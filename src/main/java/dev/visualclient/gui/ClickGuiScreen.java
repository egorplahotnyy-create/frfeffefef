package dev.visualclient.gui;

import dev.visualclient.Config;
import dev.visualclient.Module;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class ClickGuiScreen extends Screen {
    private static final int W = 100, H = 16, GAP = 8;
    private static final int COLS = Module.Category.values().length;

    public ClickGuiScreen() {
        super(Text.literal("Visual Client"));
    }

    private int left() {
        return (width - (W * COLS + GAP * (COLS - 1))) / 2;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        int x = left();
        for (Module.Category category : Module.Category.values()) {
            int y = 30;
            ctx.fill(x, y, x + W, y + H, Config.accent());
            ctx.drawCenteredTextWithShadow(textRenderer, category.name(), x + W / 2, y + 4, 0xFFFFFFFF);
            y += H;
            for (Module m : Module.values()) {
                if (m.category != category) continue;
                boolean hover = inside(mouseX, mouseY, x, y, W, H);
                ctx.fill(x, y, x + W, y + H, hover ? 0xF02A2A33 : 0xE016161C);
                if (m.enabled) ctx.fill(x, y, x + 2, y + H, Config.accent());
                String label = m == Module.ZOOM ? m.title + " x" + Config.zoom
                        : m == Module.KILLER ? m.title + ": " + Config.KILLER_MODES[Config.killerMode] : m.title;
                ctx.drawTextWithShadow(textRenderer, label, x + 6, y + 4, m.enabled ? Config.accent() : 0xFFAAAAAA);
                y += H;
            }
            x += W + GAP;
        }
        button(ctx, mouseX, mouseY, left(), "Theme: " + Config.THEMES[Config.theme]);
        button(ctx, mouseX, mouseY, left() + W + GAP, "Edit HUD");
        ctx.drawCenteredTextWithShadow(textRenderer, "ЛКМ: вкл/выкл   ПКМ: Zoom - кратность, Killer - цели",
                width / 2, 16, 0xFFCCCCCC);
    }

    private void button(DrawContext ctx, int mx, int my, int x, String label) {
        int y = height - 30;
        ctx.fill(x, y, x + W, y + H, inside(mx, my, x, y, W, H) ? 0xF02A2A33 : 0xE016161C);
        ctx.drawCenteredTextWithShadow(textRenderer, label, x + W / 2, y + 4, 0xFFFFFFFF);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mx = click.x(), my = click.y();
        int x = left();
        for (Module.Category category : Module.Category.values()) {
            int y = 30 + H;
            for (Module m : Module.values()) {
                if (m.category != category) continue;
                if (inside(mx, my, x, y, W, H)) {
                    if (click.button() == 1 && m == Module.ZOOM) nextZoom();
                    else if (click.button() == 1 && m == Module.KILLER)
                        Config.killerMode = (Config.killerMode + 1) % Config.KILLER_MODES.length;
                    else if (click.button() == 0) m.enabled = !m.enabled;
                    return true;
                }
                y += H;
            }
            x += W + GAP;
        }
        if (inside(mx, my, left(), height - 30, W, H)) {
            Config.theme = (Config.theme + 1) % Config.THEMES.length;
            return true;
        }
        if (inside(mx, my, left() + W + GAP, height - 30, W, H)) {
            client.setScreen(new HudEditorScreen(this));
            return true;
        }
        return super.mouseClicked(click, doubled);
    }

    private static void nextZoom() {
        int i = 0;
        while (i < Config.ZOOMS.length && Config.ZOOMS[i] <= Config.zoom) i++;
        Config.zoom = Config.ZOOMS[i % Config.ZOOMS.length];
    }

    @Override
    public void removed() {
        Config.save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
