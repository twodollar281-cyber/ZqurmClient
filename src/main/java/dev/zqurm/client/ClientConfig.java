package dev.zqurm.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.MinecraftClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ClientConfig {
    private ClientConfig() {}
    private static Path path() {
        return MinecraftClient.getInstance().runDirectory.toPath().resolve("config").resolve("zqurmclient.json");
    }
    public static void load() {
        Path file = path();
        if (!Files.exists(file)) return;
        try {
            JsonObject json = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            ClientFeatures.showFps = read(json, "showFps", true);
            ClientFeatures.showCoordinates = read(json, "showCoordinates", true);
            ClientFeatures.showArmorStatus = read(json, "showArmorStatus", true);
            ClientFeatures.showKeystrokes = read(json, "showKeystrokes", true);
            ClientFeatures.showCps = read(json, "showCps", true);
            ClientFeatures.showPing = read(json, "showPing", true);
            ClientFeatures.performanceMode = read(json, "performanceMode", false);
        } catch (Exception e) {
            ZqurmClient.LOGGER.warn("Could not load Zqurm Client settings; defaults will be used.", e);
        }
    }
    private static boolean read(JsonObject json, String key, boolean fallback) {
        return json.has(key) ? json.get(key).getAsBoolean() : fallback;
    }
    public static void save() {
        JsonObject json = new JsonObject();
        json.addProperty("showFps", ClientFeatures.showFps);
        json.addProperty("showCoordinates", ClientFeatures.showCoordinates);
        json.addProperty("showArmorStatus", ClientFeatures.showArmorStatus);
        json.addProperty("showKeystrokes", ClientFeatures.showKeystrokes);
        json.addProperty("showCps", ClientFeatures.showCps);
        json.addProperty("showPing", ClientFeatures.showPing);
        json.addProperty("performanceMode", ClientFeatures.performanceMode);
        try {
            Path file = path();
            Files.createDirectories(file.getParent());
            Files.writeString(file, json.toString());
        } catch (IOException e) {
            ZqurmClient.LOGGER.warn("Could not save Zqurm Client settings.", e);
        }
    }
}