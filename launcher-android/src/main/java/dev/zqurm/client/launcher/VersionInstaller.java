package dev.zqurm.client.launcher;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class VersionInstaller {
    interface Callback {
        void onProgress(String message);
        void onComplete(boolean success, String message, File versionDirectory);
    }
    private static final String MANIFEST = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();
    private final Context context;
    private final Handler main = new Handler(Looper.getMainLooper());

    VersionInstaller(Context context) { this.context = context.getApplicationContext(); }

    void install(String versionId, Callback callback) {
        EXECUTOR.execute(() -> {
            File versionDir = new File(new File(context.getFilesDir(), "minecraft/versions"), versionId);
            try {
                if (!versionId.matches("[A-Za-z0-9._-]{1,64}")) throw new IOException("Invalid version identifier.");
                post(callback, "Fetching official version metadata…");
                JSONObject manifest = getJson(MANIFEST);
                JSONObject selected = findVersion(manifest.getJSONArray("versions"), versionId);
                if (selected == null) throw new IOException("Version is no longer listed in Mojang's manifest.");
                String metadataUrl = selected.getString("url");
                String metadataSha1 = selected.optString("sha1", "");
                JSONObject metadata = getJsonVerified(metadataUrl, metadataSha1);
                JSONObject client = metadata.getJSONObject("downloads").getJSONObject("client");
                String clientUrl = client.getString("url");
                String clientSha1 = client.optString("sha1", "");
                long expectedSize = client.optLong("size", -1);

                if (!versionDir.exists() && !versionDir.mkdirs()) throw new IOException("Could not create version directory.");
                post(callback, "Downloading version metadata…");
                File metadataFile = new File(versionDir, versionId + ".json");
                writeJsonAtomically(metadataFile, metadata.toString(2));

                File clientJar = new File(versionDir, versionId + ".jar");
                if (clientJar.isFile() && verify(clientJar, clientSha1)) {
                    post(callback, "Client JAR already installed and verified.");
                } else {
                    post(callback, "Downloading Minecraft client JAR…");
                    downloadVerified(clientUrl, clientJar, clientSha1, expectedSize, callback);
                }
                post(callback, "Downloading compatible library artifacts…");
                int libraryCount = downloadLibraries(metadata, callback);
                post(callback, "Downloading asset index and game assets…");
                int assetCount = downloadAssets(metadata, callback);
                post(callback, "Verified client, libraries and assets.");
                finish(callback, true, "Minecraft " + versionId + " files installed: client JAR, " + libraryCount + " library artifacts and " + assetCount + " asset objects.", versionDir);
            } catch (Exception e) {
                finish(callback, false, "Installation failed: " + safeMessage(e), versionDir);
            }
        });
    }

    private int downloadLibraries(JSONObject metadata, Callback callback) throws Exception {
        JSONArray libraries=metadata.optJSONArray("libraries");
        if(libraries==null)return 0;
        File root=new File(context.getFilesDir(),"minecraft/libraries");
        int installed=0;
        for(int i=0;i<libraries.length();i++) {
            JSONObject lib=libraries.optJSONObject(i);
            if(lib==null || !allowedOnAndroid(lib.optJSONArray("rules")))continue;
            JSONObject downloads=lib.optJSONObject("downloads");
            JSONObject artifact=downloads==null?null:downloads.optJSONObject("artifact");
            if(artifact==null)continue;
            String relative=artifact.optString("path","");
            String url=artifact.optString("url","");
            if(relative.isEmpty()||url.isEmpty())continue;
            File target=safeChild(root,relative);
            String hash=artifact.optString("sha1","");
            long size=artifact.optLong("size",-1);
            if(!verify(target,hash))downloadVerified(url,target,hash,size,callback);
            installed++;
            if(installed%8==0)post(callback,"Libraries: "+installed+" downloaded/verified…");
        }
        return installed;
    }

    private boolean allowedOnAndroid(JSONArray rules) {
        if(rules==null||rules.length()==0)return true;
        boolean allowed=false;
        for(int i=0;i<rules.length();i++) {
            JSONObject rule=rules.optJSONObject(i);
            if(rule==null)continue;
            JSONObject os=rule.optJSONObject("os");
            if(os!=null) {
                String name=os.optString("name","");
                if(!name.isEmpty() && !"android".equals(name))continue;
            }
            allowed="allow".equals(rule.optString("action"));
        }
        return allowed;
    }

    private int downloadAssets(JSONObject metadata, Callback callback) throws Exception {
        JSONObject assetIndex=metadata.optJSONObject("assetIndex");
        if(assetIndex==null)throw new IOException("Version metadata has no asset index.");
        String indexId=assetIndex.optString("id","");
        String indexUrl=assetIndex.optString("url","");
        if(indexId.isEmpty()||indexUrl.isEmpty())throw new IOException("Asset index metadata is incomplete.");
        JSONObject index=getJsonVerified(indexUrl,assetIndex.optString("sha1",""));
        File assetsRoot=new File(context.getFilesDir(),"minecraft/assets");
        File indexes=new File(assetsRoot,"indexes");
        if(!indexes.exists()&&!indexes.mkdirs())throw new IOException("Could not create asset index directory.");
        writeJsonAtomically(new File(indexes,indexId+".json"),index.toString());
        JSONObject objects=index.optJSONObject("objects");
        if(objects==null)throw new IOException("Asset index has no objects map.");
        int total=objects.length(),done=0;
        java.util.Iterator<String> keys=objects.keys();
        while(keys.hasNext()) {
            String logicalName=keys.next();
            JSONObject item=objects.optJSONObject(logicalName);
            if(item==null)continue;
            String hash=item.optString("hash","");
            long size=item.optLong("size",-1);
            if(hash.length()!=40)throw new IOException("Invalid asset hash for "+logicalName);
            String prefix=hash.substring(0,2);
            File target=safeChild(new File(assetsRoot,"objects"),prefix+"/"+hash);
            if(!verify(target,hash))downloadVerified("https://resources.download.minecraft.net/"+prefix+"/"+hash,target,hash,size,callback);
            done++;
            if(done%40==0||done==total)post(callback,"Game assets: "+done+" / "+total);
        }
        return done;
    }

    private File safeChild(File root,String relative)throws IOException {
        File base=root.getCanonicalFile();
        File target=new File(base,relative).getCanonicalFile();
        String basePath=base.getPath()+File.separator;
        if(!target.getPath().startsWith(basePath))throw new IOException("Unsafe download path in version metadata.");
        File parent=target.getParentFile();
        if(!parent.exists()&&!parent.mkdirs())throw new IOException("Could not create download directory.");
        return target;
    }

    private JSONObject findVersion(JSONArray entries, String id) {
        for (int i=0;i<entries.length();i++) {
            JSONObject item=entries.optJSONObject(i);
            if (item != null && id.equals(item.optString("id"))) return item;
        }
        return null;
    }
    private JSONObject getJson(String url) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setConnectTimeout(15000); c.setReadTimeout(25000); c.setRequestProperty("User-Agent","ZqurmClient/0.3");
        try(InputStream in=c.getInputStream(); ByteArrayOutputStream out=new ByteArrayOutputStream()) {
            copy(in,out); return new JSONObject(out.toString("UTF-8"));
        } finally { c.disconnect(); }
    }
    private JSONObject getJsonVerified(String url,String sha1) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setConnectTimeout(15000); c.setReadTimeout(25000); c.setRequestProperty("User-Agent","ZqurmClient/0.3");
        try(InputStream in=c.getInputStream(); ByteArrayOutputStream out=new ByteArrayOutputStream()) {
            copy(in,out); byte[] bytes=out.toByteArray();
            if(!sha1.isEmpty() && !sha1.equalsIgnoreCase(sha1(bytes))) throw new IOException("Version metadata SHA-1 verification failed.");
            return new JSONObject(new String(bytes,"UTF-8"));
        } finally { c.disconnect(); }
    }
    private void downloadVerified(String url,File destination,String expectedSha1,long expectedSize,Callback callback) throws Exception {
        File part=new File(destination.getParentFile(),destination.getName()+".part");
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setConnectTimeout(20000); c.setReadTimeout(45000); c.setRequestProperty("User-Agent","ZqurmClient/0.3");
        try {
            long total=0;
            try(InputStream in=c.getInputStream(); FileOutputStream out=new FileOutputStream(part)) {
                byte[] buffer=new byte[65536]; int read;
                while((read=in.read(buffer))!=-1){out.write(buffer,0,read);total+=read;}
                out.getFD().sync();
            }
            if(expectedSize>0 && total!=expectedSize) throw new IOException("Downloaded file size does not match Mojang metadata.");
            if(!expectedSha1.isEmpty() && !expectedSha1.equalsIgnoreCase(sha1(part))) throw new IOException("Client JAR SHA-1 verification failed.");
            if(destination.exists() && !destination.delete()) throw new IOException("Could not replace old client JAR.");
            if(!part.renameTo(destination)) throw new IOException("Could not finalize downloaded client JAR.");
        } catch(Exception e) { part.delete(); throw e; }
        finally { c.disconnect(); }
    }
    private void writeJsonAtomically(File file,String value) throws Exception {
        File temp=new File(file.getParentFile(),file.getName()+".part");
        try(FileOutputStream out=new FileOutputStream(temp)){out.write(value.getBytes("UTF-8"));out.getFD().sync();}
        if(file.exists()&&!file.delete())throw new IOException("Could not replace version metadata.");
        if(!temp.renameTo(file))throw new IOException("Could not finalize version metadata.");
    }
    private boolean verify(File file,String expected) {
        if(expected==null||expected.isEmpty())return file.isFile()&&file.length()>0;
        try{return file.isFile()&&expected.equalsIgnoreCase(sha1(file));}catch(Exception ignored){return false;}
    }
    private String sha1(File file)throws Exception{
        MessageDigest digest=MessageDigest.getInstance("SHA-1");
        try(InputStream in=new FileInputStream(file)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)digest.update(b,0,n);}
        return hex(digest.digest());
    }
    private String sha1(byte[] bytes)throws Exception{return hex(MessageDigest.getInstance("SHA-1").digest(bytes));}
    private String hex(byte[] bytes){StringBuilder s=new StringBuilder();for(byte b:bytes)s.append(String.format(Locale.ROOT,"%02x",b&255));return s.toString();}
    private void copy(InputStream in,OutputStream out)throws IOException{byte[] b=new byte[32768];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}
    private String safeMessage(Exception e){String m=e.getMessage();return m==null||m.trim().isEmpty()?e.getClass().getSimpleName():m;}
    private void post(Callback cb,String message){main.post(()->cb.onProgress(message));}
    private void finish(Callback cb,boolean success,String message,File dir){main.post(()->cb.onComplete(success,message,dir));}
}
