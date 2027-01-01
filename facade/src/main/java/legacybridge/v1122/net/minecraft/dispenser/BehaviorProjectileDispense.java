package legacybridge.v1122.net.minecraft.dispenser;

import legacybridge.v1122.net.minecraft.item.ItemStack;

public abstract class BehaviorProjectileDispense extends BehaviorDefaultDispenseItem {
    public BehaviorProjectileDispense() {}
    /** dispenseStack: the mod's projectile, shot out of the front (IC2's dynamite) */
    @Override public ItemStack func_82487_b(IBlockSource source, ItemStack stack) {
        var world = source.func_82618_k();
        var pos = legacybridge.v1122.net.minecraft.block.BlockDispenser.func_149939_a(source);
        var facing = legacybridge.facade.world.LegacyBlockSource.facing(source);
        var projectile = func_82499_a(world, pos, stack);
        if (projectile == null) return stack;
        projectile.func_70186_c(facing.func_82601_c(), facing.func_96559_d() + 0.1F, facing.func_82599_e(), func_82500_b(), func_82498_a());
        world.func_72838_d((legacybridge.v1122.net.minecraft.entity.Entity) projectile);
        stack.func_190918_g(1);
        return stack;
    }
    /** getProjectileEntity: the mod's */
    protected abstract legacybridge.v1122.net.minecraft.entity.IProjectile func_82499_a(legacybridge.v1122.net.minecraft.world.World world, IPosition pos, ItemStack stack);
    /** getProjectileInaccuracy */
    protected float func_82498_a() { return 6.0F; }
    /** getProjectileVelocity */
    protected float func_82500_b() { return 1.1F; }
}
