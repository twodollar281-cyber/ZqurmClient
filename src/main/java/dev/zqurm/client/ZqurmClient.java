package dev.zqurm.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ZqurmClient implements ClientModInitializer {
    public static final String MOD_ID = "zqurmclient";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static KeyBinding openClickGui;
    private static KeyBinding[] moduleKeys;
    private static final ModuleManager.Module[] HOTKEY_MODULES = {
            ModuleManager.FPS, ModuleManager.COORDINATES, ModuleManager.ARMOR,
            ModuleManager.KEYSTROKES, ModuleManager.CPS, ModuleManager.PING,
            ModuleManager.PERFORMANCE
    };

    @Override
    public void onInitializeClient() {
        ClientConfig.load();
        openClickGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.zqurmclient.open_click_gui", InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT, "category.zqurmclient"));
        moduleKeys = new KeyBinding[HOTKEY_MODULES.length];
        for (int i = 0; i < HOTKEY_MODULES.length; i++) {
            ModuleManager.Module module = HOTKEY_MODULES[i];
            moduleKeys[i] = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                    "key.zqurmclient.module." + module.id(), InputUtil.Type.KEYSYM,
                    GLFW.GLFW_KEY_UNKNOWN, "category.zqurmclient"));
        }
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openClickGui.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new ClientClickScreen());
            }
            for (int i = 0; i < moduleKeys.length; i++) {
                while (moduleKeys[i].wasPressed()) ModuleManager.toggle(HOTKEY_MODULES[i]);
            }
        });
        ClientHud.register();
        LOGGER.info("Zqurm Client loaded with {} toggleable modules. Press Right Shift to open the ClickGUI.",
                HOTKEY_MODULES.length);
    }
}
