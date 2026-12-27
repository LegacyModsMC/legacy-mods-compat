package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Smoke test for Tinkers' Construct through its own code (K20): its material registry, melting an iron ingot into molten
 * iron (the smeltery's recipe lookup), building an iron pickaxe from parts with ToolBuilder (the tool station's logic),
 * placing a tool station block, casting molten iron into an ingot and forming a minimal smeltery. Skipped (status ok, "skipped") when Tinkers isn't loaded. Only in smoke mode.
 */
final class LegacySmokeTinkers {
    private LegacySmokeTinkers() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    /** The pickaxe it built, for the combat check. */
    static legacybridge.v1122.net.minecraft.item.ItemStack TOOL;

    static void run(ServerLevel level) {
        var pickaxe = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("tconstruct", "pickaxe")).orElse(null);
        if (!(pickaxe instanceof LegacyBridgeItem li)) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: Tinkers' Construct not loaded"); return; }
        ClassLoader cl = li.legacy().getClass().getClassLoader();
        String failed = null;
        try {
            Class<?> registry = Class.forName("slimeknights.tconstruct.library.TinkerRegistry", true, cl);
            // 1. materials, with head stats for iron
            int materials = ((java.util.Collection<?>) call(registry, null, "getAllMaterials")).size();
            Object iron = call(registry, null, "getMaterial", "iron");
            boolean ironHead = iron != null && (boolean) call(iron.getClass(), iron, "hasStats", "head");
            RESULT.put("materials", materials + " registered, iron head stats " + ironHead);
            if (materials < 10 || !ironHead) failed = "materials";

            // 2. melting: an iron ingot gives 144 mB of molten iron
            var ingot = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_111206_d("iron_ingot"));
            Object melting = call(registry, null, "getMelting", ingot);
            var fluid = melting == null ? null : (legacybridge.v1122.net.minecraftforge.fluids.FluidStack) call(melting.getClass(), melting, "getResult");
            String melt = fluid == null ? "no recipe" : fluid.getFluid().getName() + " " + fluid.amount + " mB";
            RESULT.put("melting", "iron ingot -> " + melt);
            if (failed == null && (fluid == null || !fluid.getFluid().getName().equals("iron") || fluid.amount != 144)) failed = "melting";

            // 3. an iron pickaxe from parts (pick head iron, tool rod wood, binding stone), as the tool station builds it
            Class<?> tools = Class.forName("slimeknights.tconstruct.tools.TinkerTools", true, cl);
            Class<?> mats = Class.forName("slimeknights.tconstruct.tools.TinkerMaterials", true, cl);
            var parts = legacybridge.v1122.net.minecraft.util.NonNullList.func_191196_a();
            parts.add(part(tools, mats, "toolRod", "wood")); // the pickaxe's component order: handle, head, extra
            parts.add(part(tools, mats, "pickHead", "iron"));
            parts.add(part(tools, mats, "binding", "stone"));
            parts.add(legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a); // tryBuildTool reads the parts up to the first empty slot, as the station's slots give them
            Class<?> builder = Class.forName("slimeknights.tconstruct.library.utils.ToolBuilder", true, cl);
            Object tool = builder.getMethod("tryBuildTool", legacybridge.v1122.net.minecraft.util.NonNullList.class, String.class).invoke(null, parts, "smoke pick");
            var stack = (legacybridge.v1122.net.minecraft.item.ItemStack) tool;
            Class<?> helper = Class.forName("slimeknights.tconstruct.library.utils.ToolHelper", true, cl);
            if (stack == null || stack.func_190926_b()) {
                // what went in, and what the pickaxe's own builder makes of it, to show where it stops
                StringBuilder in = new StringBuilder();
                for (Object o : parts) {
                    var p = (legacybridge.v1122.net.minecraft.item.ItemStack) o;
                    Object mat = p.func_190926_b() ? null : call(p.func_77973_b().getClass(), p.func_77973_b(), "getMaterial", p);
                    in.append(p.func_190926_b() ? "empty" : p.func_77973_b().getRegistryName() + "/" + (mat == null ? "null" : call(mat.getClass(), mat, "getIdentifier"))
                            + (p.func_77942_o() ? "+nbt" : "")).append(' ');
                }
                Object pickaxeTool = Class.forName("slimeknights.tconstruct.tools.harvest.TinkerHarvestTools", true, cl).getField("pickaxe").get(null);
                Object direct = call(pickaxeTool.getClass(), pickaxeTool, "buildItemFromStacks", parts);
                int known = ((java.util.Collection<?>) call(registry, null, "getToolStationCrafting")).size();
                RESULT.put("toolBuild", "no tool; parts " + in + "; pickaxe.buildItemFromStacks "
                        + (direct == null || ((legacybridge.v1122.net.minecraft.item.ItemStack) direct).func_190926_b() ? "empty" : "built") + "; tool station tools " + known);
                if (failed == null) failed = "toolBuild";
            } else {
                int durability = (int) call(helper, null, "getDurabilityStat", stack);
                int harvest = (int) call(helper, null, "getHarvestLevelStat", stack);
                TOOL = stack.func_77946_l();
                RESULT.put("toolBuild", stack.func_77973_b().getRegistryName() + " durability " + durability + " harvest level " + harvest);
                if (failed == null && (durability <= 0 || harvest < 2)) failed = "toolBuild"; // an iron head mines iron (level 2)
                // the same pickaxe with Fortune III across the bridge and back: modern enchantments component, then 1.12.2's again
                var fortune = legacybridge.v1122.net.minecraft.init.Enchantments.field_185308_t;
                stack.func_77966_a(fortune, 3);
                var modern = LegacyStacks.toModern(stack);
                var comp = modern.get(net.minecraft.core.component.DataComponents.ENCHANTMENTS);
                String modernText = comp == null ? "none" : comp.entrySet().stream()
                        .map(e -> e.getKey().unwrapKey().map(k -> k.identifier().toString()).orElse("?") + " " + e.getIntValue()).toList().toString();
                int back = legacybridge.v1122.net.minecraft.enchantment.EnchantmentHelper.func_77506_a(fortune, LegacyStacks.toLegacy(modern));
                RESULT.put("enchantRoundTrip", "Fortune III -> modern " + modernText + " -> legacy level " + back);
                if (failed == null && (!modernText.contains("minecraft:fortune 3") || back != 3)) failed = "enchantRoundTrip";
            }

