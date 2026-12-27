package legacybridge.backend;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Aether's three bosses as a player meets them, each pictured in its room, and the Valkyrie Queen and Sun Spirit beaten by the real
 * client in temples the mod's own structure generator built on new land: the Queen's dialogue, ten medals, sword hits, boss bar, the
 * locked stone opening and the silver key; the Spirit's lines, then its own ice balls hit back at it, the gold key, and the eternal day
 * ending in the client's sky.
 */
final class LegacyMpAetherLords {
    private LegacyMpAetherLords() {}

    static final int LENGTH = 3900;
    private static final BlockPos ROOM = new BlockPos(200, 100, 400);

    static boolean loaded() { return LegacyMpAether.loaded(); }

    private static int phase, since, locked;
    private static float full;
    private static Entity boss;
    private static AABB temple;

    private static legacybridge.v1122.net.minecraft.entity.EntityLiving legacy() {
        return (legacybridge.v1122.net.minecraft.entity.EntityLiving) ((LegacyBridgeEntity) boss).legacy();
    }

    private static void next(int t) { phase++; since = t; }

    private static String path(Entity e) { return BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(); }

    private static Entity find(ServerLevel level, AABB box, String path) {
        var found = level.getEntities((Entity) null, box, e -> path(e).equals(path));
        return found.isEmpty() ? null : found.get(0);
    }

