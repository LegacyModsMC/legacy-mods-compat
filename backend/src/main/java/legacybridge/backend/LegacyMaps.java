package legacybridge.backend;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * The land on a mod's 1.12.2 map (WR-CBE's wireless map): today's map item paints it around whoever holds it, into a map of its
 * own of the same place and scale, whose colour bytes (the same numbers as 1.12.2's) go into the mod's map.
 */
final class LegacyMaps {
    private LegacyMaps() {}

    private static final Map<String, MapItemSavedData> PAINTED = new ConcurrentHashMap<>();

    /** True when a colour changed. */
    static boolean paint(UUID id, String name, int centerX, int centerZ, int scale, byte[] colors) {
        var server = ServerLifecycleHooks.getCurrentServer();
        ServerPlayer player = server == null ? null : server.getPlayerList().getPlayer(id);
        if (player == null) return false;
        var level = (net.minecraft.server.level.ServerLevel) player.level();
        var data = PAINTED.compute(name, (k, was) -> was != null && was.dimension == level.dimension() && was.centerX == centerX && was.centerZ == centerZ ? was
                : MapItemSavedData.createFresh(centerX, centerZ, (byte) scale, false, false, level.dimension()));
        ((net.minecraft.world.item.MapItem) Items.FILLED_MAP).update(level, player, data);
        boolean changed = false;
        for (int i = 0; i < colors.length; i++) if (data.colors[i] != 0 && data.colors[i] != colors[i]) { colors[i] = data.colors[i]; changed = true; } // unpainted: keeps what was there
        return changed;
    }
}
