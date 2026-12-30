package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;

/**
 * Logistics Pipes 0.10.4.49 through its own code: a player places a provider, a basic and a supplier pipe between two chests, a
 * request pipe with a third chest, a power junction and a BuildCraft pipe beside them. The junction gets power, the supplier is
 * told to keep 16 cobblestone in its chest, and dirt is asked for as the request window does. A second network is kept in the
 * smoke world: each run finds it as the last one saved it (a server restart) and it must still route. Skipped (ok) without the mod.
 */
final class LegacySmokeLogisticsPipes {
    private LegacySmokeLogisticsPipes() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final BlockPos BASE_XZ = new BlockPos(400, 0, 3400);
    private static ServerLevel level;
    private static BlockPos base;
    private static ServerPlayer player;
    private static int ticks = -1;
    private static String failed;
    private static boolean restarted;

    private interface Check { String run() throws Throwable; }

    private static void step(String name, Check c) {
        try {
            String r = c.run();
            if (r != null) { RESULT.put(name + "Failed", r); if (failed == null) failed = name; }
        } catch (Throwable e) {
            RESULT.put(name + "Error", e.toString());
            LegacyBridgeMod.LOG.error("SMOKE logisticspipes: {} failed", name, e);
            if (failed == null) failed = name;
        }
    }

    private static BlockPos at(int x, int z) { return base.offset(x, 0, z); }

