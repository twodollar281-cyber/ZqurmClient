package dev.zqurm.client;

import java.util.List;

/**
 * Central registry for user-facing client modules.
 * Keep module state in ClientFeatures so older config files remain compatible.
 */
public final class ModuleManager {
    public enum Group { HUD, PVP, PERFORMANCE }

    public record Module(String id, String name, String description, Group group) {}

    public static final Module FPS = new Module("fps", "FPS Counter", "Live frame-rate monitor", Group.HUD);
    public static final Module COORDINATES = new Module("coordinates", "Coordinates", "Current world position (XYZ)", Group.HUD);
    public static final Module ARMOR = new Module("armor", "Armor Status", "Equipped armor durability", Group.HUD);
    public static final Module KEYSTROKES = new Module("keystrokes", "Keystrokes", "WASD and jump input display", Group.HUD);
    public static final Module CPS = new Module("cps", "CPS Counter", "Left and right click rate", Group.PVP);
    public static final Module PING = new Module("ping", "Ping Display", "Connection latency in milliseconds", Group.PVP);
    public static final Module PERFORMANCE = new Module("performance", "Performance Profile", "Reversible graphics tuning", Group.PERFORMANCE);

    public static final List<Module> ALL = List.of(FPS, COORDINATES, ARMOR, KEYSTROKES, CPS, PING, PERFORMANCE);

    private ModuleManager() {}

    public static boolean isEnabled(Module module) {
        return switch (module.id()) {
            case "fps" -> ClientFeatures.showFps;
            case "coordinates" -> ClientFeatures.showCoordinates;
            case "armor" -> ClientFeatures.showArmorStatus;
            case "keystrokes" -> ClientFeatures.showKeystrokes;
            case "cps" -> ClientFeatures.showCps;
            case "ping" -> ClientFeatures.showPing;
            case "performance" -> ClientFeatures.performanceMode;
            default -> false;
        };
    }

    public static void setEnabled(Module module, boolean enabled) {
        switch (module.id()) {
            case "fps" -> ClientFeatures.showFps = enabled;
            case "coordinates" -> ClientFeatures.showCoordinates = enabled;
            case "armor" -> ClientFeatures.showArmorStatus = enabled;
            case "keystrokes" -> ClientFeatures.showKeystrokes = enabled;
            case "cps" -> ClientFeatures.showCps = enabled;
            case "ping" -> ClientFeatures.showPing = enabled;
            case "performance" -> ClientFeatures.performanceMode = enabled;
            default -> throw new IllegalArgumentException("Unknown Zqurm module: " + module.id());
        }
        ClientConfig.save();
    }

    public static void toggle(Module module) {
        setEnabled(module, !isEnabled(module));
    }
}
