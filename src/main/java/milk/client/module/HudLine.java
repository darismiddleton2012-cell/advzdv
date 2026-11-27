package milk.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.util.function.Function;

public class HudLine extends Module {
    private final Function<MinecraftClient, String> text;

    public HudLine(String name, String description, Function<MinecraftClient, String> text) {
        super(name, description, Category.HUD);
        this.text = text;
    }

    @Override public boolean hasHud() { return true; }

    @Override
    public int renderHud(DrawContext ctx, MinecraftClient mc, int x, int y) {
        String s = text.apply(mc);
        int w = mc.textRenderer.getWidth(s);
        ctx.fill(x - 2, y - 2, x + w + 4, y + 10, 0x90101018);
        ctx.fill(x - 2, y - 2, x, y + 10, 0xFF7C5CFF);
        ctx.drawTextWithShadow(mc.textRenderer, s, x + 3, y, 0xFFFFFFFF);
        return 14;
    }
}
