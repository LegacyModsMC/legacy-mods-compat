package legacybridge.backend;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import legacybridge.v1122.net.minecraft.enchantment.Enchantment;
import legacybridge.v1122.net.minecraft.enchantment.EnumEnchantmentType;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.nbt.NBTTagList;

/**
 * Enchantments across the bridge: a legacy stack's 1.12.2 "ench" list (id, lvl) and the modern stack's enchantments
 * component are the same enchantments, matched by name (1.12.2's sweeping is today's sweeping_edge). A modern
 * enchanting table or anvil thus reaches legacy items, and a mod's own enchanting reaches the modern game.
 */
final class LegacyEnchantments {
    private LegacyEnchantments() {}

    static String modernName(String legacy) { return legacy.equals("sweeping") ? "sweeping_edge" : legacy; }
    private static Identifier modernId(Enchantment e) {
        var n = e.getRegistryName();
        return Identifier.fromNamespaceAndPath(n.func_110624_b(), n.func_110624_b().equals("minecraft") ? modernName(n.func_110623_a()) : n.func_110623_a());
    }
    /** The 1.12.2 enchantment of that modern name, null if 1.12.2 and the mods have none. */
    private static Enchantment legacy(Identifier modern) { return Enchantment.func_180305_b(modern.equals(Identifier.withDefaultNamespace("sweeping_edge")) ? "sweeping" : modern.toString()); }

    /**
     * Moves the legacy tag's "ench" entries that have a modern enchantment into out's enchantments component; entries
     * without one stay in the tag. Returns the tag to keep as custom data (a copy when changed). No server: unchanged.
     */
    static NBTTagCompound toModern(NBTTagCompound tag, ItemStack out) {
        if (tag == null || !tag.func_150297_b("ench", 9)) return tag;
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return tag;
        var lookup = server.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        NBTTagList list = tag.func_150295_c("ench", 10), left = new NBTTagList();
        var enchantments = new ItemEnchantments.Mutable(out.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        boolean moved = false;
        for (int i = 0; i < list.func_74745_c(); i++) {
            NBTTagCompound e = list.func_150305_b(i);
            Enchantment legacy = Enchantment.func_185262_c(e.func_74765_d("id"));
            var holder = legacy == null ? java.util.Optional.<net.minecraft.core.Holder.Reference<net.minecraft.world.item.enchantment.Enchantment>>empty()
                    : lookup.get(ResourceKey.create(Registries.ENCHANTMENT, modernId(legacy)));
            if (holder.isPresent()) { enchantments.set(holder.get(), e.func_74765_d("lvl")); moved = true; }
            else left.func_74742_a(e.func_74737_b());
        }
        if (!moved) return tag;
        out.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
        NBTTagCompound copy = tag.func_74737_b();
        if (left.func_82582_d()) copy.func_82580_o("ench"); else copy.func_74782_a("ench", left);
        return copy.func_82582_d() ? null : copy;
    }

    /** m's enchantments that 1.12.2 never had (density, wind burst). */
    static ItemEnchantments newer(ItemStack m) {
        var all = m.get(DataComponents.ENCHANTMENTS);
        if (all == null || all.isEmpty()) return ItemEnchantments.EMPTY;
        var left = new ItemEnchantments.Mutable(all);
        left.removeIf(h -> h.unwrapKey().map(k -> legacy(k.identifier()) != null).orElse(false));
        return left.toImmutable();
    }

    /** Appends m's modern enchantments that existed in 1.12.2 to the legacy stack's "ench" list (newer ones are left out). */
    static void toLegacy(ItemStack m, legacybridge.v1122.net.minecraft.item.ItemStack out) {
        ItemEnchantments enchantments = m.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null || enchantments.isEmpty()) return;
        for (var entry : enchantments.entrySet()) {
            Enchantment legacy = entry.getKey().unwrapKey().map(k -> legacy(k.identifier())).orElse(null);
            if (legacy != null) out.func_77966_a(legacy, entry.getIntValue());
        }
    }

    // ---- mods' own enchantments: data-pack files with the rules their code gives

    private static final java.util.Map<EnumEnchantmentType, List<String>> TODAY = java.util.Map.ofEntries( // the modern items of a 1.12.2 type, newer ones too
            java.util.Map.entry(EnumEnchantmentType.ALL, List.of("#minecraft:enchantable/durability")), java.util.Map.entry(EnumEnchantmentType.BREAKABLE, List.of("#minecraft:enchantable/durability")),
            java.util.Map.entry(EnumEnchantmentType.ARMOR, List.of("#minecraft:enchantable/armor")), java.util.Map.entry(EnumEnchantmentType.ARMOR_FEET, List.of("#minecraft:enchantable/foot_armor")),
            java.util.Map.entry(EnumEnchantmentType.ARMOR_LEGS, List.of("#minecraft:enchantable/leg_armor")), java.util.Map.entry(EnumEnchantmentType.ARMOR_CHEST, List.of("#minecraft:enchantable/chest_armor")),
            java.util.Map.entry(EnumEnchantmentType.ARMOR_HEAD, List.of("#minecraft:enchantable/head_armor")), java.util.Map.entry(EnumEnchantmentType.WEAPON, List.of("#minecraft:swords")),
            java.util.Map.entry(EnumEnchantmentType.DIGGER, List.of("#minecraft:axes", "#minecraft:pickaxes", "#minecraft:shovels")), java.util.Map.entry(EnumEnchantmentType.FISHING_ROD, List.of("#minecraft:enchantable/fishing")),
            java.util.Map.entry(EnumEnchantmentType.BOW, List.of("#minecraft:enchantable/bow")), java.util.Map.entry(EnumEnchantmentType.WEARABLE, List.of("#minecraft:enchantable/equippable")));

