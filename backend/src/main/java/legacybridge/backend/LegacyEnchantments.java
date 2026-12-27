package legacybridge.backend;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

import legacybridge.v1122.net.minecraft.enchantment.Enchantment;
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
    static String legacyName(String modern) { return modern.equals("sweeping_edge") ? "sweeping" : modern; }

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
                    : lookup.get(ResourceKey.create(Registries.ENCHANTMENT, Identifier.withDefaultNamespace(modernName(legacy.getRegistryName().func_110623_a()))));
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
        left.removeIf(h -> h.unwrapKey().map(k -> Enchantment.func_180305_b(legacyName(k.identifier().getPath())) != null).orElse(false));
        return left.toImmutable();
    }

    /** Appends m's modern enchantments that existed in 1.12.2 to the legacy stack's "ench" list (newer ones are left out). */
    static void toLegacy(ItemStack m, legacybridge.v1122.net.minecraft.item.ItemStack out) {
        ItemEnchantments enchantments = m.get(DataComponents.ENCHANTMENTS);
        if (enchantments == null || enchantments.isEmpty()) return;
        for (var entry : enchantments.entrySet()) {
            String modern = entry.getKey().unwrapKey().map(k -> k.identifier().getPath()).orElse(null);
            Enchantment legacy = modern == null ? null : Enchantment.func_180305_b(legacyName(modern));
            if (legacy != null) out.func_77966_a(legacy, entry.getIntValue());
        }
    }
}
