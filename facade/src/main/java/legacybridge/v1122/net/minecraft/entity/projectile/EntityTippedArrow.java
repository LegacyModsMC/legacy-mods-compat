// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.projectile;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityTippedArrow extends legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow {
    public EntityTippedArrow(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
    }
    public EntityTippedArrow(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p1) {
        super(p0, p1);
    }
    protected void func_70088_a() { }
    public void func_70071_h_() { super.func_70071_h_(); }
    /** arrowHit(living): shortcut: no tipped-potion effects */
    protected void func_184548_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0) { }
    protected legacybridge.v1122.net.minecraft.item.ItemStack func_184550_j() { return new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151032_g); }
    public EntityTippedArrow(legacybridge.v1122.net.minecraft.world.World p0, double p1, double p2, double p3) {
        super(p0, p1, p2, p3);
    }
    protected EntityTippedArrow() {}
    // ---- added by tools/stubgen --merge
    public void func_184555_a(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        legacybridge.facade.Stub.hit("EntityTippedArrow.func_184555_a(Lnet/minecraft/item/ItemStack;)V");
    }
}
