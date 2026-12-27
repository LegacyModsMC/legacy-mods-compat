package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Portal Gun 7.1.0 (iChunUtil worldportals), through its own code: a player fires the blue portal at one wall and the
 * orange at the facing wall (PortalGunHelper.shootPortal, what the mouse-click packet calls); the projectiles fly and
 * each leaves a portal block with a TilePortalMaster; the two portals pair; a Chickens chicken (a 1.12 entity: the bridge
 * shows 1.12 mods only 1.12 entities and players, not vanilla mobs) pushed into the blue portal comes out by the orange
 * one (skipped without Chickens). Then vanilla things, which the portal only sees as stand-ins (Compat.portalEntities):
 * a cow pushed into the blue portal, a thrown named item stack and one lying still against the portal must each come out
 * by the orange one as the same entity, unharmed, keep going the way the orange portal faces, and not go back. Skipped (ok) without Portal Gun. The box is rebuilt each run (the smoke world is kept).
 */
final class LegacySmokePortalGun {
    private LegacySmokePortalGun() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final BlockPos BASE = new BlockPos(1490, 0, 1500); // y from the world's top: open sky, its own spot; the whole box (x 1489..1501, z 1497..1503) sits in one forced chunk
    private static final int GAP = 10; // walls at x and x + GAP
    private static ServerLevel level;
    private static ClassLoader cl;
    private static BlockPos floor;
    private static legacybridge.v1122.net.minecraft.entity.EntityLiving chicken;
    private static double chickenStartX;
    private static String teleported; // where the chicken jumped to (a move of over 3 blocks in one tick)
    private static final StringBuilder trace = new StringBuilder();
    private static Object bluePortal; // WorldPortal, for the trace
    private static double lastX; // own copy: the teleport also moves the entity's lastTickPos
    private static final List<String> failed = new ArrayList<>();
    private static int tick;
    private static net.minecraft.world.entity.Entity traveller; // the vanilla entity under test
    private static ItemStack travellerStack;
    private static int jumps;
    private static double travellerLastX, exitSpeed;
    private static final String[] TRAVELLERS = {"cow", "thrownItem", "restingItem"};
    private static final int FIRST = 130, EACH = 60;

    static void start(ServerLevel l) {
        var gun = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("portalgun", "item_portalgun"));
        if (gun.isEmpty()) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: Portal Gun not loaded"); return; }
        level = l;
        cl = ((LegacyBridgeItem) gun.get()).legacy().getClass().getClassLoader();
        try {
            level.setChunkForced(BASE.getX() >> 4, BASE.getZ() >> 4, true);
            floor = BASE.atY(level.getMaxY() - 40);
            // a stone box: floor, a wall at each end (x and x + GAP), air between (clears last run's portals too)
            for (BlockPos p : BlockPos.betweenClosed(floor.offset(-1, 0, -3), floor.offset(GAP + 1, 6, 3))) {
                int dx = p.getX() - floor.getX();
                boolean solid = p.getY() == floor.getY() || dx == 0 || dx == GAP;
                level.setBlock(p, solid ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            }
            var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0f20"), "[LegacyBridgePortals]"));
            var stack = LegacyStacks.toLegacy(new ItemStack(gun.get()));
            var shoot = cls("me.ichun.mods.portalgun.common.portal.PortalGunHelper").getMethod("shootPortal", legacybridge.v1122.net.minecraft.entity.EntityLivingBase.class, legacybridge.v1122.net.minecraft.item.ItemStack.class, boolean.class);
            double feetY = floor.getY(); // shooter sunk one block: eye 1.62 above the floor's top, so the portals sit on the floor where a chicken's eye (0.64) reaches
            fake.snapTo(floor.getX() + GAP / 2.0 + 0.5, feetY, floor.getZ() + 0.5, 90f, 0f); // facing west: the x wall
            shoot.invoke(null, LegacyMenus.player(fake), stack, false); // wrapping copies the position and look
            fake.snapTo(floor.getX() + GAP / 2.0 + 0.5, feetY, floor.getZ() + 0.5, -90f, 0f); // facing east
            shoot.invoke(null, LegacyMenus.player(fake), stack, true);
            RESULT.put("fired", "blue west, orange east; gun tag " + stack.func_77978_p());
        } catch (Throwable t) { fail("fire", t); }
    }

