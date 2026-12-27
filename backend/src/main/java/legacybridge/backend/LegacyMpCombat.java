package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;

import java.util.Map;

/**
 * Multiplayer, a fight by a real client: it hits a zombie with Thaumcraft's thaumium sword (the hit lands, the sword wears), then a
 * taint crawler finds the player and bites it through its own AI, and the client sees its health go down. Six crawlers: as in 1.12.2
 * one looks for a target on 1 in 10 of its AI turns (every 3 ticks), so a single one stays idle for these 90 ticks 4% of the time.
 * Last, one of Tinkers' blue slimes (size 2) hops at the player and hurts it by touch; the client sees its size.
 * Steps run t ticks after the other checks; skipped without Thaumcraft or the Aether (whose checks come after and end the run).
 */
final class LegacyMpCombat {
    private LegacyMpCombat() {}

    static final BlockPos FLOOR = LegacyMultiplayerTest.BASE.offset(-20, 0, 30);
    static final int LENGTH = 270;
    private static final int BITTEN = 170; // the crawlers are over
    private static legacybridge.v1122.net.minecraft.entity.monster.EntitySlime slime;
    private static net.minecraft.world.entity.monster.zombie.Zombie zombie;
    private static final java.util.List<legacybridge.v1122.net.minecraft.entity.EntityLiving> CRAWLERS = new java.util.ArrayList<>();
    private static net.minecraft.world.Difficulty difficulty;

