package legacybridge.backend;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;

/**
 * Mystcraft through its own code: its blocks' tile entities are there, a linking book written in the overworld brings what
 * reads it back to that spot, and a descriptive book makes a new Age while the server runs and takes its reader there, with
 * ground from the mod's generator; the way home works too. The mod's own dropped-book mob stands in for the reader (no real player here).
 * Later the empty Ages must have unloaded and left memory, and the first comes back with what was put there. Skipped (ok) without Mystcraft.
 */
final class LegacySmokeMystcraft {
    private LegacySmokeMystcraft() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final int X = 1200, Z = 3400;
    /** The first Age, a gold block put where its reader arrived, and what each Age had in memory. */
    private static net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> first, recycled;
    private static BlockPos marker;
    private static final Map<java.lang.ref.WeakReference<Object>, String> AGES = new LinkedHashMap<>();

    private static void remember(ServerLevel age) {
        AGES.put(new java.lang.ref.WeakReference<>(age), age.dimension().identifier() + " level");
        AGES.put(new java.lang.ref.WeakReference<>(LegacyWorlds.get(age)), age.dimension().identifier() + " world");
    }

    static void finish(net.minecraft.server.MinecraftServer server) {
        if (!"ok".equals(RESULT.get("status")) || first == null) return;
        // the full run's server is behind: give the Ages the time a normal one has to let their chunks go
        for (int i = 0; i < 500; i++) {
            boolean chunks = false;
            for (var l : server.getAllLevels()) if (l.dimension().identifier().getPath().startsWith("mystcraft/") && l.getChunkSource().getLoadedChunksCount() > 0) {
                chunks = true;
                l.getChunkSource().tick(() -> true, false);
                while (l.getChunkSource().pollTask()) {}
            }
            if (!chunks) break;
            try { Thread.sleep(10); } catch (InterruptedException e) { return; }
        }
        LegacyDimensions.unloadEmpty(server);
        var loaded = server.levelKeys().stream().filter(k -> k.identifier().getPath().startsWith("mystcraft/")).map(k -> k.identifier().toString()).toList();
        for (int i = 0; i < 3; i++) System.gc();
        var held = AGES.entrySet().stream().filter(e -> e.getKey().get() != null).map(Map.Entry::getValue).toList();
        var again = server.getLevel(first); // as a player who logged out there joins
        var there = again == null ? null : again.getBlockState(marker);
        RESULT.put("unloaded", AGES.size() / 2 + " Ages visited, still loaded " + loaded + ", still in memory " + held + ", back again with " + there);
        if (!loaded.isEmpty()) RESULT.put("status", "empty Ages stay loaded");
        else if (!held.isEmpty()) RESULT.put("status", "unloaded Ages stay in memory");
        else if (there == null || !there.is(Blocks.GOLD_BLOCK)) RESULT.put("status", "an Age that unloaded didn't come back as it was");
        if (!"ok".equals(RESULT.get("status"))) return;
        // the mod recycles a dead Age's number by deleting its 1.12.2 folder: the next Age of that number must not have the old land
        var root = server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT);
        var region = root.resolve("dimensions/legacybridge/" + recycled.identifier().getPath() + "/region/r.0.0.mca");
        boolean had = java.nio.file.Files.exists(region);
        org.apache.commons.io.FileUtils.deleteQuietly(root.resolve("DIM_MYST" + recycled.identifier().getPath().substring("mystcraft/".length())).toFile());
        server.getLevel(recycled);
        boolean has = java.nio.file.Files.exists(region);
        RESULT.put("recycled", recycled.identifier() + ": land before " + had + ", after " + has);
        if (!had || has) RESULT.put("status", "a recycled Age keeps the old land");
    }

    static void run(ServerLevel level) {
        if (!legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("mystcraft")) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: Mystcraft not loaded"); return; }
        try {
            steps(level);
        } catch (Throwable e) {
            LegacyBridgeMod.LOG.error("SMOKE mystcraft failed", e);
            RESULT.put("status", e.toString());
        }
    }

    private static legacybridge.v1122.net.minecraft.item.Item item(String path) {
        return ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("mystcraft", path))).legacy();
    }

    private static void steps(ServerLevel level) throws Throwable {
        BlockPos at = new BlockPos(X, level.getMaxY() - 40, Z);
        level.setChunkForced(X >> 4, Z >> 4, true);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) for (int dy = -1; dy <= 3; dy++)
            level.setBlockAndUpdate(at.offset(dx, dy, dz), (dy < 0 ? Blocks.STONE : Blocks.AIR).defaultBlockState());

        var tiles = new ArrayList<String>();
        var machines = new java.util.HashMap<String, Object>();
        int i = 0;
        for (String name : new String[] {"writingdesk", "bookbinder", "inkmixer", "linkmodifier"}) {
            var block = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("mystcraft", "block" + name));
            if (block == Blocks.AIR) block = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("mystcraft", name));
            var p = at.offset(i++ - 2, 0, 2);
            // placed the mod's way: a modern-side placement only gets its tile entity a tick later
            var legacyBlock = ((LegacyBridgeBlock) block).legacy();
            LegacyWorlds.get(level).func_175656_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()), legacyBlock.func_176223_P());
            var tile = LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
            machines.put(name, tile);
            tiles.add(name + "=" + (tile == null ? "no tile (" + BuiltInRegistries.BLOCK.getKey(block) + ")" : tile.getClass().getSimpleName()));
        }
        RESULT.put("tiles", String.join(", ", tiles));
        if (RESULT.get("tiles").contains("no tile")) { RESULT.put("status", "a machine has no tile entity"); return; }

        var over = LegacyWorlds.get(level);
        var reader = newReader(over, at.getX() + 0.5, at.getY(), at.getZ() + 0.5);

        // the linking book: written here, read from the Age (the mod refuses a link within one dimension), so it brings its reader back to this spot
        var home = new ItemStack(item("linkbook"));
        call(home.func_77973_b(), "initialize", over, home, reader);
        reader.func_70012_b(at.getX() + 0.5, at.getY(), at.getZ() - 29.5, 0F, 0F);
        // the descriptive book from the binder: a link panel only, so the mod fills in the rest of the Age
        var cl = home.func_77973_b().getClass().getClassLoader();
        var page = Class.forName("com.xcompwiz.mystcraft.page.Page", true, cl);
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0f16"), "[LegacyBridgeMystcraft]"));
        fake.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        var player = LegacyMenus.player(fake);
        var paper = legacybridge.v1122.net.minecraft.init.Items.field_151121_aF;

        // ink mixer: with ink in its basin, paper comes out as a link panel
        var mixer = machines.get("inkmixer");
        call(mixer, "setHasInk", true);
        call(field(mixer, "inventory"), "setStackInSlot", 1, new ItemStack(paper));
        var panel = (ItemStack) call(mixer, "getCraftedItem");
        boolean isPanel = !panel.func_190926_b() && (Boolean) call(page, "isLinkPanel", panel);
        if (isPanel) call(mixer, "buildItem", panel, player);
        RESULT.put("inkMixer", isPanel ? "link panel made" : "got " + panel);

        // writing desk: ink and paper make a symbol page
        var desk = machines.get("writingdesk");
        var fluids = (java.util.Set<?>) field(Class.forName("com.xcompwiz.mystcraft.Mystcraft", true, cl), "validInks");
        var ink = legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.getFluid((String) fluids.iterator().next());
        call(desk, "setInk", new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(ink, 1000));
        call(field(desk, "inventoryStacks"), "setStackInSlot", 1, new ItemStack(paper));
        var symbols = (List<?>) call(Class.forName("com.xcompwiz.mystcraft.symbol.SymbolManager", true, cl), "getAgeSymbols");
        var symbol = call(symbols.get(0), "getRegistryName");
        call(desk, "writeSymbol", player, symbol);
        var written = (ItemStack) call(desk, "getTarget");
        var got = written.func_190926_b() ? null : call(page, "getSymbol", written);
        RESULT.put("writingDesk", symbol.equals(got) ? "wrote " + got + " (" + symbols.size() + " symbols)" : "got " + written + " " + got);

        // book binder: leather and the link panel become a descriptive book, which the mod titles and fills
        var binder = machines.get("bookbinder");
        call(field(binder, "inventory"), "setStackInSlot", 0, new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151116_aA));
        call(binder, "insertPage", (ItemStack) call(page, "createLinkPage"), 0);
        call(binder, "setBookTitle", "Smoke Age");
        var agebook = (ItemStack) call(binder, "getCraftedItem");
        if (agebook.func_190926_b()) { RESULT.put("status", "the book binder made nothing"); return; }
        call(binder, "buildItem", agebook, player);
        RESULT.put("bookBinder", agebook.func_77973_b().getClass().getSimpleName() + " " + (agebook.func_77942_o() ? "written" : "blank"));
        if (!isPanel || !symbol.equals(got) || !agebook.func_77942_o()) { RESULT.put("status", "a machine didn't do its work"); return; }
        var before = level.getServer().levelKeys();
        int had = before.size();
        var there = travel(agebook, reader, over);
        RESULT.put("descriptiveBook", where(there));
        RESULT.put("levels", had + " -> " + level.getServer().levelKeys().size());
        if (there == null || there.field_71093_bK == 0) { RESULT.put("status", "the descriptive book didn't take its reader to a new Age"); return; }
        var age = LegacyDimensions.level(there.field_71093_bK);
        if (age == null) { RESULT.put("status", "no level for Age " + there.field_71093_bK); return; }
        RESULT.put("age", age.dimension().identifier() + ", " + LegacyWorlds.get(age).field_73011_w.getClass().getSimpleName());
        var pos = BlockPos.containing(there.field_70165_t, there.field_70163_u, there.field_70161_v);
        int solid = 0, grass = 0;
        for (var p : BlockPos.betweenClosed(pos.getX() - 24, age.getMinY(), pos.getZ() - 24, pos.getX() + 24, age.getMaxY(), pos.getZ() + 24)) {
            var state = age.getBlockState(p);
            if (!state.isAir()) solid++;
            if (state.is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)) grass++;
        }
        RESULT.put("ageBlocks", solid + ", grass " + grass);
        if (solid == 0) { RESULT.put("status", "the Age is empty"); return; }
        first = age.dimension();
        marker = pos.above(8);
        age.setBlockAndUpdate(marker, Blocks.GOLD_BLOCK.defaultBlockState());
        remember(age);

        // the first reader's modern entity stayed behind with the old level: a new one reads the way home from the Age
        var inAge = LegacyWorlds.get(age);
        var again = travel(home, newReader(inAge, there.field_70165_t, there.field_70163_u, there.field_70161_v), inAge);
        RESULT.put("linkingBook", where(again));
        boolean home0 = again != null && again.field_71093_bK == 0 && Math.abs(again.field_70161_v - (at.getZ() + 0.5)) < 2;
        RESULT.put("status", home0 ? "ok" : "the linking book didn't bring its reader back from the Age to where it was written");
        if (again != null) again.func_70106_y();

        // K41: a written symbol is what the new Age is built from. The mod registers the dimension first and writes the pages after,
        // so a level made at registration would be built from an empty Age.
        call(field(binder, "inventory"), "setStackInSlot", 0, new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151116_aA));
        call(binder, "insertPage", (ItemStack) call(page, "createLinkPage"), 0);
        call(binder, "insertPage", (ItemStack) call(page, "createSymbolPage", new legacybridge.v1122.net.minecraft.util.ResourceLocation("mystcraft", "terrainvoid")), 1);
        call(binder, "setBookTitle", "Void Age");
        var voidBook = (ItemStack) call(binder, "getCraftedItem");
        call(binder, "buildItem", voidBook, player);
        var voidReader = travel(voidBook, newReader(over, at.getX() + 0.5, at.getY(), at.getZ() + 0.5), over);
        var data = Class.forName("com.xcompwiz.mystcraft.world.agedata.AgeData", true, cl)
                .getMethod("getAge", int.class, boolean.class).invoke(null, voidReader.field_71093_bK, false);
        var terrain = ((List<?>) field(data, "symbols")).stream().map(String::valueOf).filter(n -> n.startsWith("mystcraft:terrain")).toList();
        RESULT.put("voidAge", "dimension " + voidReader.field_71093_bK + ", terrain " + terrain);
        recycled = LegacyDimensions.level(voidReader.field_71093_bK).dimension();
        voidReader.func_70106_y();
        if (home0 && !terrain.equals(List.of("mystcraft:terrainvoid"))) RESULT.put("status", "the written void symbol is not what the new Age was built from: " + terrain);
        if (home0) generation(binder, player, over, at, page);
        level.setChunkForced(X >> 4, Z >> 4, false);
    }

    /** Symbols that put things in the ground: a flat Age with them against a plain flat one, and a library where the mod places one. */
    private static void generation(Object binder, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.facade.world.BridgedWorld over, BlockPos at, Class<?> page) throws Throwable {
        var plain = age(binder, player, over, at, page, "bioconnative", "modmat_water_0", "modmat_stone_0", "terrainflat");
        // the mod fills in what isn't written: a sea biome would put the ground at 0 (nothing for ores to be in), and the crystals would be ice, glass, quartz...
        var full = age(binder, player, over, at, page, "bioconnative", "modmat_water_0", "modmat_stone_0", "terrainflat", "denseores", "modmat_blockcrystal_0", "cryform", "obelisks", "dungeons");
        var spheres = age(binder, player, over, at, page, "terrainvoid", "termodspheres");
        var a = count(plain, 0, 0, 4);
        var b = count(full, 0, 0, 4);
        var c = count(spheres, 0, 0, 6);
        int crystals = b.getOrDefault("mystcraft:blockcrystal", 0), inSpheres = c.values().stream().mapToInt(Integer::intValue).sum();
        // kind by kind: the mod's dice can give either Age veins or lakes of one ore (redstone tendrils in the plain one, 30 Dec); the symbol about triples the shallow three (deep ones less)
        var ores = java.util.stream.Stream.of("coal", "iron", "gold").map(o -> "minecraft:" + o + "_ore").toList();
        long denser = ores.stream().filter(o -> b.getOrDefault(o, 0) > 2 * a.getOrDefault(o, 0)).count();
        RESULT.put("denseOres", denser + " of 3 kinds more than doubled: " + ores.stream().map(o -> o.substring(10) + " " + a.getOrDefault(o, 0) + " -> " + b.getOrDefault(o, 0)).collect(java.util.stream.Collectors.joining(", ")));
        // the mod rolls 1 in 15 a chunk: one run in 30 has none in an area this size, so look on (six areas: never by chance)
        for (int i = 1; crystals == 0 && i < 6; i++) crystals = count(full, i * 10, 0, 4).getOrDefault("mystcraft:blockcrystal", 0);
        RESULT.put("crystals", crystals + " crystal blocks");
        RESULT.put("fullAge", top(b));
        RESULT.put("fullAgeMarks", "obsidian " + b.getOrDefault("minecraft:obsidian", 0) + ", mossy cobblestone " + b.getOrDefault("minecraft:mossy_cobblestone", 0)
                + ", spawners " + b.getOrDefault("minecraft:spawner", 0));
        RESULT.put("spheres", inSpheres + " blocks in a void Age: " + top(c));
        String library = library(full);
        RESULT.put("library", library);
        if (denser < 2) RESULT.put("status", "dense ores added no ores");
        else if (crystals == 0) RESULT.put("status", "no crystal formations");
        else if (inSpheres < 100) RESULT.put("status", "no spheres");
        else if (!library.startsWith("lecterns")) RESULT.put("status", library);
    }

    private static ServerLevel age(Object binder, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.facade.world.BridgedWorld over, BlockPos at, Class<?> page, String... symbols) throws Throwable {
        call(field(binder, "inventory"), "setStackInSlot", 0, new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151116_aA));
        call(binder, "insertPage", (ItemStack) call(page, "createLinkPage"), 0);
        for (int i = 0; i < symbols.length; i++)
            call(binder, "insertPage", (ItemStack) call(page, "createSymbolPage", new legacybridge.v1122.net.minecraft.util.ResourceLocation("mystcraft", symbols[i])), i + 1);
        call(binder, "setBookTitle", "Smoke " + symbols[symbols.length - 1]);
        var book = (ItemStack) call(binder, "getCraftedItem");
        call(binder, "buildItem", book, player);
        var reader = travel(book, newReader(over, at.getX() + 0.5, at.getY(), at.getZ() + 0.5), over);
        var age = LegacyDimensions.level(reader.field_71093_bK);
        remember(age);
        reader.func_70106_y();
        return age;
    }

    /** The blocks of the chunks up to r - 1 from (cx, cz), by id, air left out; chunks are made with their neighbours so they are decorated. */
    private static Map<String, Integer> count(ServerLevel level, int cx, int cz, int r) {
        // decoration (the mod's populators and structures) is spread over ticks: run it now, before looking
        for (int x = cx - r + 1; x < cx + r; x++) for (int z = cz - r + 1; z < cz + r; z++) LegacyWorldGen.populateNow(level, new net.minecraft.world.level.ChunkPos(x, z));
        var out = new java.util.HashMap<String, Integer>();
        for (var p : BlockPos.betweenClosed((cx - r + 1) << 4, level.getMinY(), (cz - r + 1) << 4, (cx + r - 1 << 4) + 15, level.getMaxY(), (cz + r - 1 << 4) + 15)) {
            var state = level.getBlockState(p);
            if (!state.isAir()) out.merge(BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString(), 1, Integer::sum);
        }
        return out;
    }

    private static String top(Map<String, Integer> blocks) {
        return blocks.entrySet().stream().sorted((x, y) -> y.getValue() - x.getValue()).limit(14).map(e -> e.getKey().replace("minecraft:", "") + " " + e.getValue()).collect(java.util.stream.Collectors.joining(", "));
    }

    /** The mod's own scattered feature says where its libraries go: the nearest such chunk is made and looked at. */
    private static String library(ServerLevel age) throws Throwable {
        var cl = item("linkbook").getClass().getClassLoader();
        var type = Class.forName("com.xcompwiz.mystcraft.world.gen.structure.MapGenScatteredFeatureMyst", true, cl);
        var feature = (legacybridge.v1122.net.minecraft.world.gen.MapGenBase) type.getConstructor().newInstance();
        feature.field_75039_c = LegacyWorlds.get(age);
        var can = type.getDeclaredMethod("func_75047_a", int.class, int.class);
        can.setAccessible(true);
        for (int ring = 6; ring < 80; ring++)
            for (int x = -ring; x <= ring; x++) for (int z = -ring; z <= ring; z++) {
                if (Math.max(Math.abs(x), Math.abs(z)) != ring || !(Boolean) can.invoke(feature, x, z)) continue;
                var blocks = count(age, x, z, 3);
                int lecterns = blocks.getOrDefault("mystcraft:blocklectern", 0), chests = blocks.getOrDefault("minecraft:chest", 0);
                return (lecterns > 0 ? "lecterns " + lecterns + ", chests " + chests : "no library blocks") + " at chunk " + x + " " + z + ": " + top(blocks);
            }
        return "the mod places no library anywhere near";
    }

    /** The mod's dropped linking book, a living thing that can travel, standing in for a reader. */
    private static legacybridge.v1122.net.minecraft.entity.Entity newReader(legacybridge.facade.world.BridgedWorld world, double x, double y, double z) throws ReflectiveOperationException {
        var reader = (legacybridge.v1122.net.minecraft.entity.Entity) Class.forName("com.xcompwiz.mystcraft.entity.EntityLinkbook", true, item("linkbook").getClass().getClassLoader())
                .getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
        reader.func_70012_b(x, y, z, 0F, 0F);
        world.func_72838_d(reader);
        return reader;
    }

    /**
     * Reads the book (ItemLinking.activate); the bridge moves this legacy entity's dimension and position with it (or puts them back).
     * The modern copy on the other side may sit in a chunk that isn't ticking, so it can't be looked up.
     */
    private static legacybridge.v1122.net.minecraft.entity.Entity travel(ItemStack book, legacybridge.v1122.net.minecraft.entity.Entity reader,
            legacybridge.facade.world.BridgedWorld in) throws ReflectiveOperationException {
        call(book.func_77973_b(), "activate", book, in, reader);
        return reader;
    }

    private static String where(legacybridge.v1122.net.minecraft.entity.Entity e) {
        return e == null ? "gone" : "dimension " + e.field_71093_bK + " at " + (int) Math.floor(e.field_70165_t) + " " + (int) e.field_70163_u + " " + (int) Math.floor(e.field_70161_v);
    }
}
