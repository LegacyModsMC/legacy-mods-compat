// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 over the stack's "ench" list.
package legacybridge.v1122.net.minecraft.enchantment;

import legacybridge.v1122.net.minecraft.item.ItemStack;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EnchantmentHelper {
    protected EnchantmentHelper() {}

    /** getEnchantmentLevel */
    public static int func_77506_a(Enchantment ench, ItemStack stack) {
        if (stack == null || stack.func_190926_b()) return 0;
        legacybridge.v1122.net.minecraft.nbt.NBTTagList list = stack.func_77986_q();
        for (int i = 0; i < list.func_74745_c(); i++) {
            legacybridge.v1122.net.minecraft.nbt.NBTTagCompound e = list.func_150305_b(i);
            if (Enchantment.func_185262_c(e.func_74765_d("id")) == ench) return e.func_74765_d("lvl");
        }
        return 0;
    }

    /** getEnchantments: enchantment to level, in the list's order. shortcut: an enchanted book's "StoredEnchantments" aren't read. */
    public static java.util.Map func_82781_a(ItemStack stack) {
        java.util.Map<Enchantment, Integer> map = new java.util.LinkedHashMap<>();
        if (stack == null || stack.func_190926_b()) return map;
        legacybridge.v1122.net.minecraft.nbt.NBTTagList list = stack.func_77986_q();
        for (int i = 0; i < list.func_74745_c(); i++) {
            legacybridge.v1122.net.minecraft.nbt.NBTTagCompound e = list.func_150305_b(i);
            Enchantment ench = Enchantment.func_185262_c(e.func_74765_d("id"));
            if (ench != null) map.put(ench, (int) e.func_74765_d("lvl"));
        }
        return map;
    }

    /** setEnchantments: replaces the stack's "ench" list (removed when empty) */
    public static void func_82782_a(java.util.Map map, ItemStack stack) {
        legacybridge.v1122.net.minecraft.nbt.NBTTagList list = new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
        for (Object o : map.entrySet()) {
            var en = (java.util.Map.Entry<Enchantment, Integer>) o;
            if (en.getKey() == null) continue;
            legacybridge.v1122.net.minecraft.nbt.NBTTagCompound e = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
            e.func_74777_a("id", (short) Enchantment.func_185258_b(en.getKey()));
            e.func_74777_a("lvl", (short) (int) en.getValue());
            list.func_74742_a(e);
        }
        if (list.func_82582_d()) {
            if (stack.func_77942_o()) stack.func_77978_p().func_82580_o("ench");
        } else {
            if (!stack.func_77942_o()) stack.func_77982_d(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
            stack.func_77978_p().func_74782_a("ench", list);
        }
    }

    /** getModifierForCreature: the damage bonus of the stack's enchantments against that creature */
    public static float func_152377_a(ItemStack stack, legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute creature) {
        float total = 0F;
        for (Object o : func_82781_a(stack).entrySet()) {
            var en = (java.util.Map.Entry<Enchantment, Integer>) o;
            total += en.getKey().func_152376_a(en.getValue(), creature);
        }
        return total;
    }

    /** getAquaAffinityModifier: the helmet has Aqua Affinity (1.12.2 looks over all equipment; it only applies to helmets) */
    public static boolean func_185287_i(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) {
        ItemStack head = entity == null ? null : entity.func_184582_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.HEAD);
        return head != null && func_77506_a(Enchantment.func_180305_b("aqua_affinity"), head) > 0;
    }
    /** hasBindingCurse */
    public static boolean func_190938_b(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return func_77506_a(Enchantment.func_180305_b("binding_curse"), p0) > 0; }
    /** getEnchantedItem: one of the worn or held items with it, at random; EMPTY if none */
    public static legacybridge.v1122.net.minecraft.item.ItemStack func_92099_a(legacybridge.v1122.net.minecraft.enchantment.Enchantment p0, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p1) {
        var found = new java.util.ArrayList<ItemStack>();
        if (p1 != null) for (var slot : legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values()) if (func_77506_a(p0, p1.func_184582_a(slot)) > 0) found.add(p1.func_184582_a(slot));
        return found.isEmpty() ? ItemStack.field_190927_a : found.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(found.size()));
    }
    // ---- added by tools/stubgen --merge
    /** applyThornEnchantments: what the victim wears answers the hit */
    public static void func_151384_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, legacybridge.v1122.net.minecraft.entity.Entity p1) {
        for (var slot : legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values()) {
            var stack = p0 == null ? ItemStack.field_190927_a : p0.func_184582_a(slot);
            for (Object e : func_82781_a(stack).entrySet()) {
                var ench = (java.util.Map.Entry<Enchantment, Integer>) e;
                ench.getKey().func_151367_b(p0, p1, ench.getValue());
            }
        }
    }
    /** applyArthropodEnchantments: what the attacker holds adds to the hit */
    public static void func_151385_b(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, legacybridge.v1122.net.minecraft.entity.Entity p1) {
        for (var slot : legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values()) {
            var stack = p0 == null ? ItemStack.field_190927_a : p0.func_184582_a(slot);
            for (Object e : func_82781_a(stack).entrySet()) {
                var ench = (java.util.Map.Entry<Enchantment, Integer>) e;
                ench.getKey().func_151368_a(p0, p1, ench.getValue());
            }
        }
    }
    /** getMaxEnchantmentLevel: the highest on anything worn or held */
    public static int func_185284_a(legacybridge.v1122.net.minecraft.enchantment.Enchantment p0, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p1) {
        int max = 0;
        if (p1 != null && p0 != null) for (var slot : legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values()) max = Math.max(max, func_77506_a(p0, p1.func_184582_a(slot)));
        return max;
    }
    /** getKnockbackModifier */
    public static int func_77501_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0) { return func_185284_a(Enchantment.func_180305_b("knockback"), p0); }
    /** getFireAspectModifier */
    public static int func_90036_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0) { return func_185284_a(Enchantment.func_180305_b("fire_aspect"), p0); }
    /** getEfficiencyModifier */
    public static int func_185293_e(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0) { return func_185284_a(Enchantment.func_180305_b("efficiency"), p0); }
    /** addRandomEnchantment(random, stack, level, allowTreasure), by 1.12.2's rolls. shortcut: a book stays a book (no mod here enchants one this way) */
    public static ItemStack func_77504_a(java.util.Random rand, ItemStack stack, int level, boolean treasure) {
        int able = stack.func_77973_b().getItemEnchantability(stack);
        if (able <= 0) return stack;
        level += 1 + rand.nextInt(able / 4 + 1) + rand.nextInt(able / 4 + 1);
        level = Math.max(1, Math.round(level + level * (rand.nextFloat() + rand.nextFloat() - 1F) * 0.15F));
        var choice = new java.util.ArrayList<EnchantmentData>();
        for (Object o : Enchantment.field_185264_b) {
            var e = (Enchantment) o;
            if (e.func_185261_e() && !treasure || !e.canApplyAtEnchantingTable(stack)) continue;
            for (int l = e.func_77325_b(); l >= e.func_77319_d(); l--)
                if (level >= e.func_77321_a(l) && level <= e.func_77317_b(l)) { choice.add(new EnchantmentData(e, l)); break; }
        }
        while (!choice.isEmpty()) {
            var pick = (EnchantmentData) legacybridge.v1122.net.minecraft.util.WeightedRandom.func_76271_a(rand, choice);
            stack.func_77966_a(pick.field_76302_b, pick.field_76303_c);
            choice.removeIf(d -> !pick.field_76302_b.func_191560_c(d.field_76302_b));
            if (rand.nextInt(50) > level) break;
            level /= 2;
        }
        return stack;
    }
    /** getDepthStriderModifier */
    public static int func_185294_d(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0) { return func_185284_a(Enchantment.func_180305_b("depth_strider"), p0); }
}