    /** shortcut: the levels and rules only; a mod class's own damage or protection sums (calcDamageByCreature, calcModifierDamage, onEntityDamaged) don't reach the modern hit, add them when a mod's enchantment has some. */
    static void write(Path dir) throws IOException {
        var tags = new java.util.TreeMap<String, JsonArray>();
        for (Object o : ForgeRegistries.ENCHANTMENTS.getValuesCollection()) {
            var e = (Enchantment) o;
            Identifier id = modernId(e);
            if (id.getNamespace().equals("minecraft")) continue;
            try {
                JsonArray able = items(e, false), table = items(e, true);
                write(dir, id.getNamespace() + "/tags/item/enchantable/" + id.getPath(), tag(able));
                write(dir, id.getNamespace() + "/tags/item/enchantable/" + id.getPath() + "_at_table", tag(table));
                write(dir, id.getNamespace() + "/enchantment/" + id.getPath(), json(e, "#" + id.getNamespace() + ":enchantable/" + id.getPath()));
                List<String> in = e.func_185261_e() ? List.of("treasure", "tradeable", "on_random_loot") : table.isEmpty() ? List.of("tradeable", "on_random_loot") : List.of("non_treasure");
                for (String t : in) tags.computeIfAbsent(t, k -> new JsonArray()).add(id.toString());
                if (e.func_190936_d()) tags.computeIfAbsent("curse", k -> new JsonArray()).add(id.toString());
                LegacyBridgeMod.LOG.info("legacy enchantment {}: {} kinds of item, {} at the table", id, able.size(), table.size());
            } catch (RuntimeException | LinkageError ex) {
                LegacyBridgeMod.LOG.error("legacy enchantment {} left out", id, ex);
            }
        }
        for (var t : tags.entrySet()) write(dir, "minecraft/tags/enchantment/" + t.getKey(), tag(t.getValue()));
    }

    /** The modern enchantment file. 1.12.2 asked for each level's cost; today's is a straight line, drawn through the first and last level. */
    static JsonObject json(Enchantment e, String items) {
        JsonObject out = new JsonObject(), name = new JsonObject();
        name.addProperty("translate", e.func_77320_a());
        out.add("description", name);
        out.addProperty("supported_items", items);
        out.addProperty("primary_items", items + "_at_table");
        int max = Math.clamp(e.func_77325_b(), 1, 255);
        out.addProperty("max_level", max);
        out.addProperty("weight", e.func_77324_c().func_185270_a());
        out.addProperty("anvil_cost", 1 << e.func_77324_c().ordinal());
        out.add("min_cost", cost(e.func_77321_a(1), e.func_77321_a(max), max));
        out.add("max_cost", cost(e.func_77317_b(1), e.func_77317_b(max), max));
        JsonArray slots = new JsonArray(), against = new JsonArray();
        for (var s : e.legacyBridgeSlots) slots.add(s.name().toLowerCase(java.util.Locale.ROOT));
        out.add("slots", slots);
        for (Object other : ForgeRegistries.ENCHANTMENTS.getValuesCollection()) if (other != e && !e.func_191560_c((Enchantment) other)) against.add(modernId((Enchantment) other).toString());
        if (!against.isEmpty()) out.add("exclusive_set", against);
        return out;
    }
    private static JsonObject cost(int first, int last, int levels) {
        JsonObject c = new JsonObject();
        c.addProperty("base", first);
        c.addProperty("per_level_above_first", levels == 1 ? 0 : Math.round((last - first) / (float) (levels - 1)));
        return c;
    }

    /** Every item its code takes (at the enchanting table, or at all), plus newer items of its type if it takes that whole type. */
    private static JsonArray items(Enchantment e, boolean table) {
        var out = new java.util.TreeSet<String>();
        boolean ofType = false, whole = true;
        for (Object o : ForgeRegistries.ITEMS.getValuesCollection()) {
            var item = (legacybridge.v1122.net.minecraft.item.Item) o;
            var stack = new legacybridge.v1122.net.minecraft.item.ItemStack(item, 1, 0);
            boolean takes;
            try { takes = table ? e.canApplyAtEnchantingTable(stack) : e.func_92089_a(stack); } catch (RuntimeException | LinkageError odd) { continue; } // an item that can't be asked this early isn't enchantable
            if (item.getRegistryName().func_110624_b().equals("minecraft") && e.field_77351_y != null && e.field_77351_y.func_77557_a(item)) { ofType = true; whole &= takes; }
            String id = takes ? LegacyDataPack.itemId(stack) : null;
            if (id != null) out.add(id);
        }
        if (ofType && whole) out.addAll(TODAY.get(e.field_77351_y));
        JsonArray values = new JsonArray();
        out.forEach(values::add);
        return values;
    }

    private static JsonObject tag(JsonArray values) {
        JsonObject t = new JsonObject();
        t.addProperty("replace", false);
        t.add("values", values);
        return t;
    }
    private static void write(Path dir, String file, JsonObject json) throws IOException { LegacyClientAssets.write(dir.resolve("data/" + file + ".json"), json); }
}
