package legacybridge.backend;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import legacybridge.facade.world.BridgedPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jspecify.annotations.Nullable;

/**
 * 1.12.2 dimension changes (D22 teleporting): Forge's changeDimension / transferPlayerToDimension. As 1.12.2's transferEntityToWorld, the legacy
 * entity is put in the target world first and the mod's teleporter places it there (the Aether finds or builds its portal with legacy block
 * calls); then the modern entity follows to that spot with the game's own teleport, which posts PlayerChangedDimensionEvent for players (LegacyBridgeMod passes it on).
 */
final class LegacyTeleport {
    private LegacyTeleport() {}

    /** Legacy entities a teleporter is placing right now: their setPlayerLocation only moves the legacy side (the modern one is still in the old level). */
    private static final Set<legacybridge.v1122.net.minecraft.entity.Entity> PLACING = Collections.newSetFromMap(new IdentityHashMap<>());

    static @Nullable ServerLevel level(int dim) {
        var own = LegacyDimensions.level(dim);
        if (own != null) return own;
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return null;
        return server.getLevel(dim == 0 ? Level.OVERWORLD : dim == -1 ? Level.NETHER : dim == 1 ? Level.END : null);
    }

    static @Nullable Entity modern(legacybridge.v1122.net.minecraft.entity.Entity e) {
        if (e.legacyBridgeModern instanceof Entity m) return m;
        if (e instanceof BridgedPlayer bp) return LegacyMenus.modern(bp.legacyBridgeId());
        return null;
    }

    static legacybridge.v1122.net.minecraft.entity.@Nullable Entity change(legacybridge.v1122.net.minecraft.entity.Entity e, int dim, legacybridge.v1122.net.minecraftforge.common.util.@Nullable ITeleporter teleporter) {
        var target = level(dim);
        var m = modern(e);
        if (target == null || m == null || !(m.level() instanceof ServerLevel from) || m.isRemoved()) {
            LegacyBridgeMod.LOG.warn("legacy dimension change of {} to {} skipped: {}", e, dim, target == null ? "no such level" : "no modern entity");
            return null;
        }
        var oldWorld = e.field_70170_p;
        int fromDim = e.field_71093_bK;
        var world = LegacyWorlds.get(target);
        if (e instanceof BridgedPlayer bp) bp.moveTo(world, e.field_70165_t, e.field_70163_u, e.field_70161_v, e.field_70177_z, e.field_70125_A);
        else e.field_70170_p = world;
        e.field_71093_bK = dim;
        synchronized (PLACING) { PLACING.add(e); }
        try {
            // as 1.12.2, a mod dimension's arrival area is finished first: its generator may have built the platform or portal to land on
            if (LegacyDimensions.level(dim) != null) LegacyWorldGen.populateNow(target, net.minecraft.world.level.ChunkPos.containing(net.minecraft.core.BlockPos.containing(e.field_70165_t, 0, e.field_70161_v)));
            if (teleporter != null) teleporter.placeEntity(world, e, e.field_70177_z);
        } catch (RuntimeException | LinkageError x) {
            LegacyBridgeMod.LOG.error("legacy teleporter {} failed placing {} in dimension {}; it arrives where it stood", teleporter, e, dim, x);
        } finally {
            synchronized (PLACING) { PLACING.remove(e); }
        }
        var pos = new Vec3(e.field_70165_t, e.field_70163_u, e.field_70161_v);
        Entity moved = m.teleport(new TeleportTransition(target, pos, Vec3.ZERO, e.field_70177_z, e.field_70125_A, TeleportTransition.DO_NOTHING));
        if (moved == null) {
            LegacyBridgeMod.LOG.warn("legacy dimension change of {} to {}: the game refused the teleport", e, dim);
            e.field_70170_p = oldWorld;
            e.field_71093_bK = fromDim;
            return null;
        }
        legacybridge.v1122.net.minecraft.entity.Entity out = moved instanceof LegacyBridgeEntity b && b.legacy() != null ? b.legacy() : e;
        if (out != e) out.func_70012_b(pos.x, pos.y, pos.z, e.field_70177_z, e.field_70125_A); // the copy loaded the position it was saved with
        LegacyBridgeMod.LOG.info("legacy dimension change: {} from {} to {} at {}", e, fromDim, dim, pos);
        return out;
    }

    /** setPlayerLocation outside a dimension change: the modern entity moves too. */
    static void move(legacybridge.v1122.net.minecraft.entity.Entity e) {
        synchronized (PLACING) { if (PLACING.contains(e)) return; }
        var m = modern(e);
        if (m == null || m.level().isClientSide()) return;
        if (m instanceof ServerPlayer sp) sp.connection.teleport(e.field_70165_t, e.field_70163_u, e.field_70161_v, e.field_70177_z, e.field_70125_A);
        else m.snapTo(e.field_70165_t, e.field_70163_u, e.field_70161_v, e.field_70177_z, e.field_70125_A);
    }
}
