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

    @Override
    public void onInitializeClient() {
        openClickGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.zqurmclient.open_click_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.zqurmclient"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openClickGui.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ClientClickScreen());
                }
            }
        });

        ClientHud.register();
        LOGGER.info("Zqurm Client core and ClickGUI initialised. Press Right Shift to open.");
    }
}
