package legacybridge.backend;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

/**
 * The Aether by a real client (D22 teleporting): the Aether's own TeleporterAether builds a portal beside the player, who is put in it; the
 * Aether's portal block (via the bridge's entityInside) and its player tick (LivingUpdateEvent) count the time in it and send the player into the
 * Aether, where a portal is built; standing in that one, the player comes back after the same wait. The client reports seeing the Aether level.
 */
final class LegacyMpAether {
    private LegacyMpAether() {}

    static final BlockPos FLOOR = LegacyMultiplayerTest.BASE.offset(20, 0, 30);
    static final int LENGTH = 1200; // the server freezes for up to 13 s (260 ticks) on the way in and then catches up

    static boolean loaded() { return legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("aether_legacy"); }

    private static BlockPos portalThere, outAt;
    private static int outSince = -1, fallAt = -1;

    /** A 1.12.2 mod listening for dimension changes: one per trip, with the mod dimension's own number. */
    public static final class DimensionLog {
        private final Map<String, Object> out;
        DimensionLog(Map<String, Object> out) { this.out = out; }
        @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.SubscribeEvent
        public void onChange(legacybridge.v1122.net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent e) {
            if (!out.containsKey("aetherFall")) out.merge("aetherEvents", e.fromDim + ">" + e.toDim, (a, b) -> a + " " + b);
        }
    }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        if (t == 0) {
            portalThere = null; outSince = -1; fallAt = -1;
            // it ends with a fall from y 256: a server catching up after a slow moment runs 80 ticks before the client moves, and kicks it for floating
            if (l.getServer() instanceof net.minecraft.server.dedicated.DedicatedServer ds) ds.setAllowFlight(true);
            legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(new DimensionLog(out));
            for (BlockPos p : BlockPos.betweenClosed(FLOOR.offset(-4, 0, -4), FLOOR.offset(4, 6, 4)))
                l.setBlock(p, p.getY() == FLOOR.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            sp.connection.teleport(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, 0F, 0F);
        }
        if (t == 2) {
            var lp = LegacyMenus.player(sp);
            var cl = LegacyWorlds.get(LegacyDimensions.level(4)).field_73011_w.getClass().getClassLoader();
            var tp = Class.forName("com.gildedgames.the_aether.world.TeleporterAether", true, cl).getConstructor(boolean.class, legacybridge.v1122.net.minecraft.world.WorldServer.class)
                    .newInstance(true, LegacyWorlds.get(l));
            tp.getClass().getMethod("func_85188_a", legacybridge.v1122.net.minecraft.entity.Entity.class).invoke(tp, lp); // makePortal
            BlockPos portal = null;
            for (var p : BlockPos.betweenClosed(FLOOR.offset(-16, -8, -16), FLOOR.offset(16, 8, 16)))
                if (isPortal(l.getBlockState(p))) { portal = p.immutable(); break; }
            out.put("aetherPortalBuilt", portal == null ? "none" : portal.toShortString());
            if (portal != null) sp.connection.teleport(portal.getX() + 0.5, portal.getY(), portal.getZ() + 0.5, sp.getYRot(), 0F);
        }
        String dim = sp.level().dimension().identifier().toString();
        if (t > 2 && !out.containsKey("aetherIn") && dim.startsWith("legacybridge:")) out.put("aetherIn", t + " " + dim + " " + sp.blockPosition().toShortString() + " legacy dim " + LegacyMenus.player(sp).field_71093_bK);
        // in the Aether: where it put the player against its portal there; then the player steps into that portal (as a player walks in) to go back
        if (out.containsKey("aetherIn") && !out.containsKey("aetherPortalThere") && dim.startsWith("legacybridge:")) {
            BlockPos there = null;
            for (var p : BlockPos.betweenClosed(sp.blockPosition().offset(-4, -4, -4), sp.blockPosition().offset(4, 4, 4))) if (isPortal(sp.level().getBlockState(p))) { there = p.immutable(); break; }
            out.put("aetherPortalThere", there == null ? "none near " + sp.blockPosition().toShortString() : there.toShortString() + (isPortal(sp.level().getBlockState(sp.blockPosition())) ? " (player in it)" : " (player beside it, at " + sp.blockPosition().toShortString() + ")"));
            if (there != null) out.put("aetherPortalShape", shape(sp, there));
            // the Aether (as 1.12.2) keeps resetting the cooldown while the player stands in the portal: step out onto a block beside it, then back in
            if (there != null) {
                portalThere = there;
                outAt = there.offset(0, 0, 3);
                if (sp.level().getBlockState(outAt.below()).isAir()) sp.level().setBlock(outAt.below(), Blocks.STONE.defaultBlockState(), 2);
                sp.connection.teleport(outAt.getX() + 0.5, outAt.getY(), outAt.getZ() + 0.5, sp.getYRot(), 0F);
                outSince = t;
            }
        }
        // an Aether animal beside the player there: the client must see it and have a renderer for its late entity type
        if (portalThere != null && outSince >= 0 && t == outSince + 3 && dim.startsWith("legacybridge:")) out.put("aetherMob", mob(sp, outAt.offset(2, 0, 0)));
        if (portalThere != null && outSince >= 0 && t == outSince + 20 && dim.startsWith("legacybridge:")) out.put("aetherSaved", saved(sp));
        if (portalThere != null && outSince >= 0 && dim.startsWith("legacybridge:")) {
            if (t == outSince + 25) moving(sp);
            if (t == outSince + 425) moved(out);
        }
        // the animals walk into the player: pushed into the portal 3 blocks away it would leave before its time
        if (portalThere != null && !out.containsKey("aetherStepIn") && t > outSince && dim.startsWith("legacybridge:") && !sp.blockPosition().equals(outAt))
            sp.connection.teleport(outAt.getX() + 0.5, outAt.getY(), outAt.getZ() + 0.5, sp.getYRot(), 0F);
        // back only once the client has seen the animal (it holds sneak then): a server catching up would be in and out before the client moves
        if (portalThere != null && !out.containsKey("aetherStepIn") && t >= outSince + 430 && (sp.isShiftKeyDown() || t >= outSince + 700) && dim.startsWith("legacybridge:")) {
            out.put("aetherStepIn", t + " cooldown " + LegacyMenus.player(sp).field_71088_bW);
            sp.connection.teleport(portalThere.getX() + 0.5, portalThere.getY(), portalThere.getZ() + 0.5, sp.getYRot(), 0F);
        }
        else if (out.containsKey("aetherStepIn") && !out.containsKey("aetherBack") && dim.startsWith("legacybridge:") && !isPortal(sp.level().getBlockState(sp.blockPosition()))) { // pushed out of it again
            out.merge("aetherPushedOut", t + "@" + sp.blockPosition().toShortString(), (x, y) -> x + " " + y);
            sp.connection.teleport(portalThere.getX() + 0.5, portalThere.getY(), portalThere.getZ() + 0.5, sp.getYRot(), 0F);
        }
        if (out.containsKey("aetherIn") && !out.containsKey("aetherBack") && t % 20 == 0) // trace: where the player stands, its portal cooldown
            out.merge("aetherTrace", t + ":" + dim.replace("legacybridge:", "") + "@" + sp.blockPosition().toShortString() + " " + BuiltInRegistries.BLOCK.getKey(sp.level().getBlockState(sp.blockPosition()).getBlock()).getPath() + " cd" + LegacyMenus.player(sp).field_71088_bW + "; ", (a, b) -> a + "" + b);
        if (out.containsKey("aetherIn") && !out.containsKey("aetherBack") && dim.equals("minecraft:overworld")) out.put("aetherBack", t + " " + sp.blockPosition().toShortString());
        // falling out of the Aether: below y -2 its player tick sends the player to falling_dimension_id (the overworld), placed at y 256
        if (out.containsKey("aetherBack") && fallAt < 0 && t < LENGTH - 10 && dim.equals("minecraft:overworld") && t >= Integer.parseInt(String.valueOf(out.get("aetherBack")).split(" ")[0]) + 20) {
            fallAt = t;
            var aether = LegacyDimensions.level(4);
            sp.teleport(new TeleportTransition(aether, new Vec3(FLOOR.getX() + 0.5, 1, FLOOR.getZ() + 0.5), Vec3.ZERO, 0F, 0F, TeleportTransition.DO_NOTHING));
            out.put("aetherFallStart", t + " " + sp.level().dimension().identifier() + " legacy dim " + LegacyMenus.player(sp).field_71093_bK);
        }
        if (fallAt >= 0 && !out.containsKey("aetherFall") && t > fallAt + 1 && dim.equals("minecraft:overworld")) {
            out.put("aetherFall", (t - fallAt) + " ticks, at " + sp.blockPosition().toShortString());
            sp.fallDistance = 0; // it arrives at y 256: a survival test player would die on landing; FLOOR holds the portal, so go to BASE
            sp.connection.teleport(LegacyMultiplayerTest.BASE.getX() + 0.5, LegacyMultiplayerTest.BASE.getY() + 1, LegacyMultiplayerTest.BASE.getZ() + 0.5, 0F, 0F);
        }
        if (fallAt >= 0 && !out.containsKey("aetherFall") && t > fallAt && t % 10 == 0) out.merge("aetherFallTrace", t + ":" + dim.replace("legacybridge:", "") + "@" + sp.blockPosition().toShortString() + "; ", (a, b) -> a + "" + b);
        if (t == LENGTH - 10) {
            if (fallAt >= 0 && !out.containsKey("aetherFall")) out.put("aetherFall", "none, in " + dim + " at " + sp.blockPosition().toShortString());
            if (!dim.equals("minecraft:overworld")) out.put("aetherBack", "still in " + dim);
            sp.teleport(new TeleportTransition(sp.level().getServer().overworld(), Vec3.atBottomCenterOf(LegacyMultiplayerTest.BASE.above()), Vec3.ZERO, 0F, 0F, TeleportTransition.DO_NOTHING));
        }
    }

