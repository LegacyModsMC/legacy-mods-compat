package legacybridge.backend;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Aether's bosses by a real client, in a bronze dungeon made by the mod's generator: its pickaxe hits wake the Slider, the boss bar
 * shows, the last hit opens the dungeon; it clicks through the Valkyrie Queen's dialogue with ten medals in its bag; it unlocks a
 * treasure chest with the Slider's key and gets its window. Then each hostile mob is let loose on it, and must hurt, poison, seize or
 * shove it through its own AI. The server moves on when the thing has happened, or after a time limit.
 */
final class LegacyMpAetherBoss {
    private LegacyMpAetherBoss() {}

    static final String[] HOSTILE = {"EntityZephyr", "EntityAechorPlant", "EntitySwet", "EntitySentry", "EntityMimic", "EntityCockatrice", "EntityWhirlwind"};
    private static final int EACH = 200; // a 1.12.2 mob looks for a target only now and then
    static final int LENGTH = 1900 + HOSTILE.length * EACH; // each mob may take EACH + 195 (a Zephyr misses, a Swet hops about), most need far less than EACH
    private static final BlockPos FAR = new BlockPos(468, 120, 200); // further than 128 blocks: where 1.12.2 removes a mob at once
    private static final java.util.Map<String, net.minecraft.world.entity.Entity> LEFT = new java.util.LinkedHashMap<>();
    static final BlockPos YARD = new BlockPos(260, 120, 200);
    static final BlockPos ROOM = new BlockPos(200, 100, 200), CHEST = ROOM.offset(3, 1, 3);

    static boolean loaded() { return LegacyMpAether.loaded(); }

    private static int phase, since, locked;
    private static float full;
    private static int shots;

    /** Why a mob did nothing: what it targets and where it looks. */
    private static String mind(net.minecraft.world.entity.Entity e) {
        var l = (legacybridge.v1122.net.minecraft.entity.EntityLiving) ((LegacyBridgeEntity) e).legacy();
        return "target " + (l.func_70638_az() == null ? "none" : l.func_70638_az().getClass().getSimpleName()) + ", yaw " + (int) l.field_70177_z + ", on ground " + l.field_70122_E + ", age " + l.field_70173_aa + ", nearest player " + (l.field_70170_p.func_72890_a(l, 16) != null) + " of " + l.field_70170_p.field_73010_i.size()
                + ", in reach " + l.field_70170_p.func_72839_b(l, l.func_174813_aQ().func_72321_a(2.5, 2.5, 2.5)).stream().map(o -> o.getClass().getSimpleName()).toList();
    }
    private static net.minecraft.world.entity.Entity boss;

    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase legacy() {
        return (legacybridge.v1122.net.minecraft.entity.EntityLivingBase) ((LegacyBridgeEntity) boss).legacy();
    }

