package dev.zqurm.client.launcher;

import android.os.Handler;
import android.os.Looper;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class MinecraftVersionCatalog {
    interface Callback { void onLoaded(List<String> versions, boolean online); }
    private static final String MANIFEST = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json";
    private static final ExecutorService EXECUTOR = Executors.newSingleThreadExecutor();

    static void load(Callback callback) {
        EXECUTOR.execute(() -> {
            List<String> versions = new ArrayList<>();
            boolean online = false;
            HttpURLConnection connection = null;
            try {
                connection = (HttpURLConnection) new URL(MANIFEST).openConnection();
                connection.setConnectTimeout(9000);
                connection.setReadTimeout(12000);
                connection.setRequestProperty("User-Agent", "ZqurmClient/0.2");
                StringBuilder body = new StringBuilder();
                try (BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), "UTF-8"))) {
                    String line;
                    while ((line = reader.readLine()) != null) body.append(line);
                }
                JSONObject manifest = new JSONObject(body.toString());
                JSONArray entries = manifest.getJSONArray("versions");
                for (int i = 0; i < entries.length(); i++) {
                    JSONObject entry = entries.getJSONObject(i);
                    if ("release".equals(entry.optString("type"))) versions.add(entry.optString("id"));
                }
                online = !versions.isEmpty();
            } catch (Exception ignored) {
                versions.clear();
                String[] fallback = {"1.21.11","1.21.10","1.21.9","1.21.8","1.21.7","1.21.6","1.21.5","1.21.4","1.21.3","1.21.2","1.21.1","1.21","1.20.6","1.20.5","1.20.4","1.20.3","1.20.2","1.20.1","1.20","1.19.4","1.19.3","1.19.2","1.19.1","1.19","1.18.2","1.18.1","1.18","1.17.1","1.17","1.16.5","1.16.4","1.16.3","1.16.2","1.16.1","1.16","1.15.2","1.14.4","1.13.2","1.12.2","1.11.2","1.10.2","1.9.4","1.8.9","1.7.10"};
                for (String v : fallback) versions.add(v);
            } finally {
                if (connection != null) connection.disconnect();
            }
            final boolean isOnline = online;
            new Handler(Looper.getMainLooper()).post(() -> callback.onLoaded(versions, isOnline));
        });
    }
}
