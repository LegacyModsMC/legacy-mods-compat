package legacybridge.backend;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.KeyMapping;

/**
 * Multiplayer, the second half of The Aether's part: valkyrie reach by real clicks, the armour set bonuses (each against the
 * same armour without the gloves that complete the set) and a night in a skyroot bed.
 */
final class LegacyMpAetherSets {
    private LegacyMpAetherSets() {}

    static final int LENGTH = 1120;
    private static final BlockPos A = LegacyMultiplayerTest.BASE.offset(-70, 0, -20);
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] PIECES = {"helmet", "chestplate", "leggings", "boots"};

    private static ItemStack item(String path) { return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("aether_legacy", path))); }

    // ---- server ----

    private static net.minecraft.world.entity.animal.pig.Pig pig;
    private static long time;

    /** Puts the set's armour on; with gloves the set is complete. */
    private static void wear(ServerPlayer sp, String set, boolean gloves) {
        for (var slot : SLOTS) sp.setItemSlot(slot, ItemStack.EMPTY);
        noAccessories(sp);
        if (set == null) return;
        for (int i = 0; i < 4; i++) sp.setItemSlot(SLOTS[i], item(set + "_" + PIECES[i]));
        if (gloves) {
            sp.setItemInHand(InteractionHand.MAIN_HAND, item(set + "_gloves"));
            sp.gameMode.useItem(sp, sp.level(), sp.getMainHandItem(), InteractionHand.MAIN_HAND);
        }
        sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private static void noAccessories(ServerPlayer sp) {
        try {
            var loader = LegacyStacks.toLegacy(item("zanite_gemstone")).func_77973_b().getClass().getClassLoader();
            var api = Class.forName("com.gildedgames.the_aether.api.AetherAPI", true, loader);
            var instance = api.getMethod("getInstance").invoke(null);
            var get = java.util.Arrays.stream(api.getMethods()).filter(m -> m.getName().equals("get") && m.getParameterCount() == 1).findFirst().orElseThrow();
            var aether = get.invoke(instance, LegacyMenus.player(sp));
            var accessories = Class.forName("com.gildedgames.the_aether.api.player.IPlayerAether", true, loader).getMethod("getAccessoryInventory").invoke(aether);
            ((legacybridge.v1122.net.minecraft.inventory.IInventory) accessories).func_174888_l();
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static void at(ServerPlayer sp, double x, double y, double z) {
        sp.connection.teleport(A.getX() + x, A.getY() + y, A.getZ() + z, -90F, 0F);
        sp.setDeltaMovement(Vec3.ZERO);
    }

    private static void heal(ServerPlayer sp) { sp.setHealth(20F); sp.damageCooldownTime = 0; sp.clearFire(); }

    private static float lose(ServerPlayer sp, net.minecraft.world.damagesource.DamageSource source, float amount) {
        heal(sp);
        sp.hurtServer(sp.level(), source, amount);
        return 20F - sp.getHealth();
    }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) {
        var l = sp.level();
        if (t == 0) {
            sp.getAbilities().mayfly = false; // another test left flight on: a flyer takes no fall damage
            sp.onUpdateAbilities();
            LegacySmokeMachines.command(sp.level().getServer(), "weather clear 6000"); // rain puts the fire checks out
            for (var p : BlockPos.betweenClosed(A.offset(-3, 0, -6), A.offset(20, 20, 6))) l.setBlock(p, p.getY() == A.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            // two walled channels one block deep: water on the north side, lava on the south
            for (int z : new int[] {-4, 4}) for (var p : BlockPos.betweenClosed(A.offset(0, 1, z - 1), A.offset(17, 1, z + 1)))
                l.setBlock(p, p.getZ() == A.getZ() + z && p.getX() > A.getX() && p.getX() < A.getX() + 17 ? (z < 0 ? Blocks.WATER : Blocks.LAVA).defaultBlockState() : Blocks.STONE.defaultBlockState(), 2);
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            sp.removeAllEffects();
            sp.getInventory().clearContent();
            wear(sp, null, false);
            heal(sp);
            at(sp, 0.5, 1, 0.5);
        }
        // ---- reach: a pig 4.5 blocks off and a block 6.5 off, both beyond an ordinary tool
        if (t == 5) {
            pig = EntityTypes.PIG.create(l, EntitySpawnReason.COMMAND);
            pig.setNoAi(true);
            pig.snapTo(A.getX() + 5.5, A.getY() + 1, A.getZ() + 0.5, 90F, 0F);
            l.addFreshEntity(pig);
        }
        String[] tools = {"valkyrie_pickaxe", "iron_pickaxe", "valkyrie_lance"};
        for (int k = 0; k < 3; k++) {
            if (t == 10 + 50 * k) { sp.getInventory().setItem(0, k == 1 ? new ItemStack(Items.IRON_PICKAXE) : item(tools[k])); pig.setHealth(10F); pig.damageCooldownTime = 0; }
            if (t == 59 + 50 * k) out.put("machinePig_" + tools[k], pig.getHealth());
        }
        var far = A.offset(7, 2, 0);
        for (int k = 0; k < 2; k++) {
            if (t == 160 + 50 * k) { pig.discard(); l.setBlock(far, Blocks.SLIME_BLOCK.defaultBlockState(), 3); sp.getInventory().setItem(0, k == 1 ? new ItemStack(Items.IRON_PICKAXE) : item(tools[k])); }
            if (t == 205 + 50 * k) out.put("machineBlockGone_" + tools[k], l.getBlockState(far).isAir());
        }
        // ---- obsidian: half damage
        if (t == 260) { l.setBlock(far, Blocks.AIR.defaultBlockState(), 3); sp.getInventory().clearContent(); }
        for (int k = 0; k < 2; k++) {
            if (t == 265 + 15 * k) wear(sp, "obsidian", k == 1);
            if (t == 275 + 15 * k) { out.put("machineObsidianLoss" + k, lose(sp, sp.damageSources().generic(), 8F)); heal(sp); }
        }
        // ---- phoenix: no burning, and it walks through lava faster
        for (int k = 0; k < 2; k++) {
            if (t == 300 + 30 * k) wear(sp, "phoenix", k == 1);
            if (t == 310 + 30 * k) { out.put("machineFireLoss" + k, lose(sp, sp.damageSources().onFire(), 4F)); sp.damageCooldownTime = 0; sp.setHealth(20F); sp.igniteForTicks(200); }
            if (t == 320 + 30 * k) { out.put("machineFireTicks" + k, sp.getRemainingFireTicks()); heal(sp); }
        }
        for (int k = 0; k < 2; k++) {
            if (t == 360 + 70 * k) { wear(sp, "phoenix", k == 1); at(sp, 1.5, 1, 4.5); }
            if (t > 360 + 70 * k && t < 420 + 70 * k) { sp.setHealth(20F); sp.clearFire(); }
        }
        if (t == 500) { at(sp, 1.5, 1, -3.5); wear(sp, "phoenix", false); }
        if (t == 535) { out.put("machinePhoenixBootsWet", LegacyStacks.toLegacy(sp.getItemBySlot(EquipmentSlot.FEET)).func_77952_i()); heal(sp); }
        // ---- neptune: faster in water
        // it freezes this high up, and ice in the way stops the walk: a glass roof, and the water is laid again each time
        if (t == 498) {
            for (var p : BlockPos.betweenClosed(A.offset(1, 5, -4), A.offset(16, 5, -4))) l.setBlock(p, Blocks.GLASS.defaultBlockState(), 2);
        }
        if (t == 591 || t == 651) out.put("machineWaterClear" + (t == 591 ? 0 : 1), BlockPos.betweenClosedStream(A.offset(1, 1, -4), A.offset(16, 1, -4)).allMatch(p -> l.getBlockState(p).is(Blocks.WATER)));
        if (t == 498 || t == 538 || t == 598) for (var p : BlockPos.betweenClosed(A.offset(1, 1, -4), A.offset(16, 1, -4))) l.setBlock(p, Blocks.WATER.defaultBlockState(), 2);
        for (int k = 0; k < 2; k++) if (t == 540 + 60 * k) { wear(sp, "neptune", k == 1); at(sp, 1.5, 1, -3.5); }
        // ---- valkyrie: flight by holding jump, no fall damage
        for (int k = 0; k < 2; k++) {
            if (t == 660 + 70 * k) { heal(sp); wear(sp, "valkyrie", k == 1); at(sp, 0.5, 1, 0.5); }
            if (t == 800 + 50 * k) { heal(sp); wear(sp, "valkyrie", k == 1); at(sp, 0.5, 15, 0.5); }
            if (t == 840 + 50 * k) out.put("machineValkyrieFallLoss" + k, 20F - sp.getHealth());
        }
        // ---- a night in a skyroot bed
        if (t == 900) {
            wear(sp, null, false);
            heal(sp);
            at(sp, 1.5, 1, 0.5);
            sp.getInventory().setItem(0, item("skyroot_bed_item"));
            // snow falls here in some worlds: a layer of it where the bed goes kept it from being placed
            l.getServer().setWeatherParameters(6000, 0, false, false);
            for (var p : BlockPos.betweenClosed(A.offset(1, 1, -1), A.offset(5, 1, 1))) l.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            time = LegacyWorlds.get(l).func_72912_H().func_76073_f();
            LegacyWorlds.get(l).func_72912_H().func_76068_b(time - time % 24000L + 18000);
            for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, new AABB(A).inflate(40))) e.discard();
        }
        if (t == 955) out.put("machineBedSleeping", sp.isSleeping());
        if (t == 1080) {
            var spawn = sp.getRespawnConfig();
            long now = LegacyWorlds.get(l).func_72912_H().func_76073_f() % 24000L;
            out.put("machineBedMorning", (!sp.isSleeping()) + " time " + now + " spawn " + (spawn != null && spawn.respawnData().pos().distManhattan(A.offset(3, 1, 0)) <= 1));
        }
        if (t == 1085) {
            for (var p : BlockPos.betweenClosed(A.offset(1, 1, -1), A.offset(5, 1, 1))) l.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            sp.setRespawnPosition(null, false);
            LegacyWorlds.get(l).func_72912_H().func_76068_b(time);
            sp.getInventory().clearContent();
            var home = l.getServer().overworld();
            sp.teleportTo(home, LegacyMpAetherMachines.FLOOR.getX() + 0.5, LegacyMpAetherMachines.FLOOR.getY() + 1, LegacyMpAetherMachines.FLOOR.getZ() + 0.5, java.util.Set.of(), -90F, 20F, false);
        }
    }

    // ---- client ----

    static final class Client {
        private Client() {}

        private static double from, top;

        private static void hold(KeyMapping key, boolean down) { KeyMapping.set(key.getKey(), down); }

        private static void aim(net.minecraft.client.Minecraft mc, double x, double y, double z) {
            var d = new Vec3(A.getX() + x, A.getY() + y, A.getZ() + z).subtract(mc.player.getEyePosition());
            mc.player.setYRot((float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90F);
            mc.player.setXRot((float) -Math.toDegrees(Math.atan2(d.y, Math.hypot(d.x, d.z))));
            mc.player.setYHeadRot(mc.player.getYRot());
        }

        static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) {
            var player = mc.player;
            if (player == null || mc.level == null) return;
            if (t == 2) player.getInventory().setSelectedSlot(0);
            for (int k = 0; k < 3; k++) if (t >= 40 + 50 * k && t <= 42 + 50 * k) {
                aim(mc, 5.5, 1.45, 0.5);
                if (t == 42 + 50 * k) {
                    out.put("machineReachAim" + k, player.getMainHandItem().getItem() + " on " + (mc.hitResult == null ? "nothing" : mc.hitResult.getType()) + ", pig seen " + mc.level.getEntitiesOfClass(net.minecraft.world.entity.animal.pig.Pig.class, player.getBoundingBox().inflate(8)).size() + ", from " + player.position() + ", screen " + mc.gui.screen());
                    KeyMapping.click(mc.options.keyAttack.getKey());
                }
            }
            for (int k = 0; k < 2; k++) if (t >= 190 + 50 * k && t <= 192 + 50 * k) {
                aim(mc, 7.0, 2.5, 0.5);
                if (t == 192 + 50 * k) KeyMapping.click(mc.options.keyAttack.getKey());
            }
            // walk along a channel for 30 ticks: lava with the phoenix set, water with the neptune set
            for (var walk : new Object[][] {{375, "machineLavaWalk0"}, {445, "machineLavaWalk1"}, {560, "machineWaterWalk0"}, {620, "machineWaterWalk1"}}) {
                int s = (int) walk[0];
                if (t >= s && t <= s + 30) { player.setYRot(-90F); player.setXRot(0F); }
                if (t == s) { from = player.getX(); hold(mc.options.keyUp, true); }
                if (t == s + 30) { hold(mc.options.keyUp, false); out.put((String) walk[1], player.getX() - from); }
            }
            for (int k = 0; k < 2; k++) {
                int s = 680 + 70 * k;
                if (t == s) { from = player.getY(); top = 0; hold(mc.options.keyJump, true); }
                if (t > s && t < s + 45) top = Math.max(top, player.getY() - from);
                if (t == s + 40) { hold(mc.options.keyJump, false); net.minecraft.client.Screenshot.grab(mc, false); out.put("screenshot@aetherSets" + t, true); }
                if (t == s + 45) out.put("machineFlight" + k, top);
            }
            var floor = A.offset(3, 0, 0);
            if (t >= 920 && t <= 936) aim(mc, 3.5, 1.0, 0.5);
            if (t >= 920 && t <= 936) player.getInventory().setSelectedSlot(0);
            if (t >= 924 && t <= 936 && t % 4 == 0 && mc.level.getBlockState(floor.above()).isAir()) mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false));
            if (t == 940) {
                player.getInventory().setSelectedSlot(1);
                mc.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor.above()).add(0, 0.06, 0), Direction.UP, floor.above(), false));
            }
            if (t == 975) { out.put("machineBedClientSleeping", player.isSleeping()); net.minecraft.client.Screenshot.grab(mc, false); out.put("screenshot@aetherSets" + t, true); }
            if (t == 1070) { out.put("machineBedClientAwake", !player.isSleeping()); player.getInventory().setSelectedSlot(0); }
        }
    }
}
