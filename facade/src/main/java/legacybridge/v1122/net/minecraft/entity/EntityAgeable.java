// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityAgeable extends legacybridge.v1122.net.minecraft.entity.EntityCreature {
    protected EntityAgeable() {}
    public EntityAgeable(legacybridge.v1122.net.minecraft.world.World world) { super(world); }
    /** Breeding age: negative = baby, positive = breeding cooldown (1.12.2 growingAge). */
    protected int growingAge;
    @Override public void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { super.func_70014_b(nbt); nbt.func_74768_a("Age", func_70874_b()); }
    @Override public void func_70037_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { super.func_70037_a(nbt); func_70873_a(nbt.func_74762_e("Age")); }
    @Override public boolean func_70631_g_() { return growingAge < 0; }
    /** onLivingUpdate, server: a baby grows up and a parent's breeding cooldown runs out, one tick at a time (as 1.12.2) */
    @Override public void func_70636_d() {
        super.func_70636_d();
        if (field_70170_p == null || field_70170_p.field_72995_K || !func_70089_S()) return;
        int age = func_70874_b();
        if (age < 0) func_70873_a(++age); else if (age > 0) func_70873_a(--age);
    }
    // ---- added by tools/stubgen --merge
    public void func_70873_a(int p0) { growingAge = p0; }
    // ---- added by tools/stubgen --merge
    public int func_70874_b() { return growingAge; }
    // ---- added by tools/stubgen --merge
    /** createChild: abstract in 1.12.2; null = no baby (each animal class makes its own) */
    public legacybridge.v1122.net.minecraft.entity.EntityAgeable func_90011_a(legacybridge.v1122.net.minecraft.entity.EntityAgeable mate) { return null; }
    // ---- added by tools/stubgen --merge
    /** ageUp by that many seconds; a baby stops at grown up. shortcut: no "forced age" sparkles */
    public void func_175501_a(int seconds, boolean updateForcedAge) {
        int age = func_70874_b() + seconds * 20;
        func_70873_a(func_70874_b() < 0 && age > 0 ? 0 : age);
    }
}
