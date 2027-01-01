package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * IC2 Classic energy network and more machines (docs/GRAVISUITECLASSIC-COMPLETION.md P2): copper and tin cables, a
 * transformer, MFE/MFSU storage, overvoltage, four machines on a creative source, a solar panel and a geothermal
 * generator. Each check is a row of fresh blocks far from the others. Only in the Classic smoke.
 */
final class LegacySmokeIc2ClassicEnergy {
    private LegacySmokeIc2ClassicEnergy() {}

    private static final Map<String, Object> TE = new LinkedHashMap<>();
    private static final Map<String, Double> MAX = new LinkedHashMap<>(); // highest stored EU seen per storage tile
    private static BlockPos base, overBlock;

    private static ItemStack stack(Object item, int n) { return new ItemStack((Item) item, n); }

    /** Row i: stone floor and air above, 10 wide. */
    private static BlockPos row(ServerLevel level, int i) {
        BlockPos o = new BlockPos(base.getX(), base.getY(), base.getZ() + 6 * i);
        for (var p : BlockPos.betweenClosed(o.offset(-1, -1, -1), o.offset(9, 4, 4))) level.setBlock(p, p.getY() < o.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
        return o;
    }

    private static Object put(ServerLevel level, String name, BlockPos pos, String item, int meta) {
        Object te = LegacySmokeIc2Classic.place(level, pos, item, meta);
        TE.put(name, te);
        return te;
    }

    private static void facing(Object te, String dir) throws ReflectiveOperationException {
        LegacySmokeIc2Classic.call(te, "setFacing", new Class<?>[] {legacybridge.v1122.net.minecraft.util.EnumFacing.class}, legacybridge.v1122.net.minecraft.util.EnumFacing.valueOf(dir));
    }

    private static void fuel(Object gen) throws ReflectiveOperationException { LegacySmokeIc2Classic.put(gen, 1, stack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, 16)); }