    private static final Map<Entity, Vec3> FROM = new java.util.LinkedHashMap<>();

    /** The Aether's mobs near the player: a Zephyr in the air, three of each animal on the ground, and what spawned there by itself. */
    private static void moving(ServerPlayer sp) {
        FROM.clear();
        var l = sp.level();
        spawn(sp, "hostile.EntityZephyr", sp.blockPosition().offset(0, 14, 10));
        String[] animals = {"passive.EntitySheepuff", "passive.mountable.EntityPhyg", "passive.mountable.EntityFlyingCow", "passive.mountable.EntityMoa"};
        for (int i = 0; i < 12; i++) {
            var p = l.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, sp.blockPosition().offset(i % 4 * 3 - 5, 0, 4 + i / 4 * 3));
            if (p.getY() > l.getMinY() + 1) spawn(sp, animals[i % 4], p);
        }
        for (var e : l.getEntities((Entity) null, new net.minecraft.world.phys.AABB(sp.blockPosition()).inflate(60), e -> e instanceof LegacyBridgeEntity b && b.legacy() instanceof EntityLiving && BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("aether_legacy")))
            if (e.distanceToSqr(Vec3.atCenterOf(MARK)) > 9) FROM.put(e, e.position());
        for (var e : FROM.keySet()) // a walk now, not when its 1 in 120 chance comes up
            for (Object task : ((EntityLiving) ((LegacyBridgeEntity) e).legacy()).field_70714_bg.field_75782_a)
                if (((legacybridge.v1122.net.minecraft.entity.ai.EntityAITasks.EntityAITaskEntry) task).field_75733_a instanceof legacybridge.v1122.net.minecraft.entity.ai.EntityAIWander wander) wander.func_179480_f();
    }

    /** How far each went in 20 seconds. */
    private static void moved(Map<String, Object> out) {
        var far = new java.util.TreeMap<String, String>();
        FROM.forEach((e, from) -> far.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(), String.format("%.1f%s", e.position().distanceTo(from), e.isRemoved() ? " gone" : ""), (a, b) -> a + ", " + b));
        out.put("aetherMoved", far);
        FROM.keySet().forEach(e -> e.discard());
    }

    static final BlockPos MARK = new BlockPos(20, 80, 20); // fixed, near where the player lands in the Aether (the MP world persists between runs)

    /** Save/load across a server restart: what the previous run left at MARK (a holystone block and a Sheepuff in a closed stone cell),
     *  then a fresh marker for the next run. "first run" when nothing was left yet. */
    private static String saved(ServerPlayer sp) {
        var l = sp.level();
        var holystone = BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.parse("aether_legacy:holystone"));
        var cell = new net.minecraft.world.phys.AABB(MARK.above()).inflate(0.4);
        var mobs = l.getEntities((Entity) null, cell, e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("aether_legacy"));
        boolean block = l.getBlockState(MARK).is(holystone);
        String before = block && !mobs.isEmpty() ? "ok: holystone and " + BuiltInRegistries.ENTITY_TYPE.getKey(mobs.get(0).getType())
                : l.getBlockState(MARK.above(3)).is(Blocks.STONE) ? "lost: block " + BuiltInRegistries.BLOCK.getKey(l.getBlockState(MARK).getBlock()) + " mobs " + mobs.size() : "first run";
        mobs.forEach(e -> e.discard());
        for (BlockPos p : BlockPos.betweenClosed(MARK.offset(-1, 0, -1), MARK.offset(1, 3, 1))) l.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
        l.setBlock(MARK, holystone.defaultBlockState(), 2);
        l.setBlock(MARK.above(), Blocks.AIR.defaultBlockState(), 2);
        l.setBlock(MARK.above(2), Blocks.AIR.defaultBlockState(), 2);
        String spawned = mob(sp, MARK.above());
        return before + "; new marker " + spawned;
    }

    /** A Sheepuff on a stone block at pos, spawned by the legacy world; returns its modern type id or why not. */
    private static String mob(ServerPlayer sp, BlockPos pos) {
        if (sp.level().getBlockState(pos.below()).isAir()) sp.level().setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 2);
        return spawn(sp, "passive.EntitySheepuff", pos);
    }

    private static String spawn(ServerPlayer sp, String name, BlockPos pos) {
        try {
            Class<?> type = null;
            for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered())
                if (r.type().getName().equals("com.gildedgames.the_aether.entities." + name)) type = r.type();
            if (type == null) return "no " + name + " registered";
            var w = LegacyWorlds.get(sp.level());
            var e = (legacybridge.v1122.net.minecraft.entity.Entity) type.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(w);
            e.func_70012_b(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
            if (!w.func_72838_d(e)) return "spawnEntity false";
            var m = LegacyTeleport.modern(e);
            return m == null ? "no modern entity" : BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).toString();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) { return ex.toString(); }
    }

    /** What the Aether's own code sees of a portal: its pattern helper (top-left, facing, width, height) and whether the frame below is glowstone to it. */
    private static String shape(ServerPlayer sp, BlockPos portal) {
        try {
            var w = LegacyWorlds.get(sp.level());
            var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(portal.getX(), portal.getY(), portal.getZ());
            var block = w.func_180495_p(lpos).func_177230_c();
            var h = (legacybridge.v1122.net.minecraft.block.state.pattern.BlockPattern.PatternHelper) block.getClass().getMethod("func_181089_f", legacybridge.v1122.net.minecraft.world.World.class, legacybridge.v1122.net.minecraft.util.math.BlockPos.class).invoke(block, w, lpos);
            var below = lpos.func_177977_b();
            while (w.func_180495_p(below).func_177230_c() == block) below = below.func_177977_b();
            var frame = w.func_180495_p(below).func_177230_c();
            return "topLeft " + h.func_181117_a() + " forwards " + h.func_177669_b() + " up " + h.func_177668_c() + " width " + h.func_181118_d() + " height " + h.func_181119_e()
                    + "; frame below " + frame + " is Blocks.GLOWSTONE " + (frame == legacybridge.v1122.net.minecraft.init.Blocks.field_150426_aN) + " (" + legacybridge.v1122.net.minecraft.init.Blocks.field_150426_aN + ")";
        } catch (ReflectiveOperationException | RuntimeException e) { return e.toString(); }
    }

        private static boolean isPortal(net.minecraft.world.level.block.state.BlockState s) { return BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString().equals("aether_legacy:aether_portal"); }

    static final class Client {
        private Client() {}
        private static final Map<Integer, Vec3> SEEN_FROM = new java.util.HashMap<>();
        static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) {
            if (mc.level != null && !out.containsKey("aetherClient") && mc.level.dimension().identifier().getNamespace().equals("legacybridge")) out.put("aetherClient", t + " " + mc.level.dimension().identifier());
            if (mc.level != null && !out.containsKey("aetherMobSeen") && out.containsKey("aetherClient") && t % 5 == 0)
                for (var e : mc.level.entitiesForRendering())
                    if (BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("aether_legacy")) {
                        var r = mc.getEntityRenderDispatcher().getRenderer(e);
                        out.put("aetherMobSeen", t + " " + BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()) + " renderer " + (r == null ? "none" : r.getClass().getSimpleName()));
                        break;
                    }
            if (mc.level != null && out.containsKey("aetherClient")) for (var e : mc.level.entitiesForRendering()) // how far each got on this screen
                if (e instanceof LegacyBridgeEntity b && b.legacy() instanceof EntityLiving) {
                    double far = SEEN_FROM.computeIfAbsent(e.getId(), id -> e.position()).distanceTo(e.position());
                    @SuppressWarnings("unchecked") var most = (Map<String, Double>) out.computeIfAbsent("aetherSeenMoved", k -> new java.util.TreeMap<String, Double>());
                    most.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(), far, Math::max);
                }
            if (out.containsKey("aetherMobSeen")) // sneak tells the server "seen", until the client is back
                net.minecraft.client.KeyMapping.set(mc.options.keyShift.getKey(), mc.level != null && mc.level.dimension().identifier().getNamespace().equals("legacybridge"));
        }
    }
}