    private static int lockedStone(ServerLevel level, AABB b) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(b.minX, b.minY, b.minZ), BlockPos.containing(b.maxX, b.maxY, b.maxZ)))
            if (BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath().equals("locked_dungeon_block")) n++;
        return n;
    }

    /** Puts the player at a spot, looking at a point. */
    private static void look(ServerPlayer sp, double x, double y, double z, Vec3 at) {
        double dx = at.x - x, dz = at.z - z, dy = at.y - (y + 1.62);
        sp.connection.teleport(x, y, z, (float) Math.toDegrees(Math.atan2(dz, dx)) - 90F, (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))));
    }

    private static void arrive(ServerPlayer sp, ServerLevel level, double x, double y, double z) {
        sp.teleport(new net.minecraft.world.level.portal.TeleportTransition(level, new Vec3(x, y, z), Vec3.ZERO, 0F, 0F, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING));
    }

    private static int keys(ServerPlayer sp, ServerLevel level, int kind) {
        var stacks = new java.util.ArrayList<ItemStack>();
        for (int i = 0; i < sp.getInventory().getContainerSize(); i++) stacks.add(sp.getInventory().getItem(i));
        level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, temple).forEach(i -> stacks.add(i.getItem()));
        int n = 0;
        for (ItemStack s : stacks) {
            if (!BuiltInRegistries.ITEM.getKey(s.getItem()).getPath().equals("dungeon_key")) continue;
            var l = LegacyStacks.toLegacy(s);
            if (l != null && l.func_77952_i() == kind) n += s.getCount();
        }
        return n;
    }

    /** The boss's bounding start box, as the temple's own generator laid it out. */
    private static AABB box(Object start) {
        var b = ((legacybridge.v1122.net.minecraft.world.gen.structure.StructureStart) start).func_75071_a();
        return new AABB(b.field_78897_a, b.field_78895_b - 8, b.field_78896_c, b.field_78893_d, b.field_78894_e + 24, b.field_78892_f);
    }

    private static Object eternalDay(ServerLevel level) throws Exception {
        Object provider = LegacyWorlds.get(level).field_73011_w;
        return provider.getClass().getMethod("getEternalDayManager").invoke(provider);
    }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var level = LegacyDimensions.level(4);
        int row = (int) (System.currentTimeMillis() / 60000 % 3000) * 30 + 9000; // new land each run, on both temples' grids
        if (t == 0) {
            phase = 0; since = 0; boss = null;
            level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            for (var effect : java.util.List.of(net.minecraft.world.effect.MobEffects.RESISTANCE, net.minecraft.world.effect.MobEffects.FIRE_RESISTANCE, net.minecraft.world.effect.MobEffects.NIGHT_VISION, net.minecraft.world.effect.MobEffects.REGENERATION))
                sp.addEffect(new net.minecraft.world.effect.MobEffectInstance(effect, LENGTH, 4)); // the fights are about the bosses
            sp.getInventory().clearContent();
            sp.getInventory().setSelectedSlot(0);
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket(0));
            for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) level.getChunk((ROOM.getX() >> 4) + x, (ROOM.getZ() >> 4) + z);
            for (var e : level.getEntitiesOfClass(Entity.class, new AABB(ROOM).inflate(40), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
            LegacySmokeAetherDungeons.buildBronze(level, ROOM);
            arrive(sp, level, ROOM.getX() + 2.5, ROOM.getY() + 1, ROOM.getZ() + 2.5);
        }
        if (phase == 0 && t >= 20) { // the Slider asleep in its room
            boss = find(level, new AABB(ROOM).inflate(20), "slider");
            if (boss != null) look(sp, ROOM.getX() + 2.5, ROOM.getY() + 1, ROOM.getZ() + 2.5, boss.getBoundingBox().getCenter());
            next(t);
        }
        if (phase == 1 && t - since >= 80) {
            if (boss != null) boss.discard();
            temple = box(LegacySmokeAetherDungeons.place(level, "silverDungeonStructure", row));
            boss = find(level, temple, "valkyrie_queen");
            if (boss == null) { out.put("lordQueen", "no queen in the temple"); phase = 4; since = t; return; }
            sp.getInventory().setItem(20, new ItemStack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse("aether_legacy:victory_medal")), 10));
            look(sp, boss.getX() - 3.5, boss.getY(), boss.getZ(), boss.getBoundingBox().getCenter());
            full = legacy().func_110143_aJ();
            locked = lockedStone(level, temple);
            out.put("lordQueenThere", "locked stone " + locked);
            next(t);
        }
        if (phase == 2) { // the client talks to her, then it's on
            boolean ready = (boolean) legacy().getClass().getMethod("isBossReady").invoke(legacy());
            if (ready) {
                sp.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
                next(t);
            } else if (t - since > 300) { out.put("lordQueen", "her dialogue started no fight"); phase = 4; since = t; }
        }
        if (phase == 3) {
            var queen = legacy();
            if (queen.func_110143_aJ() <= 0 || queen.field_70128_L) {
                if (!out.containsKey("lordQueenDied")) out.put("lordQueenDied", t);
                if (t - (int) out.get("lordQueenDied") >= 40) {
                    out.put("lordQueen", "beaten, locked stone " + locked + " -> " + lockedStone(level, temple) + ", silver keys " + keys(sp, level, 1));
                    out.put("lordQueenOpened", lockedStone(level, temple) < locked);
                    next(t);
                }
            } else {
                if (sp.distanceTo(boss) > 3.5F) look(sp, boss.getX() - 2.5, boss.getY(), boss.getZ(), boss.getBoundingBox().getCenter());
                if (queen.func_110143_aJ() < full - 6 && !out.containsKey("lordQueenHit")) { out.put("lordQueenHit", full + " -> " + queen.func_110143_aJ()); queen.func_70606_j(1F); }
                if (t - since > 500) { out.put("lordQueen", "alive, health " + queen.func_110143_aJ()); phase = 4; since = t; }
            }
        }
        if (phase == 4 && t - since >= 20) {
            level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, temple == null ? new AABB(ROOM) : temple).forEach(Entity::discard);
            sp.getInventory().clearContent();
            var days = eternalDay(level);
            days.getClass().getMethod("setEternalDay", boolean.class).invoke(days, true);
            temple = box(LegacySmokeAetherDungeons.place(level, "goldenDungeonStructure", row));
            boss = find(level, temple, "sun_spirit");
            if (boss == null) { out.put("lordSpirit", "no sun spirit in the dungeon"); phase = 9; return; }
            arrive(sp, level, boss.getX() - 5, boss.getY(), boss.getZ());
            look(sp, boss.getX() - 5, boss.getY(), boss.getZ(), boss.getBoundingBox().getCenter());
            full = legacy().func_110143_aJ();
            locked = lockedStone(level, temple);
            out.put("lordSpiritThere", "locked stone " + locked);
            next(t);
        }
        if (phase == 5) { // the client talks until it turns on the player
            if (legacy().func_70638_az() != null) {
                out.put("lordSpiritTalked", t - since);
                sp.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
                legacy().func_70606_j(1F);
                locked = lockedStone(level, temple); // the door has closed
                next(t);
            } else if (t - since > 1800) { out.put("lordSpirit", "talking started no fight") /* eleven lines, five seconds apart */; phase = 9; }
            else if (sp.distanceTo(boss) > 5.5F) look(sp, boss.getX() - 4, boss.getY(), boss.getZ(), boss.getBoundingBox().getCenter());
        }
        if (phase == 6) {
            var spirit = legacy();
            if (spirit.func_110143_aJ() <= 0 || spirit.field_70128_L) {
                if (!out.containsKey("lordSpiritDied")) out.put("lordSpiritDied", t);
                if (t - (int) out.get("lordSpiritDied") >= 80) {
                    var days = eternalDay(level);
                    out.put("lordSpirit", "beaten by its own ice ball, locked stone " + locked + " -> " + lockedStone(level, temple) + ", gold keys " + keys(sp, level, 2)
                            + ", eternal day " + days.getClass().getMethod("isEternalDay").invoke(days));
                    out.put("lordSpiritOpened", lockedStone(level, temple) < locked);
                    days.getClass().getMethod("setEternalDay", boolean.class).invoke(days, true);
                    phase = 9;
                }
            } else {
                var ball = find(level, boss.getBoundingBox().inflate(24), "ice_ball");
                if (ball != null && sp.distanceTo(ball) > 3F) { // stand behind the ball, looking over it at the spirit
                    var from = ball.position().subtract(boss.position()).multiply(1, 0, 1).normalize();
                    look(sp, ball.getX() + from.x * 1.8, ball.getY() - 1, ball.getZ() + from.z * 1.8, new Vec3(boss.getX(), ball.getY() - 1 + 1.62, boss.getZ()));
                }
                if (t - since > 900) { out.put("lordSpirit", "alive, health " + spirit.func_110143_aJ()); phase = 9; }
            }
        }
        if (phase == 9 || t == LENGTH - 20 && phase < 99) {
            phase = 99;
            sp.getInventory().clearContent();
            sp.removeAllEffects();
            LegacySmokeAetherDungeons.release(level);
            sp.teleport(new net.minecraft.world.level.portal.TeleportTransition(level.getServer().overworld(), Vec3.atBottomCenterOf(LegacyMultiplayerTest.BASE.above()), Vec3.ZERO, 0F, 0F, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING));
        }
    }

    static final class Client {
        private Client() {}
        private static int clickedAt, barAt;
        private static final java.util.Map<String, Integer> SEEN = new java.util.HashMap<>();

        static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) throws Exception {
            if (t == 0) { clickedAt = -100; barAt = -1; SEEN.clear(); LegacyMpAetherBoss.Client.reset(); }
            if (mc.level == null || mc.player == null || !mc.level.dimension().identifier().getNamespace().equals("legacybridge")) return;
            var screen = mc.gui.screen();
            if (screen instanceof LegacyPlainScreen plain) { LegacyMpAetherBoss.Client.dialogue(plain, t, out); return; }
            if (screen != null) return;
            if (out.containsKey("lordSpiritShot")) {
                long clock = mc.level.getDefaultClockTime();
                if (!out.containsKey("lordSkyBefore")) out.put("lordSkyBefore", clock);
            }
            for (var e : mc.level.getEntities((Entity) null, mc.player.getBoundingBox().inflate(8), e -> e instanceof LegacyBridgeEntity)) {
                String type = path(e);
                String held = BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).getPath();
                boolean lord = type.equals("slider") || type.equals("valkyrie_queen") || type.equals("sun_spirit");
                if (lord) { // picture it first, a while after arriving
                    String shot = type.equals("slider") ? "lordSliderShot" : type.equals("valkyrie_queen") ? "lordQueenShot" : "lordSpiritShot";
                    if (!out.containsKey(shot)) {
                        SEEN.putIfAbsent(shot, t);
                        if (t - SEEN.get(shot) >= 40) { out.put(shot, t); LegacyMultiplayerTest.Client.shot(mc); clickedAt = t; }
                        return;
                    }
                }
                if (t - clickedAt < 15) continue;
                if (type.equals("valkyrie_queen") && held.equals("air")) {
                    talk(mc, e); clickedAt = t; return;
                }
                if (type.equals("valkyrie_queen") && held.equals("iron_sword")) {
                    Object bar = LegacyMpAetherBoss.Client.focused(e);
                    if (bar != null) {
                        out.put("lordQueenBar", bar);
                        if (barAt < 0) barAt = t;
                        else if (t - barAt >= 10 && !out.containsKey("lordQueenBarShot")) { out.put("lordQueenBarShot", t); LegacyMultiplayerTest.Client.shot(mc); }
                    }
                    if (bar != null && !out.containsKey("lordQueenBarShot")) return;
                    mc.gameMode.attack(mc.player, e); clickedAt = t; return;
                }
                if (type.equals("sun_spirit") && held.equals("air") && t - clickedAt >= 40) { talk(mc, e); clickedAt = t; return; }
                if (type.equals("sun_spirit") && held.equals("iron_sword")) {
                    Object bar = LegacyMpAetherBoss.Client.focused(e);
                    if (bar != null) out.put("lordSpiritBar", bar);
                }
                if (type.equals("ice_ball") && held.equals("iron_sword") && mc.player.distanceTo(e) < 4F) {
                    out.merge("lordIceHits", 1, (a, b) -> (int) a + (int) b);
                    mc.gameMode.attack(mc.player, e); clickedAt = t; return;
                }
            }
            // the sky after the spirit is gone: two looks, to see it move
            if (out.containsKey("lordSpiritBar") && mc.level.getEntities((Entity) null, mc.player.getBoundingBox().inflate(40), e -> path(e).equals("sun_spirit")).isEmpty()) {
                SEEN.putIfAbsent("gone", t);
                if (t - SEEN.get("gone") >= 20 && !out.containsKey("lordSkyAfter")) out.put("lordSkyAfter", mc.level.getDefaultClockTime());
                if (t - SEEN.get("gone") >= 50 && !out.containsKey("lordSkyLater")) out.put("lordSkyLater", mc.level.getDefaultClockTime());
            }
        }

        private static void talk(net.minecraft.client.Minecraft mc, Entity e) {
            mc.gameMode.interact(mc.player, e, new net.minecraft.world.phys.EntityHitResult(e), InteractionHand.MAIN_HAND);
        }
    }
}