    static void start(ServerLevel level) throws ReflectiveOperationException {
        base = new BlockPos(800, level.getMaxY() - 8, 800);
        levelRef = level;
        for (int cx = 800 >> 4; cx <= 880 >> 4; cx++) for (int cz = 800 >> 4; cz <= 850 >> 4; cz++) level.setChunkForced(cx, cz, true);
        // fresh chunks each run (the smoke world is kept), in the first forest, taiga or swamp found: IC2 plants rubber trees there (in jungle too, but its search stops at the leaf roof)
        genX = 3000 + (int) (System.currentTimeMillis() / 1000 % 100000) * 8;
        for (int i = 0; i < 600 && !treeBiomes(level, genX); i++) genX += 12; // all four sample points must be tree biomes: a few trees are chance, 100 chunks of forest make them near certain
        for (int dx = 0; dx < 11; dx++) for (int dz = 0; dz < 11; dz++) { level.setChunkForced(genX + dx, -3000 + dz, true); level.getChunk(genX + dx, -3000 + dz); }
        LegacySmokeMachines.command(level.getServer(), "time set 6000");
        Item iron = Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150366_p);
        // 0 copper cable: generator, 2 copper cables, macerator (iron ore)
        BlockPos o = row(level, 0);
        put(level, "gen0", o, "blockgenerator", 0);
        put(level, "cu1", o.east(), "blockcable", 0);
        put(level, "cu2", o.east(2), "blockcable", 0);
        put(level, "mac0", o.east(3), "blockmachinelv", 3);
        fuel(TE.get("gen0"));
        LegacySmokeIc2Classic.put(TE.get("mac0"), 0, stack(iron, 4));
        // 1 tin cable: generator, 2 tin cables, electric furnace (iron ore)
        o = row(level, 1);
        put(level, "gen1", o, "blockelectric", 4);
        setInt(TE.get("gen1"), "offer", 5);
        setInt(TE.get("gen1"), "packets", 1);
        put(level, "tin1", o.east(), "blockcable", 4);
        put(level, "tin2", o.east(2), "blockcable", 4);
        put(level, "furnace1", o.east(3), "blockmachinelv", 2);
        LegacySmokeIc2Classic.put(TE.get("furnace1"), 0, stack(iron, 4));
        // 2 transformer + MFE: generator, cable, step-up LV transformer (redstone, east), MFE (east), step-down LV transformer (west), macerator
        o = row(level, 2);
        put(level, "gen2", o, "blockgenerator", 0);
        put(level, "cu3", o.east(), "blockcable", 0);
        put(level, "tfUp", o.east(2), "blockelectric", 8);
        facing(TE.get("tfUp"), "EAST");
        level.setBlock(o.east(2).above(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        put(level, "mfe", o.east(3), "blockelectric", 1);
        facing(TE.get("mfe"), "EAST");
        put(level, "tfDown", o.east(4), "blockelectric", 8);
        facing(TE.get("tfDown"), "WEST");
        put(level, "mac2", o.east(5), "blockmachinelv", 3);
        fuel(TE.get("gen2"));
        LegacySmokeIc2Classic.put(TE.get("mac2"), 0, stack(iron, 4));
        // 3 MFSU: generator, cable, MFSU
        o = row(level, 3);
        put(level, "gen3", o, "blockgenerator", 0);
        put(level, "cu4", o.east(), "blockcable", 0);
        put(level, "mfsu", o.east(2), "blockelectric", 2);
        facing(TE.get("mfsu"), "UP");
        fuel(TE.get("gen3"));
        // 4 overvoltage: creative source offering 512 EU beside a macerator (LV: takes at most 32)
        o = row(level, 4);
        put(level, "creativeBad", o, "blockelectric", 4);
        setInt(TE.get("creativeBad"), "offer", 512);
        setInt(TE.get("creativeBad"), "packets", 1);
        put(level, "macBad", o.east(), "blockmachinelv", 3);
        overBlock = o.east();
        LegacySmokeIc2Classic.put(TE.get("macBad"), 0, stack(iron, 4));
        // 5 machines around a creative source (32 EU, 4 packets): electric furnace, extractor, compressor, recycler
        o = row(level, 5);
        BlockPos c = o.east(2).south(1);
        put(level, "creativeOk", c, "blockelectric", 4);
        put(level, "efurn", c.east(), "blockmachinelv", 2);
        put(level, "extractor", c.west(), "blockmachinelv", 4);
        put(level, "compressor", c.north(), "blockmachinelv", 5);
        put(level, "recycler", c.south(), "blockmachinelv", 7);
        LegacySmokeIc2Classic.put(TE.get("efurn"), 0, stack(iron, 4));
        LegacySmokeIc2Classic.put(TE.get("extractor"), 0, stack(Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150351_n), 4));
        LegacySmokeIc2Classic.put(TE.get("compressor"), 0, stack(Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150354_m), 4));
        LegacySmokeIc2Classic.put(TE.get("recycler"), 0, stack(Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150347_e), 16));
        // plain setBlock (a command, another mod) of a tile entity block: the legacy tile entity is there and ticks
        BlockPos plain = plainPos = o.east(7).south(2);
        var genBlock = (LegacyBridgeBlock) LegacySmokeIc2Classic.blockOf("blockgenerator");
        level.setBlock(plain, genBlock.defaultBlockState().setValue(genBlock.meta(), 0), 3);
        // (the tile entity appears on the next tick: read at the end)
        // 7 nuclear reactor (small: 3 columns): two uranium cells and a heat vent, a redstone block on top, an MFE beside it taking the EU
        o = row(level, 7);
        put(level, "reactor", o, "blockgenerator", 5);
        put(level, "mfeR", o.east(), "blockelectric", 1);
        facing(TE.get("mfeR"), "UP");
        var slotTypes = new Class<?>[] {int.class, LegacySmokeIc2Classic.STACK};
        LegacySmokeIc2Classic.call(TE.get("reactor"), "setStackInSlot", slotTypes, 0, new ItemStack(itemOfClass("ItemReactorUraniumRod"), 1, 0));
        LegacySmokeIc2Classic.call(TE.get("reactor"), "setStackInSlot", slotTypes, 1, new ItemStack(itemOfClass("ItemReactorHeatVent"), 1, 0));
        LegacySmokeIc2Classic.call(TE.get("reactor"), "setStackInSlot", slotTypes, 27, new ItemStack(itemOfClass("ItemReactorUraniumRod"), 1, 0));
        level.setBlock(o.above(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        // 6 solar panel and geothermal generator, each with a BatBox on its far side
        o = row(level, 6);
        put(level, "solar", o, "blockgenerator", 3);
        put(level, "bbSolar", o.east(), "blockelectric", 0);
        facing(TE.get("bbSolar"), "UP");
        put(level, "geo", o.south(2), "blockgenerator", 1);
        put(level, "bbGeo", o.south(2).east(), "blockelectric", 0);
        facing(TE.get("bbGeo"), "UP");
        LegacySmokeIc2Classic.put(TE.get("geo"), 1, new ItemStack((Item) ((LegacyBridgeItem) cell()).legacy(), 2, 2)); // lava cells
    }

    /** A registered legacy item by its class's simple name (the registry names come from the mod's translation keys). */
    private static Item itemOfClass(String simple) {
        for (var item : BuiltInRegistries.ITEM)
            if (item instanceof LegacyBridgeItem b && b.legacy().getClass().getSimpleName().equals(simple)) return b.legacy();
        throw new IllegalStateException("no item of class " + simple);
    }

    private static Object cell() {
        for (var id : BuiltInRegistries.ITEM.keySet())
            if (id.getNamespace().equals("ic2") && id.getPath().toLowerCase().contains("cell") && !id.getPath().contains("fuel")) { LegacySmokeIc2Classic.RESULT.put("e.cellItem", id.toString()); return BuiltInRegistries.ITEM.getValue(id); }
        throw new IllegalStateException("no ic2 cell item");
    }

    private static boolean treeBiomes(ServerLevel level, int cx) {
        for (int dx : new int[] {1, 9}) for (int dz : new int[] {1, 9}) {
            var b = level.getBiome(new BlockPos((cx + dx) * 16 + 8, 70, (-3000 + dz) * 16 + 8));
            if (b.value().getBaseTemperature() < 0.15F) return false; // snow lies there, and Classic's tree only grows where the ground has air above it
            if (!(b.is(net.minecraft.tags.BiomeTags.IS_FOREST) || b.is(net.minecraft.tags.BiomeTags.IS_TAIGA) || b.is(net.minecraft.world.level.biome.Biomes.SWAMP))) return false;
        }
        return true;
    }

    private static void setInt(Object te, String field, int v) throws ReflectiveOperationException { te.getClass().getField(field).setInt(te, v); }

    private static double stored(String name) throws ReflectiveOperationException { return ((Number) LegacySmokeMachines.slot(TE.get(name), "energy")).doubleValue(); }

    private static ServerLevel levelRef;
    private static String sun = "";
    private static double solarMax, reactorHeat, reactorOutput;
    private static int genX;
    private static BlockPos plainPos;

    private static String sunDebug(ServerLevel level) {
        try {
            var w = LegacyWorlds.get(level);
            var sp = ((legacybridge.v1122.net.minecraft.tileentity.TileEntity) TE.get("solar")).func_174877_v().func_177984_a();
            return TE.get("solar").getClass().getMethod("isSunVisible", legacybridge.v1122.net.minecraft.world.World.class, legacybridge.v1122.net.minecraft.util.math.BlockPos.class).invoke(null, w, sp)
                + " day " + w.func_72935_r() + " sky " + w.func_175710_j(sp) + " rain " + w.func_72896_J() + " thunder " + w.func_72911_I() + " biome " + w.func_180494_b(sp);
        } catch (Throwable e) { return e.toString(); }
    }

    static void tick(int t) throws ReflectiveOperationException {
        if (base == null) return;
        for (String n : new String[] {"tfUp", "mfe", "tfDown", "mfsu", "bbSolar", "bbGeo"}) MAX.merge(n, stored(n), Math::max);
        reactorHeat = Math.max(reactorHeat, ((Number) LegacySmokeIc2Classic.call(TE.get("reactor"), "getHeat", new Class<?>[0])).doubleValue());
        reactorOutput = Math.max(reactorOutput, ((Number) LegacySmokeIc2Classic.call(TE.get("reactor"), "getReactorEUEnergyOutput", new Class<?>[0])).doubleValue());
        solarMax = Math.max(solarMax, ((Number) LegacySmokeMachines.slot(TE.get("solar"), "storage")).doubleValue());
        if (t == 150) sun = sunDebug(levelRef);
    }

    private static String contents(String name) throws ReflectiveOperationException { return LegacySmokeIc2Classic.contents(TE.get(name)); }

    static String finish(ServerLevel level, Map<String, String> out) throws ReflectiveOperationException {
        if (base == null) return null;
        StringBuilder bad = new StringBuilder();
        for (String m : new String[] {"mac0", "furnace1", "mac2", "efurn", "extractor", "compressor", "recycler"}) out.put("e." + m, contents(m));
        out.put("e.max", MAX + " solarStorageMax " + solarMax);
        out.put("e.dbg.sun", sun);
        var stale = new TreeMap<String, String>(); // a machine that is no longer the one standing there explains every zero above
        for (var e : TE.entrySet()) {
            var te = (legacybridge.v1122.net.minecraft.tileentity.TileEntity) e.getValue();
            var there = LegacyWorlds.get(level).func_175625_s(te.func_174877_v());
            if (there != te || te.func_145837_r()) stale.put(e.getKey(), "invalid " + te.func_145837_r() + ", there now " + there);
        }
        out.put("e.stale", stale.toString());
        Map<String, Integer> gen = new TreeMap<>();
        for (BlockPos p : BlockPos.betweenClosed(new BlockPos(genX * 16, level.getMinY(), -3000 * 16), new BlockPos(genX * 16 + 175, level.getMaxY() - 40, -3000 * 16 + 175))) {
            var st = level.getBlockState(p);
            if (st.getBlock() instanceof LegacyBridgeBlock b) gen.merge(BuiltInRegistries.BLOCK.getKey(b) + "@" + st.getValue(b.meta()), 1, Integer::sum);
        }
        for (int dx = 0; dx < 11; dx++) for (int dz = 0; dz < 11; dz++) level.setChunkForced(genX + dx, -3000 + dz, false);
        out.put("e.worldgen", gen.toString());
        Map<String, Integer> biomes = new TreeMap<>();
        var lw = LegacyWorlds.get(level);
        for (int dx = 0; dx < 11; dx++) for (int dz = 0; dz < 11; dz++) {
            var b = lw.func_180494_b(new legacybridge.v1122.net.minecraft.util.math.BlockPos((genX + dx) * 16 + 16, 128, (-3000 + dz) * 16 + 16));
            biomes.merge(b + " " + legacybridge.v1122.net.minecraftforge.common.BiomeDictionary.getTypes(b), 1, Integer::sum);
        }
        out.put("e.biomes", biomes.toString());
        for (int m = 0; m <= 2; m++) if (!gen.containsKey("ic2:blockmetal@" + m)) bad.append("no ore blockmetal@").append(m).append("; ");
        if (gen.keySet().stream().noneMatch(k -> k.startsWith("ic2:blockrubwood@"))) bad.append("no rubber tree; ");
        out.put("e.dbg.geo", contents("geo") + " fuel " + LegacySmokeMachines.slot(TE.get("geo"), "fuel"));
        // copper and tin cable runs: the machine at the end got EU and made output (tin melts above 6 EU, so its source offers 5)
        if (!contents("mac0").contains("2=")) bad.append("copper cable; ");
        if (!contents("furnace1").contains("2=")) bad.append("tin cable; ");
        // generator, step-up transformer, MFE, step-down transformer, macerator: the macerator worked, the MFE held EU on the way
        if (!contents("mac2").contains("2=") || !(MAX.get("mfe") > 0)) bad.append("transformer/MFE; ");
        if (!(MAX.get("mfsu") > 0)) bad.append("MFSU; ");
        var plainTile = LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(plainPos.getX(), plainPos.getY(), plainPos.getZ()));
        out.put("e.setBlockTile", String.valueOf(plainTile));
        if (plainTile == null || !plainTile.getClass().getName().contains("TileEntityGenerator")) bad.append("setBlock tile entity; ");
        // overvoltage: 512 EU into an LV macerator removes it (IC2's energy net explodes the tile)
        var st = level.getBlockState(overBlock);
        out.put("e.overvoltage", "block now " + st.getBlock());
        if (st.getBlock() == LegacySmokeIc2Classic.blockOf("blockmachinelv")) bad.append("overvoltage (macerator survived); ");
        for (String m : new String[] {"efurn", "extractor", "compressor"}) if (!contents(m).contains("2=")) bad.append(m).append("; ");
        if (contents("recycler").startsWith("0=16x") || contents("recycler").isEmpty()) bad.append("recycler; ");
        out.put("e.reactor", "slots " + contents("reactor") + " max heat seen " + reactorHeat + " of " + LegacySmokeIc2Classic.call(TE.get("reactor"), "getMaxHeat", new Class<?>[0]) + ", max EU/t " + reactorOutput + ", MFE " + stored("mfeR"));
        if (!(reactorHeat > 0) || !(reactorOutput > 0) || !(stored("mfeR") > 0)) bad.append("reactor; ");
        if (!(MAX.get("bbSolar") > 0)) bad.append("solar panel; ");
        if (!(MAX.get("bbGeo") > 0)) bad.append("geothermal; ");
        return bad.length() == 0 ? null : "energy: " + bad;
    }
}
