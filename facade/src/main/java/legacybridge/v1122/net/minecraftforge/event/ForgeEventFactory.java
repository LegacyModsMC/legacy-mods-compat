package legacybridge.v1122.net.minecraftforge.event;

import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.ActionResult;
import legacybridge.v1122.net.minecraft.util.EnumActionResult;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.util.math.RayTraceResult;
import legacybridge.v1122.net.minecraft.world.World;
import legacybridge.v1122.net.minecraftforge.common.ForgeHooks;
import legacybridge.v1122.net.minecraftforge.common.MinecraftForge;
import legacybridge.v1122.net.minecraftforge.event.world.BlockEvent;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event;

public class ForgeEventFactory {
    /** posts it; a handler may cancel */
    public static BlockEvent.PlaceEvent onPlayerBlockPlace(EntityPlayer p0, legacybridge.v1122.net.minecraftforge.common.util.BlockSnapshot p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2, legacybridge.v1122.net.minecraft.util.EnumHand p3) {
        var against = p1.getWorld().func_180495_p(p1.getPos().func_177972_a(p2.func_176734_d()));
        var e = new BlockEvent.PlaceEvent(p1, against, p0, p3);
        MinecraftForge.EVENT_BUS.post(e);
        return e;
    }
    /** posts it: handlers change the drops (Tinkers' autosmelt, Thaumcraft's refining) or the chance */
    public static float fireBlockHarvesting(java.util.List p0, World p1, BlockPos p2, legacybridge.v1122.net.minecraft.block.state.IBlockState p3, int p4, float p5, boolean p6, EntityPlayer p7) {
        var e = new BlockEvent.HarvestDropsEvent(p1, p2, p3, p4, p5, p0, p7, p6);
        MinecraftForge.EVENT_BUS.post(e);
        return e.getDropChance();
    }
    protected ForgeEventFactory() {}
    /** Forge: null unless a handler cancels the nock (no legacy ArrowNockEvent handlers are bridged) */
    public static ActionResult onArrowNock(ItemStack p0, World p1, EntityPlayer p2, legacybridge.v1122.net.minecraft.util.EnumHand p3, boolean p4) {
        return null;
    }
    /** the charge unchanged (no legacy ArrowLooseEvent handlers are bridged) */
    public static int onArrowLoose(ItemStack p0, World p1, EntityPlayer p2, int p3, boolean p4) { return p3; }
    /** posts it; a handler may cancel */
    public static BlockEvent.NeighborNotifyEvent onNeighborNotify(World p0, BlockPos p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, java.util.EnumSet p3, boolean p4) {
        var e = new BlockEvent.NeighborNotifyEvent(p0, p1, p2, p3, p4);
        MinecraftForge.EVENT_BUS.post(e);
        return e;
    }
    public static ActionResult onBucketUse(EntityPlayer p0, World p1, ItemStack p2, RayTraceResult p3) {
        var event = new legacybridge.v1122.net.minecraftforge.event.entity.player.FillBucketEvent(p0, p2, p1, p3);
        if (ForgeHooks.legacyBridgePost(event)) return new ActionResult(EnumActionResult.FAIL, p2);
        if (event.getResult() != Event.Result.ALLOW) return null;
        if (p0.field_71075_bZ.field_75098_d) return new ActionResult(EnumActionResult.SUCCESS, p2);
        p2.func_190918_g(1);
        if (p2.func_190926_b()) return new ActionResult(EnumActionResult.SUCCESS, event.getFilledBucket());
        if (!p0.field_71071_by.func_70441_a(event.getFilledBucket())) p0.func_71019_a(event.getFilledBucket(), false);
        return new ActionResult(EnumActionResult.SUCCESS, p2);
    }
    public static boolean onProjectileImpact(legacybridge.v1122.net.minecraft.entity.projectile.EntityThrowable p0, RayTraceResult p1) {
        return ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.ProjectileImpactEvent(p0, p1));
    }
    /** Forge's ProjectileImpactEvent for an arrow; true: a handler cancelled the hit */
    public static boolean legacyBridgeArrowImpact(legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow arrow, RayTraceResult hit) {
        return ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.ProjectileImpactEvent(arrow, hit));
    }
    public static Event.Result canEntitySpawn(EntityLiving p0, World p1, float p2, float p3, float p4, boolean p5) {
        var e = new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingSpawnEvent.CheckSpawn(p0, p5);
        ForgeHooks.legacyBridgePost(e);
        return e.getResult();
    }
    public static boolean doSpecialSpawn(EntityLiving p0, World p1, float p2, float p3, float p4) {
        return ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingSpawnEvent.SpecialSpawn(p0));
    }
    public static int getMaxSpawnPackSize(EntityLiving p0) {
        var e = new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingPackSizeEvent(p0);
        ForgeHooks.legacyBridgePost(e);
        return e.getResult() == Event.Result.ALLOW ? e.getMaxPackSize() : p0.func_70641_bl();
    }
    public static boolean onReplaceBiomeBlocks(legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator p0, int p1, int p2, legacybridge.v1122.net.minecraft.world.chunk.ChunkPrimer p3, World p4) {
        return true; // no legacy handler replaces them
    }
    public static void onChunkPopulate(boolean p0, legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator p1, World p2, java.util.Random p3, int p4, int p5, boolean p6) {
        // the bridge posts its own populate events (LegacyWorldGen)
    }
    /** onHoeUse: -1 = cancelled, 1 = a handler tilled it itself (the hoe wears), 0 = go on */
    public static int onHoeUse(ItemStack stack, EntityPlayer player, World world, BlockPos pos) {
        var event = new legacybridge.v1122.net.minecraftforge.event.entity.player.UseHoeEvent(player, stack, world, pos);
        if (ForgeHooks.legacyBridgePost(event)) return -1;
        if (event.getResult() != Event.Result.ALLOW) return 0;
        stack.func_77972_a(1, player);
        return 1;
    }
}
