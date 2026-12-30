package legacybridge.backend;

import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.tileentity.TileEntity;
import net.minecraft.server.level.ServerLevel;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Smoke: every mod tile entity the other checks left standing (machines at work, chests with things in them) is saved as its chunk
 * would save it, made again from that and saved once more: both saves must be equal, or a restart would lose something.
 */
final class LegacySmokeSavedTiles {
    private LegacySmokeSavedTiles() {}

    /** What the mods' own 1.12.2 code writes but doesn't read back (or reads as an empty stack); looked up in each class. */
    private static final java.util.Set<String> ORIGINAL = java.util.Set.of("TileQuarry.currentTaskData", "TileQuarry.currentTaskId", "TileSpringOil.totalSources",
            "TileEntityCompactSolar.Items" /* asks for a list of lists: its batteries are lost on a restart in 1.12.2 too */, "TileEntityStirlingKineticGenerator.kUBuffer",
            "TileEntityReplicator.pattern", "TileSmeltery.insidePos", "TileSmeltery.currentTank", "TileInfusionMatrix.recipeinput", "LogisticsCraftingTableTileEntity.placedBy_name" /* read as "" when never placed by a player, then written */);

    static Map<String, Object> run(ServerLevel level) {
        Map<String, Object> out = new LinkedHashMap<>();
        Map<String, Integer> same = new TreeMap<>();
        Map<String, String> differs = new TreeMap<>();
        var world = LegacyWorlds.get(level);
        for (Object o : new ArrayList<>((List<?>) world.field_147482_g)) {
            var te = (TileEntity) o;
            if (te.func_145837_r()) continue;
            String name = te.getClass().getName();
            try {
                var saved = te.func_189515_b(new NBTTagCompound());
                var again = TileEntity.func_190200_a(world, (NBTTagCompound) LegacyNbt.toLegacy(LegacyNbt.toModern(saved)));
                String lost = again == null ? "not made again" : difference(te.getClass().getSimpleName(), saved, again.func_189515_b(new NBTTagCompound()));
                if (lost == null) same.merge(name, 1, Integer::sum);
                else differs.putIfAbsent(name, lost);
            } catch (Throwable t) { differs.putIfAbsent(name, String.valueOf(t)); }
        }
        out.put("same", same);
        out.put("differs", differs);
        out.put("status", differs.isEmpty() ? "ok" : differs.size() + " kinds differ: " + differs.keySet());
        return out;
    }

    /** The first keys whose values differ, null if none. */
    private static String difference(String tile, NBTTagCompound a, NBTTagCompound b) {
        if (a.equals(b)) return null;
        List<String> out = new ArrayList<>();
        var keys = new java.util.TreeSet<String>(a.func_150296_c());
        keys.addAll(b.func_150296_c());
        for (String k : keys) if (!ORIGINAL.contains(tile + "." + k) && !java.util.Objects.equals(a.func_74781_a(k), b.func_74781_a(k))) out.add(k + ": " + cut(a.func_74781_a(k)) + " -> " + cut(b.func_74781_a(k)));
        return out.isEmpty() ? null : String.join("; ", out);
    }

    private static String cut(Object o) { String s = String.valueOf(o); return s.length() > 200 ? s.substring(0, 200) + "…" : s; }
}
