package legacybridge.backend;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * A vanilla mob or dropped item as a 1.12.2 portal sees it (only portals: Compat.portalEntities). iChunUtil moves this
 * stand-in by its own rules (position, rotation, motion, cooldown by entity id) and legacyBridgeExit gives that to the
 * modern entity, which stays the same entity (same stack, same health).
 *
 * <p>1.12.2 removed the wall behind a portal from the entity's collisions; the modern game doesn't, so a mob or item
 * stops flush against it and its eye never crosses the surface. When it touches the surface, the stand-in is put where
 * this tick's motion carries its eye just behind it.
 */
final class LegacyPortalTravellerView extends legacybridge.v1122.net.minecraft.entity.Entity implements legacybridge.facade.world.PortalTraveller {
    private static final Map<Entity, LegacyPortalTravellerView> VIEWS = new WeakHashMap<>();
    private static final double TOUCH = 0.03, BEHIND = 0.02, CLEAR = 0.1; // CLEAR > TOUCH: what comes out doesn't go straight back
    private final java.lang.ref.WeakReference<Entity> modern; // weak: the map's value mustn't hold its key
    private Vec3 lastMotion = Vec3.ZERO;

    /** Where portals looked for travellers lately: level -> box -> game time. */
    private static final int REMEMBER = 6000; // 5 minutes: a portal in view but beyond the ticking distance isn't looking right now
    private static final Map<net.minecraft.world.level.Level, Map<net.minecraft.world.phys.AABB, Long>> PORTALS = new WeakHashMap<>();

    static synchronized void seen(net.minecraft.world.level.Level level, net.minecraft.world.phys.AABB box) {
        var boxes = PORTALS.computeIfAbsent(level, l -> new java.util.HashMap<>());
        boxes.put(box, level.getGameTime());
        if (boxes.size() > 1024) boxes.values().removeIf(t -> t < level.getGameTime() - REMEMBER);
    }

    /** Whether a working portal is within range of that spot (a client says where its portal put the player: only believed next to one). */
    static synchronized boolean portalNear(net.minecraft.world.level.Level level, Vec3 at, double range) {
        for (var e : PORTALS.getOrDefault(level, Map.of()).entrySet())
            if (e.getValue() >= level.getGameTime() - REMEMBER && e.getKey().distanceToSqr(at) <= range * range) return true;
        return false;
    }

    /** As {@link LegacyItemEntityView#unloaded}. */
    static synchronized void unloaded(net.minecraft.world.level.Level level) { VIEWS.keySet().removeIf(m -> m.level() == level); }

    private LegacyPortalTravellerView(legacybridge.v1122.net.minecraft.world.World world, Entity modern) {
        super(world);
        this.modern = new java.lang.ref.WeakReference<>(modern);
        func_145769_d(modern.getId()); // the portal keys its cooldown by it
    }

    static synchronized LegacyPortalTravellerView of(legacybridge.v1122.net.minecraft.world.World world, Entity m, int nx, int ny, int nz, double plane) {
        var v = VIEWS.computeIfAbsent(m, k -> new LegacyPortalTravellerView(world, k));
        v.read(m, new Vec3(nx, ny, nz), plane);
        return v;
    }

    private void read(Entity m, Vec3 n, double plane) {
        stand(this, m, lastMotion, func_70047_e(), n, plane);
        lastMotion = m.getDeltaMovement();
    }

