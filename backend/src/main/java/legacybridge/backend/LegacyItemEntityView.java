package legacybridge.backend;

import net.minecraft.world.entity.item.ItemEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * A modern dropped item as legacy entity queries see it: a 1.12.2 EntityItem over the modern entity (D20). Reading
 * gives its stack, setItem and setDead change the modern one. So BuildCraft's quarry collects what a block drops
 * (BlockUtil.breakBlockAndGetDrops lists item entities before and after the break). The same modern entity is always
 * the same view, as mods compare them by identity.
 */
final class LegacyItemEntityView extends legacybridge.v1122.net.minecraft.entity.item.EntityItem {
    private static final Map<ItemEntity, LegacyItemEntityView> VIEWS = new WeakHashMap<>();
    /** Views legacy code holds since the last {@link #commitAll}. */
    private static final java.util.Set<LegacyItemEntityView> OPEN = new java.util.LinkedHashSet<>();
    private final java.lang.ref.WeakReference<ItemEntity> modern; // weak: the map's value mustn't hold its key
    /** The stack handed out (1.12.2's getItem is the live stack: Tinkers' smeltery just shrinks it), a copy of it as it was, and the modern stack it came from. */
    private legacybridge.v1122.net.minecraft.item.ItemStack given, givenWas;
    private net.minecraft.world.item.ItemStack givenFrom;
    private net.minecraft.world.phys.Vec3 motion; // as last read

    private LegacyItemEntityView(legacybridge.v1122.net.minecraft.world.World world, ItemEntity modern) {
        super(world);
        this.modern = new java.lang.ref.WeakReference<>(modern);
        this.legacyBridgeUuid = modern.getUUID();
    }

    /** Null for an item legacy code can't carry (deepslate): to mods it isn't there, or ProjectE's bag would "collect" nothing and delete it. */
    static synchronized LegacyItemEntityView of(legacybridge.v1122.net.minecraft.world.World world, ItemEntity modern) {
        if (LegacyStacks.toLegacy(modern.getItem()) == null) return null;
        var v = VIEWS.computeIfAbsent(modern, m -> new LegacyItemEntityView(world, m));
        v.pushed();
        v.field_70130_N = v.field_70131_O = 0.25F; // EntityItem's size, so its box is where it lies (Thaumcraft's thaumometer aims at it)
        v.func_70107_b(modern.getX(), modern.getY(), modern.getZ());
        v.func_145769_d(modern.getId()); // entityId: seals look their target up by it
        v.field_70128_L = modern.isRemoved(); // isDead
        v.field_70122_E = modern.onGround(); // onGround (Thaumcraft's pickup seal only fetches items that lie still)
        var d = v.motion = modern.getDeltaMovement();
        v.field_70159_w = d.x; v.field_70181_x = d.y; v.field_70179_y = d.z;
        OPEN.add(v);
        return v;
    }

    /** The real item entity while it is still there, else null (also in the super constructor, before this view is bound). */
    private ItemEntity live() {
        var m = modern == null ? null : modern.get();
        return m == null || m.isRemoved() ? null : m;
    }

    /** getItem: the same stack until {@link #commit}; what legacy code changes in it reaches the real item then. */
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_92059_d() {
        var m = live();
        if (m == null) return given == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : given;
        if (given != null && net.minecraft.world.item.ItemStack.matches(givenFrom, m.getItem())) return given;
        var l = LegacyStacks.toLegacy(m.getItem());
        if (l == null) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        given = l;
        givenWas = l.func_77946_l();
        givenFrom = m.getItem().copy();
        synchronized (LegacyItemEntityView.class) { OPEN.add(this); }
        return l;
    }

    /** What legacy code added to its motion goes to the real item (OpenBlocks' vacuum hopper pulls it in). */
    void pushed() {
        var m = live();
        if (m == null || motion == null || field_70159_w == motion.x && field_70181_x == motion.y && field_70179_y == motion.z) return;
        var now = new net.minecraft.world.phys.Vec3(field_70159_w, field_70181_x, field_70179_y);
        m.setDeltaMovement(m.getDeltaMovement().add(now.subtract(motion)));
        m.needsSync = true;
        motion = now;
    }

    /** Legacy code is done with the stack for now: what it took from it is gone from the real item too. */
    void commit() {
        pushed();
        var l = given;
        var m = live();
        if (l != null && m != null && !legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(l, givenWas) && net.minecraft.world.item.ItemStack.matches(givenFrom, m.getItem())) func_92058_a(l);
        given = null;
    }

    /** A left level: a view holds its legacy world and so its level and the item that is its (weak) key. */
    static synchronized void unloaded(net.minecraft.world.level.Level level) { VIEWS.keySet().removeIf(i -> i.level() == level || level.isClientSide() && i.level().isClientSide()); }

    /** At the end of every level tick. */
    static void commitAll() {
        java.util.List<LegacyItemEntityView> open;
        synchronized (LegacyItemEntityView.class) {
            if (OPEN.isEmpty()) return;
            open = java.util.List.copyOf(OPEN);
            OPEN.clear();
        }
        for (var v : open) v.commit();
    }

    /** setItem */
    @Override public void func_92058_a(legacybridge.v1122.net.minecraft.item.ItemStack s) {
        if (modern == null) { super.func_92058_a(s); return; }
        given = null;
        if (s == null || s.func_190926_b()) { func_70106_y(); return; }
        var m = live();
        if (m != null) m.setItem(LegacyStacks.toModern(s));
    }

    /** cannotPickup (1.12.2 pickup delay 32767 and the like): the modern item entity's own pickup flag */
    @Override public boolean func_174874_s() { var m = live(); return m != null && m.hasPickUpDelay(); }

    /** setDead */
    @Override public void func_70106_y() {
        super.func_70106_y();
        var m = live();
        if (m != null) m.discard();
    }
}