    static void tick() {
        if (level == null || failed.stream().anyMatch(f -> !f.equals("teleport") && !java.util.Arrays.asList(TRAVELLERS).contains(f))) return;
        tick++;
        try {
            if (tick == 60) findPortals();
            else if (tick == 70 && failed.isEmpty()) {
                // a chicken on the floor in front of the blue portal (it teleports when its eye crosses the portal plane)
                Class<?> type;
                try { type = cls("com.setycz.chickens.entity.EntityChickensChicken"); } // one loader holds every legacy mod
                catch (ClassNotFoundException x) { RESULT.put("teleport", "skipped: Chickens not loaded"); return; }
                var world = LegacyWorlds.get(level);
                chicken = (legacybridge.v1122.net.minecraft.entity.EntityLiving) type.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
                chicken.func_70012_b(floor.getX() + 1.6, floor.getY() + 1, floor.getZ() + 0.5, 90f, 0f);
                chickenStartX = chicken.field_70165_t;
                if (!world.func_72838_d(chicken)) { chicken = null; failed.add("chickenSpawn"); }
            } else if (chicken != null && tick > 70 && tick < 110) {
                double x = chicken.field_70165_t - floor.getX();
                if (teleported == null && tick > 71 && Math.abs(x - lastX) > 3) teleported = String.format("tick %d, x %.1f", tick, x);
                lastX = x;
                if (tick < 100) {
                    var wp = bluePortal.getClass();
                    while (!wp.getSimpleName().equals("WorldPortal")) wp = wp.getSuperclass();
                    var scan = (legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB) wp.getField("scanRange").get(bluePortal);
                    boolean seen = LegacyWorlds.get(level).func_72872_a(legacybridge.v1122.net.minecraft.entity.Entity.class, scan).contains(chicken);
                    trace.append(String.format(" %.1f/%.2f/t%s%s", x, chicken.field_70159_w, wp.getField("time").get(bluePortal), seen ? "s" : ""));
                }
                if (teleported == null && tick < 90) chicken.field_70159_w = -0.3; // pushed west into the wall portal until it comes out
            }
            if (tick == 110 && chicken != null) {
                double dx = chicken.field_70165_t - floor.getX();
                RESULT.put("chicken", "from x " + String.format("%.1f", chickenStartX - floor.getX()) + " to x " + String.format("%.1f", dx) + ", y " + String.format("%.1f", chicken.field_70163_u - floor.getY()));
                RESULT.put("trace", "x/motionX/portal time, s = in its scan, per tick:" + trace);
                RESULT.put("teleported", String.valueOf(teleported));
                if (teleported == null) failed.add("teleport");
                chicken.func_70106_y(); // its turn is over: wandering on, it pushed the cow back through the portal once
                chicken = null;
            }
            if (tick >= FIRST && tick < FIRST + EACH * TRAVELLERS.length && failed.stream().noneMatch(f -> f.equals("paired") || f.equals("portals"))) travel((tick - FIRST) / EACH, (tick - FIRST) % EACH);
        } catch (Throwable t) { fail("tick" + tick, t); }
    }

