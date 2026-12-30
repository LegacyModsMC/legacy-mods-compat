package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Translocators (items from chest to chest, water from tank to tank) and ChickenChunks: a loader keeps its chunk running
 * with nobody near, lets go when broken, and does so again after a restart (the smoke world is kept).
 */
final class LegacySmokeChickenBones {
    private LegacySmokeChickenBones() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final BlockPos MOVE = new BlockPos(3304, 200, 2904), POUR = MOVE.south(4), BROKEN = new BlockPos(3608, 200, 3608), KEPT = BROKEN.east(320), AREA = KEPT.south(320);
    // the upgrades, each on a pair of its own
    private static final BlockPos FAST = MOVE.east(8), REGULATE = MOVE.east(16), SIGNAL = MOVE.east(24), REDSTONE = MOVE.east(32), GUSH = POUR.east(8);
    private static ServerLevel level;
    private static String failed;
    private static int ticks, waited;
    private static boolean chunks, looked;

    private interface Check { String run() throws Throwable; }

    private static void step(String name, Check c) {
        String r;
        try { r = c.run(); } catch (Throwable e) { LegacyBridgeMod.LOG.error("SMOKE chickenbones: {} failed", name, e); r = e.toString(); }
        if (r != null) { RESULT.put(name + "Failed", r); if (failed == null) failed = name; }
    }

    private static Block block(String ns, String path) { return BuiltInRegistries.BLOCK.getOptional(Identifier.fromNamespaceAndPath(ns, path)).orElse(null); }
    private static ItemStack stack(String ns, String path, int meta) { return LegacyStacks.toModern(LegacySmokeWireless.legacy(ns, path, meta)); }

    /** A translocator on each of the two blocks beside that spot, the western one sending. */
    private static String translocators(BlockPos p, int meta) throws ReflectiveOperationException {
        Object a = LegacySmokeWireless.use(level, stack("translocators", "translocator_part", meta), p.west(), Direction.EAST);
        Object b = LegacySmokeWireless.use(level, stack("translocators", "translocator_part", meta), p.east(), Direction.WEST);
        Object parts = LegacySmokeWireless.parts(level, p);
        if (parts == null || (int) LegacySmokeTools.call(parts, "size") != 2) return "placing gave " + a + ", " + b + " and left " + parts;
        for (int i = 0; i < 2; i++) {
            Object part = LegacySmokeTools.call(parts, "apply", i);
            if (part.getClass().getField("side").getByte(part) == 5) part.getClass().getField("invert_redstone").setBoolean(part, false); // both send when placed: an empty hand on the pin turns one round
        }
        return null;
    }

