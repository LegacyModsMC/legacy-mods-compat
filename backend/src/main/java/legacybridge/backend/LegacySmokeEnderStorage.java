package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;

/**
 * EnderStorage 2.4.6.137 (needs CodeChickenLib), through its own code: names and textures; the ender chest, ender tank
 * and ender pouch recipes (the mod's own recipe factories) reach the game and craft; ender chests placed from an item
 * carrying a colour frequency share one inventory by frequency and a different frequency does not; the frequency and
 * the contents survive the mod's own save and a manager reload; ender tanks share fluid by frequency; the pouch opens the
 * storage of its frequency (= the chest's); breaking a chest drops it with its frequency and keeps the contents.
 * Skipped (ok) without EnderStorage. Fresh positions each run (the smoke world is kept).
 */
final class LegacySmokeEnderStorage {
    private LegacySmokeEnderStorage() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final String NS = "enderstorage";
    private static final List<String> failed = new ArrayList<>();
    private static ServerLevel level;
    private static ClassLoader cl;

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath(NS, path); }

    static void run(ServerLevel l) {
        if (BuiltInRegistries.ITEM.getOptional(id("ender_pouch")).isEmpty()) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: EnderStorage not loaded"); return; }
        level = l;
        cl = ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("ender_storage"))).legacy().getClass().getClassLoader();
        step("names", LegacySmokeEnderStorage::names);
        step("recipes", LegacySmokeEnderStorage::recipes);
        step("storage", LegacySmokeEnderStorage::storage);
    }

    private interface Check { void run() throws Throwable; }

    private static void step(String name, Check c) {
        try { c.run(); }
        catch (Throwable t) {
            Throwable e = t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
            RESULT.put(name + "Error", e.toString());
            LegacyBridgeMod.LOG.error("SMOKE enderstorage: {} failed", name, e);
            failed.add(name);
        }
    }

    // ---- reflection on the mod's classes (they are relocated, so only names are known here)

    private static Object callStatic(String cls, String name, Object... args) throws ReflectiveOperationException { return call(Class.forName(cls, true, cl), name, args); }

    private static legacybridge.v1122.net.minecraft.item.ItemStack legacy(ItemStack s) { return LegacyStacks.toLegacy(s); }

    private static Object frequency(String l, String m, String r) throws ReflectiveOperationException {
        return callStatic("codechicken.enderstorage.api.Frequency", "fromString", l, m, r);
    }

    // ---- names and textures

    private static void names() {
        var entries = LegacyContent.jarEntries().values().stream().flatMap(java.util.Set::stream).collect(java.util.stream.Collectors.toSet());
        Map<String, String> want = new LinkedHashMap<>();
        want.put("ender_storage@0", "Ender Chest"); want.put("ender_storage@1", "Ender Tank"); want.put("ender_pouch@0", "Ender Pouch");
        Map<String, String> got = new LinkedHashMap<>();
        for (var key : BuiltInRegistries.ITEM.keySet()) {
            if (!key.getNamespace().equals(NS)) continue;
            var item = BuiltInRegistries.ITEM.getValue(key);
            legacybridge.v1122.net.minecraft.item.Item lg = item instanceof LegacyBridgeItem i ? i.legacy() : item instanceof LegacyBridgeBlockItem b ? b.legacy() : null;
            if (lg == null) { got.put(key.getPath(), "not bridged"); continue; }
            for (var v : LegacyContent.variants(lg, NS, key.getPath())) got.put(key.getPath() + "@" + v.meta(), v.name());
        }
        RESULT.put("names", got.toString());
        boolean namesOk = true;
        for (var e : want.entrySet()) namesOk &= e.getValue().equals(got.get(e.getKey()));
        // every look is drawn from these (the mod has no block or item models: its tile and item renderers use them)
        List<String> missing = new ArrayList<>();
        for (String t : new String[]{"enderchest", "endertank", "enderpouch", "buttons", "items/pouch/closed", "items/pouch/open"})
            if (!entries.contains("assets/" + NS + "/textures/" + t + ".png")) missing.add(t);
        RESULT.put("texturesInJar", missing.isEmpty() ? "ok" : "missing " + missing);
        // its window title is vanilla 1.12's key, read through the legacy server I18n
        String title = legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a("tile.enderChest.name");
        RESULT.put("windowTitle", title);
        if (!"Ender Chest".equals(title)) failed.add("windowTitle");
        if (!namesOk) failed.add("names");
        if (!missing.isEmpty()) failed.add("textures");
    }

    // ---- recipes

    private static void recipes() {
        Map<String, String> out = new LinkedHashMap<>();
        // the result of each recipe the mod's JSON registers (chest = meta 0, tank = meta 1, pouch)
        String[] want = {"enderstorage:ender_storage@0", "enderstorage:ender_storage@1", "enderstorage:ender_pouch@"};
        for (String w : want) {
            String got = "no recipe";
            for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues()) {
                if (!(o instanceof legacybridge.v1122.net.minecraft.item.crafting.IRecipe r)) continue;
                var res = r.func_77571_b();
                if (res == null || res.func_190926_b() || !LegacySmokeRecipes.stackName(LegacyStacks.toModern(res)).startsWith(w)) continue;
                try { got = LegacySmokeRecipes.craft(level, LegacySmokeRecipes.grid(r), null); }
                catch (RuntimeException | ReflectiveOperationException e) { got = "error " + e; }
                if (got.startsWith(w)) break;
            }
            out.put(w, got.startsWith(w) ? "ok" : got);
            if (!got.startsWith(w)) failed.add("recipe " + w);
        }
        RESULT.put("recipes", out.toString());
    }

    // ---- storage

    private static BlockPos at(int dx, int dz) { return new BlockPos(1200 + dx, level.getMaxY() - 8, 1200 + dz); }

    private static Object place(BlockPos pos, int meta, Object freq, net.minecraft.world.entity.player.Player player) throws ReflectiveOperationException {
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("ender_storage"));
        var legacyItem = (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy();
        var block = (LegacyBridgeBlock) item.getBlock();
        level.setBlock(pos, block.defaultBlockState().setValue(block.meta(), meta), 3);
        var stack = new legacybridge.v1122.net.minecraft.item.ItemStack(legacyItem, 1, meta);
        stack.func_77982_d(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
        call(freq, "writeToStack", stack); // as a crafted or picked-up chest carries it
        LegacyMachines.placeLegacy(level, pos, Direction.UP, legacyItem, stack, player);
        return LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()));
    }

    private static String freqOf(Object tile) throws ReflectiveOperationException { return String.valueOf(field(tile, "frequency")); }

    private static ItemStack diamonds(int n) { return new ItemStack(Items.DIAMOND, n); }

    private static String stackText(Object legacyStack) {
        var s = (legacybridge.v1122.net.minecraft.item.ItemStack) legacyStack;
        return s == null || s.func_190926_b() ? "empty" : LegacySmokeRecipes.stackName(LegacyStacks.toModern(s));
    }

    private static void storage() throws Throwable {
        var player = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e01"), "[LegacyBridgeEnder]"));
        level.setChunkForced(1200 >> 4, 1200 >> 4, true);
        level.getChunk(1200 >> 4, 1200 >> 4);
        for (var p : BlockPos.betweenClosed(at(-1, -1).below(), at(9, 9).above(2))) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        player.snapTo(at(0, 0).getX() + 0.5, at(0, 0).getY(), at(0, 0).getZ() + 4.5, 0, 0);
        // the storage of a run is keyed by colours: every run gets its own, because the saved ones persist in the smoke world
        String[] colours = {"red", "blue", "green", "yellow", "white", "black", "pink", "lime", "cyan", "orange", "purple", "gray"};
        int salt = (int) (System.currentTimeMillis() / 1000 % 1728), ia = salt % 12, ib = salt / 12 % 12, ic = salt / 144 % 12;
        // three frequencies that differ in the right-hand colour; the storages of earlier runs are emptied first
        Object fA = frequency(colours[ia], colours[ib], colours[ic]), fOther = frequency(colours[ia], colours[ib], colours[(ic + 1) % 12]), fluidFreq = frequency(colours[ia], colours[ib], colours[(ic + 2) % 12]);
        var storages = callStatic("codechicken.enderstorage.manager.EnderStorageManager", "instance", false);
        for (Object f : new Object[]{fA, fOther}) call(call(storages, "getStorage", f, "item"), "clearStorage");
        for (Object f : new Object[]{fluidFreq, fOther}) call(call(storages, "getStorage", f, "liquid"), "clearStorage");
        // chests
        Object chest1 = place(at(0, 0), 0, fA, player), chest2 = place(at(2, 0), 0, fA, player), chest3 = place(at(4, 0), 0, fOther, player);
        RESULT.put("chestFrequencies", freqOf(chest1) + " / " + freqOf(chest2) + " / " + freqOf(chest3));
        var inv1 = call(chest1, "getStorage"); var inv2 = call(chest2, "getStorage"); var inv3 = call(chest3, "getStorage");
        call(inv1, "func_70299_a", 3, legacy(diamonds(7)));
        String seen2 = stackText(call(inv2, "func_70301_a", 3)), seen3 = stackText(call(inv3, "func_70301_a", 3));
        boolean shared = seen2.equals("minecraft:diamond@0x7") && seen3.equals("empty") && inv1 == inv2 && inv1 != inv3;
        RESULT.put("chestShared", "same frequency sees " + seen2 + ", other frequency sees " + seen3 + (shared ? " (ok)" : " (WRONG)"));
        if (!shared) failed.add("chestShared");
        // the other chest writes, the first reads
        call(inv2, "func_70299_a", 4, legacy(new ItemStack(Items.GOLD_INGOT, 3)));
        String back = stackText(call(inv1, "func_70301_a", 4));
        RESULT.put("chestBothWays", back);
        if (!back.equals("minecraft:gold_ingot@0x3")) failed.add("chestBothWays");
        // the chest keeps its frequency in its tile NBT (the block's own save)
        var tag = (legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) call(chest1, "func_189515_b", new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
        RESULT.put("chestTileNbt", String.valueOf(tag));
        // placed again from that NBT: the same frequency
        Object reread = chest3.getClass().getConstructor().newInstance();
        call(reread, "func_145839_a", tag);
        boolean nbtOk = freqOf(reread).equals(freqOf(chest1));
        RESULT.put("chestFrequencyNbt", nbtOk ? "ok" : "WRONG " + freqOf(reread));
        if (!nbtOk) failed.add("chestFrequencyNbt");
        // the mod's own save, then a reload from disk: contents and the saved frequency are back
        var manager = callStatic("codechicken.enderstorage.manager.EnderStorageManager", "instance", false);
        call(manager, "save", true);
        callStatic("codechicken.enderstorage.manager.EnderStorageManager", "reloadManager", false);
        var reloaded = call(chest1, "getStorage");
        String after = stackText(call(reloaded, "func_70301_a", 3)) + " and " + stackText(call(reloaded, "func_70301_a", 4));
        boolean saved = reloaded != inv1 && after.equals("minecraft:diamond@0x7 and minecraft:gold_ingot@0x3");
        RESULT.put("saveAndReload", "new manager reads " + after + (saved ? " (ok)" : " (WRONG)"));
        if (!saved) failed.add("saveAndReload");
        // a save file over 2 MB: a mod's own files had no size limit in 1.12.2 (packets did)
        var big = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        for (int i = 0; i < 100; i++) big.func_74778_a("k" + i, "x".repeat(30000));
        var file = new java.io.ByteArrayOutputStream();
        legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools.func_74799_a(big, file);
        var readBack = legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools.func_74796_a(new java.io.ByteArrayInputStream(file.toByteArray()));
        if (!big.equals(readBack)) failed.add("bigSaveFile");
        // ender tanks
        Object tank1 = place(at(0, 4), 1, fluidFreq, player), tank2 = place(at(2, 4), 1, fluidFreq, player), tank3 = place(at(4, 4), 1, fOther, player);
        var water = new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.WATER, 3000);
        Object filled = call(call(tank1, "getStorage"), "fill", water, true);
        var inTank2 = (legacybridge.v1122.net.minecraftforge.fluids.FluidStack) call(call(tank2, "getStorage"), "getFluid");
        var inTank3 = (legacybridge.v1122.net.minecraftforge.fluids.FluidStack) call(call(tank3, "getStorage"), "getFluid");
        boolean tanks = Integer.valueOf(3000).equals(filled) && inTank2 != null && inTank2.amount == 3000 && (inTank3 == null || inTank3.amount == 0);
        RESULT.put("tankShared", "filled " + filled + ", same frequency holds " + (inTank2 == null ? null : inTank2.getFluid().getName() + " " + inTank2.amount) + ", other holds " + (inTank3 == null ? null : inTank3.amount) + (tanks ? " (ok)" : " (WRONG)"));
        if (!tanks) failed.add("tankShared");
        // drained again through the tile's fluid capability
        var drained = (legacybridge.v1122.net.minecraftforge.fluids.FluidStack) call(call(tank2, "getStorage"), "drain", 1000, true);
        var left = (legacybridge.v1122.net.minecraftforge.fluids.FluidStack) call(call(tank1, "getStorage"), "getFluid");
        boolean drainOk = drained != null && drained.amount == 1000 && left != null && left.amount == 2000;
        RESULT.put("tankDrain", "drained " + (drained == null ? null : drained.amount) + " from the second, the first has " + (left == null ? null : left.amount) + (drainOk ? " (ok)" : " (WRONG)"));
        if (!drainOk) failed.add("tankDrain");
        // pouch: its stack carries the frequency; right-click opens the same storage the chest shows
        var pouchItem = (LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(id("ender_pouch"));
        var pouch = new legacybridge.v1122.net.minecraft.item.ItemStack(pouchItem.legacy(), 1, 0);
        pouch.func_77982_d(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
        call(fA, "writeToStack", pouch);
        var fromPouch = callStatic("codechicken.enderstorage.api.Frequency", "readFromStack", pouch);
        var pouchStorage = call(callStatic("codechicken.enderstorage.manager.EnderStorageManager", "instance", false), "getStorage", fromPouch, "item");
        String pouchSees = stackText(call(pouchStorage, "func_70301_a", 3));
        var lp = LegacyMenus.player(player);
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, LegacyStacks.toModern(pouch));
        lp.field_71071_by.field_70462_a.set(0, pouch);
        var result = call(pouchItem.legacy(), "func_77659_a", LegacyWorlds.get(level), lp, legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
        int open = (Integer) call(pouchStorage, "openCount");
        boolean pouchOk = pouchSees.equals("minecraft:diamond@0x7") && open > 0 && lp.field_71070_bA != lp.field_71069_bz;
        RESULT.put("pouch", "frequency " + fromPouch + " sees " + pouchSees + "; right-click " + result + " opened its window: " + (lp.field_71070_bA != lp.field_71069_bz) + ", open count " + open + (pouchOk ? " (ok)" : " (WRONG)"));
        if (!pouchOk) failed.add("pouch");
        if (lp.field_71070_bA != lp.field_71069_bz) { lp.field_71070_bA.func_75134_a(lp); lp.field_71070_bA = lp.field_71069_bz; }
        // sneaking with the pouch on a chest copies the chest's frequency onto it
        var blank = new legacybridge.v1122.net.minecraft.item.ItemStack(pouchItem.legacy(), 1, 0);
        player.setShiftKeyDown(true);
        lp = LegacyMenus.player(player); // re-read: the legacy player copies the sneaking flag
        lp.field_71071_by.field_70462_a.set(0, blank);
        Object useFirst = call(pouchItem.legacy(), "onItemUseFirst", lp, LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(at(2, 0).getX(), at(2, 0).getY(), at(2, 0).getZ()),
                legacybridge.v1122.net.minecraft.util.EnumFacing.UP, 0.5F, 0.5F, 0.5F, legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
        player.setShiftKeyDown(false);
        String copied = String.valueOf(callStatic("codechicken.enderstorage.api.Frequency", "readFromStack", blank));
        boolean copyOk = copied.equals(freqOf(chest2));
        RESULT.put("pouchCopiesFrequency", "sneak-use " + useFirst + ", pouch now " + copied + (copyOk ? " (ok)" : " (WRONG: chest " + freqOf(chest2) + ")"));
        if (!copyOk) failed.add("pouchCopiesFrequency");
        // breaking it is checked in finish(): items only exist in a chunk that has ticked
        breakPlayer = player; breakFreq = freqOf(chest1); breakStorage = call(chest1, "getStorage");
    }

    private static net.minecraft.server.level.ServerPlayer breakPlayer;
    private static String breakFreq;
    private static Object breakStorage;

    /** A player mines a chest with a pickaxe: the item drops carrying the chest's frequency, and the shared contents stay (they live in the manager, not the block). */
    private static void breaking() throws Throwable {
        BlockPos pos = at(2, 0);
        breakPlayer.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        breakPlayer.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.DIAMOND_PICKAXE)); // its stone material drops only for a pickaxe, as in 1.12.2
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(6))) e.discard();
        boolean destroyed = breakPlayer.gameMode.destroyBlock(pos);
        String dropped = "none";
        boolean dropOk = false;
        for (var d : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(6))) {
            var st = d.getItem();
            if (!BuiltInRegistries.ITEM.getKey(st.getItem()).equals(id("ender_storage"))) continue;
            String f = String.valueOf(callStatic("codechicken.enderstorage.api.Frequency", "readFromStack", legacy(st)));
            dropped = LegacySmokeRecipes.stackName(st) + " carrying " + f;
            dropOk = f.equals(breakFreq);
        }
        String kept = stackText(call(breakStorage, "func_70301_a", 3));
        boolean broke = destroyed && dropOk && kept.equals("minecraft:diamond@0x7") && level.getBlockState(pos).isAir();
        RESULT.put("breakChest", "mined " + destroyed + ", dropped " + dropped + "; the shared storage still holds " + kept + (broke ? " (ok)" : " (WRONG)"));
        if (!broke) failed.add("breakChest");
    }

    /** The multiplayer test's chest: placed at pos with a fixed frequency and 7 diamonds in slot 3 (server side); returns the frequency as the server's tile prints it. */
    static String mpChest(ServerLevel l, BlockPos pos, net.minecraft.server.level.ServerPlayer sp) throws Throwable {
        level = l;
        cl = ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("ender_storage"))).legacy().getClass().getClassLoader();
        var tile = place(pos, 0, frequency("pink", "cyan", "lime"), sp);
        call(call(tile, "getStorage"), "func_70299_a", 3, legacy(diamonds(7)));
        return freqOf(tile);
    }

    /** What the mod's ray trace from this player's eyes finds at pos (its block activation needs a hit). */
    static String mpProbe(ServerLevel l, BlockPos pos, net.minecraft.server.level.ServerPlayer sp) throws Throwable {
        var lp = LegacyMenus.player(sp);
        var r = callStatic("codechicken.lib.raytracer.RayTracer", "retraceBlock", LegacyWorlds.get(l), lp, new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()));
        return "eye " + sp.getEyePosition() + " yaw " + sp.getYRot() + " pitch " + sp.getXRot() + " -> " + r;
    }

    /** The showcase client's scene: a chest and a tank (own frequencies) on a stone floor in front of the player, who holds a pouch of the chest's frequency. */
    static void showcase(ServerLevel l, net.minecraft.server.level.ServerPlayer sp) {
        try {
            level = l;
            cl = ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("ender_storage"))).legacy().getClass().getClassLoader();
            BlockPos base = new BlockPos(sp.blockPosition().getX(), Math.min(sp.blockPosition().getY() + 40, 250), sp.blockPosition().getZ() - 6);
            for (var p : BlockPos.betweenClosed(base.offset(-4, -1, -2), base.offset(4, 3, 6))) level.setBlock(p, p.getY() < base.getY() ? net.minecraft.world.level.block.Blocks.STONE.defaultBlockState() : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            sp.connection.teleport(base.getX() + 0.5, base.getY() + 1.6, base.getZ() + 3.3, 180F, 25F);
            sp.getAbilities().flying = true;
            sp.onUpdateAbilities();
            Object chestFreq = frequency("red", "blue", "yellow"), tankFreq = frequency("green", "white", "orange");
            place(base.offset(-1, 0, 0), 0, chestFreq, sp);
            // a viewer has the chest open: the server tile sees it, sends the block event, the client lid rises
            call(call(callStatic("codechicken.enderstorage.manager.EnderStorageManager", "instance", false), "getStorage", chestFreq, "item"), "openInventory");
            place(base.offset(1, 0, 0), 1, tankFreq, sp);
            var water = new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.WATER, 12000);
            call(call(callStatic("codechicken.enderstorage.manager.EnderStorageManager", "instance", false), "getStorage", tankFreq, "liquid"), "fill", water, true);
            var pouch = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(id("ender_pouch"))).legacy(), 1, 0);
            pouch.func_77982_d(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
            call(chestFreq, "writeToStack", pouch);
            sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, LegacyStacks.toModern(pouch));
        } catch (Throwable t) {
            LegacyBridgeMod.LOG.error("showcase: EnderStorage scene failed", t);
        }
    }

    static void finish() {
        if (level != null && breakPlayer != null) step("breakChest", LegacySmokeEnderStorage::breaking);
        RESULT.put("status", failed.isEmpty() ? "ok" : String.join("; ", failed));
        if (level != null) level.setChunkForced(1200 >> 4, 1200 >> 4, false);
    }
}
