package lizardcore.tweaks;

import lizardcore.Features;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

public final class Fuels {
    private Fuels() {}

    public static void register() {
        if (!Features.on("strict_fuels")) return;
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, (FurnaceFuelBurnTimeEvent e) -> {
            FurnaceFuel fuel = e.getItemStack().getItemHolder().getData(NeoForgeDataMaps.FURNACE_FUELS);
            e.setBurnTime(fuel == null ? 0 : fuel.burnTime());
        });
    }
}
