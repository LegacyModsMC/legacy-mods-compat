package legacybridge.backend;

import java.util.LinkedHashMap;
import java.util.Map;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * -PshowcaseMobLife=aether_legacy (a mod id; SHOTS=4 WAIT=160): single player, what each of the mod's mobs does by itself and to the player.
 * First those the game spawned by itself, then one of each from its egg in a walled yard on open ground, both with the player in creative;
 * then each alone with a player in survival, who hits it and kills it. Distances are taken on the server and on the client's own copy.
 * Lines "moblife:" in the log. No pass or fail here: read what each one did.
 */
final class LegacyShowcaseMobLife {
    private LegacyShowcaseMobLife() {}

    private static final class Seen { String name; Vec3 from, clientFrom; double went, clientWent; float yaw; double turned; boolean gone; String mind = ""; int ticks; }

    private static final Map<Integer, Seen> SEEN = new java.util.concurrent.ConcurrentHashMap<>();
    private static java.util.List<EntityRegistry.Registration> kinds = java.util.List.of();
    private static final int EACH = 160, FIRST = 1700;
    private static BlockPos yard;
    private static Entity one;
    private static float health;
    private static Vec3 struckAt;
    private static final Map<String, String> DID = new LinkedHashMap<>();

    static void tick(Minecraft mc, int t) {
        var server = mc.getSingleplayerServer();
        if (server == null) return;
        String mod = System.getProperty("legacybridge.showcaseMobLife");
        var me = mc.player.getUUID();
        if (t == 150 && mc.player.isDeadOrDying()) { mc.player.respawn(); mc.gui.setScreen(null); }
        mc.level.entitiesForRendering().forEach(e -> { // the client's own copy
            var s = SEEN.get(e.getId());
            if (s == null) return;
            if (s.clientFrom == null) s.clientFrom = e.position();
            s.clientWent = Math.max(s.clientWent, e.position().distanceTo(s.clientFrom));
        });
        server.execute(() -> {
            var sp = server.getPlayerList().getPlayer(me);
            if (sp == null) return;
            try { server(sp, t, mod); }
            catch (Exception | LinkageError e) { LegacyBridgeMod.LOG.error("moblife: failed at {}", t, e); }
        });
        if (t == 900 || t == 1100 || t == 1600) Screenshot.grab(mc, false);
        if (t == FIRST + EACH * Math.max(1, kinds.size()) + 60) { LegacyBridgeMod.LOG.info("moblife: done"); Screenshot.grab(mc, false); }
    }

