package legacybridge.backend;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import java.util.Map;

/**
 * Legacy (1.12.2) item stacks <-> modern ones (D17). Bridged items carry their metadata as custom model
 * data (LegacyContent.stack) and their 1.12.2 NBT as custom data; vanilla items map by registry id.
 */
final class LegacyStacks {
    private LegacyStacks() {}

    private static final java.util.Map<net.minecraft.world.item.Item, Integer> LEVELS = new java.util.concurrent.ConcurrentHashMap<>();

    /** How many charge-level models the item has (0 if none). */
    private static int levels(net.minecraft.world.item.Item modern) {
        return LEVELS.computeIfAbsent(modern, m -> {
            Identifier id = BuiltInRegistries.ITEM.getKey(m);
            return LegacyContent.levelModels(id.getNamespace(), id.getPath()).size();
        });
    }

    static ItemStack toModern(legacybridge.v1122.net.minecraft.item.ItemStack l) {
        if (l == null || l.func_190926_b()) return ItemStack.EMPTY;
        var item = l.func_77973_b();
        net.minecraft.world.item.Item modern = LegacyRegistration.modernItem(item);
        ItemStack out;
        if (modern != null) {
            int levels = levels(modern);
            double charge = levels > 1 ? LegacyMachines.chargeFraction(item, l) : -1;
            out = charge >= 0 ? LegacyContent.stack(modern, l.func_77960_j(), (int) Math.round(charge * (levels - 1))) : LegacyContent.stack(modern, l.func_77960_j());
            Identifier mid = BuiltInRegistries.ITEM.getKey(modern);
            if (LegacyContent.nbtKeyed(item, mid.getNamespace(), mid.getPath())) { // tin vs copper cable: told apart by NBT, named and drawn by key
                String key = LegacyContent.unlocalized(l);
                if (key != null) out = LegacyContent.stack(modern, l.func_77960_j(), charge >= 0 ? Integer.toString((int) Math.round(charge * (levels - 1))) : "", key);
            }
        }
        else {
            var key = (ResourceLocation) ForgeRegistries.ITEMS.getKey(item);
            if (key == null) return ItemStack.EMPTY;
            boolean damageable = item.func_77612_l() > 0;
            String id = LegacyFlattening.modernId(key.toString(), damageable ? 0 : l.func_77960_j()); // planks:1 -> spruce_planks
            if (id == null) return ItemStack.EMPTY;
            out = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(id)));
            if (damageable && l.func_77952_i() > 0) out.setDamageValue(l.func_77952_i());
        }
        out.setCount(l.func_190916_E());
        var tag = LegacyEnchantments.toModern(LegacyExtras.unpack(l.func_77978_p(), out), out); // enchantments become the modern component
        tag = named(tag, out);
        if (tag != null) out.set(DataComponents.CUSTOM_DATA, CustomData.of((CompoundTag) LegacyNbt.toModern(tag)));
        return out;
    }

    /** The legacy stack, or null if the modern item has no 1.12.2 counterpart. */
    /** The item's stack limit; the stack itself is only shown to items whose mod answers per stack. */
    static int limit(ItemStack m, legacybridge.v1122.net.minecraft.item.Item item) {
        int n = item.func_77639_j();
        if (legacybridge.facade.Overrides.has(item.getClass(), legacybridge.v1122.net.minecraft.item.Item.class, "getItemStackLimit") && !m.isEmpty()) {
            var l = toLegacy(m);
            if (l != null) n = item.getItemStackLimit(l);
        }
        return Math.clamp(n, 1, 99); // today's ceiling
    }

    static legacybridge.v1122.net.minecraft.item.ItemStack toLegacy(ItemStack m) {
        if (m.isEmpty()) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        legacybridge.v1122.net.minecraft.item.Item item;
        int meta = 0;
        if (m.getItem() instanceof LegacyBridgeItem b) { item = b.legacy(); meta = LegacyContent.metaOf(m); }
        else if (m.getItem() instanceof LegacyBridgeBlockItem b) { item = b.legacy(); meta = LegacyContent.metaOf(m); }
        else {
            Object[] old = LegacyFlattening.legacy(m.getItem()); // spruce_planks -> planks:1
            if (old == null) return m.getComponentsPatch().isEmpty() ? byOreName(m) : null; // newer than 1.12.2 (copper ingot): the ore dictionary's equivalent, if any
            item = (legacybridge.v1122.net.minecraft.item.Item) old[0];
            meta = item.func_77612_l() > 0 ? m.getDamageValue() : (Integer) old[1];
        }
        var out = new legacybridge.v1122.net.minecraft.item.ItemStack(item, m.getCount(), meta);
        CustomData data = m.get(DataComponents.CUSTOM_DATA);
        if (data != null) out.func_77982_d((legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) LegacyNbt.toLegacy(data.copyTag()));
        LegacyEnchantments.toLegacy(m, out);
        if (!LegacyExtras.pack(m, out)) return null;
        var name = m.get(DataComponents.CUSTOM_NAME);
        if (name != null) out.func_151001_c(name.getString());
        return out;
    }

    /** 1.12.2 keeps a stack's given name in its NBT (display.Name), today it is a component: moves it there, returns the tag without it (null when nothing is left). */
    private static legacybridge.v1122.net.minecraft.nbt.NBTTagCompound named(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag, ItemStack out) {
        if (tag == null || !tag.func_150297_b("display", 10) || !tag.func_74775_l("display").func_150297_b("Name", 8)) return tag;
        String name = tag.func_74775_l("display").func_74779_i("Name");
        var styled = out.get(DataComponents.CUSTOM_NAME); // came through LegacyExtras with its colours
        if (styled == null || !styled.getString().equals(name)) out.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal(name));
        var rest = tag.func_74737_b();
        rest.func_74775_l("display").func_82580_o("Name");
        if (rest.func_74775_l("display").func_82582_d()) rest.func_82580_o("display");
        return rest.func_82582_d() ? null : rest;
    }

    /** Modern common tag folders and the 1.12.2 ore dictionary prefix they mean. */
    private static final Map<String, String> TAG_TO_ORE = Map.of("ingots", "ingot", "ores", "ore", "dusts", "dust", "plates", "plate",
            "nuggets", "nugget", "gems", "gem", "storage_blocks", "block", "raw_materials", "crushed");

    /**
     * A modern item 1.12.2 never had, as the legacy item of the same ore dictionary name, found through its common
     * tags (c:ingots/copper -> ingotCopper -> IC2's copper ingot). Null if none: such items can't go into legacy code.
     */
    private static legacybridge.v1122.net.minecraft.item.ItemStack byOreName(ItemStack m) {
        for (var tag : (Iterable<net.minecraft.tags.TagKey<net.minecraft.world.item.Item>>) m.typeHolder().tags()::iterator) {
            var id = tag.location();
            if (!id.getNamespace().equals("c")) continue;
            String[] parts = id.getPath().split("/");
            if (parts.length != 2 || !TAG_TO_ORE.containsKey(parts[0])) continue;
            String name = TAG_TO_ORE.get(parts[0]) + Character.toUpperCase(parts[1].charAt(0)) + parts[1].substring(1);
            var ores = legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.getOres(name, false);
            if (ores.isEmpty()) continue;
            var l = ((legacybridge.v1122.net.minecraft.item.ItemStack) ores.get(0)).func_77946_l();
            l.func_190920_e(m.getCount());
            return l;
        }
        return null;
    }
}
