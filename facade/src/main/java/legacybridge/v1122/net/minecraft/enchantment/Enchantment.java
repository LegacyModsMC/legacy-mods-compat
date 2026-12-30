// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 for vanilla's enchantments
// (resources legacybridge/enchantments-1.12.2.tsv: id, name, class, max level, translation key, from the client jar).
package legacybridge.v1122.net.minecraft.enchantment;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraft.util.registry.RegistryNamespaced;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class Enchantment extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl {
    /** REGISTRY: enchantments by name and numeric id. shortcut: a mod's own get the next free numbers in registration order, not saved with the world (a stack in a world save keeps its modern name; only a number a mod saved itself could shift when the mods change). */
    public static final RegistryNamespaced field_185264_b = new RegistryNamespaced();

    protected String field_77350_z; // name: the translation key without "enchantment."
    private int maxLevel = 1;
    private String vanillaClass = "";

    static {
        try (var r = new java.io.BufferedReader(new java.io.InputStreamReader(
                Enchantment.class.getResourceAsStream("/legacybridge/enchantments-1.12.2.tsv"), java.nio.charset.StandardCharsets.UTF_8))) {
            for (String line; (line = r.readLine()) != null; ) {
                if (line.startsWith("#") || line.isBlank()) continue;
                String[] c = line.split("\t");
                Enchantment e = new Enchantment() {};
                e.maxLevel = Integer.parseInt(c[3]);
                e.vanillaClass = c[2];
                e.field_77350_z = c[4];
                e.legacyBridgeRarity = Rarity.valueOf(c[5]);
                e.field_77351_y = EnumEnchantmentType.valueOf(c[6]);
                e.minBase = Integer.parseInt(c[7]);
                e.minPerLevel = Integer.parseInt(c[8]);
                e.maxKind = c[9].charAt(0);
                e.maxBase = Integer.parseInt(c[9].substring(1));
                e.treasure = c[10].contains("T");
                e.curse = c[10].contains("C");
                e.conflicts = java.util.Set.of(c[11].split(","));
                ResourceLocation key = new ResourceLocation(c[1]);
                e.setRegistryName(key);
                field_185264_b.func_177775_a(Integer.parseInt(c[0]), key, e);
            }
        } catch (Exception ex) {
            throw new IllegalStateException("Legacy Mods Compat: vanilla 1.12.2 enchantment table missing from the facade jar", ex);
        }
    }

    protected Enchantment() {}
    /** A mod's enchantment joined Forge's registry: it gets its number here (one that replaces another keeps that one's). */
    public static void legacyBridgeRegister(Enchantment e) {
        if (field_185264_b.func_148757_b(e) >= 0) return;
        var old = (Enchantment) field_185264_b.func_82594_a(e.getRegistryName());
        int id = 0;
        if (old != null) id = field_185264_b.func_148757_b(old); else while (field_185264_b.func_148754_a(id) != null || id < 72) id++; // 71 is 1.12.2's last
        field_185264_b.func_177775_a(id, e.getRegistryName(), e);
    }
    /** onEntityDamaged: its owner hit somebody. The game's own enchantments do their work in the modern hit. */
    public void func_151368_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase user, legacybridge.v1122.net.minecraft.entity.Entity target, int level) {}
    /** onUserHurt: its owner was hit */
    public void func_151367_b(legacybridge.v1122.net.minecraft.entity.EntityLivingBase user, legacybridge.v1122.net.minecraft.entity.Entity attacker, int level) {}

    /** getEnchantmentID */
    public static int func_185258_b(Enchantment e) { return field_185264_b.func_148757_b(e); }
    /** getEnchantmentByID */
    public static Enchantment func_185262_c(int id) { return (Enchantment) field_185264_b.func_148754_a(id); }
    /** getEnchantmentByLocation */
    public static Enchantment func_180305_b(String name) { return (Enchantment) field_185264_b.func_82594_a(new ResourceLocation(name)); }

    /** getMaxLevel */
    public int func_77325_b() { return maxLevel; }
    /** getMinLevel */
    public int func_77319_d() { return 1; }
    /** getName: the translation key */
    public String func_77320_a() { return "enchantment." + field_77350_z; }
    /** setName */
    public Enchantment func_77322_b(String name) { field_77350_z = name; return this; }

    /** calcDamageByCreature: the damage bonus against that kind of creature, as 1.12.2's EnchantmentDamage (0 for others). */
    public float func_152376_a(int level, legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute creature) {
        if (!vanillaClass.equals("EnchantmentDamage")) return 0F;
        return switch (field_77350_z) {
            case "damage.all" -> 1.0F + Math.max(0, level - 1) * 0.5F;
            case "damage.undead" -> creature == legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute.UNDEAD ? level * 2.5F : 0F;
            case "damage.arthropods" -> creature == legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute.ARTHROPOD ? level * 2.5F : 0F;
            default -> 0F;
        };
    }
    /** getRarity */
    public legacybridge.v1122.net.minecraft.enchantment.Enchantment.Rarity func_77324_c() { return legacyBridgeRarity; }
    public enum Rarity {
        COMMON, UNCOMMON, RARE, VERY_RARE;
        /** getWeight */
        public int func_185270_a() { return new int[] {10, 5, 2, 1}[ordinal()]; }
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.enchantment.EnumEnchantmentType field_77351_y;
    /** getMinEnchantability */
    public int func_77321_a(int p0) { return minBase + (p0 - 1) * minPerLevel; }
    /** getMaxEnchantability */
    public int func_77317_b(int p0) { return switch (maxKind) { case 'm' -> func_77321_a(p0) + maxBase; case 'd' -> 1 + p0 * 10 + maxBase; default -> maxBase; }; }
    /** isCompatibleWith */
    public boolean func_191560_c(legacybridge.v1122.net.minecraft.enchantment.Enchantment p0) { return func_77326_a(p0) && p0.func_77326_a(this); }
    /** canApplyTogether */
    protected boolean func_77326_a(legacybridge.v1122.net.minecraft.enchantment.Enchantment other) { return this != other && !conflicts.contains(legacyBridgePath(other)); }
    /** canApply: at the enchanting table, or by the anvil's extras */
    public boolean func_92089_a(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        var item = p0.func_77973_b();
        if (vanillaClass.equals("EnchantmentDamage") && item instanceof legacybridge.v1122.net.minecraft.item.ItemAxe) return true;
        if (vanillaClass.equals("EnchantmentThorns") && item instanceof legacybridge.v1122.net.minecraft.item.ItemArmor) return true;
        if (vanillaClass.equals("EnchantmentDigging") && item == legacybridge.v1122.net.minecraft.init.Items.field_151097_aZ) return true;
        if (vanillaClass.equals("EnchantmentDurability") && p0.func_77984_f()) return true;
        return canApplyAtEnchantingTable(p0);
    }
    /** isCurse */
    public boolean func_190936_d() { return curse; }
    /** Forge: the item decides */
    public boolean canApplyAtEnchantingTable(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return p0.func_77973_b().canApplyAtEnchantingTable(p0, this); }
    /** Forge */
    public boolean isAllowedOnBooks() { return true; }
    /** isTreasureEnchantment */
    public boolean func_185261_e() { return treasure; }
    private Rarity legacyBridgeRarity = Rarity.COMMON;
    private int minBase = 11, minPerLevel = 10, maxBase = 5; // 1.12.2's defaults: from 1 + 10 x level, 5 wide
    private char maxKind = 'm';
    private boolean treasure, curse;
    private java.util.Set<String> conflicts = java.util.Set.of();
    private static String legacyBridgePath(Enchantment e) { return e.getRegistryName() == null ? "" : e.getRegistryName().func_110623_a(); }
    // ---- added by tools/stubgen --merge
    protected Enchantment(legacybridge.v1122.net.minecraft.enchantment.Enchantment.Rarity p0, legacybridge.v1122.net.minecraft.enchantment.EnumEnchantmentType p1, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot[] p2) { legacyBridgeRarity = p0; field_77351_y = p1; legacyBridgeSlots = p2; }
    /** The equipment it works from (applicableEquipmentTypes). */
    public legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot[] legacyBridgeSlots = {};
}
