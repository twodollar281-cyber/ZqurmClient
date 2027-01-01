package dev.zqurm.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

public final class ClientHud {
    private ClientHud() {}
    public static void register() { HudRenderCallback.EVENT.register(ClientHud::render); }

    private static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        int x = 8, y = 8;
        if (ClientFeatures.showFps) {
            pill(context, client, "FPS  " + client.getCurrentFps(), x, y);
            y += 18;
        }
        if (ClientFeatures.showCoordinates) {
            BlockPos pos = client.player.getBlockPos();
            pill(context, client, "XYZ  " + pos.getX() + "  " + pos.getY() + "  " + pos.getZ(), x, y);
            y += 18;
        }
        if (ClientFeatures.showArmorStatus) {
            for (ItemStack stack : client.player.getArmorItems()) {
                if (stack.isEmpty()) continue;
                int remaining = stack.getMaxDamage() - stack.getDamage();
                int max = stack.getMaxDamage();
                String label = stack.getName().getString() + "  " + (max == 0 ? "—" : remaining + "/" + max);
                pill(context, client, label, x, y);
                y += 18;
            }
        }
        if (ClientFeatures.showKeystrokes) {
            long window = client.getWindow().getHandle();
            boolean w = key(window, GLFW.GLFW_KEY_W), a = key(window, GLFW.GLFW_KEY_A);
            boolean s = key(window, GLFW.GLFW_KEY_S), d = key(window, GLFW.GLFW_KEY_D);
            boolean jump = client.options.jumpKey.isPressed();
            keyBox(context, client, "W", x + 25, y, w);
            keyBox(context, client, "A", x, y + 23, a);
            keyBox(context, client, "S", x + 25, y + 23, s);
            keyBox(context, client, "D", x + 50, y + 23, d);
            keyBox(context, client, "JUMP", x + 78, y + 23, jump);
        }
    }

    private static boolean key(long window, int code) { return GLFW.glfwGetKey(window, code) == GLFW.GLFW_PRESS; }
    private static void keyBox(DrawContext c, MinecraftClient client, String text, int x, int y, boolean active) {
        int width = text.length() > 1 ? 48 : 22;
        c.fill(x, y, x + width, y + 20, active ? 0xFF245D91 : 0xC9101726);
        c.drawCenteredTextWithShadow(client.textRenderer, text, x + width / 2, y + 6, 0xFFF3F7FC);
    }
    private static void pill(DrawContext c, MinecraftClient client, String value, int x, int y) {
        int width = client.textRenderer.getWidth(value) + 14;
        c.fill(x, y, x + width, y + 15, 0xB9101726);
        c.fill(x, y, x + 2, y + 15, 0xFF4C9EFF);
        c.drawTextWithShadow(client.textRenderer, value, x + 7, y + 4, 0xFFF3F7FC);
    }
}