            // 4. a tool station block, with its tile entity
            var tablesItem = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("tconstruct", "tooltables")).orElse(null);
            if (tablesItem instanceof LegacyBridgeBlockItem bi) {
                BlockPos pos = new BlockPos(560, level.getMaxY() - 40, 560); // its own spot: the smoke world is kept between runs
                level.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                Object te = LegacySmokeMachines.place(level, pos, bi, (legacybridge.v1122.net.minecraft.item.ItemBlock) bi.legacy(), 3); // TableTypes.ToolStation
                RESULT.put("toolStation", (te == null ? "no tile entity" : te.getClass().getSimpleName()) + " in " + level.getBlockState(pos));
                var lb = ((legacybridge.v1122.net.minecraft.item.ItemBlock) bi.legacy()).func_179223_d();
                int itemMeta = bi.legacy().func_77647_b(3);
                var legacyState = lb.func_176203_a(itemMeta);
                RESULT.put("toolStationMeta", "item meta " + itemMeta + ", state " + legacyState + ", back to meta " + lb.func_176201_c(legacyState));
                if (failed == null && (te == null || !te.getClass().getSimpleName().equals("TileToolStation"))) failed = "toolStation";
            } else {
                RESULT.put("toolStation", "no tooltables item");
                if (failed == null) failed = "toolStation";
            }

            // 5. casting: molten iron into an ingot cast on a casting table gives an iron ingot
            Class<?> smeltery = Class.forName("slimeknights.tconstruct.smeltery.TinkerSmeltery", true, cl);
            Object castIngot = smeltery.getField("castIngot").get(null);
            Object moltenIron = Class.forName("slimeknights.tconstruct.shared.TinkerFluids", true, cl).getField("iron").get(null);
            Object casting = call(registry, null, "getTableCasting", castIngot, moltenIron);
            var cast = casting == null ? null : (legacybridge.v1122.net.minecraft.item.ItemStack) call(casting.getClass(), casting, "getResult", castIngot, moltenIron);
            String castName = cast == null || cast.func_190926_b() ? "nothing" : String.valueOf(cast.func_77973_b().getRegistryName());
            RESULT.put("casting", "molten iron in an ingot cast -> " + castName + (castName.equals("nothing")
                    ? " (recipe " + (casting == null ? "none" : casting.getClass().getSimpleName()) + ", cast " + castIngot
                      + ", ingotIron ores " + legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.getOres("ingotIron").size()
                      + ", table recipes " + ((java.util.Collection<?>) call(registry, null, "getAllTableCastingRecipes")).size()
                      + ", iron ingot recipes " + ironIngotRecipes(registry, castIngot, moltenIron) + ")" : ""));
            if (failed == null && !castName.equals("minecraft:iron_ingot")) failed = "casting";

            // 6. smeltery: a 3x3 seared brick floor, a ring of walls with a tank and the controller (facing out, north), air
            // inside; Tinkers' own structure detection must find it and set the controller active
            BlockPos base = new BlockPos(520, level.getMaxY() - 40, 520); // its own spot: the smoke world is kept between runs
            level.setChunkForced(base.getX() >> 4, base.getZ() >> 4, true);
            Object controllerTe = buildSmeltery(level, base);
            boolean active = false;
            if (controllerTe != null) {
                call(controllerTe.getClass(), controllerTe, "checkMultiblockStructure");
                active = (boolean) call(controllerTe.getClass(), controllerTe, "isActive");
            }
            RESULT.put("smeltery", (controllerTe == null ? "no controller tile" : controllerTe.getClass().getSimpleName()) + ", formed " + active);
            if (failed == null && !active) failed = "smeltery";

            // 7. the formed smeltery at work: lava in the tank fuels it, an iron ingot melts into its tank, a drain + faucet pour
            // 144 mB onto a casting table holding an ingot cast, and an iron ingot comes out (Tinkers' own tile code, ticked here)
            if (failed == null) failed = smelteryWork(level, base, cl, controllerTe);

            // 7b. an alloy (3 copper + 1 tin -> 4 bronze, by Tinkers' own smeltery tick) and a casting basin (1296 mB molten iron -> iron block)
            if (failed == null) failed = alloyAndBasin(level, base, cl, controllerTe);

            // 8. a blue slime through Tinkers' own entity class: joins the level as a bridged entity, takes a hit and dies (finish() checks it's gone)
            if (!startSlime(level, cl) && failed == null) failed = "slime";
            // 9. a second blue slime on a stone floor: its 1.12.2 AI (hop goal + slime move helper) moves it (finish() checks)
            startHopper(level, cl);
            // 10. a slime island tree by Tinkers' own generator, vines and all
            String tree = slimeTree(level, cl);
            RESULT.put("slimeTree", tree);
            if (failed == null && !tree.startsWith("ok")) failed = "slimeTree";
        } catch (Throwable t) {
            Throwable c = t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
            RESULT.put("error", c.toString());
            LegacyBridgeMod.LOG.error("SMOKE tinkers: check failed", c);
            failed = failed == null ? "error" : failed;
        }
        RESULT.put("status", failed == null ? "ok" : failed + " failed");
    }

    /** The tree stands with its vines; a vine keeps its sides through the world, is thin, has no collision, and is climbed. */
    private static String slimeTree(ServerLevel level, ClassLoader cl) throws ReflectiveOperationException {
        Class<?> world = Class.forName("slimeknights.tconstruct.world.TinkerWorld", true, cl), gen = Class.forName("slimeknights.tconstruct.world.worldgen.SlimeTreeGenerator", true, cl);
        var states = new legacybridge.v1122.net.minecraft.block.state.IBlockState[3];
        Object log = Class.forName("slimeknights.tconstruct.shared.TinkerCommons", true, cl).getField("blockSlimeCongealed").get(null);
        Object[] blocks = {log, world.getField("slimeLeaves").get(null), world.getField("slimeVineBlue3").get(null)};
        for (int i = 0; i < 3; i++) states[i] = ((legacybridge.v1122.net.minecraft.block.Block) blocks[i]).func_176223_P();
        BlockPos at = new BlockPos(600, 200, 600);
        level.setChunkForced(at.getX() >> 4, at.getZ() >> 4, true);
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-6, -1, -6), at.offset(6, 14, 6))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        var w = LegacyWorlds.get(level);
        w.func_180501_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX(), at.getY() - 1, at.getZ()), ((legacybridge.v1122.net.minecraft.block.Block) world.getField("slimeGrass").get(null)).func_176223_P(), 2);
        var state = legacybridge.v1122.net.minecraft.block.state.IBlockState.class;
        Object tree = gen.getConstructor(int.class, int.class, state, state, state, boolean.class).newInstance(5, 4, states[0], states[1], states[2], false);
        gen.getMethod("generateTree", java.util.Random.class, legacybridge.v1122.net.minecraft.world.World.class, legacybridge.v1122.net.minecraft.util.math.BlockPos.class)
                .invoke(tree, new java.util.Random(7), w, new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX(), at.getY(), at.getZ()));
        int vines = 0, logs = 0, sideless = 0;
        BlockPos one = null;
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-6, 0, -6), at.offset(6, 14, 6))) {
            var s = w.func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
            if (s.func_177230_c() == blocks[0]) logs++;
            if (s.func_177230_c() != blocks[2]) continue;
            vines++;
            one = p.immutable();
            if (legacybridge.v1122.net.minecraft.block.BlockVine.func_176268_d(s) == 0) sideless++;
        }
        String found = logs + " trunk, " + vines + " vines, " + sideless + " without a side";
        if (logs < 5 || vines < 8 || sideless > 0) return found;
        one = at.offset(6, 0, 6); // clear of the leaves: a solid block above adds the top face
        var pos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(one.getX(), one.getY(), one.getZ());
        var lb = (legacybridge.v1122.net.minecraft.block.Block) blocks[2];
        w.func_180501_a(pos, lb.func_176203_a(4), 2); // north only
        var box = level.getBlockState(one).getShape(level, one).bounds();
        boolean thin = box.maxZ - box.minZ < 0.1, open = level.getBlockState(one).getCollisionShape(level, one).isEmpty();
        var pig = net.minecraft.world.entity.EntityTypes.PIG.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        pig.snapTo(one.getX() + 0.5, one.getY(), one.getZ() + 0.5, 0F, 0F);
        boolean climbs = pig.onClimbable();
        return (lb.func_176201_c(w.func_180495_p(pos)) == 4 && thin && open && climbs ? "ok: " : "vine wrong: ") + found + "; meta " + lb.func_176201_c(w.func_180495_p(pos)) + ", thin " + thin + ", open " + open + ", climbed " + climbs;
    }

    /** A 3x3 seared brick floor, a ring of walls with a tank (east) and the controller (north, facing out), air inside, then the south wall as a drain
     *  with a faucet outside it and a casting table under that. Returns the controller tile. */
    static Object buildSmeltery(ServerLevel level, BlockPos base) {
        for (BlockPos p : BlockPos.betweenClosed(base.offset(-3, -1, -3), base.offset(3, 3, 3))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            placeTinkers(level, base.offset(dx, 0, dz), "seared", 3); // floor: SearedType.BRICK
            if (dx == 0 && dz == 0) continue; // the inside stays air
            if (dx == 0 && dz == -1) continue; // the controller goes in last
            if (dx == 0 && dz == 1) continue; // the drain
            placeTinkers(level, base.offset(dx, 1, dz), dx == 1 && dz == 0 ? "seared_tank" : "seared", dx == 1 && dz == 0 ? 0 : 3);
        }
        placeTinkers(level, base.offset(0, 1, 1), "smeltery_io", 0); // IOType.DRAIN, facing south = horizontal index 0
        placeTinkers(level, base.offset(0, 1, 2), "faucet", 2); // facing north: it takes from the drain
        placeTinkers(level, base.offset(0, 0, 2), "casting", 0); // CastingType.TABLE
        return placeTinkers(level, base.offset(0, 1, -1), "smeltery_controller", 2); // EnumFacing.NORTH: outwards
    }

    /** Lava in the tank, then an iron ingot melted in the formed smeltery by its own ticking (a few thousand ticks at once); the molten amount. */
    static int fuelAndMelt(ServerLevel level, BlockPos base, Object controller) throws ReflectiveOperationException {
        var cap = legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY;
        Object tank = LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(base.getX() + 1, base.getY() + 1, base.getZ()));
        Object tankHandler = call(tank.getClass(), tank, "getCapability", cap, null);
        call(tankHandler.getClass(), tankHandler, "fill", new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.LAVA, 1000), true);
        call(controller.getClass(), controller, "checkMultiblockStructure"); // takes in the drain and the fuel tank
        call(controller.getClass(), controller, "func_70299_a", 0, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_111206_d("iron_ingot")));
        Object liquids = call(controller.getClass(), controller, "getTank");
        for (int ticks = 0; ticks < 6000 && (int) call(liquids.getClass(), liquids, "getFluidAmount") < 144; ticks++) call(controller.getClass(), controller, "func_73660_a");
        return (int) call(liquids.getClass(), liquids, "getFluidAmount");
    }

    /** Step 7b; the failing step's name, or null. */
    private static String alloyAndBasin(ServerLevel level, BlockPos base, ClassLoader cl, Object controller) throws ReflectiveOperationException {
        Class<?> fluids = Class.forName("slimeknights.tconstruct.shared.TinkerFluids", true, cl);
        var liquids = call(controller.getClass(), controller, "getTank");
        call(liquids.getClass(), liquids, "setCapacity", 100000); // room for the test whatever the smeltery's size
        call(liquids.getClass(), liquids, "fill", new legacybridge.v1122.net.minecraftforge.fluids.FluidStack((legacybridge.v1122.net.minecraftforge.fluids.Fluid) fluids.getField("copper").get(null), 432), true);
        call(liquids.getClass(), liquids, "fill", new legacybridge.v1122.net.minecraftforge.fluids.FluidStack((legacybridge.v1122.net.minecraftforge.fluids.Fluid) fluids.getField("tin").get(null), 144), true);
        for (int i = 0; i < 200; i++) call(controller.getClass(), controller, "func_73660_a");
        int bronze = 0;
        StringBuilder all = new StringBuilder();
        for (Object o : (java.util.List<?>) call(liquids.getClass(), liquids, "getFluids")) {
            var f = (legacybridge.v1122.net.minecraftforge.fluids.FluidStack) o;
            all.append(f.getFluid().getName()).append(' ').append(f.amount).append(", ");
            if (f.getFluid().getName().equals("bronze")) bronze = f.amount;
        }
        RESULT.put("alloy", "3 copper + 1 tin -> bronze " + bronze + " mB (tank: " + all + ")");
        if (bronze < 560) return "alloy"; // 576 in, the smeltery alloys in whole 3:1 steps and leaves a few mB (572 seen)
        // basin: 1296 mB molten iron poured into an empty basin, cast time passes, an iron block comes out
        BlockPos at = base.offset(0, 0, 5);
        level.setBlock(at.below(), Blocks.STONE.defaultBlockState(), 2);
        Object basin = placeTinkers(level, at, "casting", 1); // CastingType.BASIN
        Object handler = call(basin.getClass(), basin, "getCapability", legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
        int filled = (int) call(handler.getClass(), handler, "fill", new legacybridge.v1122.net.minecraftforge.fluids.FluidStack((legacybridge.v1122.net.minecraftforge.fluids.Fluid) fluids.getField("iron").get(null), 1296), true);
        for (int i = 0; i < 2000 && ((legacybridge.v1122.net.minecraft.item.ItemStack) call(basin.getClass(), basin, "func_70301_a", 1)).func_190926_b(); i++) call(basin.getClass(), basin, "func_73660_a");
        var out = (legacybridge.v1122.net.minecraft.item.ItemStack) call(basin.getClass(), basin, "func_70301_a", 1);
        String made = out.func_190926_b() ? "nothing" : String.valueOf(out.func_77973_b().getRegistryName());
        RESULT.put("basin", "poured " + filled + " mB molten iron, basin gives " + made);
        return made.equals("minecraft:iron_block") ? null : "basin";
    }

    /** Step 7; the failing step's name, or null. The tiles are ticked by hand (many ticks at once), as the server would over minutes. */
    private static String smelteryWork(ServerLevel level, BlockPos base, ClassLoader cl, Object controller) throws ReflectiveOperationException {
        var world = LegacyWorlds.get(level);
        var pos = (java.util.function.Function<BlockPos, Object>) p -> world.func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
        Object faucet = pos.apply(base.offset(0, 1, 2)), table = pos.apply(base.offset(0, 0, 2)), drain = pos.apply(base.offset(0, 1, 1));
        if (faucet == null || table == null || drain == null) { RESULT.put("smelteryMelt", "tiles: faucet " + faucet + ", table " + table + ", drain " + drain); return "smelteryMelt"; }
        int molten = fuelAndMelt(level, base, controller);
        Object liquids = call(controller.getClass(), controller, "getTank");
        String metal = molten == 0 ? "-" : ((legacybridge.v1122.net.minecraftforge.fluids.FluidStack) ((java.util.List<?>) call(liquids.getClass(), liquids, "getFluids")).get(0)).getFluid().getName();
        RESULT.put("smelteryMelt", "lava fuel + iron ingot -> " + molten + " mB " + metal + " in the smeltery, drain " + drain.getClass().getSimpleName());
        if (molten != 144 || !metal.equals("iron")) return "smelteryMelt";
        // cast: the ingot cast sits on the table, the faucet pours the drain's iron onto it
        Class<?> smeltery = Class.forName("slimeknights.tconstruct.smeltery.TinkerSmeltery", true, cl);
        call(table.getClass(), table, "func_70299_a", 0, smeltery.getField("castIngot").get(null));
        boolean poured = (boolean) call(faucet.getClass(), faucet, "activate");
        for (int i = 0; i < 40; i++) call(faucet.getClass(), faucet, "func_73660_a");
        for (int i = 0; i < 400 && ((legacybridge.v1122.net.minecraft.item.ItemStack) call(table.getClass(), table, "func_70301_a", 1)).func_190926_b(); i++) call(table.getClass(), table, "func_73660_a");
        var out = (legacybridge.v1122.net.minecraft.item.ItemStack) call(table.getClass(), table, "func_70301_a", 1);
        String made = out.func_190926_b() ? "nothing" : String.valueOf(out.func_77973_b().getRegistryName());
        RESULT.put("smelteryCast", "faucet poured " + poured + ", smeltery left " + call(liquids.getClass(), liquids, "getFluidAmount") + " mB, table gives " + made);
        return made.equals("minecraft:iron_ingot") ? null : "smelteryCast";
    }

    // ---- showcase (-PshowcaseTinkers=true): a formed smeltery with fuel and molten iron, two filled seared tanks, the three tool tables ----
    static BlockPos showBase;
    private static net.minecraft.world.phys.Vec3 showHome; // where the player was: the saved position would otherwise stay on the scene's platform

    /** Builds the scene on a stone floor at the player's spot (north of it) and fills the tool tables; the player stands south-east looking at the smeltery's front (north side). */
    static void showcase(ServerLevel level, net.minecraft.server.level.ServerPlayer sp) {
        try {
            var item = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("tconstruct", "pickaxe"));
            ClassLoader cl = item.getClass().getClassLoader();
            BlockPos at = new BlockPos(sp.blockPosition().getX(), Math.min(sp.blockPosition().getY() + 40, 250), sp.blockPosition().getZ() - 20);
            showBase = at;
            showHome = sp.position();
            placer = sp;
            for (var p : BlockPos.betweenClosed(at.offset(-9, -1, -6), at.offset(9, 4, 8))) level.setBlock(p, p.getY() < at.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            Object controller = buildSmeltery(level, at);
            fuelAndMelt(level, at, controller);
            // molten iron and gold in the controller's tank survive: drain nothing; two standalone tanks on the right, full of a molten metal and of lava
            var world = LegacyWorlds.get(level);
            Class<?> fluids = Class.forName("slimeknights.tconstruct.shared.TinkerFluids", true, cl);
            Object[][] tanks = {{4, "iron"}, {6, "gold"}};
            for (Object[] t : tanks) {
                Object te = placeTinkers(level, at.offset((int) t[0], 0, 0), "seared_tank", 0);
                Object handler = call(te.getClass(), te, "getCapability", legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
                call(handler.getClass(), handler, "fill", new legacybridge.v1122.net.minecraftforge.fluids.FluidStack((legacybridge.v1122.net.minecraftforge.fluids.Fluid) fluids.getField((String) t[1]).get(null), 1000), true);
            }
            // tool tables on the left: crafting station 0, stencil table 1, part builder 2, tool station 3
            for (int i = 0; i < 3; i++) placeTinkers(level, at.offset(-4 - 2 * i, 0, 0), "tooltables", new int[] {3, 2, 1}[i]);
            Class<?> tools = Class.forName("slimeknights.tconstruct.tools.TinkerTools", true, cl), mats = Class.forName("slimeknights.tconstruct.tools.TinkerMaterials", true, cl);
            Object station = world.func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX() - 4, at.getY(), at.getZ()));
            String[][] parts = {{"toolRod", "wood"}, {"pickHead", "cobalt"}, {"binding", "stone"}}; // slots 1..3 of the tool station
            for (int i = 0; i < 3; i++) call(station.getClass(), station, "func_70299_a", i + 1, part(tools, mats, parts[i][0], parts[i][1]));
            Object builder = world.func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX() - 6, at.getY(), at.getZ()));
            var pattern = new legacybridge.v1122.net.minecraft.item.ItemStack((legacybridge.v1122.net.minecraft.item.Item) tools.getField("pattern").get(null));
            Class.forName("slimeknights.tconstruct.library.tools.Pattern", true, cl).getMethod("setTagForPart", legacybridge.v1122.net.minecraft.item.ItemStack.class, legacybridge.v1122.net.minecraft.item.Item.class)
                    .invoke(null, pattern, (legacybridge.v1122.net.minecraft.item.Item) tools.getField("pickHead").get(null));
            call(builder.getClass(), builder, "func_70299_a", 0, pattern);
            call(builder.getClass(), builder, "func_70299_a", 1, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_111206_d("iron_ingot"), 4));
            sp.connection.teleport(at.getX() + 0.5, at.getY() + 2.2, at.getZ() - 8.5, 0F, 18F); // south-facing, front of the smeltery (the controller looks north)
            sp.getAbilities().flying = true;
            sp.onUpdateAbilities();
        } catch (Throwable t) {
            LegacyBridgeMod.LOG.error("showcase: Tinkers scene failed", t);
        }
    }

    /** Stands the player two blocks from the block (the window closes when the player is too far), then opens its window. */
    private static boolean openNear(net.minecraft.server.level.ServerPlayer sp, BlockPos pos) {
        sp.connection.teleport(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() - 2.5, 0F, 20F);
        return LegacyMenus.open(sp, pos, net.minecraft.core.Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(pos));
    }

    /** Showcase: what the player holds / looks at next. "south" views the back of the smeltery (drain, faucet, casting table); "broken" puts a broken pickaxe in the tool station and the hand. */
    static void showcaseStep(ServerLevel level, net.minecraft.server.level.ServerPlayer sp, String what) {
        try {
            BlockPos at = showBase;
            var world = LegacyWorlds.get(level);
            switch (what) {
                case "south" -> sp.connection.teleport(at.getX() + 0.5, at.getY() + 2.2, at.getZ() + 6.5, 180F, 18F);
                case "smeltery" -> LegacyBridgeMod.LOG.info("showcase: smeltery window opened: {}", openNear(sp, at.offset(0, 1, -1)));
                case "station" -> LegacyBridgeMod.LOG.info("showcase: station window opened: {}", openNear(sp, at.offset(-4, 0, 0)));
                case "builder" -> LegacyBridgeMod.LOG.info("showcase: builder window opened: {}", openNear(sp, at.offset(-6, 0, 0)));
                case "close" -> sp.closeContainer();
                case "home" -> sp.connection.teleport(showHome.x, showHome.y, showHome.z, 0F, 0F);
                case "broken" -> {
                    sp.closeContainer();
                    var stack = showcaseStack("tconstruct:pickaxe");
                    var legacy = LegacyStacks.toLegacy(stack);
                    ClassLoader cl = BuiltInRegistries.ITEM.getValue(Identifier.parse("tconstruct:pickaxe")).getClass().getClassLoader();
                    Class.forName("slimeknights.tconstruct.library.utils.ToolHelper", true, cl).getMethod("breakTool", legacybridge.v1122.net.minecraft.item.ItemStack.class, legacybridge.v1122.net.minecraft.entity.EntityLivingBase.class).invoke(null, legacy, null);
                    sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, LegacyStacks.toModern(legacy));
                    Object station = world.func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX() - 4, at.getY(), at.getZ()));
                    for (int i = 1; i <= 3; i++) call(station.getClass(), station, "func_70299_a", i, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
                    call(station.getClass(), station, "func_70299_a", 0, legacy.func_77946_l()); // a broken tool alone in the station's tool slot
                }
                default -> { }
            }
        } catch (Throwable t) {
            LegacyBridgeMod.LOG.error("showcase: Tinkers step {} failed", what, t);
        }
    }

    private static legacybridge.v1122.net.minecraft.entity.monster.EntitySlime slime;
    private static ServerLevel slimeLevel;
    private static final BlockPos SLIME_POS = new BlockPos(540, 0, 540);

    private static boolean startSlime(ServerLevel level, ClassLoader cl) throws ReflectiveOperationException {
        var world = LegacyWorlds.get(level);
        Class<?> c = Class.forName("slimeknights.tconstruct.world.entity.EntityBlueSlime", true, cl);
        var s = (legacybridge.v1122.net.minecraft.entity.monster.EntitySlime) c.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
        BlockPos pos = SLIME_POS.atY(level.getMaxY() - 40);
        level.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
        s.func_70012_b(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        boolean spawned = world.func_72838_d(s);
        boolean bridged = bridged(level, s);
        float health = s.func_110143_aJ(), max = s.func_110138_aP();
        boolean hit = s.func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.field_76377_j, 100.0F);
        RESULT.put("slime", s.getClass().getSimpleName() + " spawned " + spawned + ", bridged " + bridged + ", health " + health + "/" + max
                + ", hit " + hit + ", health after " + s.func_110143_aJ());
        slime = s; slimeLevel = level;
        return spawned && bridged && hit && s.func_110143_aJ() <= 0.0F;
    }

    private static legacybridge.v1122.net.minecraft.entity.monster.EntitySlime hopper;
    private static double hopX, hopZ;

    private static void startHopper(ServerLevel level, ClassLoader cl) throws ReflectiveOperationException {
        var world = LegacyWorlds.get(level);
        BlockPos pos = new BlockPos(560, level.getMaxY() - 40, 540);
        level.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(pos).inflate(12, 8, 12))) if (!(e instanceof net.minecraft.world.entity.player.Player)) e.discard();
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) for (int dy = -1; dy <= 3; dy++)
            level.setBlockAndUpdate(pos.offset(dx, dy, dz), (dy < 0 ? net.minecraft.world.level.block.Blocks.STONE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState());
        var s = (legacybridge.v1122.net.minecraft.entity.monster.EntitySlime) Class.forName("slimeknights.tconstruct.world.entity.EntityBlueSlime", true, cl).getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
        s.func_70012_b(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        if (world.func_72838_d(s)) { hopper = s; hopX = s.field_70165_t; hopZ = s.field_70161_v; }
        else RESULT.put("slimeHop", "the second slime did not spawn");
    }

    private static boolean bridged(ServerLevel level, Object legacy) {
        for (var e : level.getAllEntities())
            if (e instanceof LegacyBridgeEntity b && b.legacy() == legacy) return true;
        return false;
    }

    /** After the run's ticks: the slime played its 20-tick death and the bridge removed it */
    static void finish() {
        if (slime == null) return;
        boolean gone = !bridged(slimeLevel, slime);
        RESULT.put("slimeDeath", "deathTime " + slime.field_70725_aQ + ", dead " + slime.field_70128_L + ", removed " + gone);
        if (!(slime.field_70128_L && gone) && "ok".equals(RESULT.get("status"))) RESULT.put("status", "slimeDeath failed");
        if (hopper == null) { if ("ok".equals(RESULT.get("status"))) RESULT.put("status", "slimeHop failed"); return; }
        double moved = Math.hypot(hopper.field_70165_t - hopX, hopper.field_70161_v - hopZ);
        RESULT.put("slimeHop", String.format("blue slime on a stone floor: moved %.2f blocks across in the run, alive %s", moved, hopper.func_70089_S()));
        if (moved < 1.0 && "ok".equals(RESULT.get("status"))) RESULT.put("status", "slimeHop failed"); // tolerant: a hopping slime goes several blocks in 600 ticks
    }

    /** Diagnostic: the table recipes that make an iron ingot, with their fluid (and whether it is molten iron itself) and cast match. */
    private static String ironIngotRecipes(Class<?> registry, Object castIngot, Object moltenIron) throws ReflectiveOperationException {
        StringBuilder sb = new StringBuilder();
        for (Object r : (java.util.Collection<?>) call(registry, null, "getAllTableCastingRecipes")) {
            Class<?> c = r.getClass();
            while (c != null && !c.getSimpleName().equals("CastingRecipe")) c = c.getSuperclass();
            if (c == null) continue;
            java.lang.reflect.Field fl = c.getDeclaredField("fluid");
            fl.setAccessible(true);
            var f = ((legacybridge.v1122.net.minecraftforge.fluids.FluidStack) fl.get(r)).getFluid();
            if (!f.getName().equals("iron")) continue;
            Object castMatch = c.getField("cast").get(r);
            Object m = castMatch == null ? "no cast" : call(castMatch.getClass(), castMatch, "matches",
                    legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(1, castIngot));
            var res = (legacybridge.v1122.net.minecraft.item.ItemStack) call(r.getClass(), r, "getResult", castIngot, moltenIron);
            if (sb.length() < 900) sb.append('[').append(r.getClass().getSimpleName()).append(f == moltenIron ? " same fluid" : " other fluid object")
                    .append(", cast ").append(m).append(", gives ").append(res == null || res.func_190926_b() ? "-" : res.func_77973_b().getRegistryName()).append(']');
        }
        return sb.length() == 0 ? "none" : sb.toString();
    }

    /** Places a Tinkers block (tconstruct:path, that metadata) the way the smoke's machine helper does; its tile entity, or null. */
    private static Object placeTinkers(ServerLevel level, BlockPos pos, String path, int meta) {
        var item = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("tconstruct", path)).orElse(null);
        if (!(item instanceof LegacyBridgeBlockItem bi)) throw new IllegalStateException("no tconstruct:" + path + " block item");
        return LegacySmokeMachines.place(level, pos, bi, (legacybridge.v1122.net.minecraft.item.ItemBlock) bi.legacy(), meta, path.equals("tooltables") || path.equals("casting") ? placer : null); // the smeltery blocks take their facing from the metadata, not the placer
    }

    private static net.minecraft.world.entity.player.Player placer; // showcase: Tinkers' tables and casting blocks read the placer's facing

    /** Showcase only: a Tinkers part ("tconstruct:pick_head", iron) or tool ("tconstruct:pickaxe", "tconstruct:broadsword") with materials, as the modern stack; null if it can't be made. */
    static net.minecraft.world.item.ItemStack showcaseStack(String id) {
        try {
            ClassLoader cl = BuiltInRegistries.ITEM.getValue(Identifier.parse(id)).getClass().getClassLoader();
            Class<?> tools = Class.forName("slimeknights.tconstruct.tools.TinkerTools", true, cl), mats = Class.forName("slimeknights.tconstruct.tools.TinkerMaterials", true, cl);
            String[][] recipe = switch (id) { // shortcut: two tools; the component order is the tool's (handle, head, extra)
                case "tconstruct:pickaxe" -> new String[][] {{"toolRod", "wood"}, {"pickHead", "cobalt"}, {"binding", "stone"}};
                case "tconstruct:hammer" -> new String[][] {{"toughToolRod", "wood"}, {"hammerHead", "cobalt"}, {"largePlate", "cobalt"}, {"largePlate", "cobalt"}};
                case "tconstruct:arrow" -> new String[][] {{"arrowShaft", "wood"}, {"arrowHead", "cobalt"}, {"fletching", "feather"}};
                case "tconstruct:broadsword" -> new String[][] {{"toolRod", "wood"}, {"swordBlade", "ardite"}, {"wideGuard", "stone"}};
                default -> null;
            };
            Object stack;
            if (recipe == null) { // a single part: its field is the camel-case name, in cobalt (blue; iron is grey and shows nothing)
                String field = java.util.regex.Pattern.compile("_(.)").matcher(id.substring(id.indexOf(':') + 1)).replaceAll(m -> m.group(1).toUpperCase());
                stack = part(tools, mats, field, System.getenv().getOrDefault("SHOWCASE_MATERIAL", "cobalt")); // SHOWCASE_MATERIAL=netherrack: a TinkerMaterials field
            } else {
                var parts = legacybridge.v1122.net.minecraft.util.NonNullList.func_191196_a();
                for (var r : recipe) parts.add(part(tools, mats, r[0], r[1]));
                parts.add(legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
                stack = Class.forName("slimeknights.tconstruct.library.utils.ToolBuilder", true, cl).getMethod("tryBuildTool", legacybridge.v1122.net.minecraft.util.NonNullList.class, String.class).invoke(null, parts, "showcase");
            }
            return LegacyStacks.toModern((legacybridge.v1122.net.minecraft.item.ItemStack) stack);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LegacyBridgeMod.LOG.error("showcase: no Tinkers stack for {}", id, e);
            return null;
        }
    }

    private static Object part(Class<?> tools, Class<?> mats, String part, String material) throws ReflectiveOperationException {
        Object p = tools.getField(part).get(null);
        Object m = mats.getField(material).get(null);
        return call(p.getClass(), p, "getItemstackWithMaterial", m);
    }

    /** The public method of that name and argument count (overloads here differ by count or are unambiguous). */
    private static Object call(Class<?> owner, Object target, String name, Object... args) throws ReflectiveOperationException {
        for (Method m : owner.getMethods())
            if (m.getName().equals(name) && m.getParameterCount() == args.length) return m.invoke(target, args);
        throw new NoSuchMethodException(owner.getName() + "." + name + "/" + args.length);
    }
}
