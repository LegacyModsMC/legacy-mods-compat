package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.event.entity.item.ItemTossEvent;
import legacybridge.v1122.net.minecraftforge.event.world.BlockEvent;
import legacybridge.v1122.net.minecraftforge.event.world.ChunkWatchEvent;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.EventHooks;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Smoke test for LegacyForgeEvents and Forge's PotentialSpawns, through what the mods do with them: a note block sets off Thaumcraft's arcane
 * ear, bath salts turn water into purifying fluid, a dropped Tinkers tool neither burns nor vanishes, enderference holds an enderman,
 * rotten flesh eases unnatural hunger, blue slimes come to a slime island; and that a placement can be refused.
 */
final class LegacySmokeEvents {
    private LegacySmokeEvents() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static ServerLevel level;
    private static BlockPos base, ear, note, bath;
    private static ItemEntity salts, tool, toolInLava, stone;
    private static int ticks, saltsLife;
    private static boolean heard;
    private static String earAtFirst;

    public static final class Listener {
        boolean refuse;
        String placed = "", watched = "", thrown = "";
        @SubscribeEvent public void onPlace(BlockEvent.PlaceEvent e) {
            if (!refuse) return;
            placed = e.getBlockSnapshot().getReplacedBlock().func_177230_c().getRegistryName() + " -> " + e.getPlacedBlock().func_177230_c().getRegistryName() + " on " + e.getPlacedAgainst().func_177230_c().getRegistryName();
            e.setCanceled(true);
        }
        @SubscribeEvent public void onWatch(ChunkWatchEvent e) { watched += e.getClass().getSimpleName() + " " + e.getChunk().field_77276_a + "," + e.getChunk().field_77275_b + " " + (e.getPlayer() != null) + (e.getChunkInstance() != null) + "; "; }
        @SubscribeEvent public void onToss(ItemTossEvent e) { thrown = e.getEntityItem().func_92059_d().func_190916_E() + " by " + (e.getPlayer() != null) + ", Thaumcraft's note of who: " + !e.getEntityItem().getEntityData().func_74779_i("thrower").isEmpty(); }
    }