    /** Vanilla entity i, tick n of its turn: spawn in front of the blue portal, see it come out of the orange one and stay. */
    private static void travel(int i, int n) {
        String name = TRAVELLERS[i];
        double z = floor.getZ() + 0.5, y = floor.getY() + 1;
        if (n == 0) {
            jumps = 0; exitSpeed = 0; travellerStack = null;
            if (i == 0) {
                var cow = net.minecraft.world.entity.EntityTypes.COW.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                cow.snapTo(floor.getX() + 2.2, y, z, 90f, 0f);
                cow.removeFreeWill(); // it strolled back through the portal once
                traveller = cow;
            } else {
                travellerStack = new ItemStack(net.minecraft.world.item.Items.DIAMOND, 5);
                travellerStack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("portal " + name));
                // thrown: from 3 blocks out; resting: flush against the portal's surface (x 1), not moving
                var item = i == 1 ? new net.minecraft.world.entity.item.ItemEntity(level, floor.getX() + 4, y + 0.8, z, travellerStack.copy(), -0.5, 0.1, 0)
                        : new net.minecraft.world.entity.item.ItemEntity(level, floor.getX() + 1.125, y, z, travellerStack.copy(), 0, 0, 0);
                item.setPickUpDelay(32767);
                traveller = item;
            }
            if (!level.addFreshEntity(traveller)) failed.add(name + "Spawn");
            travellerLastX = traveller.getX();
            return;
        }
        double x = traveller.getX();
        if (Math.abs(x - travellerLastX) > 3) {
            jumps++;
            exitSpeed = traveller.getDeltaMovement().x; // the orange portal faces -x: what came in going west leaves going west
        }
        travellerLastX = x;
        if (i == 0 && jumps == 0 && n < 30) traveller.setDeltaMovement(-0.3, traveller.getDeltaMovement().y, 0); // pushed west until it goes through
        if (n < EACH - 1) return;
        double dx = x - floor.getX();
        boolean same = !traveller.isRemoved() && level.getEntity(traveller.getId()) == traveller;
        boolean intact = traveller instanceof net.minecraft.world.entity.item.ItemEntity item ? ItemStack.matches(item.getItem(), travellerStack)
                : traveller instanceof net.minecraft.world.entity.LivingEntity l && l.getHealth() == l.getMaxHealth();
        boolean movingOut = i == 2 || exitSpeed < -0.05; // the resting one had no speed to keep
        String got = String.format("jumps %d, x %.2f, y %.2f, speed out %.2f, same entity %s, intact %s", jumps, dx, traveller.getY() - floor.getY(), exitSpeed, same, intact);
        RESULT.put(name, got);
        if (jumps != 1 || dx < GAP / 2.0 || dx > GAP || !same || !intact || !movingOut) failed.add(name);
        traveller.discard();
    }

    private static void findPortals() throws Throwable {
        Class<?> base = cls("me.ichun.mods.portalgun.common.tileentity.TilePortalBase");
        Class<?> master = cls("me.ichun.mods.portalgun.common.tileentity.TilePortalMaster");
        Object blue = null, orange = null; // PortalPlacement
        List<String> found = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(floor.offset(-1, 0, -3), floor.offset(GAP + 1, 6, 3))) {
            if (!(level.getBlockEntity(p) instanceof LegacyBridgeBlockEntity be) || !master.isInstance(be.legacy())) continue;
            var portals = (Map<?, ?>) base.getField("portals").get(be.legacy());
            for (Object pp : portals.values()) {
                found.add(p.getX() - floor.getX() + "," + (p.getY() - floor.getY()) + "," + (p.getZ() - floor.getZ()));
                if (p.getX() - floor.getX() <= 1) blue = pp; else orange = pp;
            }
        }
        RESULT.put("portals", found.isEmpty() ? "none" : found + " (x,y,z from the floor; walls at x 0 and " + GAP + ")");
        if (blue == null || orange == null) { failed.add("portals"); return; }
        var pairOf = cls("me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal").getMethod("getPair");
        boolean paired = pairOf.invoke(blue) == orange && pairOf.invoke(orange) == blue;
        RESULT.put("paired", String.valueOf(paired));
        bluePortal = blue;
        var wp = pairOf.getDeclaringClass();
        RESULT.put("blue", "faceOn " + wp.getMethod("getFaceOn").invoke(blue) + ", flatPlane " + box(wp.getMethod("getFlatPlane").invoke(blue))
                + ", scanRange " + box(wp.getField("scanRange").get(blue)) + ", insides " + box(wp.getField("portalInsides").get(blue)));
        if (!paired) failed.add("paired");
    }

    private static String box(Object o) {
        var b = (legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB) o;
        return String.format("x %.2f..%.2f y %.2f..%.2f z %.2f..%.2f", b.field_72340_a - floor.getX(), b.field_72336_d - floor.getX(), b.field_72338_b - floor.getY(), b.field_72337_e - floor.getY(), b.field_72339_c - floor.getZ(), b.field_72334_f - floor.getZ());
    }

    private static Class<?> cls(String n) throws ClassNotFoundException { return Class.forName(n, true, cl); }

    private static void fail(String step, Throwable t) {
        Throwable e = t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
        RESULT.put(step + "Error", e.toString());
        LegacyBridgeMod.LOG.error("SMOKE portalgun: {} failed", step, e);
        failed.add(step);
    }

    static void finish() {
        if (level == null) return;
        for (var e : level.getEntitiesOfClass(LegacyBridgeEntity.class, new net.minecraft.world.phys.AABB(floor).inflate(GAP + 4))) e.discard(); // the world is kept: no leftover chickens or projectiles next run
        level.setChunkForced(BASE.getX() >> 4, BASE.getZ() >> 4, false);
        RESULT.put("status", failed.isEmpty() ? "ok" : "failed: " + failed);
    }
}
