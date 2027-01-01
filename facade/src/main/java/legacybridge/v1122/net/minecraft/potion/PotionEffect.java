package legacybridge.v1122.net.minecraft.potion;

import java.util.List;
import legacybridge.v1122.net.minecraft.item.ItemStack;

public class PotionEffect implements Comparable<PotionEffect> {
    private final Potion field_188420_b; // potion
    private int field_76460_b;   // duration (ticks)
    private int field_76461_c;   // amplifier
    private boolean field_82723_d, field_188421_h; // isAmbient, showParticles
    private List<ItemStack> curativeItems;
    public PotionEffect(Potion potion, int duration) { this(potion, duration, 0); }
    public PotionEffect(Potion potion, int duration, int amplifier) { this(potion, duration, amplifier, false, true); }
    public PotionEffect(Potion potion, int duration, int amplifier, boolean ambient, boolean particles) {
        field_188420_b = potion; field_76460_b = duration; field_76461_c = amplifier; field_82723_d = ambient; field_188421_h = particles;
    }
    public PotionEffect(PotionEffect other) { this(other.field_188420_b, other.field_76460_b, other.field_76461_c, other.field_82723_d, other.field_188421_h); }
    protected PotionEffect() { this(null, 0); }
    /** getPotion */ public Potion func_188419_a() { return field_188420_b; }
    public Potion getPotionRaw() { return field_188420_b; }
    /** getDuration */ public int func_76459_b() { return field_76460_b; }
    /** getAmplifier */ public int func_76458_c() { return field_76461_c; }
    /** getIsAmbient */ public boolean func_82720_e() { return field_82723_d; }
    /** doesShowParticles */ public boolean func_188418_e() { return field_188421_h; }
    /** getEffectName */ public String func_76453_d() { return field_188420_b == null ? "" : field_188420_b.func_76393_a(); }
    @Override public String toString() { return func_76453_d() + " x " + (field_76461_c + 1) + ", Duration: " + field_76460_b; }
    @Override public boolean equals(Object o) { return o instanceof PotionEffect e && e.field_188420_b == field_188420_b && e.field_76460_b == field_76460_b && e.field_76461_c == field_76461_c; }
    @Override public int hashCode() { return java.util.Objects.hash(field_188420_b, field_76460_b, field_76461_c); }
    public int compareTo(PotionEffect o) { return Integer.compare(o.field_76460_b, field_76460_b); }
    /** Forge: items that cure it (milk by default) */
    public List getCurativeItems() { if (curativeItems == null) curativeItems = new java.util.ArrayList<>(); return curativeItems; }
    public boolean isCurativeItem(ItemStack stack) { for (var c : curativeItems == null ? List.<ItemStack>of() : curativeItems) if (c.func_77969_a(stack)) return true; return false; }
    public void setCurativeItems(List items) { curativeItems = new java.util.ArrayList<>(items); }
    public void addCurativeItem(ItemStack stack) { if (!isCurativeItem(stack)) getCurativeItems().add(stack); }
    public void writeCurativeItems(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {}
    /** combine: the stronger one, else the longer one */
    public void func_76452_a(PotionEffect p0) {
        if (p0.field_76461_c > field_76461_c) { field_76461_c = p0.field_76461_c; field_76460_b = p0.field_76460_b; }
        else if (p0.field_76461_c == field_76461_c && field_76460_b < p0.field_76460_b) field_76460_b = p0.field_76460_b;
        else if (!p0.field_82723_d) field_82723_d = false;
        field_188421_h = p0.field_188421_h;
    }
    /** A tick shorter; whether anything is left. */
    public boolean legacyBridgeAge() { return --field_76460_b > 0; }
}
