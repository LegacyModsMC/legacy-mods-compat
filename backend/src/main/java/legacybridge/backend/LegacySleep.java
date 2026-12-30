package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.AbstractBedBlock;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import legacybridge.v1122.net.minecraft.block.BlockBed;
import legacybridge.v1122.net.minecraft.block.BlockHorizontal;
import legacybridge.v1122.net.minecraft.util.EnumFacing;

/**
 * Sleeping in a 1.12.2 bed. The game sleeps only in its own bed class, so the bridge lays the player down itself; the game
 * then counts the sleepers, skips the night and wakes them as usual.
 */
final class LegacySleep {
    private LegacySleep() {}

    static void register() {
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.CanContinueSleepingEvent.class, e -> {
            e.getEntity().getSleepingPos().ifPresent(p -> { if (bed(e.getEntity().level(), p) || allowed(e.getEntity(), p)) e.setContinueSleeping(true); });
        });
        NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent.class, e -> {
            if (!(e.getEntity() instanceof ServerPlayer sp)) return;
            var at = sp.getSleepingPos().orElse(null);
            if (at == null || !bed(sp.level(), at)) return;
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerWakeUpEvent(
                    LegacyMenus.player(sp)));
            wake(sp, at);
        });
    }

    /** 1.12.2's SleepingLocationCheckEvent: a mod lets a player sleep where there is no bed (OpenBlocks' sleeping bag). Asked on both sides, as there. */
    private static boolean allowed(net.minecraft.world.entity.LivingEntity who, BlockPos p) {
        if (!(who instanceof net.minecraft.world.entity.player.Player)) return false;
        var lp = who instanceof ServerPlayer sp ? LegacyMenus.player(sp) : legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
        if (lp == null) return false;
        var event = new legacybridge.v1122.net.minecraftforge.event.entity.player.SleepingLocationCheckEvent(lp, new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event);
        return event.getResult() == legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.ALLOW;
    }

    private static boolean bed(net.minecraft.world.level.Level level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof LegacyBridgeBlock b && b.legacy() instanceof BlockBed;
    }

    static boolean lieDown(ServerPlayer sp, BlockPos pos) {
        var level = sp.level();
        var around = Vec3.atBottomCenterOf(pos);
        if (!level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(around.x - 8, around.y - 5, around.z - 8, around.x + 8, around.y + 5, around.z + 8),
                e -> e instanceof net.minecraft.world.entity.monster.Monster m ? m.isPreventingPlayerRest(level, sp)
                        : e instanceof LegacyBridgeEntity b && b.legacy() instanceof legacybridge.v1122.net.minecraft.entity.monster.EntityMob).isEmpty()) return false;
        sp.stopRiding();
        sp.connection.teleport(pos.getX() + 0.5, pos.getY() + 0.6875, pos.getZ() + 0.5, sp.getYRot(), 0F);
        sp.setPose(Pose.SLEEPING);
        sp.setSleepingPos(pos);
        sp.setDeltaMovement(Vec3.ZERO);
        level.updateSleepingPlayerList();
        return true;
    }

    /** As 1.12.2 wakeUpPlayer: the bed is free again, the player stands beside it and respawns there. */
    private static void wake(ServerPlayer sp, BlockPos at) {
        var level = sp.level();
        var world = LegacyWorlds.get(level);
        var pos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX(), at.getY(), at.getZ());
        var state = world.func_180495_p(pos);
        world.func_180501_a(pos, state.func_177226_a(BlockBed.field_176471_b, false), 4);
        setSpawn(sp, level, at, false);
        standUp(sp.getType(), level, at, sp.getYRot()).ifPresent(v -> sp.connection.teleport(v.x, v.y, v.z, sp.getYRot(), 0F));
    }

    static void setSpawn(ServerPlayer sp, ServerLevel level, BlockPos pos, boolean forced) {
        if (level != null) sp.setRespawnPosition(new ServerPlayer.RespawnConfig(LevelData.RespawnData.of(level.dimension(), pos, sp.getYRot(), 0F), forced), false);
    }

    /** Somewhere to stand beside the bed; empty if the block there is no longer a bed. */
    static java.util.Optional<Vec3> standUp(net.minecraft.world.entity.EntityType<?> type, net.minecraft.world.level.CollisionGetter getter, BlockPos pos, float yaw) {
        var state = getter.getBlockState(pos);
        if (!(state.getBlock() instanceof LegacyBridgeBlock b && b.legacy() instanceof BlockBed)) return java.util.Optional.empty();
        var facing = (EnumFacing) b.legacy().func_176203_a(state.getValue(b.meta())).func_177229_b(BlockHorizontal.field_185512_D);
        return AbstractBedBlock.findStandUpPosition(type, getter, pos, net.minecraft.core.Direction.fromYRot(facing.func_176736_b() * 90), yaw);
    }
}
