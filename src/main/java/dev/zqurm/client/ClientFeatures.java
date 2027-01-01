package dev.zqurm.client;

/**
 * Runtime feature switches used by the ClickGUI and HUD.
 * Settings persistence will be added in the configuration milestone.
 */
public final class ClientFeatures {
    private ClientFeatures() {}

    public static boolean showFps = true;
    public static boolean showCoordinates = true;
    public static boolean showArmorStatus = false;
    public static boolean showKeystrokes = false;
}
