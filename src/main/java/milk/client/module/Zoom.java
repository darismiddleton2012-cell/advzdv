package milk.client.module;

import net.minecraft.client.MinecraftClient;

public class Zoom extends Module {
    private int previousFov = 70;

    public Zoom() {
        super("Zoom", "Narrow your field of view for a closer look.", Category.RENDER);
    }

    @Override
    public void onEnable(MinecraftClient mc) {
        previousFov = mc.options.getFov().getValue();
        mc.options.getFov().setValue(30);
    }

    @Override
    public void onDisable(MinecraftClient mc) {
        mc.options.getFov().setValue(previousFov);
    }
}