    static boolean loaded() { return LegacyMpAether.loaded() && BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("thaumcraft", "thaumium_sword")); }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        if (t == 0) {
            for (var p : BlockPos.betweenClosed(FLOOR.offset(-3, 0, -3), FLOOR.offset(5, 4, 3))) l.setBlock(p, p.getY() == FLOOR.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(FLOOR).inflate(6), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
            difficulty = l.getDifficulty();
            l.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true); // no peaceful: the zombie would vanish
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) if (slot.isArmor()) sp.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
            sp.setHealth(20F);
            sp.connection.teleport(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, -90F, 10F); // east
            sp.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "thaumium_sword"))));
            zombie = net.minecraft.world.entity.EntityTypes.ZOMBIE.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            zombie.setNoAi(true);
            zombie.setBaby(false);
            for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) if (slot.isArmor()) zombie.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
            zombie.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER_HELMET)); // no burning in the sun
            zombie.snapTo(FLOOR.getX() + 2.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, 90F, 0F);
            l.addFreshEntity(zombie);
            out.put("fightWear", wear(sp));
        }
        if (t == 80) {
            out.put("fightZombie", zombie.getHealth());
            out.put("fightWear", out.get("fightWear") + " " + wear(sp));
            zombie.discard();
            sp.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
            var cl = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "thaumium_sword"))).legacy().getClass().getClassLoader();
            var world = LegacyWorlds.get(l);
            var make = Class.forName("thaumcraft.common.entities.monster.tainted.EntityTaintCrawler", true, cl).getConstructor(legacybridge.v1122.net.minecraft.world.World.class);
            sp.setHealth(20F);
            boolean joined = true;
            for (int i = 0; i < 6; i++) {
                var crawler = (legacybridge.v1122.net.minecraft.entity.EntityLiving) make.newInstance(world);
                crawler.func_70107_b(FLOOR.getX() + 2.5 + i / 3, FLOOR.getY() + 1, FLOOR.getZ() - 0.5 + i % 3);
                joined &= world.func_72838_d(crawler); // it finds the player itself
                CRAWLERS.add(crawler);
            }
            out.put("fightCrawler", joined);
        }
        if (t >= 80 && t < BITTEN) out.put("fightHealth", Math.min(sp.getHealth(), out.get("fightHealth") instanceof Float f ? f : 20F));
        if (!CRAWLERS.isEmpty() && (sp.getHealth() < 20F || t == BITTEN)) { // bitten: one bite is enough, six would kill
            out.put("fightTarget", CRAWLERS.stream().map(c -> String.valueOf(c.func_70638_az())).toList().toString());
            CRAWLERS.forEach(c -> c.func_70106_y());
            CRAWLERS.clear();
        }
        if (t == BITTEN && BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("tconstruct", "materials")) instanceof LegacyBridgeItem tinkers) {
            sp.removeAllEffects();
            sp.setHealth(20F);
            for (var p : BlockPos.betweenClosed(FLOOR.offset(-3, 1, -3), FLOOR.offset(5, 3, 3))) // a rim: until it sees the player it hops anywhere
                if (p.getX() == FLOOR.getX() - 3 || p.getX() == FLOOR.getX() + 5 || Math.abs(p.getZ() - FLOOR.getZ()) == 3) l.setBlock(p, Blocks.GLASS.defaultBlockState(), 2);
            var world = LegacyWorlds.get(l);
            slime = (legacybridge.v1122.net.minecraft.entity.monster.EntitySlime) Class.forName("slimeknights.tconstruct.world.entity.EntityBlueSlime", true, tinkers.legacy().getClass().getClassLoader())
                    .getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
            slime.func_70799_a(2, true);
            slime.func_70107_b(FLOOR.getX() + 3.0, FLOOR.getY() + 1, FLOOR.getZ() + 0.5);
            slime.field_70177_z = 90F; // facing the player: at a slant the two boxes push each other apart before it can reach
            slime.func_70624_b(LegacyMenus.player(sp));
            out.put("fightSlime", world.func_72838_d(slime)); // it hops at the player itself
        }
        if (slime != null && t > BITTEN) {
            out.put("fightSlimeHealth", Math.min(sp.getHealth(), out.get("fightSlimeHealth") instanceof Float f ? f : 20F));
            if (sp.getHealth() < 20F && !out.containsKey("fightSlimeTick")) out.put("fightSlimeTick", t);
            if (t % 10 == 0) out.merge("fightSlimePath", String.format(java.util.Locale.ROOT, "%.1f,%.1f,%.1f ", slime.field_70165_t - sp.getX(), slime.field_70163_u - sp.getY(), slime.field_70161_v - sp.getZ()), (a, b) -> a + "" + b);
            if (t == LENGTH - 10) { // left alive until now, so the client surely saw it
                slime.field_70128_L = true;
                slime = null;
            }
        }
        if (t == LENGTH - 10) {
            sp.removeAllEffects();
            sp.setHealth(20F);
            l.getServer().setDifficulty(difficulty, true);
        }
    }

    private static int wear(ServerPlayer sp) { return LegacyStacks.toLegacy(sp.getMainHandItem()).func_77952_i(); }

    static final class Client {
        static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) {
            if (t >= 30 && t < 75 && !out.containsKey("fightClick") && BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).getPath().equals("thaumium_sword"))
                for (var e : mc.level.getEntitiesOfClass(net.minecraft.world.entity.monster.zombie.Zombie.class, new net.minecraft.world.phys.AABB(FLOOR).inflate(4))) { // through the client's own path: it sends the packet
                    mc.gameMode.attack(mc.player, e);
                    out.put("fightClick", t);
                    break;
                }
            if (t >= 80 && t < BITTEN) out.put("fightSeen", Math.min(mc.player.getHealth(), out.get("fightSeen") instanceof Float f ? f : 20F));
            if (t > BITTEN + 10 && t < LENGTH - 10) for (var e : mc.level.entitiesForRendering())
                if (e instanceof LegacyBridgeEntity b && b.legacy() instanceof legacybridge.v1122.net.minecraft.entity.monster.EntitySlime s && s.func_70809_q() > 0) {
                    out.put("fightSlimeSeen", String.format(java.util.Locale.ROOT, "%d %.2f", s.func_70809_q(), b.getBbWidth()));
                    out.put("fightSlimeSeenHealth", Math.min(mc.player.getHealth(), out.get("fightSlimeSeenHealth") instanceof Float f ? f : 20F));
                }
        }
    }
}