    /** The translocator on that side (4 west, 5 east) of the cell. */
    private static Object part(BlockPos cell, int side) throws ReflectiveOperationException {
        Object parts = LegacySmokeWireless.parts(level, cell);
        for (int i = 0; parts != null && i < (int) LegacySmokeTools.call(parts, "size"); i++) {
            Object part = LegacySmokeTools.call(parts, "apply", i);
            if (part.getClass().getField("side").getByte(part) == side) return part;
        }
        return null;
    }
    private static String upgraded(BlockPos cell, int side, String flag) throws ReflectiveOperationException {
        Object part = part(cell, side);
        return part == null ? "no part" : String.valueOf(part.getClass().getField(flag).getBoolean(part));
    }
    /** A player south of the cell right-clicks the plate on its west (or east) side. */
    private static void click(BlockPos cell, boolean east, ItemStack held) { click(cell, east, held, false); }
    private static void click(BlockPos cell, boolean east, ItemStack held, boolean sneaking) {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0f18"), "[LegacyBridgeT]"));
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        fake.setPos(cell.getX() + 0.5, cell.getY(), cell.getZ() + 2.5);
        fake.setShiftKeyDown(sneaking);
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
        var at = new net.minecraft.world.phys.Vec3(cell.getX() + (east ? 0.95 : 0.05), cell.getY() + 0.3, cell.getZ() + 0.6);
        fake.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, at);
        fake.gameMode.useItemOn(fake, level, fake.getMainHandItem(), net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(at, net.minecraft.core.Direction.SOUTH, cell, false));
        fake.setShiftKeyDown(false);
    }

    private static int dirt(BlockPos p) { return level.getBlockEntity(p) instanceof ChestBlockEntity c ? c.countItem(Items.DIRT) : -1; }
    private static legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler tank(BlockPos p) {
        return (legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler) LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()))
                .getCapability(legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
    }
    private static void placeTank(BlockPos p, Block tank) {
        LegacyWorlds.get(level).func_175656_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()), ((LegacyBridgeBlock) tank).legacy().func_176223_P());
    }
    private static int water(BlockPos p) { var f = tank(p).drain(Integer.MAX_VALUE, false); return f == null ? 0 : f.amount; }

    private static String loader(BlockPos p, int meta) { return loader(p, meta, null); }
    /** @param by who places it and so owns it; null: a player of no one's */
    private static String loader(BlockPos p, int meta, net.minecraft.server.level.ServerPlayer by) {
        level.setBlockAndUpdate(p.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
        var item = stack("chickenchunks", "chunk_loader", meta);
        Object r = by == null ? LegacySmokeWireless.use(level, item, p.below(), Direction.UP) : LegacySmokeWireless.use(by, item, p.below(), Direction.UP);
        return level.getBlockState(p).is(block("chickenchunks", "chunk_loader")) ? null : "using the item gave " + r + " and left " + level.getBlockState(p);
    }

    static void run(ServerLevel l) {
        chunks = block("chickenchunks", "chunk_loader") != null;
        if (!chunks && BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("translocators", "translocator_part")).isEmpty()) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: Translocators and ChickenChunks not loaded"); return; }
        level = l;
        for (var p : new BlockPos[] {MOVE, FAST, REGULATE, SIGNAL, REDSTONE}) force(p, true);
        if (chunks) force(BROKEN, true); // KEPT waits: the last run's loader must hold it alone
    }
    private static void force(BlockPos p, boolean on) { for (int cx = (p.getX() - 4) >> 4; cx <= (p.getX() + 4) >> 4; cx++) for (int cz = (p.getZ() - 4) >> 4; cz <= (p.getZ() + 4) >> 4; cz++) level.setChunkForced(cx, cz, on); }

    /** Every chunk the mod's loaders hold at KEPT and AREA runs. */
    private static boolean heldRun() {
        for (var c : legacybridge.v1122.net.minecraftforge.common.ForgeChunkManager.getPersistentChunksFor(LegacyWorlds.get(level)).keySet()) {
            var at = (legacybridge.v1122.net.minecraft.util.math.ChunkPos) c;
            for (var p : new BlockPos[] {KEPT, AREA})
                if (Math.abs(at.field_77276_a - (p.getX() >> 4)) <= 8 && Math.abs(at.field_77275_b - (p.getZ() >> 4)) <= 8 && !level.isPositionEntityTicking(new BlockPos(at.field_77276_a * 16 + 8, p.getY(), at.field_77275_b * 16 + 8))) return false;
        }
        return true;
    }

    static void tick() {
        if (level == null) return;
        // the mod wakes its loaders on the first world tick; their chunks then wait their turn behind the other sections' (on a busy machine well over two seconds)
        if (chunks && !looked && (++waited == 1200 || waited >= 40 && heldRun())) {
            looked = true;
            RESULT.put("restartWait", waited + " ticks");
            step("restart", () -> { // nothing but the mod asks for this chunk
                boolean held = level.isPositionEntityTicking(KEPT) && !legacybridge.v1122.net.minecraftforge.common.ForgeChunkManager.getPersistentChunksFor(LegacyWorlds.get(level)).get(new legacybridge.v1122.net.minecraft.util.math.ChunkPos(KEPT.getX() >> 4, KEPT.getZ() >> 4)).isEmpty();
                boolean there = level.getBlockState(KEPT).is(block("chickenchunks", "chunk_loader"));
                RESULT.put("restart", there ? "loader " + (held ? "holds its chunk again" : "forgotten") : "first run in this world");
                return there && !held ? "the last run's loader did not hold its chunk" : null;
            });
            step("restartArea", () -> { // after a restart every chunk a loader covers runs, with nobody near; asked before anything else loads them
                var held = new java.util.ArrayList<String>();
                var stopped = new java.util.ArrayList<String>();
                for (var c : legacybridge.v1122.net.minecraftforge.common.ForgeChunkManager.getPersistentChunksFor(LegacyWorlds.get(level)).keySet()) {
                    var at = (legacybridge.v1122.net.minecraft.util.math.ChunkPos) c;
                    if (Math.abs(at.field_77276_a - (AREA.getX() >> 4)) > 8 || Math.abs(at.field_77275_b - (AREA.getZ() >> 4)) > 8) continue;
                    held.add(at.field_77276_a + "," + at.field_77275_b);
                    if (!level.isPositionEntityTicking(new BlockPos(at.field_77276_a * 16 + 8, AREA.getY(), at.field_77275_b * 16 + 8))) stopped.add(at.field_77276_a + "," + at.field_77275_b);
                }
                boolean there = level.getBlockState(AREA).is(block("chickenchunks", "chunk_loader"));
                RESULT.put("restartArea", there ? held.size() + " chunks held, not running: " + stopped : "first run in this world");
                return there && (held.size() < 2 || !stopped.isEmpty()) ? "after a restart the loader holds " + held + ", of which " + stopped + " do not run" : null;
            });
            force(KEPT, true);
            force(AREA, true);
        }
        if (ticks == 0 && !((!chunks || looked) && level.isPositionEntityTicking(MOVE) && level.isPositionEntityTicking(POUR) && (!chunks || level.isPositionEntityTicking(KEPT) && level.isPositionEntityTicking(BROKEN) && level.isPositionEntityTicking(AREA)))) return;
        if (ticks == 0) {
            for (var p : BlockPos.betweenClosed(MOVE.offset(-2, 0, -1), POUR.offset(2, 1, 1))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16);
            step("items", () -> {
                level.setBlockAndUpdate(MOVE.west(), Blocks.CHEST.defaultBlockState());
                level.setBlockAndUpdate(MOVE.east(), Blocks.CHEST.defaultBlockState());
                ((ChestBlockEntity) level.getBlockEntity(MOVE.west())).setItem(3, new ItemStack(Items.DIRT, 5));
                return translocators(MOVE, 0);
            });
            step("upgradeSetup", () -> {
                for (var p : new BlockPos[] {FAST, REGULATE, SIGNAL, REDSTONE}) {
                    for (var at : new BlockPos[] {p.west(), p.east()}) {
                        if (level.getBlockEntity(at) instanceof ChestBlockEntity old) old.clearContent(); // the last run's: don't litter
                        level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
                    }
                    level.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    level.setBlockAndUpdate(p.above(), Blocks.AIR.defaultBlockState());
                    level.setBlockAndUpdate(p.west(), Blocks.CHEST.defaultBlockState());
                    level.setBlockAndUpdate(p.east(), Blocks.CHEST.defaultBlockState());
                    ((ChestBlockEntity) level.getBlockEntity(p.west())).setItem(0, new ItemStack(Items.DIRT, 64));
                }
                String r = null;
                for (var p : new BlockPos[] {FAST, REGULATE, SIGNAL, REDSTONE}) { String placed = translocators(p, 0); if (placed != null) r = placed; }
                if (r != null) return r;
                click(FAST, false, new ItemStack(Items.GLOWSTONE_DUST));
                var filter = new ItemStack(Items.DIRT, 3);
                Object receiver = part(REGULATE, 5);
                ((legacybridge.v1122.net.minecraft.item.ItemStack[]) receiver.getClass().getField("filters").get(receiver))[0] = LegacyStacks.toLegacy(filter); // set as its window does (multiplayer)
                click(REGULATE, true, new ItemStack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("translocators", "diamond_nugget")))); // the mod's default regulate item
                click(SIGNAL, false, new ItemStack(Items.IRON_INGOT));
                click(REDSTONE, false, new ItemStack(Items.REDSTONE));
                level.setBlockAndUpdate(REDSTONE.above(), Blocks.REDSTONE_BLOCK.defaultBlockState()); // same tick: the upgrade keeps the state it was put on in, so give the signal after
                String got = upgraded(FAST, 4, "fast") + " " + upgraded(REGULATE, 5, "regulate") + " " + upgraded(SIGNAL, 4, "signal") + " " + upgraded(REDSTONE, 4, "redstone");
                RESULT.put("upgrades", got);
                return got.equals("true true true true") ? null : "an upgrade did not go on: " + got;
            });
            var tank = block("buildcraftfactory", "tank");
            if (tank != null) step("fluid", () -> {
                placeTank(POUR.west(), tank);
                placeTank(POUR.east(), tank);
                tank(POUR.west()).fill(new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.WATER, 4000), true);
                placeTank(GUSH.west(), tank);
                placeTank(GUSH.east(), tank);
                tank(GUSH.west()).fill(new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.WATER, 16000), true);
                String gush = translocators(GUSH, 1);
                if (gush != null) return gush;
                click(GUSH, false, new ItemStack(Items.GLOWSTONE_DUST));
                return translocators(POUR, 1);
            });
            else RESULT.put("fluidNote", "no BuildCraft tank here");
            if (chunks) {
                step("spotLoader", () -> loader(KEPT, 1));
                step("loader", () -> loader(BROKEN, 0));
                if (!level.getBlockState(AREA).is(block("chickenchunks", "chunk_loader"))) step("areaLoader", () -> loader(AREA, 0)); // kept for the next start
                force(AREA, false);
                force(KEPT, false);
                force(BROKEN, false);
            }
        }
        if (ticks == 10 && block("buildcraftfactory", "tank") != null) step("fastFluid", () -> { // 1000 mB a tick against 100
            int there = water(GUSH.east());
            RESULT.put("fastFluid", there + " mB after 10 ticks");
            return there > 2000 ? null : "a fast fluid translocator is no faster: " + there;
        });
        if (ticks == 30) {
            step("fast", () -> { RESULT.put("fast", dirt(FAST.east()) + " of 64 moved in 30 ticks, a plain one is slower"); return dirt(FAST.east()) == 64 ? null : "not all moved: " + dirt(FAST.east()); });
            step("redstoneOn", () -> { RESULT.put("redstoneOn", dirt(REDSTONE.east()) + " moved while powered"); return dirt(REDSTONE.east()) == 0 ? null : "it sends while its signal says stop"; });
            step("signalRoom", () -> { int p = level.getDirectSignalTo(SIGNAL.west()); RESULT.put("signalRoom", "while the other end has room, power " + p); return p == 0 ? null : "the signal is on with room left"; });
            step("strip", () -> {
                click(FAST, false, ItemStack.EMPTY, true);
                String fast = upgraded(FAST, 4, "fast");
                RESULT.put("strip", "fast after a sneaking empty hand: " + fast);
                return fast.equals("false") ? null : "the upgrade stays";
            });
            level.setBlockAndUpdate(REDSTONE.above(), Blocks.AIR.defaultBlockState());
            var full = (ChestBlockEntity) level.getBlockEntity(SIGNAL.east());
            for (int i = 0; i < full.getContainerSize(); i++) full.setItem(i, new ItemStack(Items.STONE, 64));
        }
        if (ticks == 40) step("signalFull", () -> { int p = level.getDirectSignalTo(SIGNAL.west()); RESULT.put("signalFull", "with the other end full, power " + p); return p > 0 ? null : "no redstone signal"; });
        if (ticks == 150) {
            step("redstoneOff", () -> { RESULT.put("redstoneOff", dirt(REDSTONE.east()) + " moved once unpowered"); return dirt(REDSTONE.east()) > 0 ? null : "it sends nothing without the signal"; });
            step("regulate", () -> { RESULT.put("regulate", dirt(REGULATE.east()) + " dirt where the filter says 3"); return dirt(REGULATE.east()) == 3 ? null : "not regulated: " + dirt(REGULATE.east()); });
        }
        if (chunks && ticks == 200) {
            step("held", () -> {
                String at = "spot loader's chunk " + level.isPositionEntityTicking(KEPT) + ", loader's " + level.isPositionEntityTicking(BROKEN);
                RESULT.put("held", at);
                return at.contains("false") ? "a loader's chunk stopped: " + at : null;
            });
            level.setBlockAndUpdate(BROKEN, Blocks.AIR.defaultBlockState());
        }
        ticks++;
    }

    static void finish() {
        if (level == null) { RESULT.putIfAbsent("status", "ok"); return; }
        if (ticks <= 400) { RESULT.put("status", "failed: the test did not finish in time (" + ticks + " ticks)"); return; }
        step("moved", () -> {
            RESULT.put("moved", dirt(MOVE.west()) + " dirt left, " + dirt(MOVE.east()) + " arrived");
            return dirt(MOVE.east()) == 5 && dirt(MOVE.west()) == 0 ? null : RESULT.get("moved");
        });
        if (block("buildcraftfactory", "tank") != null) step("poured", () -> {
            RESULT.put("poured", water(POUR.west()) + " mB left, " + water(POUR.east()) + " mB arrived");
            return water(POUR.east()) == 4000 && water(POUR.west()) == 0 ? null : RESULT.get("poured");
        });
        if (chunks) step("letGo", () -> level.isPositionEntityTicking(BROKEN) ? "the broken loader's chunk still runs" : null);
        RESULT.put("status", failed == null ? "ok" : "failed: " + failed);
    }

    // ---- showcase (-PshowcaseBones=true): SHOTS=6
    private static BlockPos showAt;

    static void showcaseGround(net.minecraft.server.level.ServerPlayer sp) {
        level = (ServerLevel) sp.level();
        showAt = sp.blockPosition().offset(-30, 40, -30); // in the open: light
        for (int dx = -9; dx <= 9; dx++) for (int dz = -7; dz <= 7; dz++) for (int dy = -1; dy <= 4; dy++)
            level.setBlock(showAt.offset(dx, dy, dz), (dy < 0 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 3);
    }

    static void showcaseScene(net.minecraft.server.level.ServerPlayer sp) {
        try {
            var items = showAt.offset(-5, 0, 0);
            level.setBlockAndUpdate(items.west(), Blocks.CHEST.defaultBlockState());
            level.setBlockAndUpdate(items.east(), Blocks.CHEST.defaultBlockState());
            for (int i = 0; i < 27; i++) ((ChestBlockEntity) level.getBlockEntity(items.west())).setItem(i, new ItemStack(Items.GOLD_INGOT, 64)); // still moving when the picture is taken
            String r = translocators(items, 0);
            var tank = block("buildcraftfactory", "tank");
            var pour = showAt.offset(-1, 0, 0);
            if (tank != null) {
                placeTank(pour.west(), tank);
                placeTank(pour.east(), tank);
                tank(pour.west()).fill(new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.LAVA, 16000), true);
                r += ", " + translocators(pour, 1);
            }
            r += ", " + loader(showAt.offset(3, 0, 0), 0, sp) + ", " + loader(showAt.offset(6, 0, 0), 1, sp);
            level.setBlockAndUpdate(showAt.offset(1, 0, 3), block("translocators", "craftinggrid").defaultBlockState());
            LegacyBridgeMod.LOG.info("showcase: chickenbones scene {}", r);
            int n = 0;
            for (var id : BuiltInRegistries.ITEM.keySet()) if (id.getNamespace().equals("translocators") || id.getNamespace().equals("chickenchunks")) for (int meta = 0; meta < 2; meta++) {
                var it = new net.minecraft.world.entity.item.ItemEntity(level, showAt.getX() - 6.5 + n++ * 1.1, showAt.getY(), showAt.getZ() + 3.5, stack(id.getNamespace(), id.getPath(), meta), 0, 0, 0);
                it.setNeverPickUp();
                level.addFreshEntity(it);
            }
            sp.getAbilities().flying = true;
            sp.onUpdateAbilities();
            sp.connection.teleport(showAt.getX() + 0.5, showAt.getY() + 2.5, showAt.getZ() + 6.9, 180F, 25F);
        } catch (Throwable t) { LegacyBridgeMod.LOG.error("showcase: chickenbones scene failed", t); }
    }

    /** A close-up of the translocators, then in front of one, the loader and the crafting grid (planks in hand). */
    static void showcaseTurn(net.minecraft.server.level.ServerPlayer sp, int which) {
        if (which == 0) { sp.connection.teleport(showAt.getX() - 2.5, showAt.getY() + 1.2, showAt.getZ() + 3, 180F, 35F); return; }
        var at = net.minecraft.world.phys.Vec3.atBottomCenterOf(showAt).add(which == 1 ? new net.minecraft.world.phys.Vec3(-5.4, 0.35, 0.2) : which == 2 ? new net.minecraft.world.phys.Vec3(3, 0.4, 0.4) : new net.minecraft.world.phys.Vec3(1, 0.02, 3));
        sp.connection.teleport(at.x, showAt.getY(), at.z + 2.2, 180F, 30F);
        sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, which == 3 ? new ItemStack(Items.OAK_PLANKS, 8) : ItemStack.EMPTY);
        sp.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, at);
    }
}
