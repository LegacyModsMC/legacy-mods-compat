// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.potion;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PotionEffect implements java.lang.Comparable<legacybridge.v1122.net.minecraft.potion.PotionEffect> {
    private final legacybridge.v1122.net.minecraft.potion.Potion field_188420_b; // potion
    private int field_76460_b;   // duration (ticks)
    private int field_76461_c;   // amplifier
    private boolean field_82723_d, field_188421_h; // isAmbient, showParticles
    private java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> curativeItems;
    public PotionEffect(legacybridge.v1122.net.minecraft.potion.Potion potion, int duration) { this(potion, duration, 0); }
    public PotionEffect(legacybridge.v1122.net.minecraft.potion.Potion potion, int duration, int amplifier) { this(potion, duration, amplifier, false, true); }
    public PotionEffect(legacybridge.v1122.net.minecraft.potion.Potion potion, int duration, int amplifier, boolean ambient, boolean particles) {
        field_188420_b = potion; field_76460_b = duration; field_76461_c = amplifier; field_82723_d = ambient; field_188421_h = particles;
    }
    public PotionEffect(legacybridge.v1122.net.minecraft.potion.PotionEffect other) { this(other.field_188420_b, other.field_76460_b, other.field_76461_c, other.field_82723_d, other.field_188421_h); }
    protected PotionEffect() { this(null, 0); }
    /** getPotion */ public legacybridge.v1122.net.minecraft.potion.Potion func_188419_a() { return field_188420_b; }
    public legacybridge.v1122.net.minecraft.potion.Potion getPotionRaw() { return field_188420_b; }
    /** getDuration */ public int func_76459_b() { return field_76460_b; }
    /** getAmplifier */ public int func_76458_c() { return field_76461_c; }
    /** getIsAmbient */ public boolean func_82720_e() { return field_82723_d; }
    /** doesShowParticles */ public boolean func_188418_e() { return field_188421_h; }
    /** getEffectName */ public String func_76453_d() { return field_188420_b == null ? "" : field_188420_b.func_76393_a(); }
    @Override public String toString() { return func_76453_d() + " x " + (field_76461_c + 1) + ", Duration: " + field_76460_b; }
    @Override public boolean equals(java.lang.Object o) { return o instanceof PotionEffect e && e.field_188420_b == field_188420_b && e.field_76460_b == field_76460_b && e.field_76461_c == field_76461_c; }
    @Override public int hashCode() { return java.util.Objects.hash(field_188420_b, field_76460_b, field_76461_c); }
    public int compareTo(legacybridge.v1122.net.minecraft.potion.PotionEffect o) { return Integer.compare(o.field_76460_b, field_76460_b); }
    /** Forge: items that cure it (milk by default) */
    public java.util.List getCurativeItems() { if (curativeItems == null) curativeItems = new java.util.ArrayList<>(); return curativeItems; }
    public boolean isCurativeItem(legacybridge.v1122.net.minecraft.item.ItemStack stack) { for (var c : curativeItems == null ? java.util.List.<legacybridge.v1122.net.minecraft.item.ItemStack>of() : curativeItems) if (c.func_77969_a(stack)) return true; return false; }
    public void setCurativeItems(java.util.List items) { curativeItems = new java.util.ArrayList<>(items); }
    public void addCurativeItem(legacybridge.v1122.net.minecraft.item.ItemStack stack) { if (!isCurativeItem(stack)) getCurativeItems().add(stack); }
    public void writeCurativeItems(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {}
    // ---- added by tools/stubgen --merge
    /** combine: the stronger one, else the longer one */
    public void func_76452_a(legacybridge.v1122.net.minecraft.potion.PotionEffect p0) {
        if (p0.field_76461_c > field_76461_c) { field_76461_c = p0.field_76461_c; field_76460_b = p0.field_76460_b; }
        else if (p0.field_76461_c == field_76461_c && field_76460_b < p0.field_76460_b) field_76460_b = p0.field_76460_b;
        else if (!p0.field_82723_d) field_82723_d = false;
        field_188421_h = p0.field_188421_h;
    }
    /** A tick shorter; whether anything is left. */
    public boolean legacyBridgeAge() { return --field_76460_b > 0; }
}