    private static Block block(String id) { return BuiltInRegistries.BLOCK.getValue(Identifier.parse(id)); }
    private static ItemStack stack(String id) { return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(id))); }
    private static Holder<MobEffect> effect(String id) { return BuiltInRegistries.MOB_EFFECT.get(Identifier.parse(id)).orElseThrow(); }

    static void start(ServerLevel l) {
        level = l;
        for (int cx = 10; cx <= 11; cx++) for (int cz = 10; cz <= 11; cz++) l.setChunkForced(cx, cz, true);
        base = new BlockPos(168, l.getMaxY() - 40, 168);
        for (int dx = -2; dx <= 20; dx++) for (int dz = -2; dz <= 12; dz++) for (int dy = 0; dy <= 5; dy++) {
            l.removeBlockEntity(base.offset(dx, dy, dz)); // the last run's hopper would drop what it held into this run's
            l.setBlock(base.offset(dx, dy, dz), (dy == 0 ? Blocks.DIRT : Blocks.AIR).defaultBlockState(), 2);
        }
        for (var e : l.getEntities((net.minecraft.world.entity.Entity) null, new AABB(base).inflate(24), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
        var listener = new Listener();
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(listener);
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(l);
        try {
            check("place", () -> place(fake, listener));
            check("watch", () -> {
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.ChunkWatchEvent.Sent(fake, l.getChunk(10, 11), l));
                net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.ChunkWatchEvent.UnWatch(fake, new net.minecraft.world.level.ChunkPos(10, 11), l));
                return ok(listener.watched.equals("Watch 10,11 truetrue; UnWatch 10,11 truetrue; "), listener.watched);
            });
            check("toss", () -> {
                fake.snapTo(base.getX() + 0.5, base.getY() + 1, base.getZ() + 0.5);
                net.neoforged.neoforge.common.CommonHooks.onPlayerTossEvent(fake, new ItemStack(Items.STICK, 3), true, net.minecraft.util.Prediction.SERVER_ONLY);
                return ok(listener.thrown.equals("3 by true, Thaumcraft's note of who: true"), listener.thrown);
            });
            check("clearCommand", () -> {
                var player = LegacyMenus.player(fake);
                LegacyMpAetherPlayer.equip(player, "iron_ring");
                String before = LegacyMpAetherPlayer.worn(player);
                l.getServer().getCommands().performPrefixedCommand(fake.createCommandSourceStack().withPermission(net.minecraft.server.permissions.PermissionSet.ALL_PERMISSIONS), "clear");
                String after = LegacyMpAetherPlayer.worn(player);
                return ok(before.contains("iron_ring") && after.startsWith("shards") && !after.contains("iron_ring"), "wore " + before + ", after /clear " + after);
            });
            check("enderference", LegacySmokeEvents::enderference);
            check("unnaturalHunger", () -> hunger(fake));
            check("slimeIsland", LegacySmokeEvents::slimeIsland);
            check("oreExperience", () -> experience(fake));
            check("breakAsked", () -> breakAsked(fake));
            check("champion", LegacySmokeEvents::champion);
            // the ear on dirt hears a piano, as the note block on dirt plays
            ear = base.offset(4, 1, 0); note = base.offset(6, 1, 2);
            l.setBlock(ear, block("thaumcraft:arcane_ear").defaultBlockState().setValue(((LegacyBridgeBlock) block("thaumcraft:arcane_ear")).meta(), 9), 3);
            earAtFirst = l.getBlockState(ear) + " on " + l.getBlockState(ear.below());
            l.setBlock(note, Blocks.NOTE_BLOCK.defaultBlockState(), 3);
            // salts in a basin of still water, a tool about to run out of time and one in lava, a plain stone about to run out of time
            bath = base.offset(10, 1, 2);
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) l.setBlock(bath.offset(dx, 0, dz), (dx == 0 && dz == 0 ? Blocks.WATER : Blocks.STONE).defaultBlockState(), 3);
            salts = drop(stack("thaumcraft:bath_salts"), bath);
            saltsLife = salts.lifespan;
            salts.lifespan = 20;
            tool = drop(stack("tconstruct:pickaxe"), base.offset(14, 1, 2));
            tool.lifespan = 20;
            stone = drop(new ItemStack(Items.COBBLESTONE), base.offset(14, 1, 5));
            stone.lifespan = 20;
            var lava = base.offset(10, 1, 8);
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) l.setBlock(lava.offset(dx, 0, dz), (dx == 0 && dz == 0 ? Blocks.LAVA : Blocks.STONE).defaultBlockState(), 3);
            toolInLava = drop(stack("tconstruct:pickaxe"), lava);
            check("frame", () -> frame(fake));
            // Tinkers' wooden hopper: from the chest above to the one below, and a dropped stack into one with nowhere to put it
            hopper = base.offset(18, 2, 2);
            chest(hopper.above()).setItem(0, new ItemStack(Items.IRON_INGOT, 4));
            chest(hopper.below());
            l.setBlock(hopper, block("tconstruct:wooden_hopper").defaultBlockState().setValue(((LegacyBridgeBlock) block("tconstruct:wooden_hopper")).meta(), 0), 3);
            catcher = base.offset(18, 1, 6);
            l.setBlock(catcher, l.getBlockState(hopper), 3);
            caught = drop(new ItemStack(Items.COBBLESTONE, 7), catcher.above());
        } catch (RuntimeException | LinkageError t) {
            RESULT.put("setup", "FAIL " + t);
            LegacyBridgeMod.LOG.error("SMOKE events: setup failed", t);
        } finally {
            legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(listener);
        }
    }

    private static net.minecraft.world.level.block.state.BlockState state(Block b, net.minecraft.core.Direction facing) {
        for (var s : b.getStateDefinition().getPossibleStates()) for (var v : s.getValues().toList()) if (v.toString().equalsIgnoreCase("facing=" + facing)) return s;
        return b.defaultBlockState();
    }

    /** A Tinkers item frame (type 3, cobalt) for a wall: hung by a click, filled and turned by two more, saved and loaded, emptied by a hit. A second one loses its wall. */
    static LegacyBridgeEntity hang(net.minecraft.server.level.ServerLevel level, net.minecraft.server.level.ServerPlayer p, BlockPos wall, net.minecraft.core.Direction side, int type) {
        level.setBlock(wall, Blocks.STONE.defaultBlockState(), 3);
        var legacy = ((LegacyBridgeItem) stack("tconstruct:fancy_frame").getItem()).legacy();
        p.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(new legacybridge.v1122.net.minecraft.item.ItemStack(legacy, 1, type)));
        NeoForgeWorldAccess.LAST_SPAWNED = null;
        p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(level, p, InteractionHand.MAIN_HAND, p.getMainHandItem(), new BlockHitResult(Vec3.atCenterOf(wall).relative(side, 0.5), side, wall, false)));
        return NeoForgeWorldAccess.LAST_SPAWNED instanceof LegacyBridgeEntity e ? e : null;
    }

    private static LegacyBridgeEntity falling;

    private static String frame(net.minecraft.server.level.ServerPlayer fake) throws ReflectiveOperationException {
        var side = net.minecraft.core.Direction.WEST;
        var hung = hang(level, fake, base.offset(20, 1, 9), side, 3);
        boolean used = fake.getMainHandItem().isEmpty();
        if (hung == null) return "FAIL no frame came";
        var frame = (legacybridge.v1122.net.minecraft.entity.item.EntityItemFrame) hung.legacy();
        fake.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND, 2));
        for (int i = 0; i < 3; i++) hung.interact(fake, InteractionHand.MAIN_HAND, hung.position());
        int left = fake.getMainHandItem().getCount();
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
        hung.saveWithoutId(out);
        var back = (LegacyBridgeEntity) hung.getType().create(level, net.minecraft.world.entity.EntitySpawnReason.LOAD);
        back.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
        var again = (legacybridge.v1122.net.minecraft.entity.item.EntityItemFrame) back.legacy();
        String type = String.valueOf(again.getClass().getMethod("getType").invoke(again)), kept = again.func_82335_i().func_82833_r() + " turned " + again.func_82333_j() + " facing " + again.func_174811_aO();
        var box = back.getBoundingBox();
        var survival = new ServerPlayerDrops();
        String first = survival.of(() -> hung.hurtServer(level, level.damageSources().playerAttack(someone()), 1F)), second = survival.of(() -> hung.hurtServer(level, level.damageSources().playerAttack(someone()), 1F));
        falling = hang(level, fake, base.offset(20, 3, 6), side, 0);
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        level.setBlock(base.offset(20, 3, 6), Blocks.AIR.defaultBlockState(), 3);
        boolean flat = Math.abs(box.getXsize() - 1 / 16D) < 1e-6 && Math.abs(box.getYsize() - 0.75) < 1e-6 && Math.abs(box.maxX - (base.getX() + 20)) < 1e-6;
        return ok(used && left == 1 && kept.equals("Diamond turned 2 facing west") && type.equals("ARDITE") && flat && first.equals("[minecraft:diamond]") && second.equals("[tconstruct:fancy_frame]") && falling != null,
                "used up " + used + ", diamonds left " + left + ", after a save " + type + " with " + kept + ", box " + box + ", hits left " + first + " then " + second);
    }

    /** What item entities come while something runs. */
    private static final class ServerPlayerDrops {
        String of(Runnable r) {
            var left = new java.util.TreeSet<String>();
            java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> drops = e -> { if (e.getEntity() instanceof ItemEntity i) { left.add(BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).toString()); e.setCanceled(true); } };
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class, drops);
            try { r.run(); } finally { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(drops); }
            return left.toString();
        }
    }

    private static BlockPos hopper, catcher;
    private static ItemEntity caught;

    private static net.minecraft.world.level.block.entity.ChestBlockEntity chest(BlockPos at) {
        level.setBlock(at, Blocks.CHEST.defaultBlockState(), 3);
        return (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(at);
    }

    private static String hopper() {
        int left = ((net.minecraft.world.Container) level.getBlockEntity(hopper.above())).countItem(Items.IRON_INGOT), through = ((net.minecraft.world.Container) level.getBlockEntity(hopper.below())).countItem(Items.IRON_INGOT);
        var inside = ((legacybridge.v1122.net.minecraft.tileentity.TileEntityHopper) ((LegacyBridgeBlockEntity) level.getBlockEntity(catcher)).legacy());
        var held = inside.func_70301_a(0);
        return ok(left == 0 && through == 4 && caught.isRemoved() && held.func_190916_E() == 7 && inside.func_70302_i_() == 1, "of 4 ingots " + left + " left above, " + through + " below; dropped 7 cobblestone: gone " + caught.isRemoved() + ", " + held.func_190916_E() + " in its " + inside.func_70302_i_() + " slot, named " + inside.func_145748_c_().func_150260_c());
    }

    private static ItemEntity drop(ItemStack s, BlockPos at) {
        var e = new ItemEntity(level, at.getX() + 0.5, at.getY() + 0.3, at.getZ() + 0.5, s, 0, 0, 0);
        level.addFreshEntity(e);
        return e;
    }

    static void tick() {
        ticks++;
        if (note == null) return;
        if (ticks == 5) for (int i = 0; i < 2; i++) {
            var z = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse("thaumcraft:brainyzombie")).create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            z.snapTo(base.getX() + 16.5 + i * 2, base.getY() + 1, base.getZ() + 11.5);
            level.addFreshEntity(z);
            brainy[i] = (legacybridge.v1122.net.minecraft.entity.EntityCreature) ((LegacyBridgeEntity) z).legacy();
        }
        if (ticks == 25) {
            var by = undying == null ? null : LegacyMobView.of(undying);
            brainy[1].func_70624_b(null);
            brainy[0].func_70604_c(by);
            new legacybridge.v1122.net.minecraft.entity.ai.EntityAIHurtByTarget(brainy[0], true).func_75249_e();
            helped = by != null && brainy[1].func_70638_az() == by;
            for (var z : brainy) z.func_70106_y();
        }
        if (ticks == 25 && champion != null) loot = killed(champion);
        if (ticks == 25 && tainted != null) try { taintedLoot = "mark " + mark(tainted) + ", left " + killed(tainted); } catch (ReflectiveOperationException e) { taintedLoot = e.toString(); }
        if (ticks == 20) level.blockEvent(note, Blocks.NOTE_BLOCK, 0, 0);
        if (ticks > 20 && ticks < 40) heard |= level.getBestNeighborSignal(ear.above()) > 0 || level.getBestNeighborSignal(ear.north()) > 0;
    }

    private static final legacybridge.v1122.net.minecraft.entity.EntityCreature[] brainy = new legacybridge.v1122.net.minecraft.entity.EntityCreature[2];
    private static boolean helped;

    static void finish() {
        check("callsForHelp", () -> ok(helped, "the other zombie takes on who hurt the first: " + helped));
        check("championLoot", () -> ok(loot.contains("thaumcraft:loot_bag"), "left " + loot));
        check("taintedNoLoot", () -> ok(taintedLoot.startsWith("mark 13.0") && taintedLoot.contains("experience") && !taintedLoot.contains("loot_bag"), "a tainted champion: " + taintedLoot));
        check("championHeals", () -> ok(undying.getHealth() > 5, "an undying husk hurt to 5 health has " + undying.getHealth() + " now"));
        for (var e : new net.minecraft.world.entity.Entity[] {champion, undying, tainted}) if (e != null) e.discard();
        check("arcaneEar", () -> ok(heard, "its redstone signal after the note: " + heard + ", " + level.getBlockState(ear) + ", at first " + earAtFirst));
        check("woodenHopper", LegacySmokeEvents::hopper);
        check("frameFalls", () -> ok(falling.isRemoved(), "its wall gone, the frame is gone " + falling.isRemoved()));
        check("bathSalts", () -> ok(saltsLife == 200 && salts.isRemoved() && level.getBlockState(bath).is(block("thaumcraft:purifying_fluid")), "lie " + saltsLife + " ticks, gone " + salts.isRemoved() + ", water now " + level.getBlockState(bath)));
        check("tinkersToolLies", () -> ok(!tool.isRemoved() && stone.isRemoved() && !toolInLava.isRemoved(), "tool kept " + !tool.isRemoved() + ", in lava kept " + !toolInLava.isRemoved() + ", cobblestone gone " + stone.isRemoved()));
        var bad = RESULT.entrySet().stream().filter(e -> !e.getValue().startsWith("ok")).map(e -> e.getKey() + ": " + e.getValue()).toList();
        for (var e : new ItemEntity[] {tool, toolInLava}) if (e != null) e.discard();
        RESULT.put("status", bad.isEmpty() ? "ok" : String.join("; ", bad));
    }

    private static String place(net.minecraft.server.level.ServerPlayer fake, Listener listener) {
        var on = base.offset(1, 0, 4);
        fake.snapTo(on.getX() + 3, on.getY() + 1, on.getZ() + 0.5);
        fake.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COBBLESTONE, 2));
        var hit = new BlockHitResult(Vec3.atCenterOf(on).add(0, 0.5, 0), net.minecraft.core.Direction.UP, on, false);
        listener.refuse = true;
        fake.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(level, fake, InteractionHand.MAIN_HAND, fake.getMainHandItem(), hit));
        listener.refuse = false;
        boolean refused = level.getBlockState(on.above()).isAir();
        fake.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(level, fake, InteractionHand.MAIN_HAND, fake.getMainHandItem(), hit));
        boolean placed = level.getBlockState(on.above()).is(Blocks.COBBLESTONE);
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        return ok(refused && placed && listener.placed.equals("minecraft:air -> minecraft:cobblestone on minecraft:dirt"), listener.placed + ", refused " + refused + ", placed when allowed " + placed);
    }

    /** Ores mined by a player: an Aether and a Thaumcraft one, and none with silk touch. */
    private static String experience(net.minecraft.server.level.ServerPlayer fake) {
        var pick = new ItemStack(Items.DIAMOND_PICKAXE);
        var silk = new ItemStack(Items.DIAMOND_PICKAXE);
        silk.enchant(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH), 1);
        int zanite = mined(fake, pick, "aether_legacy:zanite_ore"), quartz = 0, silkZanite = mined(fake, silk, "aether_legacy:zanite_ore");
        for (int i = 0; i < 4; i++) quartz += mined(fake, pick, "thaumcraft:ore_quartz"); // 1 to 4 each
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        return ok(zanite >= 3 && zanite <= 5 && quartz >= 4 && quartz <= 16 && silkZanite == 0, "zanite " + zanite + ", four quartz " + quartz + ", zanite by silk touch " + silkZanite);
    }

    private static int mined(net.minecraft.server.level.ServerPlayer fake, ItemStack tool, String ore) {
        var at = base.offset(1, 1, 6);
        level.setBlock(at, block(ore).defaultBlockState(), 3);
        fake.setItemInHand(InteractionHand.MAIN_HAND, tool.copy());
        var state = level.getBlockState(at);
        level.removeBlock(at, false);
        var sum = new int[1]; // the entity lookup lags a tick behind a spawn
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> orbs = e -> { if (e.getEntity() instanceof net.minecraft.world.entity.ExperienceOrb o) { sum[0] += o.getValue(); e.setCanceled(true); } };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class, orbs);
        try { state.getBlock().playerDestroy(level, fake, at, state, null, fake.getMainHandItem()); }
        finally { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(orbs); }
        return sum[0];
    }

    private static final int TAINTED = 13; // ChampionModifier.mods
    private static net.minecraft.world.entity.monster.zombie.Zombie champion, undying, tainted;
    private static String loot = "", taintedLoot = "";

    private static void become(net.minecraft.world.entity.LivingEntity e, Object modifier) throws ReflectiveOperationException {
        var attribute = LegacyMobView.of(e).func_110148_a((legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttribute) thaumcraft("thaumcraft.api.ThaumcraftApiHelper").getField("CHAMPION_MOD").get(null));
        attribute.func_111124_b((legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier) modifier.getClass().getField("ATTRIBUTE_MOD_NONE").get(null));
        attribute.func_111121_a((legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier) modifier.getClass().getField("attributeMod").get(modifier));
    }

    private static net.minecraft.world.entity.monster.zombie.Zombie husk(int x) {
        var h = EntityTypes.HUSK.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND); // no sunburn
        h.setNoAi(true);
        h.setBaby(false);
        h.snapTo(base.getX() + x + 0.5, base.getY() + 1, base.getZ() + 11.5);
        return h;
    }

    private static double mark(net.minecraft.world.entity.LivingEntity m) throws ReflectiveOperationException {
        return ((legacybridge.v1122.net.minecraft.entity.EntityLivingBase) LegacyMobView.of(m)).func_110148_a((legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttribute) thaumcraft("thaumcraft.api.ThaumcraftApiHelper").getField("CHAMPION_MOD").get(null)).func_111126_e();
    }
    private static Class<?> thaumcraft(String name) throws ReflectiveOperationException { return Class.forName(name, true, ((LegacyBridgeItem) stack("thaumcraft:bath_salts").getItem()).legacy().getClass().getClassLoader()); }

    /** Thaumcraft marks every monster that comes (champion or not), and a champion keeps its mark, name and health over a save. */
    private static String champion() throws ReflectiveOperationException {
        undying = husk(2);
        level.addFreshEntity(undying);
        double plain = mark(undying);
        do { // one of 14 kinds at random; the tainted one leaves no loot bag, so that has its own husk below
            champion = husk(4);
            thaumcraft("thaumcraft.common.lib.utils.EntityUtils").getMethod("makeChampion", legacybridge.v1122.net.minecraft.entity.monster.EntityMob.class, boolean.class).invoke(null, LegacyMobView.of(champion), true);
        } while (mark(champion) == TAINTED);
        level.addFreshEntity(champion);
        double mark = mark(champion);
        var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
        champion.saveWithoutId(out);
        var back = husk(6);
        back.load(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), out.buildResult()));
        // the second becomes an undying one: it heals from LivingUpdateEvent
        var mods = (Object[]) thaumcraft("thaumcraft.common.entities.monster.mods.ChampionModifier").getField("mods").get(null);
        for (var m : mods) if (m.getClass().getField("effect").get(m).getClass().getSimpleName().equals("ChampionModUndying")) become(undying, m);
        tainted = husk(8);
        level.addFreshEntity(tainted);
        become(tainted, mods[TAINTED]);
        undying.setHealth(5);
        String name = champion.getName().getString();
        return ok(plain >= -1 && mark >= 0 && mark(back) == mark && back.getMaxHealth() == champion.getMaxHealth() && champion.getMaxHealth() > 20 && name.endsWith(" Husk") && back.getName().getString().equals(name) && champion.isPersistenceRequired(),
                "a husk that came by itself is marked " + plain + "; the champion " + mark + ", '" + name + "', health " + champion.getMaxHealth() + ", shield " + champion.getAbsorptionAmount() + ", stays " + champion.isPersistenceRequired()
                + "; saved and loaded " + mark(back) + ", '" + back.getName().getString() + "', health " + back.getMaxHealth());
    }

    private static String killed(net.minecraft.world.entity.LivingEntity m) {
        var left = new java.util.TreeSet<String>();
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> drops = e -> {
            if (e.getEntity() instanceof ItemEntity i) left.add(BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).toString());
            else if (e.getEntity() instanceof net.minecraft.world.entity.ExperienceOrb o) left.add("experience");
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent.class, drops);
        try { m.setAbsorptionAmount(0); m.hurtServer(level, level.damageSources().playerAttack(someone()), 10000F); }
        finally { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(drops); }
        return left + (m.isAlive() ? ", still alive" : "");
    }

    /** A hit by a FakePlayer earns no loot bag. */
    private static net.minecraft.server.level.ServerPlayer someone() {
        return new net.minecraft.server.level.ServerPlayer(level.getServer(), level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes(new byte[] {7}), "Hunter"), net.minecraft.server.level.ClientInformation.createDefault());
    }

    /** What a hammer asks for its neighbours: a modern mod's veto counts, an ore's experience comes back. */
    private static String breakAsked(net.minecraft.server.level.ServerPlayer fake) {
        var at = base.offset(1, 1, 6);
        level.setBlock(at, Blocks.LAPIS_ORE.defaultBlockState(), 3);
        var world = LegacyWorlds.get(level);
        var pos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX(), at.getY(), at.getZ());
        var lp = (legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP) LegacyMenus.player(fake);
        fake.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE));
        java.util.function.Consumer<net.neoforged.neoforge.event.level.block.BreakBlockEvent> veto = e -> e.setCanceled(true);
        int xp = legacybridge.v1122.net.minecraftforge.common.ForgeHooks.onBlockBreakEvent(world, null, lp, pos);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.level.block.BreakBlockEvent.class, veto);
        int refused = legacybridge.v1122.net.minecraftforge.common.ForgeHooks.onBlockBreakEvent(world, null, lp, pos);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(veto);
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        level.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
        return ok(xp >= 2 && xp <= 5 && refused == -1, "lapis ore holds " + xp + ", with a veto " + refused);
    }

    private static String enderference() {
        var man = EntityTypes.ENDERMAN.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        man.setNoAi(true);
        man.snapTo(base.getX() + 0.5, base.getY() + 1, base.getZ() + 8.5);
        level.addFreshEntity(man);
        try {
            boolean free = EventHooks.onEnderTeleport(man, man.getX() + 4, man.getY(), man.getZ()).isCanceled();
            man.addEffect(new MobEffectInstance(effect("tconstruct:enderference"), 200, 1));
            var e = EventHooks.onEnderTeleport(man, man.getX() + 4, man.getY(), man.getZ());
            return ok(!free && e.isCanceled() && e.getTargetX() == man.getX() + 4, "stopped without the effect " + free + ", with it " + e.isCanceled());
        } finally { man.discard(); }
    }

    private static String hunger(net.minecraft.server.level.ServerPlayer fake) {
        var hunger = effect("thaumcraft:unnaturalhunger");
        fake.forceAddEffect(new MobEffectInstance(hunger, 1000), null);
        try {
            EventHooks.onItemUseFinish(fake, new ItemStack(Items.ROTTEN_FLESH), 0, ItemStack.EMPTY);
            var left = fake.getEffect(hunger);
            return ok(left == null || left.getDuration() == 400, "left " + (left == null ? 0 : left.getDuration()) + " of 1000 ticks"); // 600 less each time
        } finally { fake.removeEffect(hunger); }
    }

    /** Tinkers' generator told that our platform is one of its islands, in slime grass: only blue slimes come. */
    private static String slimeIsland() throws ReflectiveOperationException {
        var grass = block("tconstruct:slime_grass").defaultBlockState();
        for (int dx = 0; dx <= 8; dx++) for (int dz = 0; dz <= 8; dz++) level.setBlock(base.offset(dx, 0, dz), grass, 2);
        level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
        var gen = Class.forName("slimeknights.tconstruct.world.worldgen.SlimeIslandGenerator", true, ((LegacyBridgeItem) stack("tconstruct:pickaxe").getItem()).legacy().getClass().getClassLoader());
        var data = gen.getDeclaredMethod("getIslandData", legacybridge.v1122.net.minecraft.world.World.class);
        data.setAccessible(true);
        var found = data.invoke(gen.getField("INSTANCE").get(null), LegacyWorlds.get(level));
        @SuppressWarnings("unchecked") var islands = (List<Object>) found.getClass().getMethod("getIslands").invoke(found);
        var box = new legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox(base.getX(), base.getY() - 8, base.getZ(), base.getX() + 8, base.getY() + 8, base.getZ() + 8);
        islands.add(box);
        var kinds = new java.util.TreeSet<String>(); // animals still come: only the island's monsters are Tinkers' to choose
        try {
            for (int i = 0; i < 60 && !kinds.contains("tconstruct:blueslime"); i++) {
                NeoForgeWorldAccess.LAST_SPAWNED = null;
                LegacySpawner.attempt(level, base.offset(4, 0, 4), legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeSpawns(), 0, 1);
                var one = NeoForgeWorldAccess.LAST_SPAWNED; // the entity lookup lags a tick behind a spawn
                if (one != null) { kinds.add(BuiltInRegistries.ENTITY_TYPE.getKey(one.getType()).toString()); one.discard(); }
            }
        } finally { islands.remove(box); }
        for (int dx = 0; dx <= 8; dx++) for (int dz = 0; dz <= 8; dz++) level.setBlock(base.offset(dx, 0, dz), Blocks.DIRT.defaultBlockState(), 2);
        return ok(kinds.contains("tconstruct:blueslime"), "came: " + kinds);
    }

    private static String ok(boolean good, String what) { return (good ? "ok: " : "FAIL ") + what; }

    private interface Check { String run() throws Exception; }
    private static void check(String name, Check c) {
        String r;
        try { r = c.run(); } catch (Exception | LinkageError t) { LegacyBridgeMod.LOG.error("SMOKE events {} failed", name, t); r = "FAIL " + t; }
        RESULT.put(name, r);
    }
}
