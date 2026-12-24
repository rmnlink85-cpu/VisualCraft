package dev.visualcraft;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

/** First-run settings screen with animated entrance, hover states and live preview. */
public final class VisualCraftScreen extends Screen {
    private final Screen parent;
    private final Animation entrance = new Animation(0.0);
    private final Animation chatHover = new Animation(0.0);
    private final Animation uiHover = new Animation(0.0);
    private final Animation inventoryHover = new Animation(0.0);
    private final Animation previewPulse = new Animation(0.0);
    private long lastPreviewPulse;
    private int panelX, panelY, panelW, panelH;

    public VisualCraftScreen(Screen parent) {
        super(Text.literal("VisualCraft Settings"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        panelW = Math.min(330, width - 32);
        panelH = 244;
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        entrance.animateTo(1.0, scaled(260), Animation.Easing.EASE_OUT_CUBIC);
        addDrawableChild(ButtonWidget.builder(toggleLabel("Chat animations", VisualCraftConfig.get().chatAnimations), b -> {
            VisualCraftConfig.get().chatAnimations = !VisualCraftConfig.get().chatAnimations;
            VisualCraftConfig.get().save(); b.setMessage(toggleLabel("Chat animations", VisualCraftConfig.get().chatAnimations));
        }).dimensions(panelX + 18, panelY + 62, panelW - 36, 20).build());
        addDrawableChild(ButtonWidget.builder(toggleLabel("Interface animations", VisualCraftConfig.get().interfaceAnimations), b -> {
            VisualCraftConfig.get().interfaceAnimations = !VisualCraftConfig.get().interfaceAnimations;
            VisualCraftConfig.get().save(); b.setMessage(toggleLabel("Interface animations", VisualCraftConfig.get().interfaceAnimations));
        }).dimensions(panelX + 18, panelY + 87, panelW - 36, 20).build());
        addDrawableChild(ButtonWidget.builder(toggleLabel("Inventory animations", VisualCraftConfig.get().inventoryAnimations), b -> {
            VisualCraftConfig.get().inventoryAnimations = !VisualCraftConfig.get().inventoryAnimations;
            VisualCraftConfig.get().save(); b.setMessage(toggleLabel("Inventory animations", VisualCraftConfig.get().inventoryAnimations));
        }).dimensions(panelX + 18, panelY + 112, panelW - 36, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Animation speed: " + speedLabel()), b -> {
            VisualCraftConfig config = VisualCraftConfig.get();
            config.animationScale = config.animationScale >= 1.75 ? 0.5 : config.animationScale + 0.25;
            config.save(); b.setMessage(Text.literal("Animation speed: " + speedLabel()));
        }).dimensions(panelX + 18, panelY + 137, panelW - 36, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
                .dimensions(panelX + 18, panelY + 207, panelW - 36, 20).build());
    }

    private static long scaled(long base) {
        return Math.max(60L, Math.round(base * VisualCraftConfig.get().animationScale));
    }

    private static Text toggleLabel(String name, boolean enabled) {
        return Text.literal(name + ": " + (enabled ? "ON" : "OFF"));
    }

    private static String speedLabel() {
        return String.format(java.util.Locale.ROOT, "%.2fx", VisualCraftConfig.get().animationScale);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        double progress = entrance.value();
        int alpha = (int) (progress * 150);
        context.fill(0, 0, width, height, (alpha << 24));
        int yOffset = (int) ((1.0 - progress) * 14);
        int x = panelX;
        int y = panelY + yOffset;
        context.fill(x, y, x + panelW, y + panelH, 0xF0181818);
        context.fill(x, y, x + panelW, y + 1, 0xFF777777);
        context.fill(x, y, x + 1, y + panelH, 0xFF555555);
        context.drawText(textRenderer, "VISUALCRAFT", x + 18, y + 15, 0xFFFFFFFF, false);
        context.drawText(textRenderer, "Smooth experience · v0.1.0", x + 18, y + 31, 0xFFAAAAAA, false);
        context.fill(x + 18, y + 49, x + panelW - 18, y + 50, 0xFF454545);

        if (VisualCraftConfig.get().previewEnabled) {
            long now = System.currentTimeMillis();
            if (now - lastPreviewPulse > 1100) {
                lastPreviewPulse = now;
                previewPulse.animateTo(1.0, scaled(360), Animation.Easing.EASE_OUT_CUBIC);
            }
            double pulse = previewPulse.value();
            if (pulse >= 0.99) previewPulse.animateTo(0.0, scaled(600), Animation.Easing.EASE_IN_OUT_CUBIC);
            int glow = (int) (20 + 20 * pulse);
            context.fill(x + 18, y + 174, x + panelW - 18, y + 198, 0xFF252525);
            context.fill(x + 23, y + 179, x + 27 + glow / 4, y + 193, 0xFF8A8A8A);
            context.drawText(textRenderer, "Preview: smooth UI feedback", x + 34, y + 182, 0xFFE0E0E0, false);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