    private static int count(ServerPlayer sp, String path) {
        int n = 0;
        var inv = sp.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++)
            if (BuiltInRegistries.ITEM.getKey(inv.getItem(i).getItem()).getPath().equals(path)) n += inv.getItem(i).getCount();
        return n;
    }

    private static ItemStack aether(String path, int n) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("aether_legacy", path)), n);
    }

    private static void next(int t) { phase++; since = t; }

    /** Beside the boss, facing it: it charges about. */
    private static void follow(ServerPlayer sp) {
        if (sp.distanceTo(boss) > 3.5F) sp.connection.teleport(boss.getX() - 2.5, boss.getY(), boss.getZ(), -90F, 10F);
    }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var level = LegacyDimensions.level(4);
        if (t == 0) {
            phase = 0; since = 0; boss = null;
            level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
            level.getChunk(ROOM);
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(ROOM).inflate(40), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
            out.put("bossDungeon", LegacySmokeAetherDungeons.buildBronze(level, ROOM));
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            sp.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, LENGTH, 4)); // the fight is about its hits, not the player's life
            sp.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, LENGTH, 0)); // the dungeon is unlit: for the screenshots
            sp.getInventory().clearContent();
            sp.getInventory().setSelectedSlot(0);
            sp.connection.send(new net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket(0));
            sp.teleport(new net.minecraft.world.level.portal.TeleportTransition(level, new Vec3(ROOM.getX() + 4.5, ROOM.getY() + 1, ROOM.getZ() + 4.5), Vec3.ZERO, 0F, 0F, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING));
        }
        if (phase == 0 && t >= 20 && sp.level() == level) {
            var sliders = level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(ROOM).inflate(20), e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals("slider"));
            if (!sliders.isEmpty()) {
                boss = sliders.get(0);
                full = legacy().func_110143_aJ();
                locked = LegacySmokeAetherDungeons.lockedStone(level, ROOM);
                sp.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.IRON_PICKAXE));
                follow(sp);
                next(t);
            } else if (t == 100) out.put("bossSlider", "no slider in the dungeon");
        }
        if (phase == 1) { // the client's own hits; after two that told, its health is cut so that the next one kills
            var s = legacy();
            float health = s.func_110143_aJ();
            if (health <= 0 || s.field_70128_L) {
                out.put("bossSlider", "dead after " + (t - since) + " ticks, locked stone " + locked + " -> " + LegacySmokeAetherDungeons.lockedStone(level, ROOM));
                out.put("bossOpened", LegacySmokeAetherDungeons.lockedStone(level, ROOM) < locked / 2);
                next(t);
            } else {
                follow(sp);
                if (health < full - 6 && !out.containsKey("bossHit")) { out.put("bossHit", full + " -> " + health + " by the client"); s.func_70606_j(1F); }
                if (t - since > 250) { out.put("bossSlider", "alive, health " + full + " -> " + health); next(t); }
            }
        }
        if (phase == 2 && t - since >= 30) { // the key dropped (and was perhaps picked up already)
            var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(ROOM).inflate(20));
            out.put("bossKey", count(sp, "dungeon_key") + drops.stream().filter(i -> BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).getPath().equals("dungeon_key")).mapToInt(i -> i.getItem().getCount()).sum());
            drops.forEach(net.minecraft.world.entity.Entity::discard);
            sp.getInventory().clearContent();
            sp.getInventory().setItem(20, aether("victory_medal", 10)); // in the bag, not in the hand
            sp.connection.teleport(ROOM.getX() + 4.5, ROOM.getY() + 1, ROOM.getZ() + 7.5, -90F, 0F);
            boss = spawn(level, "EntityValkyrieQueen", ROOM.getX() + 6.5, ROOM.getY() + 1, ROOM.getZ() + 7.5);
            legacy().getClass().getMethod("setDungeonPosition", int.class, int.class, int.class).invoke(legacy(), ROOM.getX(), ROOM.getY(), ROOM.getZ()); // as its temple does; it reads it each tick
            next(t);
        }
        if (phase == 3) {
            boolean ready = (boolean) legacy().getClass().getMethod("isBossReady").invoke(legacy());
            if (ready || t - since > 200) {
                out.put("bossQueen", "ready " + ready + ", medals left " + count(sp, "victory_medal"));
                boss.discard();
                sp.getInventory().clearContent();
                level.setBlock(CHEST, BuiltInRegistries.BLOCK.getValue(Identifier.parse("aether_legacy:treasure_chest")).defaultBlockState(), 3);
                sp.setItemInHand(InteractionHand.MAIN_HAND, aether("dungeon_key", 1));
                sp.connection.teleport(CHEST.getX() + 2.5, CHEST.getY(), CHEST.getZ() + 0.5, 90F, 30F);
                next(t);
            }
        }
        if (phase == 4 && (sp.containerMenu != sp.inventoryMenu || t - since > 150)) {
            out.put("bossChest", "window " + (sp.containerMenu != sp.inventoryMenu) + ", keys left " + count(sp, "dungeon_key"));
            next(t);
        }
        if (phase == 5 && t - since >= 30) {
            for (BlockPos p : BlockPos.betweenClosed(YARD.offset(-8, 0, -8), YARD.offset(8, 6, 8)))
                level.setBlock(p, p.getY() > YARD.getY() && (Math.abs(p.getX() - YARD.getX()) == 8 || Math.abs(p.getZ() - YARD.getZ()) == 8) ? Blocks.GLASS.defaultBlockState() /* a Swet hops off an open floor */ : p.getY() == YARD.getY() ? BuiltInRegistries.BLOCK.getValue(Identifier.parse("aether_legacy:aether_grass")).defaultBlockState() /* an Aechor plant dies off grass */ : Blocks.AIR.defaultBlockState(), 2);
            sp.closeContainer();
            sp.getInventory().clearContent();
            sp.removeAllEffects();
            boss = null;
            next(t);
        }
        if (phase >= 6 && phase < 6 + HOSTILE.length) {
            String name = HOSTILE[phase - 6];
            double far = name.equals("EntityZephyr") ? 10 : name.equals("EntityWhirlwind") ? -1 : 3; // a snowball starts four blocks ahead of a Zephyr; a Whirlwind lifts what is in its box, which (1.12.2's "expand") only reaches towards +x/+y/+z
            var home = new Vec3(YARD.getX() + 0.5 - (far - 3) * 0.7, YARD.getY() + 1, YARD.getZ() + 0.5);
            if (boss == null) {
                for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(YARD).inflate(30), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
                sp.removeAllEffects();
                sp.setHealth(20F);
                sp.connection.teleport(home.x, home.y, home.z, -90F, 0F);
                boss = spawn(level, name, home.x + far, home.y, home.z);
                since = t;
                shots = 0;
            } else {
                // it flies off to random places, out of its own range of the player: the check is what its snowballs do
                if (name.equals("EntityZephyr") && boss.position().distanceTo(home.add(far, 0, 0)) > 0.2) boss.teleportTo(home.x + far, home.y, home.z);
                shots += level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(YARD).inflate(30), e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().contains("snowball")).size();
                String did = sp.getHealth() < 20F ? "hurt " + (20F - sp.getHealth()) : !sp.getActiveEffects().isEmpty() ? "effect " + sp.getActiveEffects().iterator().next().getDescriptionId()
                        : sp.isPassenger() || !sp.getPassengers().isEmpty() ? "seized" : sp.getY() > home.y + 0.4 ? "lifted" : t - since > 10 && sp.position().distanceTo(home) > 1.5 ? "shoved" : null;
                var dropped = name.equals("EntityWhirlwind") ? level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(YARD).inflate(12)) : java.util.List.<net.minecraft.world.entity.item.ItemEntity>of();
                if (did != null && name.equals("EntityWhirlwind")) out.putIfAbsent("bossWhirlLift", did);
                if (!dropped.isEmpty()) out.putIfAbsent("bossWhirlDrop", BuiltInRegistries.ITEM.getKey(dropped.get(0).getItem().getItem()).getPath() + " after " + (t - since) + " ticks");
                if (name.equals("EntityWhirlwind")) { // its drops come after 128 ticks of a player near
                    did = out.containsKey("bossWhirlDrop") && out.containsKey("bossWhirlLift") ? out.get("bossWhirlLift") + ", dropped " + out.get("bossWhirlDrop") : null;
                    if (did == null && sp.position().distanceTo(boss.position()) > 3) sp.connection.teleport(boss.getX(), boss.getY(), boss.getZ(), -90F, 0F);
                }
                if (did != null || t - since >= EACH + 195) {
                    out.put("bossMob " + name, did != null ? did + " after " + (t - since) + " ticks" : "nothing; mob at " + boss.blockPosition().toShortString() + " removed " + boss.isRemoved() + ", shots seen " + shots + ", " + mind(boss));
                    boss.discard();
                    boss = null;
                    sp.stopRiding();
                    phase++;
                }
            }
        }
        if (phase == 6 + HOSTILE.length) { despawn(sp, level, out); since = t; phase++; return; }
        if (phase == 7 + HOSTILE.length && t - since >= 100) {
            var gone = new StringBuilder();
            var kept = new StringBuilder();
            LEFT.forEach((name, e) -> (e.isRemoved() ? gone : kept).append(name).append(' '));
            var named = LEFT.get("named").getCustomName();
            out.put("bossNameTag", (named == null ? "no name" : named.getString()) + ", " + out.get("bossNameTag"));
            out.put("bossDespawn", "gone [" + gone.toString().trim() + "] kept [" + kept.toString().trim() + "]");
            LEFT.values().forEach(net.minecraft.world.entity.Entity::discard);
            for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) level.setChunkForced((FAR.getX() >> 4) + x, (FAR.getZ() >> 4) + z, false);
            phase++;
        }
        if (phase == 8 + HOSTILE.length || t == LENGTH - 20 && phase < 99) {
            phase = 99;
            sp.closeContainer();
            sp.getInventory().clearContent();
            sp.removeAllEffects();
            sp.teleport(new net.minecraft.world.level.portal.TeleportTransition(level.getServer().overworld(), Vec3.atBottomCenterOf(LegacyMultiplayerTest.BASE.above()), Vec3.ZERO, 0F, 0F, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING));
        }
    }

    /** Mobs left far from the only player, and one near: what 1.12.2 removes and what it never does (animals, pets, a named mob). */
    private static void despawn(ServerPlayer sp, net.minecraft.server.level.ServerLevel level, Map<String, Object> out) throws Exception {
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) level.setChunkForced((FAR.getX() >> 4) + x, (FAR.getZ() >> 4) + z, true);
        for (BlockPos p : BlockPos.betweenClosed(FAR.offset(-6, 0, -6), FAR.offset(6, 6, 6)))
            level.setBlock(p, p.getY() == FAR.getY() || Math.abs(p.getX() - FAR.getX()) == 6 || Math.abs(p.getZ() - FAR.getZ()) == 6 ? Blocks.GLASS.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        sp.teleport(new net.minecraft.world.level.portal.TeleportTransition(level, new Vec3(YARD.getX() + 0.5, YARD.getY() + 1, YARD.getZ() + 0.5), Vec3.ZERO, 0F, 0F, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING));
        LEFT.clear();
        LEFT.put("near", spawn(level, "EntityZephyr", YARD.getX() + 4, YARD.getY() + 1, YARD.getZ()));
        var named = spawn(level, "EntityZephyr", YARD.getX() - 4, YARD.getY() + 1, YARD.getZ());
        var tag = new ItemStack(net.minecraft.world.item.Items.NAME_TAG);
        tag.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal("Breezy"));
        sp.setItemInHand(InteractionHand.MAIN_HAND, tag);
        named.interact(sp, InteractionHand.MAIN_HAND, Vec3.ZERO);
        out.put("bossNameTag", "tags left " + sp.getMainHandItem().getCount()); // the name follows on the mob's next tick
        named.teleportTo(FAR.getX() + 0.5, FAR.getY() + 1, FAR.getZ() + 3.5);
        LEFT.put("named", named);
        int i = 0;
        for (String name : new String[] {"EntityZephyr", "EntityAechorPlant", "EntityChickensChicken", "EntityMoa", "EntityPhyg"})
            LEFT.put(name, spawn(level, name, FAR.getX() - 3.5 + i++ * 1.8, FAR.getY() + 1, FAR.getZ() + 0.5));
        var can = new StringBuilder();
        var w = LegacyWorlds.get(level);
        for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered()) {
            if (!legacybridge.v1122.net.minecraft.entity.EntityLiving.class.isAssignableFrom(r.type())) continue;
            try {
                var e = r.type().getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(w);
                Class<?> c = r.type();
                java.lang.reflect.Method m = null;
                for (; m == null; c = c.getSuperclass()) try { m = c.getDeclaredMethod("func_70692_ba"); } catch (NoSuchMethodException ignored) {}
                m.setAccessible(true);
                if ((boolean) m.invoke(e)) can.append(r.type().getSimpleName()).append(' ');
            } catch (ReflectiveOperationException | RuntimeException ex) { can.append(r.type().getSimpleName()).append("? "); }
        }
        out.put("despawnable", can.toString().trim());
    }

    private static net.minecraft.world.entity.Entity spawn(net.minecraft.server.level.ServerLevel level, String name, double x, double y, double z) throws Exception {
        var w = LegacyWorlds.get(level);
        for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered())
            if (r.type().getSimpleName().equals(name)) {
                var e = (legacybridge.v1122.net.minecraft.entity.Entity) r.type().getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(w);
                e.func_70012_b(x, y, z, 90F, 0F);
                w.func_72838_d(e);
                return LegacyTeleport.modern(e);
            }
        throw new IllegalStateException("no " + name);
    }

    static final class Client {
        private Client() {}
        private static int clickedAt = -100, barAt = -1;
        /** For a later part that talks to the Queen too: its own clock starts at 0. */
        static void reset() { clickedAt = -100; }

        static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) throws Exception {
            if (mc.level == null || mc.player == null || !mc.level.dimension().identifier().getNamespace().equals("legacybridge")) return;
            var screen = mc.gui.screen();
            if (screen instanceof LegacyPlainScreen plain) { dialogue(plain, t, out); return; }
            if (screen instanceof LegacyScreen legacy) {
                if (!out.containsKey("bossChestWindow") && t - clickedAt >= 10) { out.put("bossChestWindow", legacy.legacyGuiName()); LegacyMultiplayerTest.Client.shot(mc); clickedAt = t; }
                else if (out.containsKey("bossChestWindow") && t - clickedAt >= 10) mc.player.closeContainer(); // (the screenshot is taken a frame later)
                return;
            }
            if (screen != null || t - clickedAt < 15) return;
            String held = BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).getPath();
            var near = mc.level.getEntities((net.minecraft.world.entity.Entity) null, mc.player.getBoundingBox().inflate(3), e -> e instanceof LegacyBridgeEntity);
            for (var e : near) {
                String type = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
                if (type.equals("slider") && held.equals("iron_pickaxe")) {
                    Object bar = focused(e);
                    if (bar != null) {
                        out.put("bossBar", bar);
                        if (barAt < 0) barAt = t;
                        else if (t - barAt >= 15 && !out.containsKey("bossBarShot")) { out.put("bossBarShot", t); LegacyMultiplayerTest.Client.shot(mc); }
                    }
                    if (bar != null && !out.containsKey("bossBarShot")) return; // hold the next hit until the bar is pictured
                    mc.gameMode.attack(mc.player, e);
                    clickedAt = t;
                    return;
                }
                if (type.equals("valkyrie_queen") && held.equals("air") && !out.containsKey("bossDialogue")) {
                    mc.gameMode.interact(mc.player, e, new net.minecraft.world.phys.EntityHitResult(e), InteractionHand.MAIN_HAND);
                    clickedAt = t;
                    return;
                }
            }
            if (BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(CHEST).getBlock()).getPath().equals("treasure_chest") && !out.containsKey("bossChestWindow")
                    && near.stream().noneMatch(e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals("valkyrie_queen"))) {
                mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(CHEST).add(0.5, 0, 0), Direction.EAST, CHEST, false));
                clickedAt = t;
            }
        }

        /** The boss this client's Aether player has focused (what its boss bar is drawn from), as "title health", or null. */
        static String focused(net.minecraft.world.entity.Entity e) throws Exception {
            var cl = ((LegacyBridgeEntity) e).legacy().getClass().getClassLoader();
            var api = Class.forName("com.gildedgames.the_aether.api.AetherAPI", true, cl);
            Object aether = api.getMethod("getInstance").invoke(null);
            Object player = api.getMethod("get", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class)
                    .invoke(aether, legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g);
            Object boss = player == null ? null : Class.forName("com.gildedgames.the_aether.api.player.IPlayerAether", true, cl).getMethod("getFocusedBoss").invoke(player);
            if (boss == null) return null;
            var type = Class.forName("com.gildedgames.the_aether.api.player.util.IAetherBoss", true, cl);
            return type.getMethod("getBossTitle").invoke(boss) + " " + type.getMethod("getBossHealth").invoke(boss);
        }

        /** The Queen's dialogue: "I wish to fight you", then (with the medals) the answer that starts it. */
        static void dialogue(LegacyPlainScreen screen, int t, Map<String, Object> out) throws Exception {
            if (t - clickedAt < 15) return;
            Object gui = screen.gui();
            if (gui == null) return;
            var options = (java.util.List<?>) gui.getClass().getMethod("getDialogueOptions").invoke(gui);
            var texts = new java.util.ArrayList<String>();
            for (Object o : options) texts.add((String) o.getClass().getMethod("getDialogueText").invoke(o));
            out.merge("bossDialogue", texts.toString(), (a, b) -> a + " then " + b);
            Object option = options.get(options.size() == 3 ? 1 : 0);
            int x = field(option, "xPosition") + 3, y = field(option, "yPosition") + 3;
            out.putIfAbsent("bossClick", x + "," + y + " width " + field(option, "width") + " in " + screen.width + "x" + screen.height);
            if (!out.containsKey("bossDialogueShot")) { out.put("bossDialogueShot", t); LegacyMultiplayerTest.Client.shot(Minecraft()); clickedAt = t; return; }
            screen.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(x, y, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0)), false);
            clickedAt = t;
        }

        private static net.minecraft.client.Minecraft Minecraft() { return net.minecraft.client.Minecraft.getInstance(); }

        private static int field(Object o, String name) throws Exception {
            var f = o.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(o);
        }
    }
}
