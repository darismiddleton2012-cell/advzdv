package milk.client.module;

import net.minecraft.client.network.PlayerListEntry;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        modules.add(new ToggleSprint());
        modules.add(new Fullbright());
        modules.add(new Zoom());

        modules.add(new HudLine("FPS", "Show frames per second.",
                mc -> mc.getCurrentFps() + " FPS"));

        modules.add(new HudLine("Coordinates", "Show your position.",
                mc -> String.format("XYZ %.1f / %.1f / %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ())));

        modules.add(new HudLine("Ping", "Show latency to the server.", mc -> {
            if (mc.getNetworkHandler() == null) return "Ping --";
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            return e == null ? "Ping --" : "Ping " + e.getLatency() + " ms";
        }));

        modules.add(new HudLine("Direction", "Show the way you are facing.", mc -> {
            String[] dirs = {"South", "West", "North", "East"};
            int i = Math.floorMod((int) Math.floor(mc.player.getYaw() / 90.0 + 0.5), 4);
            return "Facing " + dirs[i];
        }));
    }

    public List<Module> all() { return modules; }

    public List<Module> byCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.getCategory() == c) out.add(m);
        return out;
    }
}