    private static Item item(String ns, String path) { return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ns, path)); }

    static void run(ServerLevel l) {
        if (!BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("logisticspipes", "pipe_basic"))) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: Logistics Pipes not loaded"); return; }
        level = l;
        base = new BlockPos(BASE_XZ.getX(), l.getMaxY() - 40, BASE_XZ.getZ());
        for (BlockPos p : new BlockPos[] {base, kept()}) l.setChunkForced(p.getX() >> 4, p.getZ() >> 4, true);
    }

    // ---- the kept network: chest, provider, basic (takes gold), supplier and its chest; a crafting pipe and table, a request pipe and chest, a junction

    private static BlockPos kept() { return base.offset(0, 0, 16); }
    private static BlockPos k(int x, int z) { return kept().offset(x, 0, z); }

    private static void buildKept() throws Throwable {
        for (var p : BlockPos.betweenClosed(k(-1, -2), k(6, 4).above(2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (var p : BlockPos.betweenClosed(k(-1, -2), k(6, 4))) level.setBlockAndUpdate(p.below(), Blocks.STONE.defaultBlockState());
        for (BlockPos p : new BlockPos[] {k(0, 0), k(4, 0), k(2, 2)}) level.setBlock(p, Blocks.CHEST.defaultBlockState(), 3);
        place("logisticspipes", "pipe_provider", k(1, 0));
        place("logisticspipes", "pipe_basic", k(2, 0));
        place("logisticspipes", "pipe_supplier", k(3, 0));
        place("logisticspipes", "pipe_request", k(2, 1));
        place("logisticspipes", "power_junction", k(2, -1));
        place("logisticspipes", "pipe_crafting", k(1, 1));
        place("logisticspipes", "crafting_table", k(1, 2));
        stockKept();
    }

    private static void stockKept() {
        for (var p : new BlockPos[] {k(4, 0), k(2, 2)}) { chest(p).clearContent(); chest(p).setChanged(); } // the last run's deliveries: it has to route again
        chest(k(0, 0)).clearContent();
        chest(k(0, 0)).setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        chest(k(0, 0)).setItem(1, new ItemStack(Items.DIRT, 32));
        chest(k(0, 0)).setItem(2, new ItemStack(Items.OAK_LOG, 16));
    }

    /** Power, the supplier's order, the sink's filter and the crafting pipe's recipe, read from its table. */
    private static void configureKept() throws Throwable {
        call(tile(k(2, -1)), "addEnergy", 500000F);
        call(field(call(pipe(k(3, 0)), "getLogisticsModule"), "inventory"), "setInventorySlotContents", 0, identified(Items.COBBLESTONE, 16));
        call(call(call(pipe(k(2, 0)), "getLogisticsModule"), "getFilterInventory"), "setInventorySlotContents", 0, identified(Items.GOLD_INGOT, 1));
        Object table = tile(k(1, 2));
        call(field(table, "matrix"), "setInventorySlotContents", 0, identified(Items.OAK_LOG, 1));
        call(table, "cacheRecipe");
        call(call(pipe(k(1, 1)), "getLogisticsModule"), "importFromCraftingTable", LegacyMenus.player(player));
    }

    private static String saved(BlockPos p) { return level.getBlockEntity(p).saveWithFullMetadata(level.registryAccess()).toString(); }

    /** The player clicks the floor under the spot with the item. */
    private static void place(String ns, String path, BlockPos p) { place(item(ns, path), p); }

    private static void place(Item what, BlockPos p) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(what));
        player.snapTo(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 0F, 90F);
        var floor = p.below();
        player.gameMode.useItemOn(player, level, player.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false));
        if (level.getBlockState(p).isAir()) throw new IllegalStateException(what + " was not placed");
    }

    private static boolean buildcraft() { return BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("buildcrafttransport", "waterproof")); }

    private static Object tile(BlockPos p) {
        return LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
    }

    private static Object pipe(BlockPos p) throws ReflectiveOperationException { return field(tile(p), "pipe"); }

    private static Object identified(Item what, int count) throws ReflectiveOperationException {
        var type = Class.forName("logisticspipes.utils.item.ItemIdentifier", true, tile(at(2, 0)).getClass().getClassLoader());
        return call(call(type, "get", LegacyStacks.toLegacy(new ItemStack(what))), "makeStack", count);
    }

    private static Container chest(BlockPos p) { return (Container) level.getBlockEntity(p); }

    private static int held(BlockPos p, Item what) {
        int n = 0;
        var c = chest(p);
        for (int i = 0; i < c.getContainerSize(); i++) if (c.getItem(i).is(what)) n += c.getItem(i).getCount();
        return n;
    }

    private static void setup() {
        player = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0d09"), "[LegacyBridgeLP]"));
        for (var p : BlockPos.betweenClosed(at(-1, -2), at(6, 4).above(2))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (var p : BlockPos.betweenClosed(at(-1, -2), at(6, 4))) level.setBlockAndUpdate(p.below(), Blocks.STONE.defaultBlockState());
        for (BlockPos p : new BlockPos[] {at(0, 0), at(4, 0), at(2, 2)}) level.setBlock(p, Blocks.CHEST.defaultBlockState(), 3);
        chest(at(0, 0)).setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        chest(at(0, 0)).setItem(1, new ItemStack(Items.DIRT, 32));
        place("logisticspipes", "pipe_provider", at(1, 0));
        place("logisticspipes", "pipe_basic", at(2, 0));
        place("logisticspipes", "pipe_supplier", at(3, 0));
        place("logisticspipes", "pipe_request", at(2, 1));
        place("logisticspipes", "power_junction", at(2, -1));
        if (buildcraft()) step("placeBuildCraftPipe", () -> {
            var type = Class.forName("buildcraft.transport.BCTransportItems", true, tile(at(2, 0)).getClass().getClassLoader());
            place(LegacyRegistration.modernItem((legacybridge.v1122.net.minecraft.item.Item) field(type, "pipeItemStone")), at(1, -1));
            return null;
        });
    }

    static void tick() {
        if (level == null) return;
        if (ticks < 0) {
            if (!level.isPositionEntityTicking(base)) return;
            ticks = 0;
            step("place", () -> { setup(); return null; });
            restarted = !level.getBlockState(k(1, 0)).isAir() && !level.getBlockState(k(1, 2)).isAir();
            RESULT.put("keptFound", level.getBlockState(k(1, 0)).getBlock() + " " + level.getBlockEntity(k(1, 0)) + ", table " + level.getBlockState(k(1, 2)).getBlock() + " " + level.getBlockEntity(k(1, 2)));
            step("keptNetwork", () -> {
                if (restarted && tile(k(2, 1)) == null) return "the saved request pipe has no tile entity when asked for right after its chunk loads: " + (level.getBlockEntity(k(2, 1)) instanceof LegacyBridgeBlockEntity be ? be.state() : level.getBlockEntity(k(2, 1)) + " in " + level.getBlockState(k(2, 1)));
                if (restarted) stockKept(); else buildKept();
                RESULT.put("keptNetwork", restarted ? "saved by an earlier run" : "built now; checked from the next run");
                return null;
            });
            return;
        }
        if (ticks == 0 && !level.isPositionEntityTicking(kept())) return; // the kept network's own chunk may come later
        ticks++;
        if (failed != null) return;
        if (ticks == 40) step("configure", () -> {
            call(tile(at(2, -1)), "addEnergy", 500000F);
            call(field(call(pipe(at(3, 0)), "getLogisticsModule"), "inventory"), "setInventorySlotContents", 0, identified(Items.COBBLESTONE, 16));
            if (!restarted) configureKept();
            return null;
        });
        if (ticks == 100) step("keptOrder", () -> { // a network just built is checked too: the next run compares like with like
            var handler = Class.forName("logisticspipes.request.RequestHandler", true, tile(k(2, 1)).getClass().getClassLoader());
            call(handler, "request", LegacyMenus.player(player), identified(Items.DIRT, 5), pipe(k(2, 1)));
            call(handler, "request", LegacyMenus.player(player), identified(Items.OAK_PLANKS, 4), pipe(k(2, 1)));
            return null;
        });
        if (ticks == 300) step("request", () -> {
            var handler = Class.forName("logisticspipes.request.RequestHandler", true, tile(at(2, 0)).getClass().getClassLoader());
            call(handler, "request", LegacyMenus.player(player), identified(Items.DIRT, 5), pipe(at(2, 1)));
            return null;
        });
    }

    static void finish() {
        if (level == null) { RESULT.putIfAbsent("status", "ok"); return; }
        if (ticks < 0) { RESULT.put("status", "failed: the test area never loaded"); return; }
        if (failed == null && buildcraft()) step("buildcraftPipe", () -> { // the BuildCraft pipe is north of the provider
            boolean ours = ((boolean[]) field(tile(at(1, 0)), "pipeConnectionsBuffer"))[legacybridge.v1122.net.minecraft.util.EnumFacing.NORTH.ordinal()];
            Object theirs = call(call(tile(at(1, -1)), "getPipe"), "isConnected", legacybridge.v1122.net.minecraft.util.EnumFacing.SOUTH);
            RESULT.put("buildcraftPipe", "next to the provider pipe: Logistics side connected " + ours + ", BuildCraft side connected " + theirs);
            return null;
        });
        if (failed == null) {
            step("supplier", () -> {
                int got = held(at(4, 0), Items.COBBLESTONE);
                RESULT.put("supplier", "the supplier's chest has " + got + " cobblestone of the 16 it keeps; the provider's chest " + held(at(0, 0), Items.COBBLESTONE) + " of 64");
                return got == 16 ? null : "expected 16";
            });
            step("requested", () -> {
                int got = held(at(2, 2), Items.DIRT);
                RESULT.put("requested", "5 dirt asked for at the request pipe: its chest has " + got);
                return got == 5 ? null : "expected 5";
            });
        }
        if (failed == null) step("stackLimits", () -> { // each item's own, as its mod says: the disk answers through the old getItemStackLimit()
            int disk = new ItemStack(item("logisticspipes", "disk")).getMaxStackSize(), pipe = new ItemStack(item("logisticspipes", "pipe_basic")).getMaxStackSize();
            RESULT.put("stackLimits", "a disk " + disk + ", a pipe " + pipe);
            return disk == 1 && pipe == 64 ? null : "expected 1 and 64";
        });
        if (failed == null) step("keptRoutes", () -> {
            int cobble = held(k(4, 0), Items.COBBLESTONE), dirt = held(k(2, 2), Items.DIRT), planks = held(k(2, 2), Items.OAK_PLANKS);
            boolean filter = saved(k(2, 0)).contains("minecraft:gold_ingot");
            RESULT.put("keptRoutes", (restarted ? "after a restart: " : "as built: ") + "supplier's chest " + cobble + " cobblestone, request chest " + dirt + " dirt and " + planks + " planks, gold filter " + filter
                    + (cobble == 16 && dirt == 5 && planks == 4 && filter ? "" : "; sink " + saved(k(2, 0)) + " ; supplier " + saved(k(3, 0)) + " ; crafter " + saved(k(1, 1)) + " ; junction " + saved(k(2, -1))));
            return cobble == 16 && dirt == 5 && planks == 4 && filter ? null : "expected 16, 5, 4 and the filter";
        });
        if (failed != null) level.destroyBlock(k(1, 0), false); // built afresh next time
        RESULT.put("status", failed == null ? "ok" : "failed: " + failed);
    }

    // ---- showcase (-PshowcaseLogisticsPipes=true -PlegacyDir=build/set-lp): SHOTS=9 WAIT=260

    static void showcaseScene(ServerPlayer sp) {
        try {
            level = (ServerLevel) sp.level();
            base = sp.blockPosition().offset(-3, 30, -2);
            setup();
            sp.getAbilities().flying = true;
            sp.onUpdateAbilities();
            showcaseLook(sp, at(2, 1));
            call(tile(at(2, -1)), "addEnergy", 500000F);
            // its items in the hotbar, a pipe in hand, for the scene's picture
            int slot = 3;
            for (String id : new String[] {"pipe_basic", "pipe_provider", "pipe_request", "power_junction", "module_passive_supplier", "pipe_manager"}) sp.getInventory().setItem(slot++, new ItemStack(item("logisticspipes", id)));
            sp.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item("logisticspipes", "pipe_basic")));
        } catch (Throwable t) { LegacyBridgeMod.LOG.error("showcase: logistics pipes scene failed", t); }
    }

    /** The chest the player's own pipe goes next to: the client clicks its south face, then the pipe's top. */
    static BlockPos handChest() { return base == null ? null : at(5, 3); }

    /** Sets up one of the player's own right-clicks: 0 a supplier pipe in hand, 1 a wrench, 2 the same again (the window reopens). */
    static void showcaseByHand(ServerPlayer sp, int step) {
        try {
            sp.closeContainer();
            if (step == 0) {
                for (var p : BlockPos.betweenClosed(at(5, 3), at(5, 4))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                level.setBlock(at(5, 3), Blocks.CHEST.defaultBlockState(), 3);
                showcaseLook(sp, at(5, 3));
            }
            sp.setItemInHand(InteractionHand.MAIN_HAND, step == 0 ? new ItemStack(item("logisticspipes", "pipe_supplier")) : new ItemStack(item("buildcraftcore", "wrench")));
            sp.inventoryMenu.broadcastChanges();
        } catch (Throwable t) { LegacyBridgeMod.LOG.error("showcase: logistics pipes by hand failed", t); }
    }

    /** What the server has after the player's clicks: the pipes around the chest and what the open window holds. */
    static void showcaseByHandReport(ServerPlayer sp) {
        var pipes = new java.util.ArrayList<String>();
        for (var p : BlockPos.betweenClosed(at(4, 3), at(6, 5).above())) if (!level.getBlockState(p).isAir() && !p.equals(at(5, 3))) pipes.add(p.toShortString() + " " + level.getBlockState(p).getBlock().getName().getString());
        var held = new java.util.ArrayList<String>();
        for (var slot : sp.containerMenu.slots) if (slot.container != sp.getInventory() && slot.hasItem()) held.add(slot.index + " " + slot.getItem());
        LegacyBridgeMod.LOG.info("showcase: by hand: blocks next to the chest {}, server menu id {} holds {}", pipes, sp.containerMenu.containerId, held);
    }

    private static void showcaseLook(ServerPlayer sp, BlockPos p) { sp.connection.teleport(p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 2.5, 180F, 40F); }

    /** A real player right-clicks as in the game: 0 supplier and 3 provider pipe with a BuildCraft wrench, 1 request pipe and 2 junction with an empty hand. */
    static void showcaseWindow(ServerPlayer sp, int which) {
        try {
            BlockPos p = new BlockPos[] {at(3, 0), at(2, 1), at(2, -1), at(1, 0)}[which];
            sp.closeContainer();
            showcaseLook(sp, p);
            var held = which == 0 || which == 3 ? new ItemStack(item("buildcraftcore", "wrench")) : ItemStack.EMPTY;
            sp.setItemInHand(InteractionHand.MAIN_HAND, held);
            var result = sp.gameMode.useItemOn(sp, level, held, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false));
            LegacyBridgeMod.LOG.info("showcase: logistics window {} at {}: {} menu {}", which, p, result, sp.containerMenu.getClass().getSimpleName());
        } catch (Throwable t) { LegacyBridgeMod.LOG.error("showcase: logistics pipes window failed", t); }
    }
}
