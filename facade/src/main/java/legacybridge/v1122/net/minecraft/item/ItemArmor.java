// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemArmor extends legacybridge.v1122.net.minecraft.item.Item {
    public static java.lang.String[] field_94603_a = {"minecraft:items/empty_armor_slot_boots", "minecraft:items/empty_armor_slot_leggings", "minecraft:items/empty_armor_slot_chestplate", "minecraft:items/empty_armor_slot_helmet"};
    public legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot field_77881_a;
    /** MAX_DAMAGE_ARRAY: durability per armor slot index (feet, legs, chest, head). */
    private static final int[] field_77882_bY = {13, 15, 16, 11};
    public int field_77879_b;   // damageReduceAmount
    public float field_189415_e; // toughness
    public int field_77880_c;   // renderIndex
    private ArmorMaterial field_77878_bZ; // material
    // shortcut: no creative tab or dispenser behaviour yet (CreativeTabs is a stub); add when armor is used in game.
    public ItemArmor(ArmorMaterial material, int renderIndex, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot) {
        this.field_77878_bZ = material;
        this.field_77881_a = slot;
        this.field_77880_c = renderIndex;
        this.field_77879_b = material.func_78044_b(slot);
        func_77656_e(material.func_78046_a(slot));
        this.field_189415_e = material.func_189416_e();
        this.field_77777_bU = 1;
    }
    /** getArmorMaterial */
    public ArmorMaterial func_82812_d() { return field_77878_bZ; }
    /** getItemEnchantability: the material's */
    public int func_77619_b() { return field_77878_bZ.func_78045_a(); }
    /** hasColor: dyed leather */
    public boolean func_82816_b_(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        var d = p0.func_179543_a("display");
        return field_77878_bZ == ArmorMaterial.LEATHER && d != null && d.func_150297_b("color", 3);
    }
    /** getColor: the dye, leather brown without one, white for other materials */
    public int func_82814_b(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        if (field_77878_bZ != ArmorMaterial.LEATHER) return 0xFFFFFF;
        return func_82816_b_(p0) ? p0.func_179543_a("display").func_74762_e("color") : 10511680;
    }
    /** removeColor */
    public void func_82815_c(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        var d = p0.func_179543_a("display");
        if (field_77878_bZ == ArmorMaterial.LEATHER && d != null) d.func_82580_o("color");
    }
    /** setColor: leather only */
    public void func_82813_b(legacybridge.v1122.net.minecraft.item.ItemStack p0, int p1) {
        if (field_77878_bZ != ArmorMaterial.LEATHER) throw new UnsupportedOperationException("Can't dye non-leather!");
        p0.func_190925_c("display").func_74768_a("color", p1);
    }
    /** getIsRepairable: by its material */
    public boolean func_82789_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {
        var mat = field_77878_bZ.getRepairItemStack();
        return !mat.func_190926_b() && legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.itemMatches(mat, p1, false);
    }
    protected ItemArmor() {}

    /** 1.12.2 values. The constructor shape is what Forge's EnumHelper.addArmorMaterial passes. */
    public enum ArmorMaterial {
        // shortcut: equip sounds are null (no vanilla SoundEvents in the facade yet).
        LEATHER("leather", 5, new int[]{1, 2, 3, 1}, 15, null, 0.0F),
        CHAIN("chainmail", 15, new int[]{1, 4, 5, 2}, 12, null, 0.0F),
        IRON("iron", 15, new int[]{2, 5, 6, 2}, 9, null, 0.0F),
        GOLD("gold", 7, new int[]{1, 3, 5, 2}, 25, null, 0.0F),
        DIAMOND("diamond", 33, new int[]{3, 6, 8, 3}, 10, null, 2.0F);

        private final String field_179243_f;      // name (texture name)
        private final int field_78048_f;          // maxDamageFactor
        private final int[] field_78049_g;        // damageReductionAmountArray
        private final int field_78055_h;          // enchantability
        private final legacybridge.v1122.net.minecraft.util.SoundEvent field_185020_j;
        private final float field_189417_k;       // toughness

        ArmorMaterial(String name, int maxDamageFactor, int[] reduction, int enchantability, legacybridge.v1122.net.minecraft.util.SoundEvent sound, float toughness) {
            field_179243_f = name; field_78048_f = maxDamageFactor; field_78049_g = reduction;
            field_78055_h = enchantability; field_185020_j = sound; field_189417_k = toughness;
        }
        /** Forge: a mod's own material names what repairs it */
        public legacybridge.v1122.net.minecraft.item.ItemStack repairMaterial = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        public ArmorMaterial setRepairItem(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
            if (!repairMaterial.func_190926_b()) throw new RuntimeException("Repair material has already been set");
            if (this == LEATHER || this == CHAIN || this == IRON || this == GOLD || this == DIAMOND) throw new RuntimeException("Can not change vanilla armor repair materials");
            repairMaterial = stack;
            return this;
        }
        public legacybridge.v1122.net.minecraft.item.ItemStack getRepairItemStack() {
            var own = switch (this) {
                case LEATHER -> legacybridge.v1122.net.minecraft.init.Items.field_151116_aA;
                case CHAIN, IRON -> legacybridge.v1122.net.minecraft.init.Items.field_151042_j;
                case GOLD -> legacybridge.v1122.net.minecraft.init.Items.field_151043_k;
                case DIAMOND -> legacybridge.v1122.net.minecraft.init.Items.field_151045_i;
                default -> null;
            };
            return own == null ? repairMaterial : new legacybridge.v1122.net.minecraft.item.ItemStack(own, 1, 32767);
        }
        /** getDurability */
        public int func_78046_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot) { return field_77882_bY[slot.func_188454_b()] * field_78048_f; }
        /** getDamageReductionAmount */
        public int func_78044_b(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot) { return field_78049_g[slot.func_188454_b()]; }
        public int func_78045_a() { return field_78055_h; }
        public legacybridge.v1122.net.minecraft.util.SoundEvent func_185017_b() { return field_185020_j; }
        public String func_179242_c() { return field_179243_f; }
        public float func_189416_e() { return field_189417_k; }
    }
    /** Forge */
    public boolean hasOverlay(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return field_77878_bZ == ArmorMaterial.LEATHER || func_82814_b(p0) != 0xFFFFFF; }
}