    /** Puts a legacy entity where a modern one stands, as a portal with this face (outward normal, position along it) is to see it. */
    private static void stand(legacybridge.v1122.net.minecraft.entity.Entity to, Entity m, Vec3 lastMotion, double eyeHeight, Vec3 n, double plane) {
        Vec3 motion = m.getDeltaMovement();
        // the game zeroes the speed into a wall on impact: keep the speed it arrived with (momentum through the portal)
        double into = -motion.dot(n), before = -lastMotion.dot(n);
        if (before > into) motion = motion.add(n.scale(into - before));
        to.field_70130_N = m.getBbWidth();
        to.field_70131_O = m.getBbHeight();
        double x = m.getX(), y = m.getY(), z = m.getZ();
        var box = m.getBoundingBox();
        double gap = n.x > 0 ? box.minX - plane : n.x < 0 ? plane - box.maxX : n.y > 0 ? box.minY - plane : n.y < 0 ? plane - box.maxY : n.z > 0 ? box.minZ - plane : plane - box.maxZ;
        if (gap >= -TOUCH && gap <= TOUCH) {
            double behind = plane - (n.x + n.y + n.z) * BEHIND;
            if (n.x != 0) x = behind - motion.x;
            else if (n.y != 0) y = behind - eyeHeight - motion.y;
            else z = behind - motion.z;
        }
        to.func_70107_b(x, y, z);
        to.field_70169_q = to.field_70142_S = x; to.field_70167_r = to.field_70137_T = y; to.field_70166_s = to.field_70136_U = z;
        to.field_70159_w = motion.x; to.field_70181_x = motion.y; to.field_70179_y = motion.z;
        to.field_70177_z = to.field_70126_B = m.getYRot(); to.field_70125_A = to.field_70127_C = m.getXRot();
        to.field_70122_E = m.onGround();
        to.field_70143_R = (float) m.fallDistance;
        to.field_70128_L = m.isRemoved();
    }

    @Override public float func_70047_e() { var m = modern.get(); return m == null ? 0F : m.getEyeHeight(); }

    @Override public void legacyBridgeExit(int nx, int ny, int nz, double plane) {
        var m = modern.get();
        if (m == null || m.isRemoved()) return;
        lastMotion = leave(this, m, nx, ny, nz, plane);
        if (m instanceof net.minecraft.world.entity.LivingEntity l) { l.setYHeadRot(field_70177_z); l.setYBodyRot(field_70177_z); }
        if (m instanceof net.minecraft.world.entity.Mob mob) mob.getNavigation().stop(); // its old path leads back into the wall
        m.needsSync = true; // the client gets the new motion
    }

    /** The modern entity takes what the portal did to the legacy one; returns its new motion. */
    private static Vec3 leave(legacybridge.v1122.net.minecraft.entity.Entity from, Entity m, int nx, int ny, int nz, double plane) {
        double x = from.field_70165_t, y = from.field_70163_u, z = from.field_70161_v;
        // wholly in front of the exit surface, or the game would push it out of the wall
        double half = m.getBbWidth() / 2 + CLEAR;
        if (nx != 0) x = nx > 0 ? Math.max(x, plane + half) : Math.min(x, plane - half);
        if (ny != 0) y = ny > 0 ? Math.max(y, plane + CLEAR) : Math.min(y, plane - m.getBbHeight() - CLEAR);
        if (nz != 0) z = nz > 0 ? Math.max(z, plane + half) : Math.min(z, plane - half);
        m.snapTo(x, y, z, from.field_70177_z, from.field_70125_A);
        from.func_70107_b(x, y, z);
        var motion = new Vec3(from.field_70159_w, from.field_70181_x, from.field_70179_y);
        m.setDeltaMovement(motion);
        m.fallDistance = from.field_70143_R;
        m.setOnGround(false);
        return motion;
    }

    /** The local player: the portal gets the legacy one itself, which then tells the server, as 1.12.2. Client only. */
    static final class Client {
        private static Vec3 lastMotion = Vec3.ZERO;

        static legacybridge.v1122.net.minecraft.entity.Entity player(net.minecraft.world.level.Level level, net.minecraft.world.phys.AABB box, int nx, int ny, int nz, double plane) {
            var p = net.minecraft.client.Minecraft.getInstance().player;
            var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
            if (p == null || lp == null || p.level() != level || p.isPassenger() || p.isSpectator() || !p.getBoundingBox().intersects(box)) return null;
            lp.legacyBridgeEyeHeight = p.getEyeHeight();
            stand(lp, p, lastMotion, p.getEyeHeight(), new Vec3(nx, ny, nz), plane);
            lastMotion = p.getDeltaMovement();
            return lp;
        }

        static void exit(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp, int nx, int ny, int nz, double plane) {
            var p = net.minecraft.client.Minecraft.getInstance().player;
            if (p != null && lp == legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g) lastMotion = leave(lp, p, nx, ny, nz, plane);
        }
    }

    @Override public void func_70071_h_() {}
    @Override protected void func_70088_a() {}
    @Override protected void func_70037_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {}
    @Override protected void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {}
}
