package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * BuildCraft 8's everyday machines through its own code (docs/BUILDCRAFT-COMPLETION.md), part of smoke section
 * `buildcraft`: engines (redstone, stirling on coal, combustion on fuel + water) burn and make MJ; a redstone engine
 * powers a wooden item pipe that pulls from a chest through stone pipes into another chest; the same with fluid pipes
 * between two tanks; a pump on an engine pumps a water pool. Results go into {@link LegacySmokeBuildCraft#RESULT}.
 */
final class LegacySmokeBuildCraftParts {
    private LegacySmokeBuildCraftParts() {}

    private static final Map<String, String> R = LegacySmokeBuildCraft.RESULT;
    private static final BlockPos BASE = new BlockPos(960, 0, 960);
    static final Map<String, String> FAILED = new LinkedHashMap<>();
    private static ServerLevel level;
    private static ClassLoader bc;
    private static net.minecraft.world.entity.player.Player player;
    private static BlockPos chestB, pumpPos;
    private static Object tankA, tankB, pump, stirling, combustion, redstone, distiller;
    private static BlockPos wellPos;
    private static double peakHeatStirling, peakHeatCombustion;
    private static long peakPowerStirling, peakPowerCombustion;

    private static BlockPos at(int dx, int dz) { return BASE.offset(dx, level.getMaxY() - 40, dz); }

    private static Object field(String cls, String name) throws ReflectiveOperationException {
        return Class.forName(cls, true, bc).getField(name).get(null);
    }

    /** Calls a public or inherited method by name and argument count. */
    static Object call(Object o, String name, Object... args) throws ReflectiveOperationException {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass())
            for (Method m : c.getDeclaredMethods())
                if (m.getName().equals(name) && m.getParameterCount() == args.length && fits(m, args)) { m.setAccessible(true); return m.invoke(o, args); }
        throw new NoSuchMethodException(name + " on " + o.getClass());
    }

    /** Overloads of one name and arity: the one whose parameters take these arguments. */
    private static boolean fits(Method m, Object[] args) {
        var types = m.getParameterTypes();
        for (int i = 0; i < types.length; i++) if (args[i] != null && !types[i].isPrimitive() && !types[i].isInstance(args[i])) return false;
        return true;
    }

    /** Places a legacy block item as a player standing above it would (pipes and engines read their placer). */
    private static Object put(BlockPos pos, legacybridge.v1122.net.minecraft.item.Item legacy, int meta) { return put(pos, legacy, meta, 90F); }

    private static Object put(BlockPos pos, legacybridge.v1122.net.minecraft.item.Item legacy, int meta, float pitch) { return put(pos, legacy, meta, pitch, 0F); }

    private static Object put(BlockPos pos, legacybridge.v1122.net.minecraft.item.Item legacy, int meta, float pitch, float yaw) {
        var item = (LegacyBridgeBlockItem) LegacyRegistration.modernItem(legacy);
        var block = (LegacyBridgeBlock) item.getBlock();
        var state = block.defaultBlockState();
        if (state.hasProperty(block.meta())) state = state.setValue(block.meta(), meta);
        level.setBlock(pos, state, 3);
        player.snapTo(pos.getX() + 0.5, pos.getY() + (pitch < 0 ? -3 : 1), pos.getZ() + 0.5, yaw, pitch);
        LegacyMachines.placeLegacy(level, pos, Direction.UP, (legacybridge.v1122.net.minecraft.item.ItemBlock) legacy, new legacybridge.v1122.net.minecraft.item.ItemStack(legacy, 1, meta), player);
        return LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()));
    }

    private static legacybridge.v1122.net.minecraft.item.Item block(String ns, String path) {
        return ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ns, path))).legacy();
    }

    /** For the Chickens smoke: a wooden item pipe with a redstone engine at enginePos, then `stones` stone pipes east of it. Null when BuildCraft's smoke setup did not run. */
    static boolean pipeChain(BlockPos wood, BlockPos enginePos, int stones) throws ReflectiveOperationException {
        if (level == null || player == null) return false;
        put(wood, pipe("pipeItemWood"), 0);
        for (int i = 1; i <= stones; i++) put(wood.east(i), pipe("pipeItemStone"), 0);
        engine(enginePos, 0);
        return true;
    }

    private static legacybridge.v1122.net.minecraft.item.Item pipe(String name) throws ReflectiveOperationException {
        return (legacybridge.v1122.net.minecraft.item.Item) field("buildcraft.transport.BCTransportItems", name);
    }

    private static Object coalEngine(BlockPos pos) throws ReflectiveOperationException {
        Object e = engine(pos, 1);
        call(LegacySmokeMachines.slot(e, "invFuel"), "setStackInSlot", 0, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, 8));
        return e;
    }

    /** An engine of a type (EnumEngineType ordinal: wood 0, stone 1, iron 2), turned toward a receiver if one is next to it, with a redstone block on top. */
    private static Object engine(BlockPos pos, int type) throws ReflectiveOperationException {
        Object te = put(pos, block("buildcraftcore", "engine"), type);
        call(te, "rotateIfInvalid");
        level.setBlock(pos.above(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        return te;
    }

    static void start(ServerLevel l) {
        level = l;
        try {
            bc = block("buildcraftbuilders", "quarry").getClass().getClassLoader();
            player = net.neoforged.neoforge.common.util.FakePlayerFactory.get(l, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0d01"), "[LegacyBridgePipes]"));
            l.setChunkForced(BASE.getX() >> 4, BASE.getZ() >> 4, true);
            for (var p : BlockPos.betweenClosed(at(-1, -1).below(4), at(10, 52).above(3))) l.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, net.minecraft.world.phys.AABB.encapsulatingFullBlocks(at(-2, -2).below(5), at(11, 53).above(4)))) e.discard();

            // items: chest A (16 cobblestone) | wooden pipe (engine above) | 3 stone pipes | chest B
            l.setBlock(at(0, 0), Blocks.CHEST.defaultBlockState(), 3);
            if (l.getBlockEntity(at(0, 0)) instanceof net.minecraft.world.Container c) c.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 16));
            chestB = at(5, 0);
            l.setBlock(chestB, Blocks.CHEST.defaultBlockState(), 3);
            put(at(1, 0), pipe("pipeItemWood"), 0);
            for (int x = 2; x <= 4; x++) put(at(x, 0), pipe("pipeItemStone"), 0);
            redstone = engine(at(1, 0).above(), 0);

            // fluids: tank A (4000 mB water) | wooden fluid pipe (engine above) | 3 stone fluid pipes | tank B
            tankA = put(at(0, 4), block("buildcraftfactory", "tank"), 0);
            call(LegacySmokeMachines.slot(tankA, "tank"), "fill", new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.WATER, 4000), true);
            tankB = put(at(5, 4), block("buildcraftfactory", "tank"), 0);
            put(at(1, 4), pipe("pipeFluidWood"), 0);
            for (int x = 2; x <= 4; x++) put(at(x, 4), pipe("pipeFluidStone"), 0);
            engine(at(1, 4).above(), 0);

            // pump: a 3x3 water pool 2 deep under it, a stirling engine beside it
            pumpPos = at(1, 8);
            for (var p : BlockPos.betweenClosed(pumpPos.offset(-1, -3, -1), pumpPos.offset(1, -1, 1)))
                l.setBlock(p, p.getY() == pumpPos.getY() - 3 || Math.abs(p.getX() - pumpPos.getX()) + Math.abs(p.getZ() - pumpPos.getZ()) > 2 ? Blocks.STONE.defaultBlockState() : Blocks.WATER.defaultBlockState(), 2);
            pump = put(pumpPos, block("buildcraftfactory", "pump"), 0);
            coalEngine(pumpPos.east()); // a stirling engine: a redstone engine's trickle takes most of the smoke to pay one bucket (10 MJ)

            // distiller: 4000 mB of oil, a stirling engine beside it
            distiller = put(at(4, 8), block("buildcraftfactory", "distiller"), 0);
            var oil = legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.getFluid("oil");
            if (oil != null) call(LegacySmokeMachines.slot(distiller, "tankIn"), "fill", new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(oil, 4000), true);
            coalEngine(at(5, 8));

            // mining well on a stone column 4 deep, a stirling engine beside it
            wellPos = at(7, 8);
            for (int d = 1; d <= 4; d++) l.setBlock(wellPos.below(d), Blocks.STONE.defaultBlockState(), 2);
            put(wellPos, block("buildcraftfactory", "mining_well"), 0);
            coalEngine(wellPos.north());

            // engines alone: stirling on 8 coal, combustion on 4 buckets of fuel and 4 of water
            stirling = engine(at(0, 12), 1);
            call(LegacySmokeMachines.slot(stirling, "invFuel"), "setStackInSlot", 0, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, 8));
            combustion = engine(at(4, 12), 2);
            var fuel = legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.getFluid("fuel_light");
            R.put("fuelFluid", String.valueOf(fuel == null ? null : fuel.getName()));
            if (fuel != null) call(LegacySmokeMachines.slot(combustion, "tankFuel"), "fill", new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(fuel, 4000), true);
            call(LegacySmokeMachines.slot(combustion, "tankCoolant"), "fill", new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.WATER, 4000), true);
            markers();
            startMore();
            wrench();
        } catch (Throwable t) {
            error("setup", t);
        }
    }

    /** A wooden engine between two pipes (two valid receivers): a right-click with BuildCraft's wrench, through the full player path, turns it to the other one. */
    private static void wrench() throws ReflectiveOperationException {
        var pos = at(8, 4);
        put(pos.west(), pipe("pipeItemWood"), 0);
        put(pos.east(), pipe("pipeItemWood"), 0);
        Object te = put(pos, block("buildcraftcore", "engine"), 0);
        call(te, "rotateIfInvalid");
        Object before = LegacySmokeMachines.slot(te, "currentDirection");
        var wrench = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("buildcraftcore", "wrench")));
        player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, wrench);
        var r = ((net.minecraft.server.level.ServerPlayer) player).gameMode.useItemOn((net.minecraft.server.level.ServerPlayer) player, level, wrench, net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false));
        Object after = LegacySmokeMachines.slot(te, "currentDirection");
        R.put("wrench", "engine facing " + before + " -> " + after + " (" + r + ")");
        if (before == null || before.equals(after) || !r.consumesAction()) FAILED.put("wrench", "engine did not turn: " + before + " -> " + after);
    }

    /**
     * Markers hang on a solid side like a torch (1.12.2 canPlaceBlockOnSide): refused in mid-air, placed on stone. The path marker
     * also drops once the stone goes (neighborChanged); the volume marker's own neighborChanged never did, in 1.12.2 either.
     */
    private static void markers() {
        BlockPos stone = at(0, 20), spot = stone.above();
        level.setBlock(stone, Blocks.STONE.defaultBlockState(), 3);
        StringBuilder out = new StringBuilder();
        for (String id : new String[] {"marker_volume", "marker_path"}) {
            var marker = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("buildcraftcore", id)));
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, marker.copy());
            marker.useOn(new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(stone.above(3)), Direction.UP, stone.above(4), false)));
            boolean air = !level.getBlockState(stone.above(5)).isAir();
            player.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(stone).add(0, 0.5, 0), Direction.UP, stone, false)));
            boolean onStone = !level.getBlockState(spot).isAir();
            level.setBlock(stone, Blocks.AIR.defaultBlockState(), 3);
            boolean gone = level.getBlockState(spot).isAir();
            out.append(id).append(": floating placed ").append(air).append(", on stone placed ").append(onStone).append(", gone with support ").append(gone).append("; ");
            if (air || !onStone || (id.equals("marker_path") && !gone)) FAILED.put("markers", out.toString());
            level.setBlock(spot, Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(stone, Blocks.STONE.defaultBlockState(), 3);
        }
        R.put("markers", out.toString());
    }

    private static void error(String what, Throwable t) {
        Throwable c = t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
        FAILED.put(what, c.toString());
        LegacyBridgeMod.LOG.error("SMOKE buildcraft parts: " + what + " failed", c);
        level = null;
    }

    static void tick() {
        if (level == null) return;
        try {
            if (++ticks == 40) lateSetup();
            if (ticks == 300) topUpTable();
            if (gateLogic != null) gatePeak = Math.max(gatePeak, level.getSignal(gateLamp(), Direction.EAST)); // the pipe's signal into the lamp east of it
            peakHeatStirling = Math.max(peakHeatStirling, (Double) call(stirling, "getHeat"));
            peakHeatCombustion = Math.max(peakHeatCombustion, (Double) call(combustion, "getHeat"));
            peakPowerStirling = Math.max(peakPowerStirling, (Long) LegacySmokeMachines.slot(stirling, "power"));
            peakPowerCombustion = Math.max(peakPowerCombustion, (Long) LegacySmokeMachines.slot(combustion, "power"));
        } catch (Throwable t) {
            error("tick", t);
        }
    }

    private static int amount(Object te, String tank) throws ReflectiveOperationException {
        return (Integer) call(LegacySmokeMachines.slot(te, tank), "getFluidAmount");
    }

    static void finish() {
        if (level == null) return;
        try {
            int inB = 0;
            if (level.getBlockEntity(chestB) instanceof net.minecraft.world.Container c)
                for (int i = 0; i < c.getContainerSize(); i++) inB += c.getItem(i).getCount();
            R.put("pipeItems", inB + " cobblestone reached chest B (redstone engine " + LegacySmokeMachines.slot(redstone, "isRedstonePowered") + ", facing " + LegacySmokeMachines.slot(redstone, "currentDirection") + ")");
            if (inB <= 0) FAILED.put("pipeItems", "no items through the pipes");
            int a = amount(tankA, "tank"), b = amount(tankB, "tank");
            R.put("pipeFluids", "tank A " + a + " mB, tank B " + b + " mB");
            if (b <= 0) FAILED.put("pipeFluids", "no water through the fluid pipes");
            int pumped = amount(pump, "tank");
            R.put("pump", pumped + " mB pumped, water under it " + level.getBlockState(pumpPos.below()).is(Blocks.WATER));
            if (pumped <= 0) {
                var left = new java.util.ArrayList<String>();
                call(pump, "getDebugInfo", left, new java.util.ArrayList<String>(), legacybridge.v1122.net.minecraft.util.EnumFacing.UP);
                R.put("pumpDebug", left + " battery " + LegacySmokeMachines.slot(pump, "battery") + " queue " + LegacySmokeMachines.slot(pump, "queue"));
                FAILED.put("pump", "pumped nothing");
            }
            int gas = amount(distiller, "tankGasOut"), liquid = amount(distiller, "tankLiquidOut");
            R.put("distiller", "oil left " + amount(distiller, "tankIn") + " mB, gas out " + gas + " mB, liquid out " + liquid + " mB");
            if (gas + liquid <= 0) FAILED.put("distiller", "distilled nothing");
            // every machine saves (the world save writes each one; a throw keeps stale data)
            var unsaved = new java.util.ArrayList<String>();
            var w = LegacyWorlds.get(level);
            for (var p : BlockPos.betweenClosed(at(-1, -1), at(10, 52).above(1))) {
                var te = w.func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
                if (te == null || !te.getClass().getName().startsWith("buildcraft")) continue;
                try { te.func_189515_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()); }
                catch (RuntimeException e) { unsaved.add(te.getClass().getSimpleName() + ": " + e); }
            }
            R.put("saves", unsaved.isEmpty() ? "every machine saves" : unsaved.toString());
            if (!unsaved.isEmpty()) FAILED.put("saves", unsaved.toString());
            int stoneLeft = 0;
            for (int d = 1; d <= 4; d++) if (level.getBlockState(wellPos.below(d)).is(Blocks.STONE)) stoneLeft++;
            R.put("miningWell", (4 - stoneLeft) + " of 4 stone below mined");
            if (stoneLeft == 4) FAILED.put("miningWell", "mined nothing");
            R.put("stirling", "heat peak " + peakHeatStirling + ", power peak " + peakPowerStirling + " µMJ, burning " + call(stirling, "isBurning"));
            if (peakPowerStirling <= 0) FAILED.put("stirling", "no MJ from coal");
            R.put("combustion", "heat peak " + peakHeatCombustion + ", power peak " + peakPowerCombustion + " µMJ, fuel left " + amount(combustion, "tankFuel") + " mB");
            if (peakPowerCombustion <= 0) FAILED.put("combustion", "no MJ from fuel");
            finishMore();
        } catch (Throwable t) {
            error("finish", t);
        }
    }

    // ---- P2 checks (docs/BUILDCRAFT-COMPLETION.md #9-#16): rows of z 16 and up, so the first rows stay as they were ----

    private static BlockPos chestAt(BlockPos p, int cobble) {
        level.setBlock(p, Blocks.CHEST.defaultBlockState(), 3);
        if (cobble > 0 && level.getBlockEntity(p) instanceof net.minecraft.world.Container c) c.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE, cobble));
        return p;
    }

    private static int count(BlockPos p) {
        int n = 0;
        if (level.getBlockEntity(p) instanceof net.minecraft.world.Container c) for (int i = 0; i < c.getContainerSize(); i++) n += c.getItem(i).getCount();
        return n;
    }

    private static Object pipeBehaviour(BlockPos p) throws ReflectiveOperationException {
        var te = LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
        return call(call(te, "getPipe"), "getBehaviour");
    }

    private static BlockPos goldDst, ironNorth, ironEast, diaNorth, diaEast, obsDst, kinWell;

    private static void startMore() throws ReflectiveOperationException {
        startOil();
        startGate();
        startFiller();
        // gold pipe: items run through two of them
        chestAt(at(0, 16), 16);
        put(at(1, 16), pipe("pipeItemWood"), 0);
        put(at(2, 16), pipe("pipeItemGold"), 0);
        put(at(3, 16), pipe("pipeItemGold"), 0);
        goldDst = chestAt(at(4, 16), 0);
        engine(at(1, 16).above(), 0);
        // iron pipe turned north: items go to the north chest only
        chestAt(at(0, 19), 16);
        put(at(1, 19), pipe("pipeItemWood"), 0);
        put(at(2, 19), pipe("pipeItemIron"), 0);
        ironNorth = chestAt(at(2, 18), 0);
        ironEast = chestAt(at(3, 19), 0);
        engine(at(1, 19).above(), 0);
        call(pipeBehaviour(at(2, 19)), "setCurrentDir", legacybridge.v1122.net.minecraft.util.EnumFacing.NORTH);
        // diamond pipe with cobblestone filtered to the north side: cobblestone goes north, not east
        chestAt(at(0, 23), 16);
        put(at(1, 23), pipe("pipeItemWood"), 0);
        put(at(2, 23), pipe("pipeItemDiamond"), 0);
        diaNorth = chestAt(at(2, 22), 0);
        diaEast = chestAt(at(3, 23), 0);
        engine(at(1, 23).above(), 0);
        call(LegacySmokeMachines.slot(pipeBehaviour(at(2, 23)), "filters"), "setStackInSlot", legacybridge.v1122.net.minecraft.util.EnumFacing.NORTH.ordinal() * 9, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150347_e), 1));
        // obsidian pipe: its only pipe-side connection is the chest (east), so it sucks from the west; an engine on the south powers it
        put(at(2, 30), pipe("pipeItemObsidian"), 0);
        obsDst = chestAt(at(3, 30), 0);
        level.setBlock(at(1, 30).below(), Blocks.STONE.defaultBlockState(), 3); // the dropped cobblestone rests here (else it falls away before the engine warms up)
        engine(at(2, 31), 0);
        var drop = new net.minecraft.world.entity.item.ItemEntity(level, at(1, 30).getX() + 0.5, at(1, 30).getY() + 0.5, at(1, 30).getZ() + 0.5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 8), 0, 0, 0); // no random toss (see the chute)
        level.addFreshEntity(drop);
        // kinesis pipes: a stirling engine pushes MJ through a wooden and two stone power pipes into a mining well
        coalEngine(at(0, 26));
        put(at(1, 26), pipe("pipePowerWood"), 0);
        put(at(2, 26), pipe("pipePowerStone"), 0);
        put(at(3, 26), pipe("pipePowerStone"), 0);
        kinWell = at(4, 26);
        for (int d = 1; d <= 4; d++) level.setBlock(kinWell.below(d), Blocks.STONE.defaultBlockState(), 2);
        put(kinWell, block("buildcraftfactory", "mining_well"), 0);
        // chute (faces up): picks up the cobblestone lying above it, drops it into the chest below, a redstone engine beside it
        chutePos = at(2, 34);
        chuteDst = chestAt(chutePos.below(), 0);
        put(chutePos, block("buildcraftfactory", "chute"), 0);
        engine(chutePos.east(), 0);
        level.addFreshEntity(new net.minecraft.world.entity.item.ItemEntity(level, chutePos.getX() + 0.5, chutePos.getY() + 1.1, chutePos.getZ() + 0.5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE, 8), 0, 0, 0)); // no random toss: up to 0.1 b/t sideways carried it off the chute's 1-block top in ~1 run of 3
        // flood gate: 4000 mB of water on a stone floor floods the blocks around it
        floodPos = at(6, 34);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) level.setBlock(floodPos.offset(dx, -1, dz), Blocks.STONE.defaultBlockState(), 2);
        flood = put(floodPos, block("buildcraftfactory", "flood_gate"), 0);
        call(LegacySmokeMachines.slot(flood, "tank"), "fill", new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.WATER, 4000), true);
        // auto workbench: blueprint two planks in a column = sticks, eight planks inside, a redstone engine beside it
        autoPos = at(2, 38);
        autoBench = put(autoPos, block("buildcraftfactory", "autoworkbench_item"), 0);
        var planks = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150344_f), 1);
        call(LegacySmokeMachines.slot(autoBench, "invBlueprint"), "setStackInSlot", 0, planks.func_77946_l());
        call(LegacySmokeMachines.slot(autoBench, "invBlueprint"), "setStackInSlot", 3, planks.func_77946_l());
        call(LegacySmokeMachines.slot(autoBench, "invMaterials"), "setStackInSlot", 0, new legacybridge.v1122.net.minecraft.item.ItemStack(planks.func_77973_b(), 8));
        engine(autoPos.east(), 0);
        // heat exchanger: three in a row (start, middle, end) form one section
        heatA = put(at(6, 38), block("buildcraftfactory", "heat_exchange"), 0);
        heatB = put(at(7, 38), block("buildcraftfactory", "heat_exchange"), 0);
        heatC = put(at(8, 38), block("buildcraftfactory", "heat_exchange"), 0);
        // assembly table with a laser on top and a stirling engine beside the laser: four redstone dust become a chipset
        tablePos = at(6, 42);
        table = put(tablePos, block("buildcraftsilicon", "assembly_table"), 0);
        tableChest = chestAt(tablePos.below(), 0); // the table hands its chipset to a neighbouring inventory
        call(LegacySmokeMachines.slot(table, "inv"), "setStackInSlot", 0, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151137_ax, 4));
        laser = put(tablePos.above(), block("buildcraftsilicon", "laser"), 0, -90F);
        coalEngine(tablePos.above().east());
    }

    private static int oilCx, oilCz;
    private static String oilScan;

    /** Oil worldgen: BuildCraft's generator decides per chunk from a seed and the biome; find a chunk with a spring in a fixed region, generate it and its neighbours. */
    private static void startOil() throws ReflectiveOperationException {
        var gen = Class.forName("buildcraft.energy.generation.OilGenerator", true, bc);
        var getStructures = gen.getMethod("getStructures", legacybridge.v1122.net.minecraft.world.World.class, int.class, int.class);
        long t0 = System.nanoTime();
        int scanned = 0;
        int x0 = 3000 + 200 * (int) (level.getGameTime() / LegacySmokeMachines.TICKS); // fresh chunks each run: the world persists, and a chunk populates once
        search:
        for (int x = x0; x < x0 + 150; x++) for (int z = 3000; z < 3150; z++) {
            scanned++;
            var list = (java.util.List<?>) getStructures.invoke(null, LegacyWorlds.get(level), x, z);
            if (list.stream().anyMatch(o -> o.getClass().getSimpleName().equals("Spring"))) { oilCx = x; oilCz = z; break search; }
        }
        oilScan = scanned + " chunks scanned in " + (System.nanoTime() - t0) / 1_000_000 + " ms";
        var cfg = Class.forName("buildcraft.energy.BCEnergyConfig", true, bc);
        var biome = LegacyWorlds.get(level).func_180494_b(new legacybridge.v1122.net.minecraft.util.math.BlockPos(3000 * 16 + 8, 64, 3000 * 16 + 8));
        oilScan += ", biome " + (biome == null ? null : biome.getRegistryName()) + ", excluded " + cfg.getField("excludedBiomes").get(null) + " blacklist " + cfg.getField("excludedBiomesIsBlackList").get(null) + ", rate " + cfg.getField("oilWellGenerationRate").get(null) + ", large " + cfg.getField("largeOilGenProb").get(null) + ", dims " + cfg.getField("excludedDimensions").get(null) + " " + cfg.getField("excludedDimensionsIsBlackList").get(null);
        if (oilCx == 0) return;
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) { level.setChunkForced(oilCx + dx, oilCz + dz, true); level.getChunk(oilCx + dx, oilCz + dz); }
    }

    private static void finishOil() {
        if (oilCx == 0) { R.put("oilWorldgen", "no spring in " + oilScan); FAILED.put("oilWorldgen", "no spring chunk found"); return; }
        int springs = 0, oil = 0;
        for (var p : BlockPos.betweenClosed(new BlockPos((oilCx - 1) * 16, level.getMinY(), (oilCz - 1) * 16), new BlockPos((oilCx + 2) * 16 - 1, level.getMaxY(), (oilCz + 2) * 16 - 1))) {
            var id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock());
            if (id.getNamespace().equals("buildcraftcore") && id.getPath().equals("spring")) springs++;
            else if (id.getNamespace().equals("buildcraftenergy") && id.getPath().startsWith("fluid_block_oil")) oil++;
        }
        R.put("oilWorldgen", "spring chunk " + oilCx + "," + oilCz + ": " + springs + " springs, " + oil + " oil blocks (" + oilScan + ")");
        var spring = level.getChunkSource().getChunkNow(oilCx, oilCz);
        R.put("oilDebug", "spring chunk loaded " + (spring != null) + ", legacy population pending " + (spring == null ? null : spring.getData(LegacyWorldGen.PENDING)));
        if (springs == 0 || oil == 0) FAILED.put("oilWorldgen", "a spring chunk generated no spring or no oil");
    }

    private static Object gateLogic, fillerTe;
    private static int gatePeak;
    private static BlockPos fillerBox;

    private static Object enumConst(String cls, String name) throws ReflectiveOperationException { return field(cls, name); }

    /** A gate on a pipe whose trigger is always true and action is "redstone output": the gate must output a redstone signal. */
    private static BlockPos gateLamp() { return at(1, 44); }
    private static Object gateWires;

    private static void startGate() throws ReflectiveOperationException {
        var te = put(at(0, 44), pipe("pipeItemWood"), 0);
        level.setBlock(gateLamp(), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        var variant = Class.forName("buildcraft.silicon.gate.GateVariant", true, bc).getConstructors()[0].newInstance(
                enumConst("buildcraft.silicon.gate.EnumGateLogic", "AND"), enumConst("buildcraft.silicon.gate.EnumGateMaterial", "IRON"), enumConst("buildcraft.silicon.gate.EnumGateModifier", "NO_MODIFIER"));
        Object gate = null;
        for (var c : Class.forName("buildcraft.silicon.plug.PluggableGate", true, bc).getConstructors())
            if (c.getParameterTypes()[3].getSimpleName().equals("GateVariant")) gate = c.newInstance(field("buildcraft.silicon.BCSiliconPlugs", "gate"), te, legacybridge.v1122.net.minecraft.util.EnumFacing.UP, variant);
        call(te, "replacePluggable", legacybridge.v1122.net.minecraft.util.EnumFacing.UP, gate);
        gateLogic = LegacySmokeMachines.slot(gate, "logic");
        var pair = ((Object[]) LegacySmokeMachines.slot(gateLogic, "statements"))[0];
        call(LegacySmokeMachines.slot(pair, "trigger"), "set", pick((java.util.Collection<?>) call(gateLogic, "getAllValidTriggers"), "trigger.true"));
        call(LegacySmokeMachines.slot(pair, "action"), "set", pick((java.util.Collection<?>) call(gateLogic, "getAllValidActions"), "redstone.output"));
        // wire: a red wire in the same pipe, the gate's second pair (always true -> red pipe signal) powers it
        try {
            gateWires = call(te, "getWireManager");
            call(gateWires, "addPart", Class.forName("buildcraft.api.transport.EnumWirePart", true, bc).getEnumConstants()[0], legacybridge.v1122.net.minecraft.item.EnumDyeColor.RED);
            var pair2 = ((Object[]) LegacySmokeMachines.slot(gateLogic, "statements"))[1];
            call(LegacySmokeMachines.slot(pair2, "trigger"), "set", pick((java.util.Collection<?>) call(gateLogic, "getAllValidTriggers"), "trigger.true"));
            call(LegacySmokeMachines.slot(pair2, "action"), "set", pick((java.util.Collection<?>) call(gateLogic, "getAllValidActions"), "red"));
        } catch (Throwable t) { R.put("wireSetup", String.valueOf(t)); }
    }

    /** The wrapped statement a gate offers whose tag contains the text (what a player picks in the gate's window). */
    private static Object pick(java.util.Collection<?> offered, String tag) throws ReflectiveOperationException {
        var tags = new java.util.ArrayList<String>();
        for (var w : offered) { var t = String.valueOf(call(w, "getUniqueTag")); tags.add(t); if (t.contains(tag)) return w; }
        throw new IllegalStateException("gate offers no " + tag + ": " + tags);
    }

    /** A filler with a stirling engine, 16 stone, a 3x3 box and the "fill" pattern fills the box with stone. */
    private static void startFiller() throws ReflectiveOperationException {
        var f = at(0, 47);
        fillerTe = put(f, block("buildcraftbuilders", "filler"), 0);
        coalEngine(f.east());
        call(LegacySmokeMachines.slot(fillerTe, "invResources"), "setStackInSlot", 0, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150348_b), 16));
        fillerBox = at(3, 46);
        var min = new legacybridge.v1122.net.minecraft.util.math.BlockPos(fillerBox.getX(), fillerBox.getY(), fillerBox.getZ());
        var max = min.func_177982_a(2, 0, 2);
        call(LegacySmokeMachines.slot(fillerTe, "box"), "initialize", Class.forName("buildcraft.lib.misc.data.Box", true, bc).getConstructor(min.getClass(), min.getClass()).newInstance(min, max));
        call(fillerTe, "setPattern", field("buildcraft.builders.BCBuildersStatements", "PATTERN_FILL"), java.lang.reflect.Array.newInstance(Class.forName("buildcraft.api.statements.IStatementParameter", true, bc), 0));
        call(LegacySmokeMachines.slot(fillerTe, "patternStatement"), "postSetFromGui", -1); // what the window does after a pick: rebuilds the building info
        // a second filler placed against a Land Mark area (3 volume markers at corners of a 5x1x5 area) takes that area as its box
        var m1 = at(6, 50);
        Object marker = null;
        for (var p : new BlockPos[] {m1, m1.east(4), m1.south(4)}) { var t = put(p, block("buildcraftcore", "marker_volume"), 0); if (marker == null) marker = t; }
        // a real right-click (empty hand) on the marker: the block's own onBlockActivated through the bridge, as a player does it
        R.put("markerClick", String.valueOf(LegacyMenus.open((net.minecraft.server.level.ServerPlayer) player, m1, Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(m1))));
        R.put("markerConn", String.valueOf(call(marker, "min")) + " .. " + call(marker, "max"));
        markerFiller = put(m1.west(), block("buildcraftbuilders", "filler"), 0, 0F, -90F); // looks east at the marker: faces west, its area is east
        markerBoxMin = m1;
        startLateMarkers();
        coalEngine(m1.west(2));
        call(LegacySmokeMachines.slot(markerFiller, "invResources"), "setStackInSlot", 0, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150348_b), 64));
        call(markerFiller, "setPattern", field("buildcraft.builders.BCBuildersStatements", "PATTERN_FILL"), java.lang.reflect.Array.newInstance(Class.forName("buildcraft.api.statements.IStatementParameter", true, bc), 0));
        call(LegacySmokeMachines.slot(markerFiller, "patternStatement"), "postSetFromGui", -1);
    }
    private static Object markerFiller, lateFiller;
    private static BlockPos lateMarker;
    /** The order of the play test: filler first, then a square of 4 Land Marks behind it, then a right-click on one. */
    private static void startLateMarkers() throws ReflectiveOperationException {
        var f = at(8, 54);
        lateFiller = put(f, block("buildcraftbuilders", "filler"), 0, 0F, -90F);
        lateMarker = f.east();
        for (var p : new BlockPos[] {lateMarker, lateMarker.east(3), lateMarker.south(3), lateMarker.east(3).south(3)}) put(p, block("buildcraftcore", "marker_volume"), 0);
        R.put("lateClick", String.valueOf(LegacyMenus.open((net.minecraft.server.level.ServerPlayer) player, lateMarker, Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(lateMarker))));
    }
    private static BlockPos markerBoxMin;

    private static void finishGateAndFiller() throws ReflectiveOperationException {
        boolean lit = level.getBlockState(gateLamp()).getValue(net.minecraft.world.level.block.RedstoneLampBlock.LIT);
        R.put("gate", "redstone output peak " + gatePeak + ", lamp lit " + lit + ", on " + LegacySmokeMachines.slot(gateLogic, "isOn"));
        R.put("gateDebug", "active actions " + LegacySmokeMachines.slot(gateLogic, "activeActions") + ", triggerOn " + java.util.Arrays.toString((boolean[]) LegacySmokeMachines.slot(gateLogic, "triggerOn")) + ", actionOn " + java.util.Arrays.toString((boolean[]) LegacySmokeMachines.slot(gateLogic, "actionOn")) + ", side " + LegacySmokeMachines.slot(gateLogic, "redstoneOutputSide"));
        var dbg = new java.util.ArrayList<String>();
        call(fillerTe, "getDebugInfo", dbg, new java.util.ArrayList<String>(), legacybridge.v1122.net.minecraft.util.EnumFacing.UP);
        R.put("fillerDebug", dbg + " hasBox " + call(fillerTe, "hasBox") + " valid " + call(fillerTe, "isValid") + " locked " + call(fillerTe, "isLocked") + " mode " + LegacySmokeMachines.slot(fillerTe, "mode") + " finished " + LegacySmokeMachines.slot(fillerTe, "finished") + " toPlace " + call(fillerTe, "getCountToPlace") + " pattern " + call(LegacySmokeMachines.slot(fillerTe, "patternStatement"), "get") + " box " + LegacySmokeMachines.slot(fillerTe, "box") + " res " + call(LegacySmokeMachines.slot(fillerTe, "invResources"), "getStackInSlot", 0));
        var mbox = LegacySmokeMachines.slot(markerFiller, "box");
        R.put("fillerMarker", "box " + mbox + " hasBox " + call(markerFiller, "hasBox"));
        var tag = (legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) call(markerFiller, "func_189515_b", new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
        var again = Class.forName("buildcraft.lib.misc.data.Box", true, bc).getConstructor().newInstance();
        call(again, "initialize", tag.func_74775_l("box"));
        int mstone = 0;
        for (var p : BlockPos.betweenClosed(markerBoxMin, markerBoxMin.offset(4, 0, 4))) if (level.getBlockState(p).is(Blocks.STONE)) mstone++;
        R.put("fillerMarkerBuilt", mstone + " of 25 stone placed; " + call(markerFiller, "isValid") + " " + call(markerFiller, "getCountToPlace"));
        if (mstone == 0) FAILED.put("fillerMarkerBuilt", "the marker-area filler placed no stone");
        var lm = call(lateMarker == null ? null : level == null ? null : LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(lateMarker.getX(), lateMarker.getY(), lateMarker.getZ())), "max");
        R.put("lateMarkerArea", "connected max " + lm + "; filler placed first has box " + call(lateFiller, "hasBox") + " (BuildCraft only reads markers in the filler's onPlacedBy, as in 1.12.2)");
        if (!String.valueOf(lm).contains("x=" + (lateMarker.getX() + 3))) FAILED.put("markerClick", "right-clicking a Land Mark did not connect the markers: max " + lm);
        // a quarry placed on the area calls removeFromWorld: the server's marker cache must drop every marker (that sends the clients the removal, so the lasers go)
        var lmTile = LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(lateMarker.getX(), lateMarker.getY(), lateMarker.getZ()));
        if (lmTile != null) {
            call(lmTile, "removeFromWorld");
            var cache = call(field("buildcraft.core.marker.VolumeCache", "INSTANCE"), "getSubCache", LegacyWorlds.get(level));
            var left = new java.util.ArrayList<String>();
            for (var p : new BlockPos[] {lateMarker, lateMarker.east(3), lateMarker.south(3), lateMarker.east(3).south(3)})
                if ((Boolean) call(cache, "hasLoadedOrUnloadedMarker", new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ())) || call(cache, "getConnection", new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ())) != null) left.add(p.toShortString());
            R.put("markerRemoved", "markers still cached or connected: " + left + "; block now " + level.getBlockState(lateMarker));
            if (!left.isEmpty()) FAILED.put("markerRemoved", "volume markers destroyed by removeFromWorld stayed in BuildCraft's marker cache (breakBlock not called): " + left);
        }
        R.put("fillerMarkerNbt", tag.func_74775_l("box") + " -> " + again);
        if (!(Boolean) call(markerFiller, "hasBox") || !String.valueOf(call(mbox, "min")).equals(String.valueOf(call(again, "min"))) || !String.valueOf(call(mbox, "min")).contains("x=" + markerBoxMin.getX() + ", y=" + markerBoxMin.getY() + ", z=" + markerBoxMin.getZ())) FAILED.put("fillerMarker", "a filler placed against Land Marks ignored their area: " + mbox);
        boolean wired = gateWires != null && (Boolean) call(gateWires, "isAnyPowered", legacybridge.v1122.net.minecraft.item.EnumDyeColor.RED);
        R.put("wire", "red wire powered " + wired);
        if (!wired) FAILED.put("wire", "the gate's pipe signal didn't power the red wire");
        if (gatePeak <= 0 || !lit) FAILED.put("gate", "the gate's redstone output didn't light the lamp beside its pipe");
        int stone = 0;
        for (var p : BlockPos.betweenClosed(fillerBox, fillerBox.offset(2, 0, 2))) if (level.getBlockState(p).is(Blocks.STONE)) stone++;
        R.put("filler", stone + " of 9 stone placed in its box");
        if (stone == 0) FAILED.put("filler", "the filler placed no stone in its box");
    }

    private static BlockPos chutePos, chuteDst, floodPos, autoPos, tablePos;
    private static Object flood, autoBench, heatA, heatB, heatC, table, laser;
    private static int ticks;

    /** After a few ticks the assembly table knows its recipes: the player would click the chipset's row to save it. */
    private static void lateSetup() throws ReflectiveOperationException {
        @SuppressWarnings("unchecked") var states = (java.util.SortedMap<Object, Object>) LegacySmokeMachines.slot(table, "recipesStates");
        var saved = Class.forName("buildcraft.silicon.EnumAssemblyRecipeState", true, bc).getField("SAVED").get(null);
        var names = new java.util.ArrayList<String>();
        for (var k : new java.util.ArrayList<>(states.keySet())) {
            var out = (legacybridge.v1122.net.minecraft.item.ItemStack) LegacySmokeMachines.slot(k, "output");
            names.add(LegacySmokeMachines.slot(k, "recipe") + " " + out.func_77973_b().getRegistryName() + "@" + out.func_77960_j() + "x" + out.func_190916_E());
            if (out.func_77973_b() == field("buildcraft.silicon.BCSiliconItems", "redstoneChipset")) states.put(k, saved);
        }
        R.put("assemblyRecipes", names.toString());
    }

    private static long laserPower;
    private static BlockPos tableChest;

    /**
     * A redstone chipset costs 10,000 MJ, days of a stirling engine's laser: once the laser has delivered some, top the
     * table up to its target so the craft and its output run within the smoke's ticks.
     */
    private static void topUpTable() throws ReflectiveOperationException {
        laserPower = (Long) LegacySmokeMachines.slot(table, "power");
        long target = (Long) call(table, "getTarget");
        if (laserPower <= 0 || target <= 0) return;
        for (Class<?> c = table.getClass(); c != null; c = c.getSuperclass())
            try { var f = c.getDeclaredField("power"); f.setAccessible(true); f.setLong(table, target); return; } catch (NoSuchFieldException ignored) {}
    }

    private static void finishMore() {
        finishOil();
        try { finishGateAndFiller(); } catch (Throwable t) { error("gate/filler", t); }
        int g = count(goldDst), in = count(ironNorth), ie = count(ironEast), dn = count(diaNorth), de = count(diaEast), o = count(obsDst);
        R.put("pipeGold", g + " cobblestone through gold pipes");
        if (g <= 0) FAILED.put("pipeGold", "nothing through gold pipes");
        R.put("pipeIron", in + " north, " + ie + " east");
        if (in <= 0 || ie > 0) FAILED.put("pipeIron", "iron pipe turned north gave north " + in + ", east " + ie);
        R.put("pipeDiamond", dn + " north (filtered), " + de + " east");
        if (dn <= 0 || de > 0) FAILED.put("pipeDiamond", "diamond pipe filter gave north " + dn + ", east " + de);
        R.put("pipeObsidian", o + " cobblestone sucked up");
        if (o <= 0) {
            try {
                var b = pipeBehaviour(at(2, 30));
                var left = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, net.minecraft.world.phys.AABB.encapsulatingFullBlocks(at(-1, 29), at(4, 32)));
                R.put("pipeObsidianDebug", "open face " + call(b, "getOpenFace") + ", connected " + java.util.Arrays.stream(legacybridge.v1122.net.minecraft.util.EnumFacing.values()).filter(f -> { try { return (Boolean) call(call(LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(at(2, 30).getX(), at(2, 30).getY(), at(2, 30).getZ())), "getPipe"), "isConnected", f); } catch (Exception e) { return false; } }).toList() + ", items left " + left.size() + " " + left.stream().map(e -> e.position() + "x" + e.getItem().getCount()).toList());
            } catch (Throwable t) { R.put("pipeObsidianDebug", t.toString()); }
            FAILED.put("pipeObsidian", "obsidian pipe sucked nothing");
        }
        try { moreResults(); } catch (Throwable t) { error("moreResults", t); }
        int mined = 0;
        for (int d = 1; d <= 4; d++) if (!level.getBlockState(kinWell.below(d)).is(Blocks.STONE)) mined++;
        R.put("pipeKinesis", mined + " of 4 stone mined by a well on power pipes");
        if (mined == 0) FAILED.put("pipeKinesis", "no MJ through the power pipes");
    }

    private static void moreResults() throws ReflectiveOperationException {
        int c = count(chuteDst);
        R.put("chute", c + " cobblestone carried down, chute faces " + LegacyWorlds.get(level).func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(chutePos.getX(), chutePos.getY(), chutePos.getZ())));
        if (c <= 0) FAILED.put("chute", "chute moved nothing");
        int water = 0;
        for (var p : BlockPos.betweenClosed(floodPos.offset(-6, -1, -6), floodPos.offset(6, 1, 6))) if (level.getBlockState(p).is(Blocks.WATER)) water++;
        var seen = new java.util.TreeSet<String>();
        for (var p : BlockPos.betweenClosed(floodPos.offset(-6, -1, -6), floodPos.offset(6, 1, 6))) { var st = level.getBlockState(p); if (!st.isAir() && !st.is(Blocks.STONE)) seen.add(st.toString()); }
        R.put("floodGate", water + " water blocks, tank " + amount(flood, "tank") + " mB, blocks " + seen);
        if (water <= 0) FAILED.put("floodGate", "flooded nothing");
        var res = (legacybridge.v1122.net.minecraft.item.ItemStack) call(LegacySmokeMachines.slot(autoBench, "invResult"), "getStackInSlot", 0);
        R.put("autoWorkbench", "result " + res.func_77973_b().getClass().getSimpleName() + " x" + res.func_190916_E() + " " + res.func_77977_a());
        R.put("autoDebug", "recipe " + ((legacybridge.v1122.net.minecraft.item.ItemStack) call(autoBench, "getCurrentRecipeOutput")).func_77973_b().getRegistryName() + " x" + ((legacybridge.v1122.net.minecraft.item.ItemStack) call(autoBench, "getCurrentRecipeOutput")).func_190916_E() + ", canCraft " + call(LegacySmokeMachines.slot(autoBench, "crafting"), "canCraft") + ", power " + LegacySmokeMachines.slot(autoBench, "powerStored") + ", blueprint0 " + call(LegacySmokeMachines.slot(autoBench, "invBlueprint"), "getStackInSlot", 0) + ", materials " + call(LegacySmokeMachines.slot(autoBench, "invMaterials"), "getStackInSlot", 0) + ", state " + LegacyWorlds.get(level).func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(autoPos.getX(), autoPos.getY(), autoPos.getZ())));
        if (res.func_190926_b()) FAILED.put("autoWorkbench", "crafted nothing");
        R.put("heatExchanger", "A start " + call(heatA, "isStart") + " end " + call(heatA, "isEnd") + ", B start " + call(heatB, "isStart") + " end " + call(heatB, "isEnd") + ", C start " + call(heatC, "isStart") + " end " + call(heatC, "isEnd"));
        R.put("chuteDebug", "inv " + ((legacybridge.v1122.net.minecraft.item.ItemStack) call(LegacySmokeMachines.slot(LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(chutePos.getX(), chutePos.getY(), chutePos.getZ())), "inv"), "getStackInSlot", 0)).func_77973_b().getRegistryName() + " / " + call(LegacySmokeMachines.slot(LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(chutePos.getX(), chutePos.getY(), chutePos.getZ())), "inv"), "getStackInSlot", 0) + ", entities " + level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(chutePos).inflate(3)).stream().map(e -> e.position() + "x" + e.getItem().getCount()).toList() + ", progress " + LegacySmokeMachines.slot(LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(chutePos.getX(), chutePos.getY(), chutePos.getZ())), "progress") + ", above " + count(chutePos.above()) + ", below " + count(chutePos.below()) + ", tile at above " + LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(chutePos.getX(), chutePos.getY() + 1, chutePos.getZ())) + ", below " + LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(chutePos.getX(), chutePos.getY() - 1, chutePos.getZ())));
        R.put("heatDebug2", "checkNeighbours " + LegacySmokeMachines.slot(heatA, "checkNeighbours") + "/" + LegacySmokeMachines.slot(heatB, "checkNeighbours"));
        R.put("heatDebug", LegacyWorlds.get(level).func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(at(6, 38).getX(), at(6, 38).getY(), at(6, 38).getZ())).toString());
        if (call(heatA, "getSection") == null || call(heatC, "getSection") == null) FAILED.put("heatExchanger", "no exchange section formed");
        var items = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, net.minecraft.world.phys.AABB.encapsulatingFullBlocks(tablePos.offset(-4, -4, -4), tablePos.offset(4, 4, 4)));
        R.put("assembly", "table power " + LegacySmokeMachines.slot(table, "power") + " of " + call(table, "getTarget") + ", dust left " + ((legacybridge.v1122.net.minecraft.item.ItemStack) call(LegacySmokeMachines.slot(table, "inv"), "getStackInSlot", 0)).func_190916_E() + ", states " + ((java.util.SortedMap<?, ?>) LegacySmokeMachines.slot(table, "recipesStates")).values() + ", items dropped " + items.stream().map(e -> e.getItem().toString()).toList() + ", laser facing " + LegacyWorlds.get(level).func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(tablePos.getX(), tablePos.getY() + 1, tablePos.getZ())));
        R.put("assemblyLaser", laserPower + " µMJ from the laser by tick 300");
        if (laserPower <= 0) FAILED.put("assemblyLaser", "the laser gave the table no power");
        int chips = 0;
        if (level.getBlockEntity(tableChest) instanceof net.minecraft.world.Container ct)
            for (int i = 0; i < ct.getContainerSize(); i++) if (ct.getItem(i).getItem().toString().contains("redstone_chipset")) chips += ct.getItem(i).getCount();
        R.put("assemblyChipsets", chips + " redstone chipset(s) in the chest under the table");
        if (chips <= 0) FAILED.put("assembly", "no redstone chipset made");
    }
}