    private static void server(ServerPlayer sp, int t, String mod) throws Exception {
        if (t == 200) {
            kinds = EntityRegistry.legacyBridgeRegistered().stream().filter(r -> (mod.contains(":") ? r.id().toString().equals(mod) : r.id().toString().startsWith(mod + ":")) && EntityLiving.class.isAssignableFrom(r.type()) && !java.lang.reflect.Modifier.isAbstract(r.type().getModifiers())).toList();
            if (mod.contains(":")) kinds = java.util.Collections.nCopies(8, kinds.get(0)); // one kind, eight times over
            sp.level().getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
            sp.setGameMode(GameType.CREATIVE);
            var level = mod.startsWith("aether_legacy") ? LegacyDimensions.level(4) : sp.level();
            sp.teleportTo(level, 0.5, 120, 0.5, java.util.Set.of(), 0F, 20F, true);
        }
        if (t < 260) return;
        var level = sp.level();
        if (t == 260) { // open ground near the middle, as a player lands on
            for (int r = 0; yard == null && r < 160; r += 8) for (int a = 0; yard == null && a < 12; a++) {
                var p = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos((int) (Math.cos(a * 0.523) * r), 0, (int) (Math.sin(a * 0.523) * r)));
                if (p.getY() > level.getMinY() + 5) yard = p;
            }
            if (yard == null) yard = new BlockPos(0, 120, 0);
            stand(sp, 0, 6, -14);
            LegacyBridgeMod.LOG.info("moblife: {} kinds in {}, yard {} on {}", kinds.size(), level.dimension().identifier(), yard, level.getBlockState(yard.below()));
        }
        // 1: what the game spawned by itself
        if (t > 300 && t < 900 && t % 20 == 0) for (var e : level.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(sp.blockPosition()).inflate(96), e -> e.legacy() instanceof EntityLiving)) watch(e, "natural ");
        SEEN.forEach((id, s) -> look(level, id, s));
        if (t == 900) report("natural");
        // 2: one of each from its egg; the player stays in creative
        if (t == 910) {
            clear(level);
            build(level);
            int n = 0;
            for (var r : kinds) spawn(level, r, yard.offset(n % 5 * 7 - 14, 1, n++ / 5 * 7 - 10), "egg ");
            stand(sp, 0, 16, -22);
        }
        if (t == 1690) { report("creative"); clear(level); }
        // 3: each alone with a player in survival
        int i = (t - FIRST) / EACH, k = (t - FIRST) % EACH;
        if (t < FIRST || i >= kinds.size()) { if (t == FIRST + EACH * kinds.size() + 40) { DID.forEach((n, d) -> LegacyBridgeMod.LOG.info("moblife: survival {}: {}", n, d)); clear(level); sp.setGameMode(GameType.CREATIVE); sp.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(20); } return; }
        String name = kinds.get(i).id() + (mod.contains(":") ? " " + (i + 1) : "");
        if (k == 0) {
            clear(level);
            sp.setGameMode(GameType.SURVIVAL);
            sp.removeAllEffects();
            sp.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 4000, 1));
            sp.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(400); // it must live: a dead one is nobody's target, and seven Fire Minions stood idle
            sp.setHealth(400F);
            sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
            stand(sp, 0, 1, 0);
            one = spawn(level, kinds.get(i), yard.offset(0, 1, 6), "survival ");
        }
        if (one == null) return;
        var l = (EntityLiving) ((LegacyBridgeEntity) one).legacy();
        if (sp.getHealth() < 400F) did(name, "hurt the player");
        if (k > 5 && k < 110 && (sp.isPassenger() || !sp.getPassengers().isEmpty())) did(name, "seized the player");
        if (!sp.getActiveEffects().stream().allMatch(e -> e.is(net.minecraft.world.effect.MobEffects.REGENERATION))) did(name, "poisoned the player");
        if (l.func_70638_az() != null) did(name, "targeted the player");
        if (k == 109) sp.setHealth(400F);
        if (k == 110 && !one.isRemoved()) { // hit it as a player beside it does
            sp.stopRiding();
            sp.connection.teleport(one.getX(), one.getY(), one.getZ() - 1.8, 0F, 0F);
            health = l.func_110143_aJ();
            struckAt = one.position();
            sp.resetAttackStrengthTicker();
            sp.attack(one);
            did(name, l.func_110143_aJ() < health ? "took the hit (" + health + " to " + l.func_110143_aJ() + ")" : "SHRUGGED OFF the hit");
        }
        if (k == 135 && !one.isRemoved()) {
            did(name, String.format("moved %.1f after it", one.position().distanceTo(struckAt)));
            l.func_70606_j(1F);
            l.field_70172_ad = 0;
            sp.connection.teleport(one.getX(), one.getY(), one.getZ() - 1.8, 0F, 0F);
            sp.attack(one);
        }
        if (k == EACH - 1) {
            did(name, one.isRemoved() || l.func_110143_aJ() <= 0F ? "died" : "STILL ALIVE with " + l.func_110143_aJ());
            var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(yard).inflate(20)).stream().map(d -> BuiltInRegistries.ITEM.getKey(d.getItem().getItem()).getPath()).distinct().toList();
            did(name, "dropped " + drops);
        }
    }

    private static void did(String name, String what) { DID.merge(name, what, (a, b) -> a.contains(b) ? a : a + ", " + b); }

    private static void stand(ServerPlayer sp, int x, int y, int z) {
        sp.getAbilities().flying = y > 1;
        sp.onUpdateAbilities();
        sp.connection.teleport(yard.getX() + x + 0.5, yard.getY() + y, yard.getZ() + z + 0.5, 0F, y > 1 ? 30F : 0F);
    }

    /** A floor of the ground that is there, a wall three high so that walkers stay in. */
    private static void build(ServerLevel level) {
        var ground = level.getBlockState(yard.below());
        if (ground.isAir()) ground = Blocks.GRASS_BLOCK.defaultBlockState();
        for (var p : BlockPos.betweenClosed(yard.offset(-22, 0, -18), yard.offset(22, 14, 18))) {
            boolean wall = Math.abs(p.getX() - yard.getX()) == 22 || Math.abs(p.getZ() - yard.getZ()) == 18;
            level.setBlock(p, p.getY() == yard.getY() ? ground : wall && p.getY() < yard.getY() + 4 ? Blocks.GLASS.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        }
    }

    private static void clear(ServerLevel level) {
        SEEN.clear();
        one = null;
        level.getEntitiesOfClass(Entity.class, new AABB(yard).inflate(96), e -> !(e instanceof net.minecraft.world.entity.player.Player)).forEach(Entity::discard);
    }

    private static Entity spawn(ServerLevel level, EntityRegistry.Registration r, BlockPos at, String how) {
        var type = BuiltInRegistries.ENTITY_TYPE.getValue(net.minecraft.resources.Identifier.parse(r.id().toString()));
        var e = type.spawn(level, at, EntitySpawnReason.SPAWN_ITEM_USE);
        if (!(e instanceof LegacyBridgeEntity b)) { LegacyBridgeMod.LOG.info("moblife: {} {} did not spawn: {}", how, r.id(), e); return null; }
        watch(b, how);
        return b;
    }

    private static void watch(LegacyBridgeEntity e, String how) {
        SEEN.computeIfAbsent(e.getId(), id -> { var s = new Seen(); s.name = how + BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()); s.from = e.position(); s.yaw = e.getYRot(); return s; });
    }

    private static void look(ServerLevel level, int id, Seen s) {
        var e = level.getEntity(id);
        if (e == null || e.isRemoved()) { s.gone = true; return; }
        s.ticks++;
        s.went = Math.max(s.went, e.position().distanceTo(s.from));
        s.turned = Math.max(s.turned, Math.abs(net.minecraft.util.Mth.wrapDegrees(e.getYRot() - s.yaw)));
        var l = (EntityLiving) ((LegacyBridgeEntity) e).legacy();
        s.mind = "age " + l.field_70173_aa + " idle " + l.func_70654_ax() + (l.field_70122_E ? " on ground" : " in air") + (l.func_175446_cd() ? " NO AI" : "") + (level.isPositionEntityTicking(e.blockPosition()) ? "" : " NOT TICKING") + " at " + e.blockPosition().toShortString();
    }

    private static void report(String phase) {
        SEEN.values().stream().sorted(java.util.Comparator.comparing(s -> s.name)).forEach(s -> LegacyBridgeMod.LOG.info("moblife: {} went {} (client {}), turned {}, {} ticks{}, {}", s.name,
                String.format("%.1f", s.went), String.format("%.1f", s.clientWent), (int) s.turned, s.ticks, s.gone ? " GONE" : "", s.mind));
        LegacyBridgeMod.LOG.info("moblife: {} {} watched", phase, SEEN.size());
    }
}
