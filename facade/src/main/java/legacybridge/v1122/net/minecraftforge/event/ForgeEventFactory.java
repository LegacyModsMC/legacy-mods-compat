// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ForgeEventFactory {
    /** posts it; a handler may cancel */
    public static legacybridge.v1122.net.minecraftforge.event.world.BlockEvent.PlaceEvent onPlayerBlockPlace(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraftforge.common.util.BlockSnapshot p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2, legacybridge.v1122.net.minecraft.util.EnumHand p3) {
        var against = p1.getWorld().func_180495_p(p1.getPos().func_177972_a(p2.func_176734_d()));
        var e = new legacybridge.v1122.net.minecraftforge.event.world.BlockEvent.PlaceEvent(p1, against, p0, p3);
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(e);
        return e;
    }
    /** posts it: handlers change the drops (Tinkers' autosmelt, Thaumcraft's refining) or the chance */
    public static float fireBlockHarvesting(java.util.List p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, legacybridge.v1122.net.minecraft.block.state.IBlockState p3, int p4, float p5, boolean p6, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p7) {
        var e = new legacybridge.v1122.net.minecraftforge.event.world.BlockEvent.HarvestDropsEvent(p1, p2, p3, p4, p5, p0, p7, p6);
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(e);
        return e.getDropChance();
    }
    protected ForgeEventFactory() {}
    // ---- added by tools/stubgen --merge
    public static void onPlayerDestroyItem(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, legacybridge.v1122.net.minecraft.util.EnumHand p2) {
        legacybridge.facade.Stub.hit("ForgeEventFactory.onPlayerDestroyItem(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/EnumHand;)V");
    }
    public static boolean onExplosionStart(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.world.Explosion p1) {
        legacybridge.facade.Stub.hit("ForgeEventFactory.onExplosionStart(Lnet/minecraft/world/World;Lnet/minecraft/world/Explosion;)Z");
        return false;
    }
    public static void onExplosionDetonate(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.world.Explosion p1, java.util.List p2, double p3) {
        legacybridge.facade.Stub.hit("ForgeEventFactory.onExplosionDetonate(Lnet/minecraft/world/World;Lnet/minecraft/world/Explosion;Ljava/util/List;D)V");
    }
    /** Forge: null unless a handler cancels the nock (no legacy ArrowNockEvent handlers are bridged) */
    public static legacybridge.v1122.net.minecraft.util.ActionResult onArrowNock(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p2, legacybridge.v1122.net.minecraft.util.EnumHand p3, boolean p4) {
        return null;
    }
    /** the charge unchanged (no legacy ArrowLooseEvent handlers are bridged) */
    public static int onArrowLoose(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p2, int p3, boolean p4) { return p3; }
    /** posts it; a handler may cancel */
    public static legacybridge.v1122.net.minecraftforge.event.world.BlockEvent.NeighborNotifyEvent onNeighborNotify(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, java.util.EnumSet p3, boolean p4) {
        var e = new legacybridge.v1122.net.minecraftforge.event.world.BlockEvent.NeighborNotifyEvent(p0, p1, p2, p3, p4);
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(e);
        return e;
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.ActionResult onBucketUse(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.item.ItemStack p2, legacybridge.v1122.net.minecraft.util.math.RayTraceResult p3) {
        var event = new legacybridge.v1122.net.minecraftforge.event.entity.player.FillBucketEvent(p0, p2, p1, p3);
        if (legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event)) return new legacybridge.v1122.net.minecraft.util.ActionResult(legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL, p2);
        if (event.getResult() != legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW) return null;
        if (p0.field_71075_bZ.field_75098_d) return new legacybridge.v1122.net.minecraft.util.ActionResult(legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS, p2);
        p2.func_190918_g(1);
        if (p2.func_190926_b()) return new legacybridge.v1122.net.minecraft.util.ActionResult(legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS, event.getFilledBucket());
        if (!p0.field_71071_by.func_70441_a(event.getFilledBucket())) p0.func_71019_a(event.getFilledBucket(), false);
        return new legacybridge.v1122.net.minecraft.util.ActionResult(legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS, p2);
    }
    public static boolean onProjectileImpact(legacybridge.v1122.net.minecraft.entity.projectile.EntityThrowable p0, legacybridge.v1122.net.minecraft.util.math.RayTraceResult p1) {
        return legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.ProjectileImpactEvent(p0, p1));
    }
    /** Forge's ProjectileImpactEvent for an arrow; true: a handler cancelled the hit */
    public static boolean legacyBridgeArrowImpact(legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow arrow, legacybridge.v1122.net.minecraft.util.math.RayTraceResult hit) {
        return legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.ProjectileImpactEvent(arrow, hit));
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result canEntitySpawn(legacybridge.v1122.net.minecraft.entity.EntityLiving p0, legacybridge.v1122.net.minecraft.world.World p1, float p2, float p3, float p4, boolean p5) {
        var e = new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingSpawnEvent.CheckSpawn(p0, p5);
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(e);
        return e.getResult();
    }
    public static boolean doSpecialSpawn(legacybridge.v1122.net.minecraft.entity.EntityLiving p0, legacybridge.v1122.net.minecraft.world.World p1, float p2, float p3, float p4) {
        return legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingSpawnEvent.SpecialSpawn(p0));
    }
    public static int getMaxSpawnPackSize(legacybridge.v1122.net.minecraft.entity.EntityLiving p0) {
        var e = new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingPackSizeEvent(p0);
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(e);
        return e.getResult() == legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW ? e.getMaxPackSize() : p0.func_70641_bl();
    }
    public static boolean onReplaceBiomeBlocks(legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator p0, int p1, int p2, legacybridge.v1122.net.minecraft.world.chunk.ChunkPrimer p3, legacybridge.v1122.net.minecraft.world.World p4) {
        return true; // no legacy handler replaces them
    }
    public static void onChunkPopulate(boolean p0, legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator p1, legacybridge.v1122.net.minecraft.world.World p2, java.util.Random p3, int p4, int p5, boolean p6) {
        // the bridge posts its own populate events (LegacyWorldGen)
    }
    /** onHoeUse: -1 = cancelled, 1 = a handler tilled it itself (the hoe wears), 0 = go on */
    public static int onHoeUse(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        var event = new legacybridge.v1122.net.minecraftforge.event.entity.player.UseHoeEvent(player, stack, world, pos);
        if (legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event)) return -1;
        if (event.getResult() != legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW) return 0;
        stack.func_77972_a(1, player);
        return 1;
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraftforge.event.entity.player.ItemTooltipEvent onItemTooltip(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1, java.util.List p2, legacybridge.v1122.net.minecraft.client.util.ITooltipFlag p3) {
        legacybridge.facade.Stub.hit("ForgeEventFactory.onItemTooltip(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;Ljava/util/List;Lnet/minecraft/client/util/ITooltipFlag;)Lnet/minecraftforge/event/entity/player/ItemTooltipEvent;");
        return null;
    }
}
