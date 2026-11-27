package milk.client.gui;

import milk.client.MilkClient;
import milk.client.module.Category;
import milk.client.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final int PANEL_W = 118;
    private static final int HEADER_H = 18;
    private static final int ROW_H = 17;
    private static final int ACCENT = 0xFF7C5CFF;
    private static final int ACCENT_2 = 0xFF4FD1FF;

    private static final List<Panel> PANELS = new ArrayList<>();

    private static class Panel {
        final Category cat;
        int x, y;
        boolean dragging;
        int dragX, dragY;
        Panel(Category cat, int x, int y) { this.cat = cat; this.x = x; this.y = y; }
    }

    private long openedAt;
    private Module hovered;

    public ClickGuiScreen() {
        super(Text.literal("Milk Client"));
    }

    @Override
    protected void init() {
        openedAt = System.currentTimeMillis();
        if (PANELS.isEmpty()) {
            int x = 30;
            for (Category c : Category.values()) {
                PANELS.add(new Panel(c, x, 40));
                x += PANEL_W + 14;
            }
        }
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float t = Math.min(1f, (System.currentTimeMillis() - openedAt) / 180f);
        int a = (int) (150 * t);
        ctx.fillGradient(0, 0, width, height, (a << 24) | 0x0A0A14, ((a / 2) << 24) | 0x1A1030);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        renderBackground(ctx, mouseX, mouseY, delta);
        hovered = null;

        String title = "MILK CLIENT";
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, 12, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, "Right Shift to close", width / 2, 24, 0xFF8888AA);

        for (Panel p : PANELS) {
            if (p.dragging) {
                p.x = mouseX - p.dragX;
                p.y = mouseY - p.dragY;
            }
            renderPanel(ctx, p, mouseX, mouseY);
        }

        if (hovered != null) {
            String d = hovered.getDescription();
            int w = textRenderer.getWidth(d);
            int tx = Math.min(mouseX + 10, width - w - 8);
            int ty = mouseY + 10;
            ctx.fill(tx - 4, ty - 3, tx + w + 4, ty + 11, 0xF0101018);
            ctx.fill(tx - 4, ty - 3, tx - 2, ty + 11, ACCENT);
            ctx.drawTextWithShadow(textRenderer, d, tx, ty, 0xFFFFFFFF);
        }
    }

    private void renderPanel(DrawContext ctx, Panel p, int mouseX, int mouseY) {
        List<Module> mods = MilkClient.modules.byCategory(p.cat);
        int bodyH = mods.size() * ROW_H;

        ctx.fill(p.x - 1, p.y - 1, p.x + PANEL_W + 1, p.y + HEADER_H + bodyH + 1, 0x40000000);
        ctx.fillGradient(p.x, p.y, p.x + PANEL_W, p.y + HEADER_H, ACCENT, ACCENT_2);
        ctx.drawTextWithShadow(textRenderer, p.cat.label, p.x + 6, p.y + 5, 0xFFFFFFFF);
        ctx.fill(p.x, p.y + HEADER_H, p.x + PANEL_W, p.y + HEADER_H + bodyH, 0xE0141420);

        int ry = p.y + HEADER_H;
        for (Module m : mods) {
            boolean over = mouseX >= p.x && mouseX < p.x + PANEL_W && mouseY >= ry && mouseY < ry + ROW_H;
            if (over) { hovered = m; ctx.fill(p.x, ry, p.x + PANEL_W, ry + ROW_H, 0x30FFFFFF); }

            m.anim += ((m.isEnabled() ? 1f : 0f) - m.anim) * 0.25f;

            int textColor = m.isEnabled() ? 0xFFFFFFFF : 0xFF9A9AB0;
            ctx.drawTextWithShadow(textRenderer, m.getName(), p.x + 7, ry + 5, textColor);

            int pw = 18, ph = 8;
            int px = p.x + PANEL_W - pw - 7, py = ry + 4;
            int off = 0xFF2A2A3C;
            ctx.fill(px, py, px + pw, py + ph, blend(off, ACCENT, m.anim));
            int kx = px + 1 + Math.round((pw - ph) * m.anim);
            ctx.fill(kx, py + 1, kx + ph - 2, py + ph - 1, 0xFFFFFFFF);

            if (m.isEnabled()) ctx.fill(p.x, ry, p.x + 2, ry + ROW_H, ACCENT);
            ry += ROW_H;
        }
    }

    private static int blend(int a, int b, float t) {
        int r = (int) (((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = (int) (((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = (int) ((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = PANELS.size() - 1; i >= 0; i--) {
            Panel p = PANELS.get(i);
            List<Module> mods = MilkClient.modules.byCategory(p.cat);

            if (mx >= p.x && mx < p.x + PANEL_W && my >= p.y && my < p.y + HEADER_H) {
                if (button == 0) {
                    p.dragging = true;
                    p.dragX = (int) mx - p.x;
                    p.dragY = (int) my - p.y;
                    PANELS.remove(i);
                    PANELS.add(p);
                }
                return true;
            }

            int ry = p.y + HEADER_H;
            for (Module m : mods) {
                if (mx >= p.x && mx < p.x + PANEL_W && my >= ry && my < ry + ROW_H) {
                    if (button == 0) m.toggle();
                    return true;
                }
                ry += ROW_H;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        for (Panel p : PANELS) p.dragging = false;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
