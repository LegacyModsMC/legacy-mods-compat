package legacybridge.backend;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraftforge.fluids.Fluid;
import legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Smoke: every IC2 machine and generator (ic2:te variant) with item slots, run by IC2's own code. Each is placed alone at a
 * fresh far position; a machine gets energy every tick through its energy component, its input slots an item from its own
 * recipe manager (else the first item the slot accepts), and its tanks the first fluid they take. After the smoke's ticks:
 * which made output (items in an output slot, a new fluid, or for a generator stored energy). Required: the clear-cut
 * processing machines below.
 */
final class LegacySmokeMachineSweep {
    private LegacySmokeMachineSweep() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    /** Machines that need nothing but energy and an input: these must produce. */
    private static final List<String> REQUIRED = List.of("macerator", "extractor", "compressor", "electric_furnace", "induction_furnace",
            "metal_former", "ore_washing_plant", "block_cutter", "solid_canner", "centrifuge", "blast_furnace", "fermenter"); // not the recycler: its scrap is random (1 in 8)
    private record Machine(String name, Object te, boolean generator, String fed, Map<String, String> tanksBefore) {}
    private static final List<Machine> MACHINES = new ArrayList<>();
    private static ServerLevel level;

    static void start(ServerLevel l) {
        level = l;
        try {
            var te = (LegacyBridgeBlockItem) net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "te"));
            var legacyItem = (legacybridge.v1122.net.minecraft.item.ItemBlock) te.legacy();
            BlockPos base = new BlockPos(-3000, l.getMaxY() - 20, 3000);
            List<ItemStack> anyItem = anyItem();
            int n = 0;
            for (var v : LegacyContent.variants(legacyItem, "ic2", "te")) {
                if (v.key() == null || v.key().endsWith(".invalid")) continue;
                String name = v.key().substring(v.key().lastIndexOf('.') + 1);
                BlockPos pos = base.offset(3 * (n % 16), 0, 3 * (n / 16));
                n++;
                l.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
                for (BlockPos p : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 2, 1))) // the smoke world is kept between runs
                    l.setBlock(p, p.getY() < pos.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
                Object t;
                try {
                    t = LegacySmokeMachines.place(l, pos, te, legacyItem, v.meta());
                } catch (Throwable e) {
                    RESULT.put(name, "placing failed: " + e);
                    continue;
                }
                if (t == null) continue;
                List<Object> inputs = new ArrayList<>();
                boolean hasOutput = false;
                for (Object s : slots(t)) {
                    String kind = s.getClass().getSimpleName();
                    if (kind.contains("Output")) hasOutput = true;
                    else if (!kind.contains("Upgrade") && !kind.contains("Charge") && !kind.contains("Reactor") && (Boolean) call(s, "canInput")) inputs.add(s);
                }
                Object energy = field(t, "energy");
                boolean generator = energy != null && ((java.util.Set<?>) call(energy, "getSinkDirs")).isEmpty() && !((java.util.Set<?>) call(energy, "getSourceDirs")).isEmpty();
                if (!generator && (!hasOutput || inputs.isEmpty())) { l.setBlock(pos, Blocks.AIR.defaultBlockState(), 3); n--; continue; } // not a processing machine
                StringBuilder fed = new StringBuilder();
                for (Object s : inputs) if (s.getClass().getName().contains("Processable")) fill(s, inputs, ownCandidates(s), fed); // a recipe first
                for (Object s : inputs) if ((Boolean) call(s, "isEmpty") && !s.getClass().getSimpleName().contains("Discharge") && !s.getClass().getSimpleName().contains("Liquid")) fill(s, inputs, anyItem, fed); // fluids go in through the capability
                var h = handler(t);
                if (h != null) fill(h, fed);
                warm(t, fed);
                if (HEATED.contains(name)) heatFromFront(l, pos, t, te, legacyItem, fed);
                MACHINES.add(new Machine(name, t, generator, fed.toString().trim(), tanks(t)));
            }
            RESULT.put("machines", MACHINES.size() + " of " + n + " placed: " + MACHINES.stream().map(Machine::name).toList());
            chain(l, te, legacyItem, base.offset(0, 0, -12));
            lavaChain(l, te, legacyItem, base.offset(0, 0, -16));
            Object[] mfeChain = {lavaExchanger, lavaStirling, lavaBox};
            overLevel = l; overPos = base.offset(0, 0, -20).east(2);
            lavaChain(l, te, legacyItem, base.offset(0, 0, -20), "ic2.te.batbox"); // 50 EU/t into a tier-1 BatBox: IC2 blows the BatBox up
            overBox = lavaBox;
            lavaExchanger = mfeChain[0]; lavaStirling = mfeChain[1]; lavaBox = mfeChain[2];
        } catch (Throwable t) {
            RESULT.put("error", t.toString());
            LegacyBridgeMod.LOG.error("SMOKE machineSweep: setup failed", t);
        }
    }

    /** Machines that take heat from the heat source (IHeatSource) on their front: one is placed there, facing back at the machine. */
    private static final List<String> HEATED = List.of("blast_furnace", "fermenter");

    private static void heatFromFront(ServerLevel l, BlockPos pos, Object machine, LegacyBridgeBlockItem te, legacybridge.v1122.net.minecraft.item.ItemBlock legacyItem, StringBuilder fed) {
        try {
            var front = (legacybridge.v1122.net.minecraft.util.EnumFacing) call(machine, "getFacing");
            Object heat = LegacySmokeMachines.place(l, pos.relative(Direction.values()[front.ordinal()]), te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.solid_heat_generator"));
            if (call(heat, "getFacing") != front.func_176734_d()) LegacyMenus.method(heat, "setFacing", legacybridge.v1122.net.minecraft.util.EnumFacing.class).invoke(heat, front.func_176734_d());
            Object fuel = LegacySmokeMachines.slot(heat, "fuelSlot");
            fuel.getClass().getMethod("put", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(fuel, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, 64));
            fed.append("heat generator on ").append(front).append(' ');
        } catch (Throwable e) {
            fed.append("heat generator failed: ").append(e instanceof java.lang.reflect.InvocationTargetException i ? i.getCause() : e).append(' ');
        }
    }

    private static Object chainEnd, chainStirling;
    private static String CHAIN_SETUP = "";

    /** IC2's heat and kinetic chain: a solid heat generator (coal) -> Stirling kinetic generator -> kinetic generator (EU). Each faces the next. */
    private static void chain(ServerLevel l, LegacyBridgeBlockItem te, legacybridge.v1122.net.minecraft.item.ItemBlock legacyItem, BlockPos p) {
        try {
            l.setChunkForced(p.getX() >> 4, p.getZ() >> 4, true);
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(3, 1, 1))) l.setBlock(q, q.getY() < p.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
            Object heat = LegacySmokeMachines.place(l, p, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.solid_heat_generator"));
            Object stirling = chainStirling = LegacySmokeMachines.place(l, p.east(), te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.stirling_kinetic_generator"));
            chainEnd = LegacySmokeMachines.place(l, p.east(2), te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.kinetic_generator"));
            // the Stirling generator's water (filled before it turns: its fluid sides follow its facing) (coolant in, hot coolant out)
            var st = (legacybridge.v1122.net.minecraft.tileentity.TileEntity) stirling;
            var cap = legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY;
            String cooled = "no fluid capability";
            var sides = new java.util.ArrayList<legacybridge.v1122.net.minecraft.util.EnumFacing>(java.util.Arrays.asList(legacybridge.v1122.net.minecraft.util.EnumFacing.values()));
            sides.add(0, null); // no side: the whole block
            for (var side : sides)
                if (st.hasCapability(cap, side)) {
                    var h = (legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler) st.getCapability(cap, side);
                    int filled = h.fill(new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.WATER, 8000), true);
                    if (filled > 0) { cooled = filled + " water from " + side; break; }
                }
            var east = legacybridge.v1122.net.minecraft.util.EnumFacing.EAST;
            LegacyMenus.method(heat, "setFacing", legacybridge.v1122.net.minecraft.util.EnumFacing.class).invoke(heat, east);
            LegacyMenus.method(stirling, "setFacing", legacybridge.v1122.net.minecraft.util.EnumFacing.class).invoke(stirling, east);
            LegacyMenus.method(chainEnd, "setFacing", legacybridge.v1122.net.minecraft.util.EnumFacing.class).invoke(chainEnd, east.func_176734_d());
            Object fuel = LegacySmokeMachines.slot(heat, "fuelSlot");
            fuel.getClass().getMethod("put", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(fuel, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, 16));
            CHAIN_SETUP = "placed; " + cooled;
        } catch (Throwable e) {
            RESULT.put("chain", "setup failed: " + e);
            LegacyBridgeMod.LOG.warn("SMOKE machineSweep: heat chain setup failed", e);
        }
    }

    private static Object lavaExchanger, lavaStirling, lavaBox;
    private static ServerLevel overLevel;
    private static Object overBox;
    private static BlockPos overPos;

    private static void lavaChain(ServerLevel l, LegacyBridgeBlockItem te, legacybridge.v1122.net.minecraft.item.ItemBlock legacyItem, BlockPos p) {
        lavaChain(l, te, legacyItem, p, "ic2.te.mfe");
    }

    /** From a play test: a liquid heat exchanger (lava, 10 heat conductors) -> Stirling generator (heat to EU) -> BatBox. Each faces the next. */
    private static void lavaChain(ServerLevel l, LegacyBridgeBlockItem te, legacybridge.v1122.net.minecraft.item.ItemBlock legacyItem, BlockPos p, String sink) {
        try {
            l.setChunkForced(p.getX() >> 4, p.getZ() >> 4, true);
            for (BlockPos q : BlockPos.betweenClosed(p.offset(-1, -1, -1), p.offset(3, 1, 1))) l.setBlock(q, q.getY() < p.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
            lavaExchanger = LegacySmokeMachines.place(l, p, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.liquid_heat_exchanger"));
            lavaStirling = LegacySmokeMachines.place(l, p.east(), te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.stirling_generator"));
            lavaBox = LegacySmokeMachines.place(l, p.east(2), te, legacyItem, LegacySmokeMachines.variant(legacyItem, sink)); // 100 hU/t makes 50 EU/t: over a BatBox's 32
            var facing = LegacyMenus.method(lavaExchanger, "setFacing", legacybridge.v1122.net.minecraft.util.EnumFacing.class);
            var east = legacybridge.v1122.net.minecraft.util.EnumFacing.EAST;
            facing.invoke(lavaExchanger, east);
            LegacyMenus.method(lavaStirling, "setFacing", legacybridge.v1122.net.minecraft.util.EnumFacing.class).invoke(lavaStirling, east.func_176734_d()); // it draws from the block it faces
            LegacyMenus.method(lavaBox, "setFacing", legacybridge.v1122.net.minecraft.util.EnumFacing.class).invoke(lavaBox, east); // its output face away: a BatBox takes power in on every other side
            var conductor = Class.forName("ic2.api.item.IC2Items", true, lavaExchanger.getClass().getClassLoader()).getMethod("getItem", String.class, String.class).invoke(null, "crafting", "heat_conductor");
            Object slots = LegacySmokeMachines.slot(lavaExchanger, "heatexchangerslots");
            var put = slots.getClass().getMethod("put", int.class, legacybridge.v1122.net.minecraft.item.ItemStack.class);
            for (int i = 0; i < 10; i++) put.invoke(slots, i, ((legacybridge.v1122.net.minecraft.item.ItemStack) conductor).func_77946_l());
            var tank = (legacybridge.v1122.net.minecraftforge.fluids.FluidTank) call(lavaExchanger, "getInputTank");
            int filled = tank.fill(new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.LAVA, 8000), true);
            RESULT.put("lavaChainSetup", "conductor " + conductor + ", lava filled " + filled + ", max heat/t " + call(lavaExchanger, "getMaxHeatEmittedPerTick"));
        } catch (Throwable e) {
            RESULT.put("lavaChain", "setup failed: " + (e instanceof java.lang.reflect.InvocationTargetException i ? i.getCause() : e));
            LegacyBridgeMod.LOG.warn("SMOKE machineSweep: lava chain setup failed", e);
        }
    }

    private static Object callQuiet(Object box) {
        try { return call(field(box, "energy"), "getEnergy"); } catch (Throwable e) { return e.toString(); }
    }

    /** Every server tick: machines (not generators) get their energy store topped up, as a cable would. */
    static void tick() {
        for (Machine m : MACHINES) {
            if (m.generator()) continue;
            try {
                Object energy = field(m.te(), "energy");
                if (energy != null) call(energy, "addEnergy", (Double) call(energy, "getFreeEnergy"));
            } catch (Throwable e) {
                RESULT.putIfAbsent(m.name() + "Energy", e.toString());
            }
        }
    }

    static void finish() {
        if (RESULT.containsKey("error")) { RESULT.put("status", "setup failed: " + RESULT.get("error")); return; }
        List<String> made = new ArrayList<>(), failed = new ArrayList<>();
        for (Machine m : MACHINES) {
            try {
                StringBuilder out = new StringBuilder();
                for (Object s : slots(m.te())) if (s.getClass().getSimpleName().contains("Output") && !(Boolean) call(s, "isEmpty")) out.append(contents(s)).append(' ');
                Map<String, String> tanks = tanks(m.te());
                tanks.forEach((k, v) -> { if (!v.equals(m.tanksBefore().get(k)) && !v.startsWith("empty")) out.append(k).append('=').append(v).append(' '); });
                Object energy = field(m.te(), "energy");
                double eu = energy == null ? 0 : (Double) call(energy, "getEnergy");
                if (m.generator() && eu > 0) out.append(eu).append(" EU");
                boolean ok = !out.isEmpty();
                (ok ? made : failed).add(m.name());
                RESULT.put(m.name(), (ok ? "made " + out.toString().trim() : "nothing") + "; fed [" + m.fed() + "]" + (m.generator() ? "" : ", energy " + eu)
                        + (ok ? "" : "; inputs " + inputsNow(m.te()) + (tanks.isEmpty() ? "" : ", tanks " + tanks) + state(m.te())));
            } catch (Throwable e) {
                failed.add(m.name());
                RESULT.put(m.name(), "error: " + e);
            }
        }
        try {
            if (chainEnd != null) {
                RESULT.put("chain", "kinetic generator offers " + LegacyMenus.method(chainEnd, "getOfferedEnergy").invoke(chainEnd) + " EU/t, its kinetic source " + LegacySmokeMachines.slot(chainEnd, "source")
                        + "; Stirling " + chainStirling + " heat buffer " + LegacySmokeMachines.slot(chainStirling, "heatbuffer") + " tanks " + tanks(chainStirling) + "; setup " + CHAIN_SETUP);
            }
        } catch (Throwable e) { RESULT.put("chain", "read failed: " + e); }
        try {
            if (lavaBox != null) RESULT.put("lavaChain", "mfe " + call(field(lavaBox, "energy"), "getEnergy") + " EU; exchanger max heat/t " + call(lavaExchanger, "getMaxHeatEmittedPerTick") + " (window shows " + LegacySmokeMachines.slot(lavaExchanger, "maxHeatEmitpeerTick") + ")"
                    + ", buffer " + LegacySmokeMachines.slot(lavaExchanger, "HeatBuffer") + ", tanks " + tanks(lavaExchanger) + "; Stirling producing " + call(lavaStirling, "getProduction") + " EU/t, its heat source " + LegacySmokeMachines.slot(lavaStirling, "source"));
        } catch (Throwable e) { RESULT.putIfAbsent("lavaChain", "read failed: " + e); }
        if (overPos != null) RESULT.put("overvoltage", overLevel.getBlockState(overPos).isAir() ? "batbox exploded" : "batbox still there: " + overLevel.getBlockState(overPos)
                + ", " + callQuiet(overBox) + " EU");
        RESULT.put("producing", made.size() + ": " + made);
        RESULT.put("notProducing", failed.size() + ": " + failed);
        // a machine still mid-way through its first operation (IC2's ore washing plant, block cutter and thermal centrifuge take ~500 ticks) is working
        List<String> missing = REQUIRED.stream().filter(r -> !made.contains(r) && !String.valueOf(RESULT.get(r)).matches(".*progress [1-9][0-9]*.*")).toList();
        boolean chainWorks = String.valueOf(RESULT.get("chain")).matches("kinetic generator offers [1-9].*");
        boolean lavaWorks = String.valueOf(RESULT.get("lavaChain")).matches("mfe [1-9][0-9]{2,}.*");
        RESULT.put("status", !missing.isEmpty() ? "processing machines made nothing: " + missing : !chainWorks ? "the heat -> kinetic -> EU chain made nothing: " + RESULT.get("chain")
                : !lavaWorks ? "lava heat exchanger -> Stirling -> MFE made nothing: " + RESULT.get("lavaChain")
                : !"batbox exploded".equals(RESULT.get("overvoltage")) ? "overvoltage: " + RESULT.get("overvoltage") : "ok");
    }

    /** A machine that heats up before it works (a heat field and a static maxHeat) starts warm, as after running a while: the smoke's ticks are too few to warm from cold. */
    private static void warm(Object te, StringBuilder fed) throws ReflectiveOperationException {
        Object max = staticField(te, "maxHeat"), heat = field(te, "heat");
        if (!(max instanceof Number m) || !(heat instanceof Number)) return;
        for (Class<?> c = te.getClass(); c != null; c = c.getSuperclass())
            try {
                Field f = c.getDeclaredField("heat");
                f.setAccessible(true);
                if (f.getType() == short.class) f.setShort(te, m.shortValue()); else f.setInt(te, m.intValue());
                fed.append("heat ").append(m).append(' ');
                return;
            } catch (NoSuchFieldException ignored) { }
    }

    /** Why a machine may be idle: progress and heat, and what its recipe slots would do now. */
    private static String state(Object te) throws ReflectiveOperationException {
        StringBuilder sb = new StringBuilder();
        for (String f : new String[] {"progress", "heat", "workheat"}) { Object v = field(te, f); if (v instanceof Number) sb.append(", ").append(f).append(' ').append(v); }
        for (Object s : slots(te)) if (method(s, "process", 0) != null) {
            Object r = call(s, "process");
            sb.append(", ").append(call(s, "toString").toString().replaceAll("\\s+", " ")).append(" recipe ")
                    .append(r == null ? "none" : call(r, "getOutput") + " meta " + call(call(r, "getRecipe"), "getMetaData"));
        }
        return sb.toString();
    }

    private static Object staticField(Object o, String name) throws ReflectiveOperationException {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            try { Field f = c.getDeclaredField(name); f.setAccessible(true); return java.lang.reflect.Modifier.isStatic(f.getModifiers()) ? f.get(null) : null; } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }

    /** Put the first candidate the slot accepts (a stack of a few operations' worth). For a recipe input made of parts (a can and its filling), each part goes to the first input slot that takes it. */
    private static void fill(Object slot, List<Object> inputs, List<ItemStack> candidates, StringBuilder fed) throws ReflectiveOperationException {
        for (ItemStack c : candidates) {
            if (!(Boolean) call(slot, "isEmpty")) return;
            if (!(Boolean) call(slot, "accepts", c)) continue;
            ItemStack s = c.func_77946_l();
            s.func_190920_e(Math.min(s.func_77976_d(), Math.max(1, s.func_190916_E()) * 8));
            call(slot, "put", s);
            fed.append(s).append(' ');
            return;
        }
    }

    /** Candidates from the slot's own recipe manager: every input stack of every recipe, parts of composite inputs too. */
    private static List<ItemStack> ownCandidates(Object slot) throws ReflectiveOperationException {
        List<ItemStack> out = new ArrayList<>();
        Object manager = field(slot, "recipeManager");
        if (manager == null || !(Boolean) call(manager, "isIterable")) return out;
        // the easiest recipes first: a recipe's "hardness" (the block cutter's blade tier) must not exceed the basic tool's
        List<Object> recipes = new ArrayList<>();
        for (Object r : (Iterable<?>) call(manager, "getRecipes")) recipes.add(r);
        recipes.sort(java.util.Comparator.comparingInt(r -> {
            try { var meta = call(r, "getMetaData"); return meta instanceof legacybridge.v1122.net.minecraft.nbt.NBTTagCompound t ? t.func_74762_e("hardness") : 0; }
            catch (ReflectiveOperationException e) { return 0; }
        }));
        for (Object r : recipes) {
            Object in = call(r, "getInput");
            for (Object part : parts(in)) {
                var stacks = (List<?>) call(part, "getInputs");
                if (stacks.isEmpty()) continue;
                ItemStack s = ((ItemStack) stacks.get(0)).func_77946_l();
                s.func_190920_e(Math.max(1, (Integer) call(part, "getAmount")));
                out.add(s);
            }
            if (out.size() > 40) break;
        }
        return out;
    }

    /** An IC2 recipe input (has getInputs), or the recipe-input fields of a composite input. */
    private static List<Object> parts(Object in) throws ReflectiveOperationException {
        if (in == null) return List.of();
        if (method(in, "getInputs", 0) != null) return List.of(in);
        List<Object> out = new ArrayList<>();
        for (Class<?> c = in.getClass(); c != null && c != Object.class; c = c.getSuperclass())
            for (Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object v = f.get(in);
                if (v != null && method(v, "getInputs", 0) != null) out.add(v);
            }
        return out;
    }

    /** Vanilla basics, then every bridged item stack. */
    private static List<ItemStack> anyItem() {
        List<ItemStack> out = new ArrayList<>();
        for (var i : new net.minecraft.world.item.Item[] {net.minecraft.world.item.Items.IRON_ORE, net.minecraft.world.item.Items.COBBLESTONE, net.minecraft.world.item.Items.SAND, net.minecraft.world.item.Items.COAL})
            out.add(LegacyStacks.toLegacy(new net.minecraft.world.item.ItemStack(i)));
        for (var b : LegacyRegistration.bridgedItems()) out.addAll(LegacyContent.subItems(b.legacy()));
        return out;
    }

    private static void fill(IFluidHandler h, StringBuilder fed) {
        List<Fluid> fluids = new ArrayList<>();
        fluids.add(FluidRegistry.WATER);
        new java.util.TreeMap<String, Fluid>(FluidRegistry.getRegisteredFluids()).values().forEach(f -> { if (!fluids.contains(f)) fluids.add(f); });
        for (Fluid f : fluids) {
            int took = h.fill(new FluidStack(f, 8000), true);
            if (took > 0) { fed.append(f.getName()).append(' ').append(took).append("mB "); return; }
        }
    }

    private static IFluidHandler handler(Object te) {
        var t = (legacybridge.v1122.net.minecraft.tileentity.TileEntity) te;
        var up = legacybridge.v1122.net.minecraft.util.EnumFacing.UP;
        return t.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, up) ? (IFluidHandler) t.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, up) : null;
    }

    /** The tile entity's InvSlot fields (any field whose type has put/accepts/canInput). */
    private static List<Object> slots(Object te) throws ReflectiveOperationException {
        List<Object> out = new ArrayList<>();
        for (Class<?> c = te.getClass(); c != null; c = c.getSuperclass())
            for (Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
                f.setAccessible(true);
                Object v = f.get(te);
                if (v != null && !out.contains(v) && method(v, "canInput", 0) != null && method(v, "accepts", 1) != null) out.add(v);
            }
        return out;
    }

    /** Each FluidTank field: fluid and amount. */
    private static Map<String, String> tanks(Object te) throws ReflectiveOperationException {
        Map<String, String> out = new LinkedHashMap<>();
        for (Class<?> c = te.getClass(); c != null; c = c.getSuperclass())
            for (Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers()) || !legacybridge.v1122.net.minecraftforge.fluids.FluidTank.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                var tank = (legacybridge.v1122.net.minecraftforge.fluids.FluidTank) f.get(te);
                if (tank == null) continue;
                var fs = tank.getFluid();
                out.put(f.getName(), fs == null ? "empty" : fs.getFluid().getName() + " " + fs.amount);
            }
        return out;
    }

    private static String inputsNow(Object te) throws ReflectiveOperationException {
        StringBuilder sb = new StringBuilder();
        for (Object s : slots(te)) if (!s.getClass().getSimpleName().contains("Output") && !(Boolean) call(s, "isEmpty")) sb.append(call(s, "toString").toString().replaceAll("\\s+", " ")).append(' ').append(contents(s)).append("; ");
        return sb.toString().trim();
    }

    private static String contents(Object slot) throws ReflectiveOperationException {
        StringBuilder sb = new StringBuilder();
        int size = (Integer) call(slot, "size");
        for (int i = 0; i < size; i++) { var s = (ItemStack) call(slot, "get", i); if (s != null && !s.func_190926_b()) sb.append(s).append(' '); }
        return sb.toString().trim();
    }

    private static Object field(Object o, String name) throws ReflectiveOperationException {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass()) {
            try { Field f = c.getDeclaredField(name); f.setAccessible(true); return f.get(o); } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }

    private static Method method(Object o, String name, int args) {
        for (Method m : o.getClass().getMethods()) if (m.getName().equals(name) && m.getParameterCount() == args) { m.setAccessible(true); return m; }
        return null;
    }

    private static Object call(Object o, String name, Object... args) throws ReflectiveOperationException {
        Method m = method(o, name, args.length);
        if (m == null) throw new NoSuchMethodException(name + " on " + o.getClass());
        return m.invoke(o, args);
    }
}
