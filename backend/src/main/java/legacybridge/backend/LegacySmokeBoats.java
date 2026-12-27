package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Smoke test for boats and riding (D20 note "boats and riding"), through IC2's own code. Required: a player uses IC2's
 * rubber boat item on a stone pool of water and a bridged boat appears; right-clicking it seats the player (modern
 * riding, the legacy passenger list follows, the player controls it); a copy of the boat in a client view of the same
 * world, with a client player aboard holding forward, rows across the water (1.12.2 moves a boat on its rider's client);
 * on the server the boat takes the position a client sends; the player gets off; a hit breaks it into its item; it saves
 * and loads. Reported: the electric boat's distance with forward held. Only in smoke mode.
 */
final class LegacySmokeBoats {
    private LegacySmokeBoats() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static ServerLevel level;
    private static net.neoforged.neoforge.common.util.FakePlayer fake;
    private static LegacyBridgeEntity boat;
    private static BlockPos pool;
    private static int ticks;
    private static String fail;
    private static boolean mounted, followed, dismounted, dropped;
    private static double rowed, targetZ;
    private static final java.util.Set<Integer> itemsBefore = new java.util.HashSet<>(); // dropped items of earlier runs (the world is kept)
    private static final int W = 7, L = 24; // pool size (x, z)

    static void start(ServerLevel l) {
        level = l;
        int y = l.getMaxY() - 30;
        pool = new BlockPos(200, y, 96);
        for (int cx = pool.getX() >> 4; cx <= (pool.getX() + W + 1) >> 4; cx++) for (int cz = pool.getZ() >> 4; cz <= (pool.getZ() + L + 1) >> 4; cz++) l.setChunkForced(cx, cz, true);
        var area = new net.minecraft.world.phys.AABB(pool.getX() - 2, y - 2, pool.getZ() - 2, pool.getX() + W + 3, y + 8, pool.getZ() + L + 3);
        for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, area, e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard(); // the world is kept between runs
        var stone = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        var water = net.minecraft.world.level.block.Blocks.WATER.defaultBlockState();
        for (int dx = -1; dx <= W; dx++) for (int dz = -1; dz <= L; dz++) {
            boolean wall = dx < 0 || dx == W || dz < 0 || dz == L;
            l.setBlock(pool.offset(dx, 0, dz), stone, 3);
            l.setBlock(pool.offset(dx, 1, dz), wall ? stone : water, 3);
            for (int dy = 2; dy < 6; dy++) l.setBlock(pool.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        }
        fake = new Rider(l, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0b0a"), "[LegacyBridgeBoat]"));
        try {
            var legacyWater = LegacyWorlds.get(l).func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(pool.getX() + 1, y + 1, pool.getZ() + 1));
            RESULT.put("legacyWater", String.valueOf(legacyWater));
            // the boat item, used on the water from the pool's edge (IC2's ItemIC2Boat ray traces to the water and spawns it)
            fake.snapTo(pool.getX() + 3.5, y + 3, pool.getZ() + 2.5, 0F, 70F);
            fake.setItemInHand(InteractionHand.MAIN_HAND, boatStack(1));
            fake.getMainHandItem().use(l, fake, InteractionHand.MAIN_HAND);
            boat = NeoForgeWorldAccess.LAST_SPAWNED != null && net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(NeoForgeWorldAccess.LAST_SPAWNED.getType()).toString().equals("ic2:rubber_boat") ? NeoForgeWorldAccess.LAST_SPAWNED : null;
            RESULT.put("placed", boat == null ? "no boat (item left " + fake.getMainHandItem() + ")" : boat.legacy() + " at " + fmt(boat.position()));
            if (boat == null) { fail = "the rubber boat item placed no boat"; return; }
            // right-click: IC2's boat (vanilla EntityBoat.processInitialInteract) seats the player
            var r = boat.interact(fake, InteractionHand.MAIN_HAND, boat.position());
            var lp = LegacyMenus.player(fake);
            mounted = fake.getVehicle() == boat && boat.legacy().func_184196_w(lp) && boat.getControllingPassenger() == fake;
            RESULT.put("mount", r + ", riding " + (fake.getVehicle() == boat) + ", legacy passengers " + boat.legacy().func_184188_bt() + ", controlled by the player " + (boat.getControllingPassenger() == fake));
            // save and load: the modern entity's own data holds the legacy entity's
            var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, l.registryAccess());
            boat.saveWithoutId(out);
            var tag = out.buildResult();
            var copy = net.minecraft.world.entity.EntityType.create(boat.getType(), net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, l.registryAccess(), tag), l, net.minecraft.world.entity.EntitySpawnReason.LOAD).orElse(null);
            boolean loaded = copy instanceof LegacyBridgeEntity c && c.legacy() != null && c.legacy().getClass() == boat.legacy().getClass() && c.legacy().func_70092_e(boat.getX(), boat.getY(), boat.getZ()) < 1.0E-6;
            RESULT.put("saveLoad", loaded ? "reloaded as " + ((LegacyBridgeEntity) copy).legacy() : "failed: " + copy + " from " + tag);
            if (!loaded) fail = "the boat didn't save and load";
            // the rider's client: a copy of the boat in a client view of this world, a client player aboard holding forward
            rowed = row(boat.legacy().getClass(), 60);
            RESULT.put("rubberRowed60Ticks", String.format("%.2f blocks", rowed));
            try {
                var electric = Class.forName(boat.legacy().getClass().getName().replace("EntityBoatRubber", "EntityBoatElectric"), true, boat.legacy().getClass().getClassLoader());
                RESULT.put("electricRowed60Ticks", String.format("%.2f blocks (reported)", row(electric, 60)));
            } catch (Throwable t) { RESULT.put("electricRowed60Ticks", "error: " + t); }
        } catch (Throwable t) {
            fail = "setup failed: " + t;
            LegacyBridgeMod.LOG.error("SMOKE boats: setup failed", t);
        } finally {
            fake.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        }
    }

    /** A boat of that legacy class rowed forward for that many ticks in a client view of the pool; how far it got. */
    private static double row(Class<?> cls, int n) throws ReflectiveOperationException {
        var real = LegacyWorlds.get(level).access();
        var clientView = (legacybridge.facade.backend.Backend.WorldAccess) java.lang.reflect.Proxy.newProxyInstance(LegacySmokeBoats.class.getClassLoader(),
                new Class<?>[] {legacybridge.facade.backend.Backend.WorldAccess.class}, (proxy, m, args) -> {
                    if (m.getName().equals("isRemote")) return true;
                    try { return m.invoke(real, args); } catch (java.lang.reflect.InvocationTargetException e) { throw e.getCause(); }
                });
        var world = new legacybridge.facade.world.BridgedWorld(clientView);
        var b = (legacybridge.v1122.net.minecraft.entity.item.EntityBoat) cls.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
        double x = pool.getX() + W / 2.0, z = pool.getZ() + 3.5, y = pool.getY() + 1 + 0.8;
        b.func_70012_b(x, y, z, 0F, 0F); // facing +z, down the pool
        var rider = legacybridge.v1122.net.minecraft.client.entity.EntityPlayerSP.legacyBridgeCreate();
        rider.field_70170_p = world;
        rider.func_70107_b(x, y, z);
        if (!rider.func_184205_a(b, true)) throw new IllegalStateException("the client player couldn't board");
        for (int i = 0; i < n; i++) {
            b.func_184442_a(false, false, true, false);
            b.func_70071_h_();
            b.func_184232_k(rider);
        }
        double dx = b.field_70165_t - x, dz = b.field_70161_v - z;
        if (Math.abs(b.field_70163_u - y) > 1) throw new IllegalStateException("the boat didn't float: y " + y + " -> " + b.field_70163_u);
        return Math.sqrt(dx * dx + dz * dz);
    }

    /** Every server tick: the server follows a client's vehicle move, the rider gets off, a hit breaks the boat. */
    static void tick() {
        if (boat == null || fail != null) return;
        ticks++;
        try {
            if (ticks == 3) RESULT.put("seat", String.format("the rider's feet %.2f below the boat (1.12.2: 0.45)", boat.getY() - fake.getY()));
            if (ticks == 5) { targetZ = boat.getZ() + 2; boat.absSnapTo(boat.getX(), boat.getY(), targetZ, boat.getYRot(), 0F); } // what ServerGamePacketListenerImpl.handleMoveVehicle does
            if (ticks >= 7 && ticks <= 20 && !followed) { // the entity's tick can come a tick or more after the move (1 in 5 smoke runs failed checking only tick 7)
                var l = boat.legacy();
                followed = Math.abs(l.field_70161_v - targetZ) < 0.05 && Math.abs(boat.getZ() - targetZ) < 0.05;
                RESULT.put("serverFollowsClient", "legacy z " + String.format("%.2f", l.field_70161_v) + ", modern z " + String.format("%.2f", boat.getZ()));
            }
            if (ticks == 22) {
                fake.stopRiding(); // what a sneaking rider does (Player.tick: wantsToStopRiding)
                dismounted = fake.getVehicle() == null && boat.legacy().func_184188_bt().isEmpty() && LegacyMenus.player(fake).func_184187_bx() == null;
                RESULT.put("dismount", "riding " + fake.getVehicle() + ", legacy passengers " + boat.legacy().func_184188_bt());
            }
            if (ticks == 24) {
                for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, boat.getBoundingBox().inflate(3))) itemsBefore.add(it.getId());
                fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL); // a creative player's hit breaks it without a drop, as 1.12.2
                boolean hit = boat.hurtServer(level, level.damageSources().playerAttack(fake), 5F);
                RESULT.put("hit", hit + ", legacy dead " + boat.legacy().field_70128_L);
            }
            if (ticks == 26) {
                var items = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, boat.getBoundingBox().inflate(3), it -> !itemsBefore.contains(it.getId()));
                var expected = boatStack(1);
                for (var it : items) if (net.minecraft.world.item.ItemStack.isSameItemSameComponents(it.getItem(), expected)) dropped = true;
                RESULT.put("drop", "boat removed " + boat.isRemoved() + ", items " + items.stream().map(i -> i.getItem().toString() + " " + LegacyStacks.toLegacy(i.getItem())).toList().toString());
            }
        } catch (Throwable t) {
            fail = "tick " + ticks + " failed: " + t;
            LegacyBridgeMod.LOG.error("SMOKE boats: tick failed", t);
        }
    }

    static void finish() {
        String f = fail != null ? fail
                : !mounted ? "the player didn't board the boat"
                : rowed < 2 ? "the boat didn't row forward on water"
                : !followed ? "the server boat didn't take the client's position: target z " + targetZ + ", " + RESULT.get("serverFollowsClient")
                : !dismounted ? "the player didn't get off"
                : !dropped ? "breaking the boat dropped no rubber boat item"
                : null;
        RESULT.put("status", f == null ? "ok" : f);
    }

    /** A fake player that can ride: NeoForge's FakePlayer refuses startRiding, so this calls Entity's own (all its checks; no packets to send). */
    private static final class Rider extends net.neoforged.neoforge.common.util.FakePlayer {
        Rider(ServerLevel level, com.mojang.authlib.GameProfile profile) { super(level, profile); }
        @Override public boolean startRiding(net.minecraft.world.entity.Entity vehicle, boolean force, boolean sendEventAndTriggers) {
            try {
                var entity = net.minecraft.world.entity.Entity.class;
                return (boolean) java.lang.invoke.MethodHandles.privateLookupIn(entity, java.lang.invoke.MethodHandles.lookup()).findSpecial(entity, "startRiding",
                        java.lang.invoke.MethodType.methodType(boolean.class, entity, boolean.class, boolean.class), entity)
                        .invoke(this, vehicle, force, sendEventAndTriggers);
            } catch (Throwable t) { throw new IllegalStateException(t); }
        }
    }

    private static net.minecraft.world.item.ItemStack boatStack(int meta) {
        var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "boat"));
        var l = LegacyStacks.toLegacy(new net.minecraft.world.item.ItemStack(item));
        l.func_77964_b(meta);
        return LegacyStacks.toModern(l);
    }

    private static String fmt(net.minecraft.world.phys.Vec3 v) { return String.format("%.2f, %.2f, %.2f", v.x, v.y, v.z); }
}
