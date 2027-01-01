package dev.zqurm.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;

public final class ClientHud {
    private ClientHud() {}

    public static void register() {
        HudRenderCallback.EVENT.register(ClientHud::render);
    }

    private static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) {
            return;
        }

        int x = 8;
        int y = 8;
        if (ClientFeatures.showFps) {
            String fps = "FPS  " + client.getCurrentFps();
            drawPill(context, client, fps, x, y);
            y += 18;
        }
        if (ClientFeatures.showCoordinates) {
            BlockPos pos = client.player.getBlockPos();
            String coordinates = "XYZ  " + pos.getX() + "  " + pos.getY() + "  " + pos.getZ();
            drawPill(context, client, coordinates, x, y);
        }
    }

    private static void drawPill(DrawContext context, MinecraftClient client, String value, int x, int y) {
        int width = client.textRenderer.getWidth(value) + 14;
        context.fill(x, y, x + width, y + 15, 0xB9101726);
        context.fill(x, y, x + 2, y + 15, 0xFF4C9EFF);
        context.drawTextWithShadow(client.textRenderer, value, x + 7, y + 4, 0xFFF3F7FC);
    }
}
