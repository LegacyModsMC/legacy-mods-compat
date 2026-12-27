package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Smoke test of a basic IC2 setup: generator (coal) - copper cable - BatBox - cable - cable - macerator
 * (copper ore), an electric furnace (iron ore) on the last cable. Cables are placed with IC2's own cable
 * item through a fake player's right-click, as a player would. Only in smoke mode.
 */
final class LegacySmokeNetwork {
    private LegacySmokeNetwork() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static ServerLevel level;
    private static BlockPos origin;
    private static final Map<String, Object> TE = new LinkedHashMap<>();

    static void start(ServerLevel level) { start(level, new BlockPos(0, level.getMaxY() - 20, 8)); }

    /** Build the setup with the generator at o, running east (also used by the showcase, D17). */
    static void start(ServerLevel level, BlockPos o) {
        LegacySmokeNetwork.level = level;
        try {
            int y = o.getY();
            origin = o;
            for (int x = o.getX(); x <= o.getX() + 7; x++) for (int z = o.getZ() - 1; z <= o.getZ() + 2; z++) { // the smoke world is kept between runs: start from stone and air
                level.setBlock(new BlockPos(x, y - 1, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
                level.setBlock(new BlockPos(x, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
            var te = (LegacyBridgeBlockItem) item("ic2", "te");
            var ib = (legacybridge.v1122.net.minecraft.item.ItemBlock) te.legacy();
            // machines are placed by a player (as in play: IC2 sets their facing from the placer); these face south, the showcase camera
            var placer = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
            placer.snapTo(o.getX() + 0.5, y, o.getZ() + 3.5, 180F, 0F);
            TE.put("generator", machine(o, te, ib, "generator", placer));
            cable(o.east());
            // the BatBox by a player standing east of it, looking west: IC2 turns its output face towards them (east, to the consumers)
            placer.snapTo(o.east(4).getX() + 0.5, y, o.getZ() + 0.5, 90F, 0F);
            TE.put("batbox", machine(o.east(2), te, ib, "batbox", placer));
            RESULT.put("batboxFacing", String.valueOf(LegacyMenus.method(TE.get("batbox"), "getFacing").invoke(TE.get("batbox"))));
            RESULT.put("generatorFacing", String.valueOf(LegacyMenus.method(TE.get("generator"), "getFacing").invoke(TE.get("generator")))); // placed facing the player: south
            cable(o.east(3));
            cable(o.east(4));
            placer.snapTo(o.getX() + 0.5, y, o.getZ() + 3.5, 180F, 0F);
            TE.put("macerator", machine(o.east(5), te, ib, "macerator", placer));
            TE.put("electric_furnace", machine(o.east(4).south(), te, ib, "electric_furnace", placer));
            for (var e : TE.entrySet()) RESULT.put(e.getKey(), String.valueOf(e.getValue()));
            // a redstone block on the BatBox: IC2 hears of it through neighborChanged and reads the power from the legacy world
            level.setBlock(o.east(2).above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(o.east(2).above(), net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
            var cbe = level.getBlockEntity(o.east());
            RESULT.put("cableJoins", level.getBlockState(o.east()).toString().replaceAll(".*\\[|\\]", ""));
            RESULT.put("cableVariant", String.valueOf(NeoForgeWorldAccess.ic2Variant(cbe instanceof LegacyBridgeBlockEntity be0 ? be0.legacy() : null)));
            RESULT.put("cables", level.getBlockState(o.east()) + " be=" + cbe + " legacy=" + (cbe instanceof LegacyBridgeBlockEntity be ? be.legacy() : null)
                    + " world=" + LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(o.east().getX(), o.east().getY(), o.east().getZ())));
            put(TE.get("generator"), "fuelSlot", new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, 16));
            var resource = (legacybridge.v1122.net.minecraft.item.Item) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("ic2:resource"));
            put(TE.get("macerator"), "inputSlot", new legacybridge.v1122.net.minecraft.item.ItemStack(resource, 4, 1));
            put(TE.get("electric_furnace"), "inputSlot", new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Blocks.field_150366_p, 4)); // iron ore
        } catch (Throwable t) {
            RESULT.put("error", String.valueOf(t));
            LegacyBridgeMod.LOG.error("SMOKE network: setup failed", t);
        }
    }

    static void finish() {
        if (RESULT.containsKey("error")) { RESULT.put("status", "setup failed"); return; }
        try {
            for (String m : new String[]{"generator", "batbox", "macerator", "electric_furnace"}) {
                Object te = TE.get(m);
                if (te == null) continue;
                Object energy = field(te, "energy");
                if (energy != null) RESULT.put(m + "Energy", String.valueOf(energy.getClass().getMethod("getEnergy").invoke(energy)));
                for (String slot : new String[]{"inputSlot", "outputSlot", "fuelSlot"}) {
                    Object s = field(te, slot);
                    if (s != null) RESULT.put(m + "." + slot, String.valueOf(s.getClass().getMethod("get").invoke(s)));
                }
            }
            for (var e : java.util.Map.of("cableDrops", origin.east(), "maceratorDrops", origin.east(5)).entrySet()) {
                var drops = net.minecraft.world.level.block.Block.getDrops(level.getBlockState(e.getValue()), level, e.getValue(), level.getBlockEntity(e.getValue()));
                RESULT.put(e.getKey(), drops.stream().map(d -> d.getCount() + "x" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(d.getItem()) + "@" + LegacyContent.metaOf(d)).toList().toString());
            }
            wrench();
            boolean crushed = !((legacybridge.v1122.net.minecraft.item.ItemStack) get(TE.get("macerator"), "outputSlot")).func_190926_b();
            boolean smelted = !((legacybridge.v1122.net.minecraft.item.ItemStack) get(TE.get("electric_furnace"), "outputSlot")).func_190926_b();
            Object rs = field(TE.get("batbox"), "redstone");
            int power = (Integer) rs.getClass().getMethod("getRedstoneInput").invoke(rs);
            RESULT.put("batboxRedstoneInput", String.valueOf(power));
            if (power <= 0) { RESULT.put("status", "the BatBox doesn't see the redstone block on it"); return; }
            RESULT.put("status", crushed && smelted ? "ok" : "macerator " + (crushed ? "worked" : "idle") + ", electric furnace " + (smelted ? "worked" : "idle"));
        } catch (Throwable t) {
            RESULT.put("status", "error: " + t);
        }
    }

    /** IC2's wrench: right-click turns the BatBox to the clicked side; sneak-right-click picks up the electric furnace. */
    private static void wrench() throws ReflectiveOperationException {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        var wrench = new net.minecraft.world.item.ItemStack(item("ic2", "wrench"));
        BlockPos batbox = origin.east(2), furnace = origin.east(4).south();
        fake.setPos(batbox.getX() + 0.5, batbox.getY() + 1, batbox.getZ() + 0.5);
        fake.setShiftKeyDown(false);
        RESULT.put("wrenchTurn", use(fake, wrench, batbox, Direction.UP) + " facing " + LegacyMenus.method(TE.get("batbox"), "getFacing").invoke(TE.get("batbox")));
        fake.setShiftKeyDown(true);
        String r = use(fake, wrench, furnace, Direction.UP);
        var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(furnace).inflate(2)).stream()
                .map(e -> e.getItem().getCount() + "x" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(e.getItem().getItem()) + "@" + LegacyContent.metaOf(e.getItem())).toList();
        RESULT.put("wrenchPickUp", r + ", block now " + level.getBlockState(furnace).getBlock() + ", drops " + drops);
        fake.setShiftKeyDown(false);
    }

    private static String use(net.minecraft.world.entity.player.Player p, net.minecraft.world.item.ItemStack stack, BlockPos pos, Direction face) {
        p.setItemInHand(InteractionHand.MAIN_HAND, stack.copy());
        var hit = new BlockHitResult(Vec3.atCenterOf(pos).relative(face, 0.5), face, pos, false);
        var ctx = new UseOnContext(p, InteractionHand.MAIN_HAND, hit);
        var r = p.getMainHandItem().onItemUseFirst(ctx);
        return r.consumesAction() ? "used" : String.valueOf(r);
    }

    private static net.minecraft.world.item.Item item(String ns, String path) {
        return net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath(ns, path));
    }

    private static Object machine(BlockPos pos, LegacyBridgeBlockItem item, legacybridge.v1122.net.minecraft.item.ItemBlock legacy, String name) {
        return machine(pos, item, legacy, name, null);
    }

    private static Object machine(BlockPos pos, LegacyBridgeBlockItem item, legacybridge.v1122.net.minecraft.item.ItemBlock legacy, String name, net.minecraft.world.entity.player.Player placer) {
        int meta = -1;
        for (var v : LegacyContent.variants(legacy, "ic2", "te")) if (("ic2.te." + name).equals(v.key())) meta = v.meta();
        if (meta < 0) throw new IllegalStateException("no IC2 te variant " + name);
        var block = (LegacyBridgeBlock) item.getBlock();
        level.setBlock(pos, block.defaultBlockState().setValue(block.meta(), meta), 3);
        LegacyMachines.placeLegacy(level, pos, Direction.UP, legacy, new legacybridge.v1122.net.minecraft.item.ItemStack(legacy, 1, meta), placer);
        return LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()));
    }

    /** Blocks IC2 draws with its own model code besides cables: crop sticks on farmland, foam walls, item pipes (joined). */
    static BlockPos modelRowAt;

    static void modelRow(BlockPos o) {
        modelRowAt = o;
        for (int x = -1; x <= 8; x++) for (int z = -2; z <= 4; z++) { // a clear stone floor
            level.setBlock(o.offset(x, -1, z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            for (int y = 0; y < 5; y++) level.setBlock(o.offset(x, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        }
        level.setBlock(o.below(), net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState(), 3);
        level.setBlock(o.east().below(), net.minecraft.world.level.block.Blocks.FARMLAND.defaultBlockState(), 3);
        cable(o, new net.minecraft.world.item.ItemStack(item("ic2", "crop_stick")));
        cable(o.east(), new net.minecraft.world.item.ItemStack(item("ic2", "crop_stick"), 2));
        RESULT.put("cropBelow", String.valueOf(level.getBlockState(o.below()).getBlock()) + " " + level.getBlockState(o));
        cable(o.east(2), LegacyContent.stack(item("ic2", "wall"), 13));
        cable(o.east(3), LegacyContent.stack(item("ic2", "wall"), 5));
        var pipes = LegacyContent.subItems(((LegacyBridgeItem) item("ic2", "pipe")).legacy()).stream().map(LegacyStacks::toModern).toList();
        cable(o.east(4), pipes.get(0));
        for (int i = 1; i < 3 && i < pipes.size(); i++) place(o.east(4 + i), pipes.get(0), Direction.EAST); // against the previous pipe's side, as a player would
        if (pipes.size() > 1) cable(o.east(7), pipes.get(pipes.size() - 1));
        LegacyBridgeMod.LOG.info("showcase: model row at {}: {}", o, RESULT);
    }

    /** A fake player right-clicks the top of the stone below with an IC2 copper cable. */
    private static void cable(BlockPos pos) { cable(pos, new net.minecraft.world.item.ItemStack(item("ic2", "cable"), 8)); }

    /** Showcase (D20 TESRs): blocks with 1.12.2 renderers in a row south of o: a personal safe and a wind kinetic generator with a rotor. */
    static BlockPos renderersAt;

    static void renderers(BlockPos o) {
        renderersAt = o;
        var te = (LegacyBridgeBlockItem) item("ic2", "te");
        var ib = (legacybridge.v1122.net.minecraft.item.ItemBlock) te.legacy();
        var placer = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        placer.snapTo(o.getX() + 0.5, o.getY(), o.getZ() + 6.5, 180F, 0F); // facing north, as the camera
        machine(o.east(1), te, ib, "personal_chest", placer);
        Object wind = machine(o.east(5), te, ib, "wind_kinetic_generator", placer);
        try {
            put(wind, "rotorSlot", LegacyStacks.toLegacy(new net.minecraft.world.item.ItemStack(item("ic2", "rotor_wood"))));
        } catch (ReflectiveOperationException | RuntimeException e) {
            LegacyBridgeMod.LOG.warn("showcase: no rotor in the wind generator", e);
        }
    }

    /** Showcase: the first seven cable kinds IC2 lists (tin, gold, glass fibre, insulated...), in the row in front of the machines at o. */
    static void cableKinds(BlockPos o) {
        var kinds = LegacyContent.subItems(((LegacyBridgeItem) item("ic2", "cable")).legacy()).stream().map(LegacyStacks::toModern).toList();
        int[] east = {0, 1, 2, 3, 5, 6, 7}; // 4 is the electric furnace
        for (int i = 0; i < kinds.size() && i < east.length; i++) cable(o.south().east(east[i]), kinds.get(i));
    }

    /** Placed by clicking the face of the block on the other side (pos.relative(face.getOpposite())). */
    private static void place(BlockPos pos, net.minecraft.world.item.ItemStack stack, Direction face) {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        var against = pos.relative(face.getOpposite());
        fake.setItemInHand(InteractionHand.MAIN_HAND, stack.copy());
        var hit = new BlockHitResult(Vec3.atCenterOf(against).relative(face, 0.5), face, against, false);
        RESULT.put("placedAt" + pos.toShortString().replace(", ", ","), stack.useOn(new UseOnContext(fake, InteractionHand.MAIN_HAND, hit)) + " " + level.getBlockState(pos).getBlock());
    }

    private static void cable(BlockPos pos, net.minecraft.world.item.ItemStack stack) {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        fake.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var hit = new BlockHitResult(new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5), Direction.UP, pos.below(), false);
        var r = stack.useOn(new UseOnContext(fake, InteractionHand.MAIN_HAND, hit));
        RESULT.put("cableAt" + pos.toShortString().replace(", ", ","), r + " " + level.getBlockState(pos).getBlock());
    }

    private static void put(Object te, String slot, legacybridge.v1122.net.minecraft.item.ItemStack stack) throws ReflectiveOperationException {
        Object s = field(te, slot);
        s.getClass().getMethod("put", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(s, stack);
    }

    private static Object get(Object te, String slot) throws ReflectiveOperationException {
        Object s = field(te, slot);
        return s.getClass().getMethod("get").invoke(s);
    }

    private static Object field(Object te, String name) throws ReflectiveOperationException {
        for (Class<?> c = te.getClass(); c != null; c = c.getSuperclass()) {
            try { var f = c.getDeclaredField(name); f.setAccessible(true); return f.get(te); } catch (NoSuchFieldException ignored) { }
        }
        return null;
    }
}
