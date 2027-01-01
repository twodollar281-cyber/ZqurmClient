package dev.zqurm.client.launcher;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.animation.ValueAnimator;
import android.widget.*;
import android.content.SharedPreferences;
import android.text.TextWatcher;
import android.text.Editable;
import org.json.JSONObject;
import java.util.*;

public class MainActivity extends Activity {
    private static final String PREFS = "zqurm_launcher";
    private LinearLayout root, profileRow;
    private TextView profileName, versionValue, versionMeta, status, installStatus;
    private String selectedProfile = "Player";
    private String selectedVersion = "1.20.1";
    private SharedPreferences prefs;
    private int glow = 0;
    private final List<String> versions = new ArrayList<>();
    private boolean versionsOnline = false;

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    private GradientDrawable shape(int color, int stroke, int radius) {
        GradientDrawable d = new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius));
        if (stroke != 0) d.setStroke(dp(1), stroke); return d;
    }
    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
    }
    private LinearLayout vertical() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private void pad(View v, int h, int top, int bottom) { v.setPadding(dp(h), dp(top), dp(h), dp(bottom)); }
    private LinearLayout.LayoutParams lp(int w, int h) { return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h)); }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        selectedProfile = prefs.getString("profile", "Player");
        selectedVersion = getProfileVersion(selectedProfile);
        buildUi();
        loadVersions();
    }

    private void buildUi() {
        root = vertical(); root.setPadding(dp(20), dp(22), dp(20), dp(22));
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF071326, 0xFF0B1D3B, 0xFF10152D}));
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true); scroll.addView(root); setContentView(scroll);

        LinearLayout top = new LinearLayout(this); top.setGravity(Gravity.CENTER_VERTICAL);
        top.addView(new BrandMark(this), lp(58,58));
        LinearLayout brand = vertical(); brand.setPadding(dp(12),0,0,0);
        brand.addView(text("ZQURM",23,0xFFF4F8FF,true));
        brand.addView(text("CLIENT  •  JAVA EDITION",10,0xFF6FA9FF,true));
        top.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
        TextView beta=text("BETA  02",10,0xFF9FC4FF,true); beta.setBackground(shape(0x223E8BFF,0x554D8FFF,18)); pad(beta,12,8,8); top.addView(beta);
        root.addView(top);

        TextView headline=text("Your world.\nYour client.",31,0xFFF5F8FF,true);
        headline.setPadding(0,dp(34),0,dp(8)); root.addView(headline);
        root.addView(text("A cleaner way to launch Minecraft.",14,0xFF9BAFCB,false));

        LinearLayout hero=vertical(); hero.setBackground(shape(0xFF122747,0xFF244C7D,22)); pad(hero,20,20,20);
        LinearLayout.LayoutParams heroLp=lp(-1,-2); heroLp.topMargin=dp(26); root.addView(hero,heroLp);
        LinearLayout heroTop=new LinearLayout(this); heroTop.setGravity(Gravity.CENTER_VERTICAL);
        heroTop.addView(text("MINECRAFT JAVA",12,0xFF79B5FF,true),new LinearLayout.LayoutParams(0,-2,1));
        heroTop.addView(text("LOCAL PROFILE",10,0xFF7DE0C3,true)); hero.addView(heroTop);
        TextView selected=text("Ready for your next session",20,0xFFF3F7FF,true);
        selected.setPadding(0,dp(18),0,dp(4)); hero.addView(selected);
        hero.addView(text("Each profile keeps its own selected version.",12,0xFF9DB3D1,false));

        sectionLabel("PLAYER PROFILE");
        profileRow=new LinearLayout(this); profileRow.setGravity(Gravity.CENTER_VERTICAL);
        profileRow.setBackground(shape(0xFF101F38,0xFF263E61,14)); pad(profileRow,14,13,13);
        Avatar avatar=new Avatar(this,selectedProfile); profileRow.addView(avatar,lp(38,38));
        LinearLayout profileTexts=vertical(); profileTexts.setPadding(dp(12),0,0,0);
        profileName=text(selectedProfile,15,0xFFEAF2FF,true);
        profileTexts.addView(profileName); profileTexts.addView(text("On-device local account",10,0xFF7894B8,false));
        profileRow.addView(profileTexts,new LinearLayout.LayoutParams(0,-2,1));
        profileRow.addView(text("MANAGE  ›",11,0xFF76B4FF,true));
        profileRow.setOnClickListener(v->chooseProfile()); root.addView(profileRow,lp(-1,-2));

        sectionLabel("MINECRAFT VERSION");
        LinearLayout versionRow=new LinearLayout(this); versionRow.setGravity(Gravity.CENTER_VERTICAL);
        versionRow.setBackground(shape(0xFF101F38,0xFF263E61,14)); pad(versionRow,16,13,13);
        LinearLayout versionTexts=vertical();
        versionTexts.addView(text("Java Edition release",13,0xFFEAF2FF,true));
        versionMeta=text("Loading official version list…",10,0xFF7894B8,false);
        versionMeta.setPadding(0,dp(3),0,0); versionTexts.addView(versionMeta);
        versionRow.addView(versionTexts,new LinearLayout.LayoutParams(0,-2,1));
        versionValue=text(selectedVersion+"  ▾",16,0xFF8FC5FF,true); versionRow.addView(versionValue);
        versionRow.setOnClickListener(v->chooseVersion()); root.addView(versionRow,lp(-1,64));

        TextView install=text("↓    INSTALL SELECTED VERSION",14,0xFFB8D9FF,true);
        install.setGravity(Gravity.CENTER); install.setBackground(shape(0xFF16345A,0xFF315B88,14));
        LinearLayout.LayoutParams installLp=lp(-1,52); installLp.topMargin=dp(12); root.addView(install,installLp);
        installStatus=text("Downloads verified client, libraries and game assets.",10,0xFF7894B8,false);
        installStatus.setPadding(dp(4),dp(9),dp(4),0); root.addView(installStatus);
        install.setOnClickListener(v->installSelectedVersion(install));

        TextView play=text("▶    PLAY",17,0xFF06152A,true); play.setGravity(Gravity.CENTER);
        play.setBackground(shape(0xFF69B7FF,0,16));
        LinearLayout.LayoutParams playLp=lp(-1,58); playLp.topMargin=dp(25); root.addView(play,playLp);
        play.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Runtime not connected yet")
            .setMessage("Your local profile and version choice are saved. Minecraft runtime and legitimate game authentication still need to be integrated before PLAY can start the game.")
            .setPositiveButton("Got it",null).show());

        status=text("LAUNCHER PREVIEW  •  GAME RUNTIME NOT INSTALLED",10,0xFF7894B8,false);
        status.setGravity(Gravity.CENTER); status.setPadding(0,dp(18),0,0); root.addView(status);
        TextView footer=text("ZQURMCLIENT  /  BUILT FOR YOUR NEXT ADVENTURE",9,0xFF526D91,true);
        footer.setGravity(Gravity.CENTER); footer.setPadding(0,dp(28),0,0); root.addView(footer);
        animateBrand();
    }

    private void sectionLabel(String value) {
        TextView t=text(value,11,0xFF8EACD2,true); t.setPadding(0,dp(26),0,dp(9)); root.addView(t);
    }
    private Set<String> getAccounts() {
        Set<String> set=new HashSet<>(prefs.getStringSet("local_accounts",new HashSet<String>(Arrays.asList("Player"))));
        set.add(selectedProfile); return set;
    }
    private void chooseProfile() {
        List<String> accounts=new ArrayList<>(getAccounts()); Collections.sort(accounts,String.CASE_INSENSITIVE_ORDER);
        String[] choices=new String[accounts.size()+2];
        for(int i=0;i<accounts.size();i++) choices[i]=(accounts.get(i).equals(selectedProfile)?"✓  ":"   ")+accounts.get(i);
        choices[accounts.size()]="＋  Create local profile";
        choices[accounts.size()+1]="⚙  Remove a profile";
        new AlertDialog.Builder(this).setTitle("Local profiles").setItems(choices,(d,which)->{
            if(which<accounts.size()) selectProfile(accounts.get(which));
            else if(which==accounts.size()) createProfile();
            else removeProfile();
        }).show();
    }
    private void selectProfile(String name) {
        selectedProfile=name; selectedVersion=getProfileVersion(name);
        prefs.edit().putString("profile",name).apply();
        profileName.setText(name); versionValue.setText(selectedVersion+"  ▾");
        profileRow.removeViewAt(0); profileRow.addView(new Avatar(this,name),0,lp(38,38));
    }
    private void createProfile() {
        EditText input=new EditText(this); input.setSingleLine(true); input.setHint("Username (3–16 characters)");
        input.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PERSON_NAME);
        new AlertDialog.Builder(this).setTitle("Create local profile")
            .setMessage("Saved only on this device. No online account is needed.")
            .setView(input).setNegativeButton("Cancel",null).setPositiveButton("Create",(dialog,which)->{
                String name=input.getText().toString().trim();
                if(!name.matches("[A-Za-z0-9_]{3,16}")) { message("Invalid username","Use 3–16 letters, numbers or underscores."); return; }
                for(String old:getAccounts()) if(old.equalsIgnoreCase(name)) { message("Profile exists","Choose a different username."); return; }
                Set<String> accounts=getAccounts(); accounts.add(name);
                prefs.edit().putStringSet("local_accounts",accounts).apply(); selectProfile(name);
            }).show();
    }
    private void removeProfile() {
        List<String> accounts=new ArrayList<>(getAccounts());
        for (java.util.Iterator<String> it=accounts.iterator(); it.hasNext();) {
            if (it.next().equals(selectedProfile)) it.remove();
        }
        if(accounts.isEmpty()){message("No other profiles","Create or select another profile before removing this one.");return;}
        String[] choices=accounts.toArray(new String[0]);
        new AlertDialog.Builder(this).setTitle("Remove local profile").setItems(choices,(d,which)->{
            String name=accounts.get(which);
            new AlertDialog.Builder(this).setTitle("Remove "+name+"?")
                .setMessage("This removes the local profile and its saved version from this device.")
                .setNegativeButton("Cancel",null).setPositiveButton("Remove",(x,y)->{
                    Set<String> updated=getAccounts(); updated.remove(name);
                    prefs.edit().putStringSet("local_accounts",updated).remove("version_"+name).apply();
                }).show();
        }).show();
    }
    private void message(String title,String body){new AlertDialog.Builder(this).setTitle(title).setMessage(body).setPositiveButton("OK",null).show();}
    private String getProfileVersion(String name){return prefs.getString("version_"+name,"1.20.1");}
    private void loadVersions() {
        MinecraftVersionCatalog.load((items,online)->{
            versions.clear(); versions.addAll(items); versionsOnline=online;
            if(!versions.contains(selectedVersion)) versions.add(0,selectedVersion);
            versionMeta.setText(online?versions.size()+" official releases • searchable list":"Offline list • connect to load the full official catalogue");
        });
    }
    private void installSelectedVersion(TextView button) {
        new AlertDialog.Builder(this).setTitle("Install Minecraft "+selectedVersion+"?")
            .setMessage("This downloads the official client, libraries and asset files from Mojang. It may use a large amount of mobile data and storage. Continue?")
            .setNegativeButton("Cancel",null).setPositiveButton("Download",(dialog,which)->{
                button.setEnabled(false);
                button.setText("INSTALLING…");
                installStatus.setText("Preparing verified download…");
                new VersionInstaller(this).install(selectedVersion,new VersionInstaller.Callback(){
                    public void onProgress(String message){installStatus.setText(message);}
                    public void onComplete(boolean success,String message,java.io.File directory){
                        button.setEnabled(true); button.setText("↓    INSTALL SELECTED VERSION");
                        installStatus.setText(message);
                        if(success) {
                            prefs.edit().putString("installed_"+selectedVersion,directory.getAbsolutePath()).apply();
                            new AlertDialog.Builder(MainActivity.this).setTitle("Version files downloaded")
                                .setMessage(message+"\\n\\nThe compatible Java runtime, Android graphics/input backend and launch integration are still required before this version can start.")
                                .setPositiveButton("OK",null).show();
                        } else message("Version download failed",message);
                    }
                });
            }).show();
    }

    private void chooseVersion() {
        if(versions.isEmpty()){message("Loading versions","The version catalogue is still loading. Try again in a moment.");return;}
        LinearLayout panel=vertical(); panel.setPadding(dp(16),dp(8),dp(16),dp(8));
        EditText search=new EditText(this); search.setSingleLine(true); search.setHint("Search versions, e.g. 1.8.9");
        panel.addView(search,lp(-1,48));
        ListView list=new ListView(this); panel.addView(list,new LinearLayout.LayoutParams(-1,dp(360)));
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,new ArrayList<>(versions));
        list.setAdapter(adapter);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Select Minecraft release").setView(panel)
            .setNegativeButton("Close",null).create();
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int st,int c,int a){}
            public void onTextChanged(CharSequence s,int st,int before,int count){
                adapter.getFilter().filter(s);
            }
            public void afterTextChanged(Editable e){}
        });
        list.setOnItemClickListener((parent,view,position,id)->{
            String choice=adapter.getItem(position);
            if(choice!=null){selectedVersion=choice; prefs.edit().putString("version_"+selectedProfile,choice).apply();
                versionValue.setText(choice+"  ▾"); dialog.dismiss();}
        });
        dialog.show();
    }
    private void animateBrand() {
        ValueAnimator animator=ValueAnimator.ofInt(0,1000); animator.setDuration(3200);
        animator.setRepeatCount(ValueAnimator.INFINITE); animator.setRepeatMode(ValueAnimator.REVERSE);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(a->{glow=(Integer)a.getAnimatedValue();root.invalidate();}); animator.start();
    }
    private class Avatar extends View {
        private final Paint p=new Paint(3); private final String name;
        Avatar(android.content.Context c,String n){super(c);name=n;}
        @Override protected void onDraw(Canvas c){
            float w=getWidth(),h=getHeight(); int[] colors={0xFF287CEB,0xFF805AD5,0xFF0D9488,0xFFB7791F,0xFFCA526A};
            int color=colors[Math.abs(name.hashCode())%colors.length];
            p.setColor(color);c.drawCircle(w/2,h/2,Math.min(w,h)/2,p);
            p.setColor(Color.WHITE);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(h*.42f);
            String initials=name.substring(0,Math.min(1,name.length())).toUpperCase(Locale.ROOT);
            c.drawText(initials,w/2,h*.64f,p);
        }
    }
    private class BrandMark extends View {
        private final Paint p=new Paint(3); BrandMark(android.content.Context c){super(c);}
        @Override protected void onDraw(Canvas c){
            super.onDraw(c);float w=getWidth(),h=getHeight();
            p.setShader(new LinearGradient(0,0,w,h,new int[]{0xFF287CEB,0xFF44D5D0},null,Shader.TileMode.CLAMP));
            c.drawRoundRect(0,0,w,h,dp(17),dp(17),p);p.setShader(null);
            p.setColor(0xFF07172E);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(5));p.setStrokeJoin(Paint.Join.ROUND);
            Path z=new Path();z.moveTo(w*.25f,h*.30f);z.lineTo(w*.75f,h*.30f);z.lineTo(w*.30f,h*.70f);z.lineTo(w*.75f,h*.70f);
            c.drawPath(z,p);p.setStyle(Paint.Style.FILL);p.setColor(0x55FFFFFF);
            c.drawCircle(w*.78f,h*.20f,dp(3)+(glow/1000f)*dp(2),p);
        }
    }
}
