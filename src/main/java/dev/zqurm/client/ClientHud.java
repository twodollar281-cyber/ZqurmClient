package dev.zqurm.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.ParticlesMode;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayDeque;

public final class ClientHud {
    private static final ArrayDeque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final ArrayDeque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static boolean leftWasDown;
    private static boolean rightWasDown;
    private static Integer previousFpsLimit;
    private static Integer previousViewDistance;
    private static Integer previousSimulationDistance;
    private static Double previousEntityDistance;
    private static CloudRenderMode previousCloudMode;
    private static ParticlesMode previousParticlesMode;
    private static boolean performanceApplied;

    private ClientHud() {}
    public static void register() { HudRenderCallback.EVENT.register(ClientHud::render); }

    private static void render(DrawContext context, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        applyPerformanceProfile(client);
        updateClickCounter(client);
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
        if (ClientFeatures.showCps) {
            pill(context, client, "CPS  L " + LEFT_CLICKS.size() + "  R " + RIGHT_CLICKS.size(), x, y);
            y += 18;
        }
        if (ClientFeatures.showPing) {
            int ping = client.getNetworkHandler() == null ? -1
                    : client.getNetworkHandler().getPlayerListEntry(client.player.getUuid()) == null ? -1
                    : client.getNetworkHandler().getPlayerListEntry(client.player.getUuid()).getLatency();
            pill(context, client, "PING  " + (ping < 0 ? "—" : ping + " ms"), x, y);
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

    private static void updateClickCounter(MinecraftClient client) {
        long now = System.currentTimeMillis();
        long window = client.getWindow().getHandle();
        boolean left = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean right = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        if (left && !leftWasDown) LEFT_CLICKS.addLast(now);
        if (right && !rightWasDown) RIGHT_CLICKS.addLast(now);
        leftWasDown = left;
        rightWasDown = right;
        while (!LEFT_CLICKS.isEmpty() && now - LEFT_CLICKS.peekFirst() > 1000L) LEFT_CLICKS.removeFirst();
        while (!RIGHT_CLICKS.isEmpty() && now - RIGHT_CLICKS.peekFirst() > 1000L) RIGHT_CLICKS.removeFirst();
    }

    private static void applyPerformanceProfile(MinecraftClient client) {
        if (ClientFeatures.performanceMode && !performanceApplied) {
            previousFpsLimit = client.options.getMaxFps().getValue();
            previousViewDistance = client.options.getViewDistance().getValue();
            previousSimulationDistance = client.options.getSimulationDistance().getValue();
            previousEntityDistance = client.options.getEntityDistanceScaling().getValue();
            previousCloudMode = client.options.getCloudRenderMode().getValue();
            previousParticlesMode = client.options.getParticles().getValue();

            client.options.getMaxFps().setValue(120);
            client.options.getViewDistance().setValue(Math.min(8, previousViewDistance));
            client.options.getSimulationDistance().setValue(Math.min(5, previousSimulationDistance));
            client.options.getEntityDistanceScaling().setValue(Math.min(0.75D, previousEntityDistance));
            client.options.getCloudRenderMode().setValue(CloudRenderMode.OFF);
            client.options.getParticles().setValue(ParticlesMode.MINIMAL);
            performanceApplied = true;
            client.options.write();
        } else if (!ClientFeatures.performanceMode && performanceApplied) {
            if (previousFpsLimit != null) client.options.getMaxFps().setValue(previousFpsLimit);
            if (previousViewDistance != null) client.options.getViewDistance().setValue(previousViewDistance);
            if (previousSimulationDistance != null) client.options.getSimulationDistance().setValue(previousSimulationDistance);
            if (previousEntityDistance != null) client.options.getEntityDistanceScaling().setValue(previousEntityDistance);
            if (previousCloudMode != null) client.options.getCloudRenderMode().setValue(previousCloudMode);
            if (previousParticlesMode != null) client.options.getParticles().setValue(previousParticlesMode);
            performanceApplied = false;
            client.options.write();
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