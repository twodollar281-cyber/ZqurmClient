package dev.zqurm.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ClientClickScreen extends Screen {
    private static final int BG = 0xE9101726;
    private static final int CARD = 0xF0182639;
    private static final int ACCENT = 0xFF4C9EFF;
    private static final int MUTED = 0xFF9AAEC5;
    private static final int WHITE = 0xFFF3F7FC;

    private String category = "HUD";
    private int left, top, panelWidth, panelHeight;

    public ClientClickScreen() { super(Text.literal("Zqurm Client")); }

    @Override
    protected void init() {
        clearChildren();
        panelWidth = Math.min(450, Math.max(280, width - 32));
        panelHeight = Math.min(286, Math.max(250, height - 24));
        left = (width - panelWidth) / 2;
        top = (height - panelHeight) / 2;

        int tabWidth = (panelWidth - 48) / 3;
        int tabX = left + 16;
        addTab("HUD", tabX, top + 62, tabWidth);
        addTab("PvP", tabX + tabWidth + 8, top + 62, tabWidth);
        addTab("Survival", tabX + (tabWidth + 8) * 2, top + 62, tabWidth);

        if ("HUD".equals(category)) {
            int y = top + 88;
            int w = panelWidth - 36;
            addToggle("FPS Counter", ClientFeatures.showFps, left + 18, y, w, v -> {
                ClientFeatures.showFps = v; ClientConfig.save();
            });
            addToggle("Coordinates", ClientFeatures.showCoordinates, left + 18, y + 40, w, v -> {
                ClientFeatures.showCoordinates = v; ClientConfig.save();
            });
            addToggle("Armor Status", ClientFeatures.showArmorStatus, left + 18, y + 80, w, v -> {
                ClientFeatures.showArmorStatus = v; ClientConfig.save();
            });
            addToggle("Keystrokes", ClientFeatures.showKeystrokes, left + 18, y + 120, w, v -> {
                ClientFeatures.showKeystrokes = v; ClientConfig.save();
            });
        } else if ("PvP".equals(category)) {
            int y = top + 88;
            int w = panelWidth - 36;
            addToggle("CPS Counter", ClientFeatures.showCps, left + 18, y, w, v -> {
                ClientFeatures.showCps = v; ClientConfig.save();
            });
            addToggle("Ping Display", ClientFeatures.showPing, left + 18, y + 40, w, v -> {
                ClientFeatures.showPing = v; ClientConfig.save();
            });
        } else {
            int y = top + 88;
            int w = panelWidth - 36;
            addToggle("Performance Profile", ClientFeatures.performanceMode, left + 18, y, w, v -> {
                ClientFeatures.performanceMode = v; ClientConfig.save();
            });
        }
    }

    private void addTab(String name, int x, int y, int w) {
        addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> {
            category = name;
            init();
        }).dimensions(x, y, w, 21).build());
    }

    private void addToggle(String name, boolean enabled, int x, int y, int w,
                           java.util.function.Consumer<Boolean> setter) {
        addDrawableChild(ButtonWidget.builder(Text.literal(enabled ? "ON" : "OFF"), b -> {
            setter.accept(!enabled);
            init();
        }).dimensions(x + w - 48, y + 7, 36, 18).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99050A12);
        context.fill(left, top, left + panelWidth, top + panelHeight, BG);
        float pulse = 0.5f + 0.5f * (float) Math.sin(System.currentTimeMillis() / 420.0);
        int accentWidth = (int) (panelWidth * (0.72f + pulse * 0.20f));
        context.fill(left, top, left + accentWidth, top + 3, ACCENT);
        // Original ZQURM monogram: a small animated blue tile and geometric Z.
        int logoX = left + 18, logoY = top + 12;
        context.fill(logoX, logoY, logoX + 22, logoY + 22, 0xFF2368A8);
        context.fill(logoX + 5, logoY + 5, logoX + 17, logoY + 8, WHITE);
        context.fill(logoX + 14, logoY + 8, logoX + 17, logoY + 14, WHITE);
        context.fill(logoX + 5, logoY + 14, logoX + 17, logoY + 17, WHITE);
        context.drawTextWithShadow(textRenderer, "ZQURM", left + 47, top + 17, WHITE);
        context.drawTextWithShadow(textRenderer, "CLIENT  /  1.20.1", left + 109, top + 17, ACCENT);
        context.drawTextWithShadow(textRenderer, "CLEAN • MODULAR • MOBILE-CONSCIOUS", left + 18, top + 38, MUTED);

        int tabWidth = (panelWidth - 48) / 3;
        int tabX = left + 16;
        drawTab(context, "HUD", tabX, top + 62, tabWidth);
        drawTab(context, "PvP", tabX + tabWidth + 8, top + 62, tabWidth);
        drawTab(context, "Survival", tabX + (tabWidth + 8) * 2, top + 62, tabWidth);

        int x = left + 18, y = top + 88, w = panelWidth - 36;
        if ("HUD".equals(category)) {
            drawCard(context, "FPS Counter", "Live frame-rate monitor", ClientFeatures.showFps, x, y, w);
            drawCard(context, "Coordinates", "Current world position (XYZ)", ClientFeatures.showCoordinates, x, y + 40, w);
            drawCard(context, "Armor Status", "Equipped armor and remaining durability", ClientFeatures.showArmorStatus, x, y + 80, w);
            drawCard(context, "Keystrokes", "Live WASD and jump input display", ClientFeatures.showKeystrokes, x, y + 120, w);
        } else if ("PvP".equals(category)) {
            drawCard(context, "CPS Counter", "Live left and right click rate", ClientFeatures.showCps, x, y, w);
            drawCard(context, "Ping Display", "Connection latency in milliseconds", ClientFeatures.showPing, x, y + 40, w);
            context.drawTextWithShadow(textRenderer, "Fair-play tools • no anti-cheat bypass", x + 10, y + 88, MUTED);
        } else {
            drawCard(context, "Performance Profile", "120 FPS cap • view 8 • simulation 5", ClientFeatures.performanceMode, x, y, w);
            context.drawTextWithShadow(textRenderer, "Minimal particles • clouds off • entity range 75%", x + 10, y + 42, MUTED);
            context.drawTextWithShadow(textRenderer, "Original graphics settings are restored when disabled.", x + 10, y + 56, MUTED);
        }
        context.drawTextWithShadow(textRenderer, "RIGHT SHIFT  •  CLOSE", left + 18, top + panelHeight - 17, MUTED);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawTab(DrawContext c, String name, int x, int y, int w) {
        boolean selected = category.equals(name);
        c.fill(x, y, x + w, y + 21, selected ? 0xFF244D78 : 0xFF1D2D43);
        c.drawCenteredTextWithShadow(textRenderer, Text.literal(name), x + w / 2, y + 6, selected ? WHITE : MUTED);
    }

    private void drawCard(DrawContext c, String name, String desc, boolean on, int x, int y, int w) {
        c.fill(x, y, x + w, y + 34, CARD);
        c.fill(x, y, x + 3, y + 34, on ? ACCENT : 0xFF40516A);
        c.drawTextWithShadow(textRenderer, name, x + 11, y + 5, WHITE);
        c.drawTextWithShadow(textRenderer, desc, x + 11, y + 21, MUTED);
    }

    @Override public boolean shouldPause() { return false; }
}