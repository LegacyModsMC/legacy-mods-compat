package legacybridge.backend;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Aether's mining, tools, block behaviour, buckets, recipes, weapons, projectiles and machines, through the player paths
 * (a fake player digs, clicks, attacks and uses items) and judged by what happens to blocks, items and health. Skipped (ok)
 * without The Aether.
 */
final class LegacySmokeAetherItems {
    private LegacySmokeAetherItems() {}

    static final Map<String, Object> RESULT = new LinkedHashMap<>();
    private static final List<String> FAILED = new ArrayList<>();
    private static final BlockPos BASE = new BlockPos(516, 260, 516); // in the chunks the smoke run keeps ticking entities
    private static ServerLevel level;
    private static ServerPlayer player;
    private static int ticks;
    private static final List<Runnable> LATER = new ArrayList<>(), MACHINES = new ArrayList<>();
    private static boolean on;

    private interface Step { void run() throws Throwable; }

    private static void step(String name, Step s) {
        try { s.run(); } catch (Throwable e) {
            LegacyBridgeMod.LOG.error("smoke aetherItems: {} failed", name, e);
            check(name, false, e.toString());
        }
    }

    private static void check(String name, boolean ok, Object detail) {
        RESULT.put(name, (ok ? "ok" : "FAIL") + " " + detail);
        if (!ok) FAILED.add(name);
    }

