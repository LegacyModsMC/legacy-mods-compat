package legacybridge.backend;

import com.mojang.serialization.Dynamic;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Vanilla items across the 1.13 flattening and later renames (planks:1 is spruce_planks now), worked out
 * by the game's own world-upgrade data fixers from 1.12.2's data version, not a hand-written table.
 */
final class LegacyFlattening {
    private LegacyFlattening() {}

    /** 1.12.2's world data version. */
    private static final int DATA_1_12_2 = 1343;

    private static final Map<String, String> UP = new ConcurrentHashMap<>();
    private static Map<Item, Object[]> down; // modern item -> {legacy item, meta}

    /** The modern item id for a 1.12.2 vanilla item id and metadata, or null if it no longer exists. */
    static String modernId(String legacyId, int meta) {
        String r = UP.computeIfAbsent(legacyId + "@" + meta, k -> {
            CompoundTag old = new CompoundTag();
            old.putString("id", legacyId);
            old.putByte("Count", (byte) 1);
            old.putShort("Damage", (short) meta);
            try {
                var fixed = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<>(NbtOps.INSTANCE, old),
                        DATA_1_12_2, SharedConstants.getCurrentVersion().dataVersion().version());
                String id = fixed.get("id").asString("");
                return BuiltInRegistries.ITEM.containsKey(Identifier.parse(id)) && !id.equals("minecraft:air") ? id : "";
            } catch (RuntimeException e) {
                return "";
            }
        });
        return r.isEmpty() ? null : r;
    }

    /** The 1.12.2 vanilla item and metadata a modern vanilla item came from, or null. */
    static synchronized Object[] legacy(Item modern) {
        if (down == null) {
            Map<Item, Object[]> m = new HashMap<>();
            for (Object k : ForgeRegistries.ITEMS.getKeys()) {
                if (!k.toString().startsWith("minecraft:")) continue;
                var item = (legacybridge.v1122.net.minecraft.item.Item) ForgeRegistries.ITEMS.getValue((ResourceLocation) k);
                int metas = item.func_77614_k() ? 16 : 1; // getHasSubtypes
                for (int meta = 0; meta < metas; meta++) {
                    String id = modernId(k.toString(), meta);
                    if (id != null) m.putIfAbsent(BuiltInRegistries.ITEM.getValue(Identifier.parse(id)), new Object[]{item, meta});
                }
            }
            down = m;
            LegacyBridgeMod.LOG.info("vanilla item flattening: {} modern items map back to 1.12.2", m.size());
        }
        return down.get(modern);
    }
}
