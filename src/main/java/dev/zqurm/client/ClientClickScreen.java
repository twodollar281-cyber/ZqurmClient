package dev.zqurm.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class ClientClickScreen extends Screen {
    private static final int BACKGROUND = 0xE9101726;
    private static final int PANEL = 0xF0182639;
    private static final int PANEL_ALT = 0xF01D2D43;
    private static final int ACCENT = 0xFF4C9EFF;
    private static final int MUTED = 0xFF9AAEC5;
    private static final int WHITE = 0xFFF3F7FC;

    private String category = "HUD";
    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;

    public ClientClickScreen() {
        super(Text.literal("Zqurm Client"));
    }

    @Override
    protected void init() {
        clearChildren();
        panelWidth = Math.min(520, Math.max(300, width - 32));
        panelHeight = Math.min(340, Math.max(250, height - 32));
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        int tabY = panelTop + 62;
        int tabX = panelLeft + 18;
        int tabWidth = Math.min(112, (panelWidth - 48) / 3);
        addTab("HUD", tabX, tabY, tabWidth);
        addTab("PvP", tabX + tabWidth + 6, tabY, tabWidth);
        addTab("Survival", tabX + (tabWidth + 6) * 2, tabY, tabWidth);

        int contentX = panelLeft + 20;
        int contentY = panelTop + 112;
        int contentWidth = panelWidth - 40;
        if ("HUD".equals(category)) {
            addFeature("FPS Counter", "Shows the current frame rate.", ClientFeatures.showFps,
                    contentX, contentY, contentWidth, value -> ClientFeatures.showFps = value);
            addFeature("Coordinates", "Displays your current XYZ position.", ClientFeatures.showCoordinates,
                    contentX, contentY + 58, contentWidth, value -> ClientFeatures.showCoordinates = value);
            addFeature("Armor Status", "Armor overlay — next implementation step.", ClientFeatures.showArmorStatus,
                    contentX, contentY + 116, contentWidth, value -> ClientFeatures.showArmorStatus = value);
            addFeature("Keystrokes", "Input overlay — next implementation step.", ClientFeatures.showKeystrokes,
                    contentX, contentY + 174, contentWidth, value -> ClientFeatures.showKeystrokes = value);
        } else if ("PvP".equals(category)) {
            addInfoCard("PvP utilities", "Keystrokes, CPS and combat information are planned here. Gameplay-altering modules will remain subject to each server's rules.",
                    contentX, contentY, contentWidth, 116);
        } else {
            addInfoCard("Survival tools", "Durability, biome information and inventory quality-of-life features are planned for this section.",
                    contentX, contentY, contentWidth, 116);
        }
    }

    private void addTab(String name, int x, int y, int tabWidth) {
        addDrawableChild(ButtonWidget.builder(Text.literal(name), button -> {
            category = name;
            init();
        }).dimensions(x, y, tabWidth, 26).build());
    }

    private void addFeature(String name, String description, boolean enabled,
                            int x, int y, int w, java.util.function.Consumer<Boolean> setter) {
        addDrawableChild(ButtonWidget.builder(Text.literal(enabled ? "ON" : "OFF"), button -> {
            boolean next = !enabled;
            setter.accept(next);
            init();
        }).dimensions(x + w - 62, y + 12, 48, 24).build());
    }

    private void addInfoCard(String title, String description, int x, int y, int w, int h) {
        // The card itself is rendered in render(); this invisible child reserves no interaction.
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x99050A12);
        context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + panelHeight, BACKGROUND);
        context.fill(panelLeft, panelTop, panelLeft + panelWidth, panelTop + 3, ACCENT);

        context.drawTextWithShadow(textRenderer, "ZQURM", panelLeft + 20, panelTop + 18, WHITE);
        context.drawTextWithShadow(textRenderer, "CLIENT  /  1.20.1", panelLeft + 82, panelTop + 18, ACCENT);
        context.drawTextWithShadow(textRenderer, "CUSTOM CLIENT CONTROL CENTER", panelLeft + 20, panelTop + 38, MUTED);

        int tabY = panelTop + 62;
        int tabX = panelLeft + 18;
        int tabWidth = Math.min(112, (panelWidth - 48) / 3);
        drawTab(context, "HUD", tabX, tabY, tabWidth);
        drawTab(context, "PvP", tabX + tabWidth + 6, tabY, tabWidth);
        drawTab(context, "Survival", tabX + (tabWidth + 6) * 2, tabY, tabWidth);

        int contentX = panelLeft + 20;
        int contentY = panelTop + 102;
        int contentWidth = panelWidth - 40;
        if ("HUD".equals(category)) {
            drawFeatureCard(context, "FPS Counter", "Shows the current frame rate.", contentX, contentY, contentWidth, ClientFeatures.showFps);
            drawFeatureCard(context, "Coordinates", "Displays your current XYZ position.", contentX, contentY + 58, contentWidth, ClientFeatures.showCoordinates);
            drawFeatureCard(context, "Armor Status", "Armor overlay — next implementation step.", contentX, contentY + 116, contentWidth, ClientFeatures.showArmorStatus);
            drawFeatureCard(context, "Keystrokes", "Input overlay — next implementation step.", contentX, contentY + 174, contentWidth, ClientFeatures.showKeystrokes);
        } else if ("PvP".equals(category)) {
            drawFeatureCard(context, "PvP utilities", "Keystrokes, CPS and combat information are planned here.", contentX, contentY, contentWidth, false);
            context.drawTextWithShadow(textRenderer, "Modules will follow server rules.", contentX + 12, contentY + 42, MUTED);
        } else {
            drawFeatureCard(context, "Survival tools", "Durability, biome and inventory helpers are planned here.", contentX, contentY, contentWidth, false);
            context.drawTextWithShadow(textRenderer, "More survival features coming next.", contentX + 12, contentY + 42, MUTED);
        }

        context.drawTextWithShadow(textRenderer, "RIGHT SHIFT  •  CLOSE", panelLeft + 20,
                panelTop + panelHeight - 18, MUTED);
        super.render(context, mouseX, mouseY, delta);
    }

    private void drawTab(DrawContext context, String name, int x, int y, int w) {
        boolean selected = category.equals(name);
        context.fill(x, y, x + w, y + 26, selected ? 0xFF244D78 : PANEL_ALT);
        context.drawCenteredTextWithShadow(textRenderer, Text.literal(name), x + w / 2, y + 9,
                selected ? WHITE : MUTED);
    }

    private void drawFeatureCard(DrawContext context, String name, String description,
                                 int x, int y, int w, boolean enabled) {
        context.fill(x, y, x + w, y + 50, PANEL);
        context.fill(x, y, x + 3, y + 50, enabled ? ACCENT : 0xFF40516A);
        context.drawTextWithShadow(textRenderer, name, x + 12, y + 8, WHITE);
        context.drawTextWithShadow(textRenderer, description, x + 12, y + 27, MUTED);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
