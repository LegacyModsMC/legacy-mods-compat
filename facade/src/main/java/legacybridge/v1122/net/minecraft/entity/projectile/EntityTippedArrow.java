package legacybridge.v1122.net.minecraft.entity.projectile;

import legacybridge.v1122.net.minecraft.world.World;

public class EntityTippedArrow extends EntityArrow {
    public EntityTippedArrow(World p0) {
        super(p0);
    }
    public EntityTippedArrow(World p0, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p1) {
        super(p0, p1);
    }
    protected void func_70088_a() { }
    public void func_70071_h_() { super.func_70071_h_(); }
    /** arrowHit(living): shortcut: no tipped-potion effects */
    protected void func_184548_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0) { }
    protected legacybridge.v1122.net.minecraft.item.ItemStack func_184550_j() { return new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151032_g); }
    public EntityTippedArrow(World p0, double p1, double p2, double p3) {
        super(p0, p1, p2, p3);
    }
    protected EntityTippedArrow() {}
}