    static void start(ServerLevel l) {
        if (!legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("aether_legacy")) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: The Aether not loaded"); return; }
        level = l;
        on = true;
        player = new net.neoforged.neoforge.common.util.FakePlayer(l, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0ae70001"), "[LegacyAether]"));
        for (var p : BlockPos.betweenClosed(BASE.offset(-2, -1, -2), BASE.offset(40, 6, 46)))
            l.setBlock(p, p.getY() == BASE.getY() - 1 ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        for (var e : l.getEntitiesOfClass(Entity.class, new AABB(net.minecraft.world.phys.Vec3.atLowerCornerOf(BASE.offset(-2, -1, -2)), net.minecraft.world.phys.Vec3.atLowerCornerOf(BASE.offset(41, 7, 47))), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
        step("mining", LegacySmokeAetherItems::mining);
        step("blocks", LegacySmokeAetherItems::blocks);
        step("recipes", LegacySmokeAetherItems::recipes);
        step("buckets", LegacySmokeAetherItems::buckets);
        step("aetherRules", LegacySmokeAetherItems::aetherRules);
        setTime(level, level.getDefaultClockTime());
        step("weapons", LegacySmokeAetherItems::weapons);
        step("projectiles", LegacySmokeAetherItems::projectiles);
        step("beds", LegacySmokeAetherItems::beds);
        step("recipeSweep", LegacySmokeAetherItems::sweeps);
        step("everyBlock", LegacySmokeAetherItems::everyBlock);
        step("shapes", LegacySmokeAetherItems::shapes);
        step("machinePlacing", LegacySmokeAetherItems::machines);
    }

    static void tick() {
        if (!on) return;
        ticks++;
        if (ticks == 3) step("machines", LegacySmokeAetherItems::fill);
        if (ticks == 40) { LATER.forEach(r -> step("after40", r::run)); LATER.clear(); }
    }

    static void finish() {
        if (!on) return;
        LATER.forEach(r -> step("atEnd", r::run)); // a short run ends before tick 40's turn
        LATER.clear();
        MACHINES.forEach(r -> step("machineResults", r::run));
        RESULT.put("status", FAILED.isEmpty() ? "ok" : "failed: " + String.join(", ", FAILED));
    }

    // ---- helpers ----

    private static Identifier id(String path) { return path.indexOf(':') < 0 ? Identifier.fromNamespaceAndPath("aether_legacy", path) : Identifier.parse(path); }
    private static Block block(String path) { return BuiltInRegistries.BLOCK.getValue(id(path)); }
    private static ItemStack item(String path) { return new ItemStack(BuiltInRegistries.ITEM.getValue(id(path))); }
    private static ItemStack item(String path, int meta) {
        var legacy = LegacyStacks.toLegacy(item(path));
        return LegacyStacks.toModern(new legacybridge.v1122.net.minecraft.item.ItemStack(legacy.func_77973_b(), 1, meta));
    }
    private static String name(ItemStack s) { return s.isEmpty() ? "empty" : BuiltInRegistries.ITEM.getKey(s.getItem()).getPath() + (LegacyStacks.toLegacy(s).func_77960_j() > 0 && !LegacyStacks.toLegacy(s).func_77984_f() ? "@" + LegacyStacks.toLegacy(s).func_77960_j() : ""); }
    private static int wear(ItemStack s) { var l = LegacyStacks.toLegacy(s); return l == null || !l.func_77984_f() ? 0 : l.func_77952_i(); } // a mod item's wear is its 1.12.2 damage
    /** A fake player never ticks, so its swing never charges: charged here, as a player waiting between hits. */
    private static void charge() {
        try { var f = net.minecraft.world.entity.LivingEntity.class.getDeclaredField("attackStrengthTicker"); f.setAccessible(true); f.setInt(player, 100); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static BlockState state(String path, int meta) {
        var b = block(path);
        var s = b.defaultBlockState();
        return b instanceof LegacyBridgeBlock lb && s.hasProperty(lb.meta()) ? s.setValue(lb.meta(), meta) : s;
    }

    private static void hold(ItemStack s) { player.getInventory().clearContent(); player.getInventory().setSelectedSlot(0); player.setItemInHand(InteractionHand.MAIN_HAND, s); }

    private static void stand(double x, double y, double z, float yaw, float pitch) {
        player.snapTo(x, y, z, yaw, pitch);
        player.setYHeadRot(yaw);
    }

    private static Map<String, Integer> drops(BlockPos at, double r, boolean take) {
        Map<String, Integer> out = new java.util.TreeMap<>();
        for (var e : player.level().getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(r))) {
            out.merge(name(e.getItem()), e.getItem().getCount(), Integer::sum);
            if (take) e.discard();
        }
        return out;
    }

    /** Places the state, digs it with the tool, returns what fell. */
    private static Map<String, Integer> dig(BlockState s, ItemStack tool) {
        var at = BASE.offset(0, 0, 0);
        level.setBlock(at, s, 3);
        drops(at, 2, true);
        stand(at.getX() - 1.5, at.getY(), at.getZ() + 0.5, -90F, 20F);
        hold(tool);
        player.gameMode.destroyBlock(at);
        var got = drops(at, 3, true);
        level.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
        return got;
    }

    private static int count(Map<String, Integer> m, String key) { return m.getOrDefault(key, 0); }

    private static void useOn(BlockPos pos, Direction face) {
        var hit = new Vec3(pos.getX() + 0.5 + face.getStepX() * 0.5, pos.getY() + 0.5 + face.getStepY() * 0.5, pos.getZ() + 0.5 + face.getStepZ() * 0.5);
        player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, pos, false));
    }

    private static void use() { player.gameMode.useItem(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND); }

    private static <T extends Mob> T mob(EntityType<T> type, double x, double y, double z) {
        var m = type.create(level, EntitySpawnReason.COMMAND);
        m.setNoAi(true);
        m.snapTo(x, y, z, 90F, 0F);
        level.addFreshEntity(m);
        return m;
    }

    // ---- mining and tools ----

    private static void mining() {
        var a = dig(state("holystone", 0), item("skyroot_pickaxe"));
        var b = dig(state("holystone", 0), item("minecraft:stone_pickaxe"));
        check("skyrootDoubleHolystone", count(a, "holystone") == 2 && count(b, "holystone") == 1, "skyroot " + a + " stone tool " + b);
        a = dig(state("ambrosium_ore", 0), item("skyroot_pickaxe"));
        b = dig(state("holystone", 1), item("skyroot_pickaxe")); // placed by a player: meta 1, no double
        check("skyrootDoubleAmbrosium", count(a, "ambrosium_shard") == 2 && count(b, "holystone") == 1, "natural ore " + a + " placed holystone " + b);
        a = dig(state("aether_log", 0), item("skyroot_axe"));
        check("skyrootDoubleLog", count(a, "aether_log") == 2, a);
        a = dig(state("aether_log", 1), item("zanite_axe")); // golden oak
        b = dig(state("aether_log", 1), item("skyroot_axe"));
        check("goldenAmber", count(a, "golden_amber") >= 1 && count(b, "golden_amber") == 0, "zanite axe " + a + " skyroot axe " + b);
        a = dig(state("gravitite_ore", 0), item("zanite_pickaxe"));
        b = dig(state("gravitite_ore", 0), item("holystone_pickaxe"));
        check("gravititeHarvestLevel", count(a, "gravitite_ore") == 1 && count(b, "gravitite_ore") == 0, "zanite " + a + " holystone " + b);
        a = dig(state("zanite_ore", 0), item("holystone_pickaxe"));
        check("zaniteOreDrop", count(a, "zanite_gemstone") >= 1, a);
        var shards = 0;
        for (int i = 0; i < 400; i++) shards += count(dig(state("holystone", 1), item("holystone_pickaxe")), "ambrosium_shard");
        check("holystoneToolShards", shards >= 5 && shards <= 50, shards + " from 400 blocks (1.12.2: 6 in 100)");
        var stone = state("holystone", 1);
        var fresh = item("zanite_pickaxe");
        var worn = item("zanite_pickaxe", 230);
        check("zaniteSpeedGrows", worn.getDestroySpeed(stone) > fresh.getDestroySpeed(stone), "fresh " + fresh.getDestroySpeed(stone) + " worn " + worn.getDestroySpeed(stone));
        a = dig(state("holystone", 0), item("valkyrie_pickaxe"));
        check("valkyriePickaxeMines", count(a, "holystone") == 1, a);
        // gravitite tool: right-click lifts the block
        var at = BASE.offset(6, 0, 0);
        level.setBlock(at, state("holystone", 1), 3);
        hold(item("gravitite_pickaxe"));
        stand(at.getX() - 1.5, at.getY(), at.getZ() + 0.5, -90F, 20F);
        useOn(at, Direction.WEST);
        int wear = wear(player.getMainHandItem());
        LATER.add(() -> {
            var above = 0;
            for (var e : level.getEntitiesOfClass(Entity.class, new AABB(at).inflate(2, 30, 2))) if (BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().contains("floating") && e.getY() > at.getY() + 0.5) above++;
            boolean rose = level.getBlockState(at).isAir() && (above > 0 || level.getBlockState(at.above(1)).is(block("holystone")) || BlockPos.betweenClosedStream(at.above(1), at.above(40)).anyMatch(p -> level.getBlockState(p).is(block("holystone"))));
            check("gravititeToolLifts", rose && wear == 4, "block left " + level.getBlockState(at).isAir() + " rising entities " + above + " wear " + wear);
        });
    }

    // ---- block behaviour ----

    private static void blocks() {
        var at = BASE.offset(10, 0, 0);
        level.setBlock(at, state("quicksoil", 0), 3);
        float slip = level.getBlockState(at).getFriction(level, at, null);
        check("quicksoilSlippery", slip > 1.05F, slip);
        level.setBlock(at.offset(0, 0, 4), Blocks.WATER.defaultBlockState(), 3);
        level.setBlock(at.offset(1, 0, 4), state("icestone", 0), 3);
        var ice = level.getBlockState(at.offset(0, 0, 4));
        check("icestoneFreezesWater", ice.is(Blocks.ICE), ice.getBlock());
        level.setBlock(at.offset(1, 0, 4), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(at.offset(0, 0, 4), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(at.offset(4, 0, 0), state("ambrosium_torch", 0), 3);
        check("ambrosiumTorchLight", level.getBlockState(at.offset(4, 0, 0)).getLightEmission() >= 14, level.getBlockState(at.offset(4, 0, 0)).getLightEmission());
        // berry bush: digging it gives berries and leaves the stem
        var bush = at.offset(6, 0, 0);
        level.setBlock(bush.below(), state("aether_grass", 1), 3);
        level.setBlock(bush, state("berry_bush", 0), 3);
        drops(bush, 2, true);
        hold(ItemStack.EMPTY);
        player.gameMode.destroyBlock(bush);
        var got = drops(bush, 3, true);
        check("berryBush", count(got, "blue_berry") >= 1 && level.getBlockState(bush).is(block("berry_bush_stem")), got + " left " + level.getBlockState(bush).getBlock());
        // bone meal grows a skyroot sapling
        var sapling = at.offset(2, 0, 10);
        level.setBlock(sapling.below(), state("aether_grass", 1), 3);
        level.setBlock(sapling, state("skyroot_sapling", 0), 3);
        hold(new ItemStack(Items.BONE_MEAL, 64));
        for (int i = 0; i < 40 && level.getBlockState(sapling).is(block("skyroot_sapling")); i++) useOn(sapling, Direction.UP);
        check("saplingBoneMeal", level.getBlockState(sapling).is(block("aether_log")), level.getBlockState(sapling).getBlock() + " bone meal left " + player.getMainHandItem().getCount());
        // aerclouds: a long fall onto a cold one does no harm; a blue one throws you up
        var cold = at.offset(14, 0, 0);
        level.setBlock(cold, state("aercloud", 0), 3);
        var pig = mob(EntityTypes.PIG, cold.getX() + 0.5, cold.getY() + 8, cold.getZ() + 0.5);
        pig.setNoAi(false);
        var blue = at.offset(18, 0, 0);
        level.setBlock(blue, state("aercloud", 1), 3);
        var drop = new ItemEntity(level, blue.getX() + 0.5, blue.getY() + 1.2, blue.getZ() + 0.5, new ItemStack(Items.STICK), 0, 0, 0);
        level.addFreshEntity(drop);
        LATER.add(() -> {
            check("aercloudBreaksFall", pig.getHealth() == pig.getMaxHealth() && pig.getY() < cold.getY() + 2, "pig health " + pig.getHealth() + " y " + (pig.getY() - cold.getY()));
            check("blueAercloudThrows", drop.getY() > blue.getY() + 4, "stick rose " + (drop.getY() - blue.getY()));
            pig.discard();
            drop.discard();
        });
    }

    // ---- crafting ----

    private static ItemStack craft(int w, int h, ItemStack... grid) {
        var input = CraftingInput.of(w, h, List.of(grid));
        return level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).map(r -> r.value().assemble(input)).orElse(ItemStack.EMPTY);
    }

    private static void recipes() {
        var E = ItemStack.EMPTY;
        var wrong = new ArrayList<String>();
        int n = 0;
        var plank = item("skyroot_plank");
        var stick = item("skyroot_stick");
        n++; var r = craft(1, 1, item("aether_log")); if (!name(r).equals("skyroot_plank") || r.getCount() != 4) wrong.add("planks=" + name(r));
        n++; r = craft(1, 2, plank, plank.copy()); if (!name(r).equals("skyroot_stick") || r.getCount() != 4) wrong.add("sticks=" + name(r));
        String[][] mats = {{"skyroot", "skyroot_plank"}, {"holystone", "holystone"}, {"zanite", "zanite_gemstone"}, {"gravitite", "enchanted_gravitite"}};
        for (var m : mats) {
            var x = item(m[1]);
            n++; r = craft(3, 3, x.copy(), x.copy(), x.copy(), E, stick.copy(), E, E, stick.copy(), E); if (!name(r).equals(m[0] + "_pickaxe")) wrong.add(m[0] + " pickaxe=" + name(r));
            n++; r = craft(3, 3, x.copy(), x.copy(), E, x.copy(), stick.copy(), E, E, stick.copy(), E); if (!name(r).equals(m[0] + "_axe")) wrong.add(m[0] + " axe=" + name(r));
            n++; r = craft(1, 3, x.copy(), stick.copy(), stick.copy()); if (!name(r).equals(m[0] + "_shovel")) wrong.add(m[0] + " shovel=" + name(r));
            n++; r = craft(1, 3, x.copy(), x.copy(), stick.copy()); if (!name(r).equals(m[0] + "_sword")) wrong.add(m[0] + " sword=" + name(r));
        }
        for (var m : new String[][] {{"zanite", "zanite_gemstone"}, {"gravitite", "enchanted_gravitite"}}) {
            var x = item(m[1]);
            n++; r = craft(3, 2, x.copy(), x.copy(), x.copy(), x.copy(), E, x.copy()); if (!name(r).equals(m[0] + "_helmet")) wrong.add(m[0] + " helmet=" + name(r));
            n++; r = craft(3, 3, x.copy(), E, x.copy(), x.copy(), x.copy(), x.copy(), x.copy(), x.copy(), x.copy()); if (!name(r).equals(m[0] + "_chestplate")) wrong.add(m[0] + " chestplate=" + name(r));
            n++; r = craft(3, 3, x.copy(), x.copy(), x.copy(), x.copy(), E, x.copy(), x.copy(), E, x.copy()); if (!name(r).equals(m[0] + "_leggings")) wrong.add(m[0] + " leggings=" + name(r));
            n++; r = craft(3, 2, x.copy(), E, x.copy(), x.copy(), E, x.copy()); if (!name(r).equals(m[0] + "_boots")) wrong.add(m[0] + " boots=" + name(r));
        }
        var hs = item("holystone");
        var z = item("zanite_gemstone");
        var shard = item("ambrosium_shard");
        n++; r = craft(1, 2, shard, stick.copy()); if (!name(r).equals("ambrosium_torch")) wrong.add("torch=" + name(r));
        n++; r = craft(3, 3, hs.copy(), hs.copy(), hs.copy(), hs.copy(), z.copy(), hs.copy(), hs.copy(), hs.copy(), hs.copy()); if (!name(r).equals("enchanter")) wrong.add("altar=" + name(r));
        n++; r = craft(3, 3, hs.copy(), hs.copy(), hs.copy(), hs.copy(), item("icestone"), hs.copy(), plank.copy(), plank.copy(), plank.copy()); if (!name(r).equals("freezer")) wrong.add("freezer=" + name(r));
        var torch = item("ambrosium_torch");
        n++; r = craft(3, 3, hs.copy(), hs.copy(), hs.copy(), hs.copy(), torch, hs.copy(), hs.copy(), hs.copy(), hs.copy()); if (!name(r).equals("incubator")) wrong.add("incubator=" + name(r));
        check("recipes", wrong.isEmpty(), wrong.isEmpty() ? n + " crafts right" : wrong);
    }

    // ---- buckets, milk, the portal ----

    private static void buckets() {
        var at = BASE.offset(0, 0, 20);
        // water: a skyroot bucket takes a source and pours it again
        for (var p : BlockPos.betweenClosed(at.offset(-1, 0, -1), at.offset(1, 0, 1))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(at, Blocks.WATER.defaultBlockState(), 3);
        stand(at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 0F, 90F);
        hold(item("skyroot_bucket"));
        use();
        var full = player.getMainHandItem().copy();
        boolean took = level.getBlockState(at).isAir();
        check("skyrootBucketFills", took && name(full).equals("skyroot_bucket@1"), name(full) + " source gone " + took);
        hold(item("skyroot_bucket", 1));
        use();
        check("skyrootBucketPours", level.getFluidState(at).isSource() && name(player.getMainHandItem()).equals("skyroot_bucket"), level.getBlockState(at).getBlock() + " in hand " + name(player.getMainHandItem()));
        level.setBlock(at, Blocks.STONE.defaultBlockState(), 3);
        // milk
        var cow = mob(EntityTypes.COW, at.getX() + 3.5, at.getY(), at.getZ() + 0.5);
        hold(item("skyroot_bucket"));
        stand(at.getX() + 1.5, at.getY(), at.getZ() + 0.5, -90F, 20F);
        player.interactOn(cow, InteractionHand.MAIN_HAND, cow.position().add(0, 1, 0));
        check("skyrootBucketMilks", name(player.getMainHandItem()).equals("skyroot_bucket@4") || player.getInventory().getNonEquipmentItems().stream().anyMatch(s -> name(s).equals("skyroot_bucket@4")), name(player.getMainHandItem()));
        cow.discard();
        // poison is drunk, the remedy cures
        player.removeAllEffects();
        var poison = item("skyroot_bucket", 2);
        hold(poison);
        var after = poison.getItem().finishUsingItem(poison, level, player);
        boolean sick = player.getActiveEffects().stream().anyMatch(e -> e.getEffect().unwrapKey().map(k -> k.identifier().getPath().contains("inebriation")).orElse(false));
        check("poisonBucket", sick && name(after).equals("skyroot_bucket"), "effects " + player.getActiveEffects() + " left " + name(after));
        var remedy = item("skyroot_bucket", 3);
        hold(remedy);
        remedy.getItem().finishUsingItem(remedy, level, player);
        check("remedyBucketCures", sick && player.getActiveEffects().isEmpty(), player.getActiveEffects());
        player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, 200));
        var milk = item("skyroot_bucket", 4);
        hold(milk);
        milk.getItem().finishUsingItem(milk, level, player);
        check("milkBucketCures", player.getActiveEffects().isEmpty(), player.getActiveEffects());
        player.removeAllEffects();
        // a water bucket in a glowstone frame lights the Aether portal
        var frame = BASE.offset(10, 0, 20);
        for (int x = 0; x < 4; x++) for (int y = 0; y < 5; y++) level.setBlock(frame.offset(x, y, 0), x == 0 || x == 3 || y == 0 || y == 4 ? Blocks.GLOWSTONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        stand(frame.getX() + 1.5, frame.getY() + 1.2, frame.getZ() + 0.5, 0F, 90F);
        hold(new ItemStack(Items.WATER_BUCKET));
        use();
        var inside = level.getBlockState(frame.offset(1, 1, 0));
        check("waterBucketLightsPortal", inside.is(block("aether_portal")) && player.getMainHandItem().is(Items.BUCKET), inside.getBlock() + " in hand " + name(player.getMainHandItem()));
        for (var p : BlockPos.betweenClosed(frame, frame.offset(3, 4, 0))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
    }

    /** In the Aether fire can't be lit, torches can't be placed and lava turns to aerogel. */
    private static void aetherRules() {
        var aether = LegacyDimensions.level(4);
        var at = new BlockPos(8, 200, 8);
        aether.getChunk(at);
        for (var p : BlockPos.betweenClosed(at.offset(-2, -1, -2), at.offset(2, 3, 2))) aether.setBlock(p, p.getY() < at.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        var overworld = player;
        player = new net.neoforged.neoforge.common.util.FakePlayer(aether, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0ae70002"), "[LegacyAetherThere]"));
        try {
            stand(at.getX() - 0.5, at.getY(), at.getZ() + 0.5, -90F, 45F);
            hold(new ItemStack(Items.FLINT_AND_STEEL));
            useOn(at.below(), Direction.UP);
            boolean noFire = aether.getBlockState(at).isAir();
            hold(new ItemStack(Items.TORCH));
            useOn(at.below(), Direction.UP);
            check("noFireOrTorchInAether", noFire && aether.getBlockState(at).isAir(), "fire kept out " + noFire + ", after torch " + aether.getBlockState(at).getBlock());
            stand(at.getX() + 0.5, at.getY() + 0.2, at.getZ() + 0.5, 0F, 90F);
            hold(new ItemStack(Items.LAVA_BUCKET));
            use();
            check("lavaTurnsToAerogel", aether.getBlockState(at).is(block("aerogel")), aether.getBlockState(at).getBlock() + " in hand " + name(player.getMainHandItem()));
        } finally { player = overworld; }
    }

    /** Every recipe the mod declares, not a chosen few. */
    private static void sweeps() {
        int[] crafts = {0}, cooked = {0};
        var wrong = LegacySmokeAetherSweeps.crafting((size, grid) -> craft(size[0], size[1], grid), crafts);
        check("allCraftingRecipes", wrong.isEmpty() && crafts[0] > 90, wrong.isEmpty() ? crafts[0] + " crafts right" : crafts[0] + " tried, wrong: " + wrong);
        wrong = LegacySmokeAetherSweeps.machines(level, BASE.offset(38, 0, 40), BASE.offset(38, 0, 44), cooked);
        check("allMachineRecipes", wrong.isEmpty() && cooked[0] > 20, wrong.isEmpty() ? cooked[0] + " recipes right" : cooked[0] + " tried, wrong: " + wrong);
    }

    // ---- the skyroot bed ----

    /** A bed placed from its item six blocks along x, facing east; returns the foot. */
    private static BlockPos placeBed(BlockPos ground) {
        for (var p : BlockPos.betweenClosed(ground.offset(-1, 0, -1), ground.offset(3, 0, 1))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 3);
        for (var p : BlockPos.betweenClosed(ground.offset(-1, 1, -1), ground.offset(3, 3, 1))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        stand(ground.getX() - 1.5, ground.getY() + 1, ground.getZ() + 0.5, -90F, 30F);
        hold(item("skyroot_bed_item"));
        useOn(ground, Direction.UP);
        return ground.above();
    }

    private static boolean isBed(BlockPos at) { return level.getBlockState(at).is(block("skyroot_bed")); }

    private static void sleptFor(int ticks) {
        try { var f = net.minecraft.world.entity.player.Player.class.getDeclaredField("sleepCounter"); f.setAccessible(true); f.setInt(player, ticks); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static void setTime(ServerLevel l, long time) {
        LegacyWorlds.get(l).func_72912_H().func_76068_b(time);
        l.environmentAttributes().invalidateTickCache(); // else the day or night is only seen next tick
        l.getWeatherData().setRaining(false); // a new world may start wet, which darkens the day and puts fires out
        l.getWeatherData().setThundering(false);
        l.setRainLevel(0F);
        l.setThunderLevel(0F);
        l.updateSkyBrightness();
    }

    private static void beds() {
        var ground = BASE.offset(16, -1, 14);
        var foot = placeBed(ground);
        var head = foot.east();
        check("skyrootBedPlaces", isBed(foot) && isBed(head) && player.getMainHandItem().isEmpty(), level.getBlockState(foot).getBlock() + " + " + level.getBlockState(head).getBlock() + " left " + name(player.getMainHandItem()));
        double height = level.getBlockState(foot).getCollisionShape(level, foot, net.minecraft.world.phys.shapes.CollisionContext.empty()).max(Direction.Axis.Y);
        check("skyrootBedShape", Math.abs(height - 0.5625) < 0.001, height);
        long time = LegacyWorlds.get(level).func_72912_H().func_76073_f();
        hold(ItemStack.EMPTY);
        setTime(level, time - time % 24000L + 1000);
        useOn(foot, Direction.UP);
        boolean dayAwake = !player.isSleeping();
        setTime(level, time - time % 24000L + 18000);
        useOn(foot, Direction.UP);
        int meta = level.getBlockState(head).getValue(((LegacyBridgeBlock) level.getBlockState(head).getBlock()).meta());
        check("skyrootBedSleeps", dayAwake && player.isSleeping() && (meta & 4) != 0, "awake by day " + dayAwake + " (sky darkness " + level.getSkyDarken() + ", clock " + level.getDefaultClockTime() + ")" + " asleep at night " + player.isSleeping() + " head meta " + meta);
        player.stopSleepInBed(false, true);
        meta = level.getBlockState(head).getValue(((LegacyBridgeBlock) level.getBlockState(head).getBlock()).meta());
        var spawn = player.getRespawnConfig() == null ? null : player.getRespawnConfig().respawnData().pos();
        var back = player.findRespawnPositionAndUseSpawnBlock(false, net.minecraft.world.level.portal.TeleportTransition.DO_NOTHING).position();
        check("skyrootBedSpawnPoint", !player.isSleeping() && (meta & 4) == 0 && head.equals(spawn) && back.distanceTo(Vec3.atCenterOf(head)) < 3,
                "spawn " + spawn + " bed " + head + " respawns at " + back + " head meta " + meta);
        setTime(level, time);
        // breaking either half takes both and gives one bed; creative gives none
        for (var half : new BlockPos[] {foot, head}) {
            var f = placeBed(ground);
            var broken = half.equals(foot) ? f : f.east();
            drops(f, 4, true);
            hold(ItemStack.EMPTY);
            player.gameMode.destroyBlock(broken);
            var got = drops(f, 4, true);
            check(half.equals(foot) ? "skyrootBedBrokenAtFoot" : "skyrootBedBrokenAtHead", !isBed(f) && !isBed(f.east()) && got.equals(Map.of("skyroot_bed_item", 1)), got);
        }
        var f = placeBed(ground);
        drops(f, 4, true);
        player.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.CREATIVE);
        player.gameMode.destroyBlock(f);
        player.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        var got = drops(f, 4, true);
        check("skyrootBedCreativeBreak", !isBed(f) && !isBed(f.east()) && got.isEmpty(), got);
        // in the Aether: by day a click only sets the spawn point; a night slept there brings the Aether's morning
        var aether = LegacyDimensions.level(4);
        var there = new BlockPos(8, 199, 24);
        aether.getChunk(there);
        var overworld = player;
        var overworldLevel = level;
        player = new net.neoforged.neoforge.common.util.FakePlayer(aether, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0ae70003"), "[LegacyAetherAsleep]"));
        level = aether;
        try {
            var bed = placeBed(there);
            long at = LegacyWorlds.get(aether).func_72912_H().func_76073_f();
            hold(ItemStack.EMPTY);
            setTime(aether, at - at % 72000L + 1000);
            useOn(bed, Direction.UP);
            var set = player.getRespawnConfig();
            check("skyrootBedAetherSpawn", !player.isSleeping() && set != null && set.respawnData().dimension() == aether.dimension() && set.respawnData().pos().equals(bed.east()),
                    set == null ? "no spawn point" : set.respawnData().globalPos());
            setTime(aether, 66000); // night, once the eternal day is over (it allows no sleep at all)
            eternalDay(aether, false);
            useOn(bed, Direction.UP);
            boolean slept = player.isSleeping();
            sleptFor(100);
            var others = legacybridge.facade.world.BridgedWorld.server().func_71218_a(0).field_73010_i;
            var kept = new ArrayList<Object>(others);
            others.clear();
            player.stopSleepInBed(false, true);
            others.addAll(kept);
            long morning = LegacyWorlds.get(aether).func_72912_H().func_76073_f();
            check("skyrootBedAetherMorning", slept && morning % 24000L == 0 && morning > 66000, "slept " + slept + " time " + morning);
            eternalDay(aether, true);
            setTime(aether, at);
            level.destroyBlock(bed, false);
        } finally {
            player = overworld;
            level = overworldLevel;
        }
    }

    // ---- every block: placed from its item, its shape, what it gives back ----

    private static double volume(BlockPos at) {
        return level.getBlockState(at).getCollisionShape(level, at, net.minecraft.world.phys.shapes.CollisionContext.empty()).toAabbs().stream()
                .mapToDouble(b -> b.getXsize() * b.getYsize() * b.getZsize()).sum();
    }
    private static net.minecraft.world.phys.shapes.VoxelShape solid(BlockPos at) { return level.getBlockState(at).getCollisionShape(level, at, net.minecraft.world.phys.shapes.CollisionContext.empty()); }
    private static double top(BlockPos at) { var s = solid(at); return s.isEmpty() ? 0 : s.max(Direction.Axis.Y); }
    private static double bottom(BlockPos at) { var s = solid(at); return s.isEmpty() ? 0 : s.min(Direction.Axis.Y); }

    private static final BlockPos PAD = BASE.offset(16, -1, 40);

    private static void clearPad() {
        for (var p : BlockPos.betweenClosed(PAD.offset(-2, 0, -2), PAD.offset(5, 0, 2))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
        for (var p : BlockPos.betweenClosed(PAD.offset(-2, 1, -2), PAD.offset(5, 4, 2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        drops(PAD.above(), 6, true);
    }

    /** Places the held item against that face of pos, the player looking east. */
    private static void place(BlockPos against, Direction face, double hitY) {
        stand(PAD.getX() - 1.5, PAD.getY() + 1, PAD.getZ() + 0.5, -90F, 30F);
        var hit = new Vec3(against.getX() + 0.5 + face.getStepX() * 0.5, face.getAxis() == Direction.Axis.Y ? against.getY() + 0.5 + face.getStepY() * 0.5 : against.getY() + hitY, against.getZ() + 0.5 + face.getStepZ() * 0.5);
        player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(hit, face, against, false));
    }

    private static Map<String, Integer> broken(BlockPos at, String tool) {
        drops(at, 4, true);
        hold(item(tool));
        player.gameMode.destroyBlock(at);
        return drops(at, 4, true);
    }

    private static final Map<String, java.util.Set<String>> DROPS_ELSE = Map.of("aether_grass", java.util.Set.of("aether_dirt"), "enchanted_aether_grass", java.util.Set.of("aether_dirt"),
            "ambrosium_ore", java.util.Set.of("ambrosium_shard"), "zanite_ore", java.util.Set.of("zanite_gemstone"), "berry_bush", java.util.Set.of("blue_berry"),
            "skyroot_bookshelf", java.util.Set.of("book"), "aether_portal", java.util.Set.of(), "chest_mimic", java.util.Set.of(), "quicksoil_glass", java.util.Set.of(), "treasure_chest", java.util.Set.of());

    private static void everyBlock() {
        var at = PAD.above();
        var notPlaced = new ArrayList<String>();
        var odd = new java.util.TreeMap<String, String>();
        var wrongShape = new ArrayList<String>();
        int placed = 0;
        for (var item : BuiltInRegistries.ITEM) {
            var key = BuiltInRegistries.ITEM.getKey(item);
            if (!key.getNamespace().equals("aether_legacy")) continue;
            var legacy = LegacyStacks.toLegacy(new ItemStack(item)).func_77973_b();
            if (!(legacy instanceof legacybridge.v1122.net.minecraft.item.ItemBlock ib)) continue;
            var block = ib.func_179223_d();
            clearPad();
            // plants want the Aether's grass under them
            if (block instanceof legacybridge.v1122.net.minecraft.block.BlockBush) level.setBlock(PAD, state("aether_grass", 1), 2);
            hold(new ItemStack(item, 4));
            place(PAD, Direction.UP, 0);
            var now = level.getBlockState(at);
            if (now.isAir()) { notPlaced.add(key.getPath()); continue; }
            placed++;
            String kind = block instanceof legacybridge.v1122.net.minecraft.block.BlockSlab && !key.getPath().contains("double") ? "slab" : block instanceof legacybridge.v1122.net.minecraft.block.BlockStairs ? "stairs"
                    : block instanceof legacybridge.v1122.net.minecraft.block.BlockFence ? "fence" : block instanceof legacybridge.v1122.net.minecraft.block.BlockFenceGate ? "gate"
                    : block.getClass().getSimpleName().equals("BlockAetherWall") ? "wall" : "";
            double h = top(at), v = volume(at);
            if (kind.equals("slab") && !(Math.abs(h - 0.5) < 0.01 && Math.abs(v - 0.5) < 0.01)) wrongShape.add(key.getPath() + " height " + h);
            if (kind.equals("stairs") && !(Math.abs(v - 0.75) < 0.01)) wrongShape.add(key.getPath() + " volume " + v);
            if ((kind.equals("fence") || kind.equals("wall")) && !(Math.abs(h - 1.5) < 0.01 && v < 0.5)) wrongShape.add(key.getPath() + " height " + h + " volume " + v);
            if (kind.equals("gate") && !(Math.abs(h - 1.5) < 0.01)) wrongShape.add(key.getPath() + " height " + h);
            var got = broken(at, "gravitite_pickaxe");
            var path = key.getPath();
            if (path.endsWith("_leaves") || path.equals("present")) continue; // chance: saplings, the present's surprise
            var want = path.endsWith("_double_slab") ? Map.of(path.replace("_double", ""), 2) : Map.of(path, 1);
            var other = DROPS_ELSE.get(path);
            if (other != null ? !got.keySet().equals(other) : !got.equals(want)) odd.put(path, got.toString());
        }
        check("everyBlockPlaces", notPlaced.isEmpty() && placed > 40, placed + " placed, refused " + notPlaced);
        check("everyShapeByKind", wrongShape.isEmpty(), wrongShape.isEmpty() ? "slabs half, stairs three quarters, fences, walls and gates one and a half high" : wrongShape);
        check("everyBlockDrops", odd.isEmpty(), odd.isEmpty() ? "itself, double slabs two, ores and grass what 1.12.2 gave" : odd);
        // the present's TNT and the chest mimic must not stay
        level.getEntities((Entity) null, new AABB(PAD).inflate(8), e -> e instanceof LegacyBridgeEntity).forEach(Entity::discard);
    }

    private static void shapes() {
        var at = PAD.above();
        var east = at.east();
        // a slab on a slab makes the double block, which gives two back; one hung under a block is the upper half
        clearPad();
        hold(item("holystone_slab").copyWithCount(4));
        place(PAD, Direction.UP, 0);
        place(at, Direction.UP, 0);
        boolean doubled = Math.abs(volume(at) - 1) < 0.01;
        var got = broken(at, "gravitite_pickaxe");
        check("slabDoubles", doubled && got.equals(Map.of("holystone_slab", 2)), "full " + doubled + " gave " + got);
        clearPad();
        level.setBlock(at.above(2), Blocks.STONE.defaultBlockState(), 2);
        hold(item("holystone_slab").copyWithCount(4));
        place(at.above(2), Direction.DOWN, 0);
        check("slabUpperHalf", Math.abs(bottom(at.above()) - 0.5) < 0.01, "from " + bottom(at.above()) + " to " + top(at.above()));
        clearPad();
        hold(item("holystone_stairs").copyWithCount(4));
        place(PAD, Direction.UP, 0); // the player looks east
        int faced = level.getBlockState(at).getValue(((LegacyBridgeBlock) level.getBlockState(at).getBlock()).meta());
        check("stairsFaceThePlacer", faced == 0, "meta " + faced);
        // stairs turn a corner with a neighbour facing across
        clearPad();
        level.setBlock(at, state("holystone_stairs", 0), 3); // faces east
        double straight = volume(at);
        level.setBlock(at.east(), state("holystone_stairs", 2), 3); // the one ahead faces south
        double outer = volume(at);
        level.setBlock(at.east(), Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(at.west(), state("holystone_stairs", 2), 3); // the one behind faces south
        double inner = volume(at);
        check("stairsCorners", Math.abs(straight - 0.75) < 0.01 && Math.abs(outer - 0.625) < 0.01 && Math.abs(inner - 0.875) < 0.01, "straight " + straight + " outer " + outer + " inner " + inner);
        // fences and walls join each other and solid blocks
        for (var name : new String[] {"skyroot_fence", "holystone_wall"}) {
            clearPad();
            level.setBlock(at, state(name, 0), 3);
            double alone = solid(at).max(Direction.Axis.X);
            level.setBlock(east, Blocks.STONE.defaultBlockState(), 3);
            double joined = solid(at).max(Direction.Axis.X);
            check(name.endsWith("fence") ? "fenceJoins" : "wallJoins", alone < 0.8 && joined == 1, "alone reaches " + alone + ", beside stone " + joined);
        }
        // the gate opens to a hand and closes again
        clearPad();
        hold(item("skyroot_fence_gate"));
        place(PAD, Direction.UP, 0);
        hold(ItemStack.EMPTY);
        boolean shut = !solid(at).isEmpty();
        useOn(at, Direction.WEST);
        boolean open = solid(at).isEmpty();
        useOn(at, Direction.WEST);
        check("fenceGateOpens", shut && open && !solid(at).isEmpty(), "shut " + shut + " opened " + open + " shut again " + !solid(at).isEmpty());
        clearPad();
    }

    /** The eternal day stands at noon, as in a new world: the manager's hour and the provider's own copy, the one it shows. */
    static void noon(Object provider, Object manager) throws ReflectiveOperationException {
        manager.getClass().getMethod("setTime", long.class).invoke(manager, 6000L);
        var shown = provider.getClass().getDeclaredField("aetherTime");
        shown.setAccessible(true);
        shown.setLong(provider, 6000L);
    }

    static void eternalDay(ServerLevel aether, boolean on) {
        try {
            var provider = LegacyWorlds.get(aether).field_73011_w;
            var f = provider.getClass().getDeclaredField("eternalDayManager");
            f.setAccessible(true);
            f.get(provider).getClass().getMethod("setEternalDay", boolean.class).invoke(f.get(provider), on);
            f.get(provider).getClass().getMethod("setShouldCycleCatchup", boolean.class).invoke(f.get(provider), on); // else the sky winds round to the real time first
            if (on) noon(provider, f.get(provider));
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    // ---- weapons ----

    private static LivingEntity target;
    private static float hit(ItemStack weapon, EntityType<? extends Mob> type) {
        var at = BASE.offset(24, 0, 20);
        if (target != null) target.discard();
        target = mob(type, at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        if (type == EntityTypes.ZOMBIE) target.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        stand(at.getX() - 1.5, at.getY(), at.getZ() + 0.5, -90F, 20F);
        player.setItemInHand(InteractionHand.MAIN_HAND, weapon);
        float before = target.getHealth();
        charge();
        player.attack(target);
        return before - target.getHealth();
    }

    private static void weapons() {
        player.getInventory().clearContent();
        hit(item("flaming_sword"), EntityTypes.ZOMBIE);
        check("flamingSwordBurns", target.getRemainingFireTicks() > 0, target.getRemainingFireTicks());
        float holy = hit(item("holy_sword"), EntityTypes.ZOMBIE), plain = hit(item("minecraft:diamond_sword"), EntityTypes.ZOMBIE);
        check("holySwordSmitesUndead", holy >= 14F && holy > plain + 5F, "holy " + holy + " diamond " + plain);
        var box = new AABB(BASE.offset(24, 0, 20)).inflate(5);
        level.getEntities((Entity) null, box, e -> e instanceof net.minecraft.world.entity.LightningBolt).forEach(Entity::discard);
        hit(item("lightning_sword"), EntityTypes.PIG);
        int bolts = level.getEntities((Entity) null, box, e -> e instanceof net.minecraft.world.entity.LightningBolt).size();
        check("lightningSword", bolts >= 1, bolts + " bolt(s)");
        level.getEntities((Entity) null, box, e -> e instanceof net.minecraft.world.entity.LightningBolt).forEach(Entity::discard);
        hit(item("gravitite_sword"), EntityTypes.PIG);
        check("gravititeSwordLaunches", target.getDeltaMovement().y > 0.5, target.getDeltaMovement().y);
        player.setHealth(10F);
        hit(item("vampire_blade"), EntityTypes.PIG);
        check("vampireBladeHeals", player.getHealth() == 11F, player.getHealth());
        player.setHealth(player.getMaxHealth());
        hit(item("pig_slayer"), EntityTypes.PIG);
        check("pigSlayerKillsPig", !target.isAlive() || target.getHealth() <= 0, target.getHealth());
        var at = BASE.offset(24, 0, 20);
        int stacks = 0, kills = 0;
        for (int i = 0; i < 4; i++) {
            drops(at, 4, true);
            hit(item("skyroot_sword"), EntityTypes.PIG);
            target.setHealth(0.5F);
            target.damageCooldownTime = 0;
            charge();
            player.attack(target);
            var fell = level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(4)).size();
            stacks += fell;
            if (!target.isAlive() || target.getHealth() <= 0) kills++;
        }
        drops(at, 4, true);
        check("skyrootSwordDoublesDrops", kills == 4 && stacks >= 8, stacks + " stacks from " + kills + " pigs (one each without it)");
        int candy = 0;
        for (int i = 0; i < 16; i++) {
            drops(at, 4, true);
            hit(item("candy_cane_sword"), EntityTypes.ZOMBIE);
            candy += count(drops(at, 4, true), "candy_cane");
        }
        check("candyCaneSword", candy > 0 && candy < 16, candy + " canes from 16 hits (1.12.2: half)");
        var lance = item("valkyrie_lance");
        float dealt = hit(lance, EntityTypes.PIG);
        double lanceDamage = attackDamage(lance); // a fake player never ticks, so what it holds gives it no modifiers
        check("valkyrieLanceHits", dealt > 0F && lanceDamage > 5 && wear(player.getMainHandItem()) == 1, "dealt " + dealt + " weapon damage " + lanceDamage + " wear " + wear(player.getMainHandItem()));
        var fresh = item("zanite_sword");
        var worn = item("zanite_sword", 230);
        double a = attackDamage(fresh), b = attackDamage(worn);
        check("zaniteSwordGrows", b > a, "fresh " + a + " worn " + b);
        target.discard();
    }

    private static double attackDamage(ItemStack s) {
        player.getInventory().setSelectedSlot(0);
        player.getInventory().setItem(0, s);
        s.inventoryTick(level, player, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        double[] sum = {0};
        player.getMainHandItem().forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (attribute, modifier) -> {
            if (attribute.is(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) sum[0] += modifier.amount();
        });
        return sum[0];
    }

    // ---- projectiles ----

    /** The mod's own Moa, raised by a player (only those obey the staff). */
    private static Object grownMoa(BlockPos at) {
        try {
            var loader = LegacyStacks.toLegacy(item("zanite_gemstone")).func_77973_b().getClass().getClassLoader();
            var type = Class.forName("com.gildedgames.the_aether.entities.passive.mountable.EntityMoa", true, loader);
            var world = LegacyWorlds.get(level);
            var moa = (legacybridge.v1122.net.minecraft.entity.Entity) type.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
            moa.func_70107_b(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            type.getMethod("setPlayerGrown", boolean.class).invoke(moa, true);
            world.func_72838_d(moa);
            return moa;
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static boolean sitting(LegacyBridgeEntity moa) {
        try { return (boolean) moa.legacy().getClass().getMethod("isSitting").invoke(moa.legacy()); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static int lane;
    /** A pig on a pedestal six blocks ahead of the shooting spot, its body at eye height. */
    private static LivingEntity range() {
        var at = BASE.offset(0, 0, 26 + 4 * lane++);
        for (var p : BlockPos.betweenClosed(at.offset(9, 0, -1), at.offset(9, 4, 1))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 3); // a wall behind
        level.setBlock(at.offset(6, 0, 0), Blocks.STONE.defaultBlockState(), 3);
        var pig = mob(EntityTypes.PIG, at.getX() + 6.5, at.getY() + 1, at.getZ() + 0.5);
        stand(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, -90F, 0F);
        return pig;
    }

    private static void projectiles() {
        // golden dart shooter: spends a dart, hurts
        var pig = range();
        hold(item("dart_shooter"));
        player.getInventory().setItem(1, item("dart").copyWithCount(5));
        use();
        int darts = player.getInventory().getItem(1).getCount();
        // poison
        var sickPig = range();
        hold(item("dart_shooter", 1));
        player.getInventory().setItem(1, item("dart", 1).copyWithCount(5));
        use();
        // enchanted darts hit harder than golden ones
        var enchanted = range();
        hold(item("dart_shooter", 2));
        player.getInventory().setItem(1, item("dart", 2).copyWithCount(5));
        use();
        // phoenix bow with a plain arrow
        var burnt = range();
        hold(item("phoenix_bow"));
        player.getInventory().setItem(1, new ItemStack(Items.ARROW, 3));
        var bow = player.getMainHandItem();
        bow.getItem().releaseUsing(bow, level, player, bow.getUseDuration(player) - 30);
        int arrows = player.getInventory().getItem(1).getCount();
        // hammer of Notch
        var hammered = range();
        hold(item("notch_hammer"));
        use();
        // lightning knife
        var struck = range();
        hold(item("lightning_knife").copyWithCount(4));
        use();
        int knives = player.getMainHandItem().getCount();
        LATER.add(() -> {
            check("dartShooter", darts == 4 && pig.getHealth() < pig.getMaxHealth(), "darts left " + darts + " pig " + pig.getHealth());
            boolean poisoned = sickPig.getActiveEffects().stream().anyMatch(e -> e.getEffect().unwrapKey().map(k -> k.identifier().getPath().contains("inebriation")).orElse(false));
            check("poisonDart", poisoned, "effects " + sickPig.getActiveEffects() + " health " + sickPig.getHealth());
            // 1.12.2 sets every dart's damage in entityInit, which EntityArrow's constructor then overwrites: all hit alike
            check("enchantedDart", enchanted.getHealth() < enchanted.getMaxHealth() && enchanted.getHealth() == pig.getHealth(), "golden took " + (pig.getMaxHealth() - pig.getHealth()) + " enchanted " + (enchanted.getMaxHealth() - enchanted.getHealth()));
            enchanted.discard();
            check("phoenixBow", arrows == 2 && burnt.getHealth() < burnt.getMaxHealth() - 3 && burnt.getRemainingFireTicks() > 0, "arrows left " + arrows + " pig " + burnt.getHealth() + " fire " + burnt.getRemainingFireTicks());
            check("notchHammer", hammered.getHealth() <= hammered.getMaxHealth() - 4, "pig " + hammered.getHealth());
            check("lightningKnife", knives == 3 && (struck.isRemoved() || struck.getHealth() < struck.getMaxHealth()), "knives left " + knives + " pig gone (lightning turns it) " + struck.isRemoved() + " health " + struck.getHealth());
            for (var p : List.of(pig, sickPig, burnt, hammered, struck)) p.discard();
            pickUp();
        });
        var grown = grownMoa(new BlockPos(BASE.getX() + 34, BASE.getY(), BASE.getZ() + 34));
        {
            // a sitting command: the nature staff on a grown Moa
            var found = level.getEntities((Entity) null, new AABB(BASE.offset(34, 0, 34)).inflate(4), e -> e instanceof LegacyBridgeEntity b && b.legacy() == grown);
            if (found.isEmpty()) throw new IllegalStateException("no moa");
            var moa = (LegacyBridgeEntity) found.get(0);
            stand(moa.getX() - 1.5, moa.getY(), moa.getZ(), -90F, 20F);
            hold(item("nature_staff"));
            player.interactOn(moa, InteractionHand.MAIN_HAND, moa.position().add(0, 1, 0));
            var sits = sitting(moa);
            int staffWear = wear(player.getMainHandItem());
            player.interactOn(moa, InteractionHand.MAIN_HAND, moa.position().add(0, 1, 0));
            check("natureStaff", sits && staffWear == 2 && !sitting(moa), "sat " + sits + " then " + sitting(moa) + " staff wear " + staffWear);
            moa.discard();
        }
        // cloud staff: two cloud minions
        stand(BASE.getX() + 30.5, BASE.getY(), BASE.getZ() + 40.5, -90F, 0F);
        hold(item("cloud_staff"));
        use();
        long clouds = level.getEntities((Entity) null, new AABB(player.blockPosition()).inflate(6), e -> e instanceof LegacyBridgeEntity b && b.legacy().getClass().getSimpleName().equals("EntityMiniCloud")).size();
        check("cloudStaff", clouds == 2 && wear(player.getMainHandItem()) == 1, clouds + " clouds, wear " + player.getMainHandItem().getDamageValue());
    }

    /** A dart or arrow stuck in a wall is picked up by walking into it. */
    private static void pickUp() {
        var at = BASE.offset(0, 0, 26 + 4 * lane++);
        for (var p : BlockPos.betweenClosed(at.offset(3, 0, -1), at.offset(3, 3, 1))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 3);
        stand(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, -90F, 0F);
        hold(item("dart_shooter"));
        player.getInventory().setItem(1, item("dart").copyWithCount(1));
        use();
        var found = level.getEntities((Entity) null, new AABB(at).inflate(5), e -> e instanceof LegacyBridgeEntity b && b.legacy() instanceof legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow);
        if (found.isEmpty()) { check("dartPickup", false, "no dart"); return; }
        var dart = (LegacyBridgeEntity) found.get(0);
        var legacy = (legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow) dart.legacy();
        for (int i = 0; i < 40; i++) legacy.func_70071_h_();
        player.getInventory().clearContent();
        dart.playerTouch(player);
        var has = player.getInventory().getNonEquipmentItems().stream().filter(s -> !s.isEmpty()).map(LegacySmokeAetherItems::name).toList();
        check("dartPickup", has.contains("dart") && legacy.field_70128_L, "inventory " + has + " in wall " + legacy.field_70254_i + " at x " + (legacy.field_70165_t - at.getX()));
        dart.discard();
    }

    // ---- machines ----

    private static final String[] MACHINE_AT = {"enchanter 0 0 0", "enchanter 0 1 4", "freezer 0 0 8", "freezer 0 0 12", "incubator 0 0 16", "enchanter 4 0 0"};
    private static BlockPos machineAt(int i) {
        var m = MACHINE_AT[i].split(" ");
        return BASE.offset(30 + Integer.parseInt(m[1]), Integer.parseInt(m[2]), Integer.parseInt(m[3]));
    }

    private static legacybridge.v1122.net.minecraft.inventory.IInventory machine(int i) {
        var at = machineAt(i);
        return level.getBlockEntity(at) instanceof LegacyBridgeBlockEntity be && be.legacy() instanceof legacybridge.v1122.net.minecraft.inventory.IInventory inv ? inv : null;
    }

    private static void machines() {
        for (int i = 0; i < MACHINE_AT.length; i++) {
            level.setBlock(machineAt(i), Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(machineAt(i), state(MACHINE_AT[i].split(" ")[0], 0), 3);
        }
        level.setBlock(machineAt(1).below(), state("enchanted_gravitite", 0), 3); // the altar works faster over it
        level.setBlock(machineAt(3).below(), state("icestone", 0), 3); // and the freezer over icestone
    }

    private static void put(legacybridge.v1122.net.minecraft.inventory.IInventory inv, int slot, ItemStack s) { inv.func_70299_a(slot, LegacyStacks.toLegacy(s)); }
    private static String at(legacybridge.v1122.net.minecraft.inventory.IInventory inv, int slot) {
        var m = LegacyStacks.toModern(inv.func_70301_a(slot));
        return name(m) + "x" + m.getCount() + (wear(m) > 0 ? " damaged " + wear(m) : "");
    }

    /** Every moa by the incubator, however deep: a chick may hop off the edge. */
    private static java.util.List<Entity> moas() {
        return level.getEntities((Entity) null, new AABB(machineAt(4)).inflate(40, 300, 40), e -> e instanceof LegacyBridgeEntity b && b.legacy().getClass().getSimpleName().equals("EntityMoa"));
    }
    private static void clearMoas() { moas().forEach(Entity::discard); }

    private static void fill() {
        clearMoas(); // an earlier run's
        var at = machineAt(0);
        var altar = machine(0);
        var worn = item("skyroot_pickaxe", 30);
        put(altar, 0, worn);
        put(altar, 1, item("ambrosium_shard").copyWithCount(2));
        var boosted = machine(1);
        put(boosted, 0, item("gravitite_ore"));
        put(boosted, 1, item("ambrosium_shard").copyWithCount(2));
        var freezer = machine(2);
        put(freezer, 0, item("aercloud"));
        put(freezer, 1, item("icestone").copyWithCount(2));
        var bucket = machine(3);
        put(bucket, 0, item("skyroot_bucket", 1));
        put(bucket, 1, item("icestone"));
        var incubator = machine(4);
        put(incubator, 0, item("ambrosium_torch").copyWithCount(2));
        put(incubator, 1, item("moa_egg"));
        ((legacybridge.v1122.net.minecraft.inventory.ISidedInventory) incubator).func_174885_b(0, 0);
        // a hopper feeds the altar its fuel
        var fedAt = machineAt(5);
        var fed = machine(5);
        put(fed, 0, item("blue_berry"));
        level.setBlock(fedAt.above(), Blocks.HOPPER.defaultBlockState(), 3);
        ((net.minecraft.world.level.block.entity.HopperBlockEntity) level.getBlockEntity(fedAt.above())).setItem(0, item("ambrosium_shard"));
        LATER.add(() -> {
            var lit = level.getBlockState(at);
            check("altarLights", lit.getBlock() instanceof LegacyBridgeBlock lb && lit.getValue(lb.meta()) == 1, lit);
            clearMoas(); // saved ones come with their chunk, after the first sweep
            ((legacybridge.v1122.net.minecraft.inventory.ISidedInventory) incubator).func_174885_b(0, 5699 - 100);
        });
        MACHINES.add(() -> {
            check("altarRepairs", at(altar, 2).equals("skyroot_pickaxex1") && at(altar, 0).startsWith("empty"), "out " + at(altar, 2) + " in " + at(altar, 0));
            check("altarEnchantsOreFaster", at(boosted, 2).startsWith("enchanted_gravitite"), "out " + at(boosted, 2) + " in " + at(boosted, 0));
            check("freezerAercloud", at(freezer, 2).equals("aercloud@1x1"), "out " + at(freezer, 2) + " in " + at(freezer, 0));
            check("freezerWaterBucket", at(bucket, 2).startsWith("ice") && at(bucket, 0).startsWith("skyroot_bucketx1"), "out " + at(bucket, 2) + " bucket " + at(bucket, 0));
            var moas = moas();
            check("incubatorHatches", moas.size() == 1 && at(incubator, 1).startsWith("empty"), moas.size() + " moa at " + moas.stream().map(m -> m.blockPosition().toShortString() + " age " + m.tickCount).toList() + " (machine " + at.offset(0, 0, 16).toShortString() + "), egg slot " + at(incubator, 1) + " torches " + at(incubator, 0));
            moas.forEach(Entity::discard);
            check("hopperFuelsAltar", at(fed, 2).startsWith("enchanted_blueberry"), "out " + at(fed, 2) + " fuel " + at(fed, 1) + " in " + at(fed, 0) + " fields " + fed.func_174887_a_(0) + "/" + fed.func_174887_a_(2)
                    + " hopper " + ((net.minecraft.world.level.block.entity.HopperBlockEntity) level.getBlockEntity(fedAt.above())).getItem(0));
            // breaking a machine spills what it holds
            put(freezer, 0, item("holystone"));
            drops(at.offset(0, 0, 8), 3, true);
            level.destroyBlock(at.offset(0, 0, 8), true);
            var spilled = drops(at.offset(0, 0, 8), 4, true);
            check("machineSpills", count(spilled, "holystone") == 1 && count(spilled, "aercloud@1") == 1 && count(spilled, "freezer") == 1, spilled);
        });
    }
}
