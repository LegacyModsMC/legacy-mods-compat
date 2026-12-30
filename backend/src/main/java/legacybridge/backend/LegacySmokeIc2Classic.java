package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

import java.util.LinkedHashMap;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.charge;

/**
 * IC2 Classic 1.5.15 + Gravisuit Classic 1.0.8.5 (docs/GRAVISUITECLASSIC-COMPLETION.md), the separate Classic set (D21).
 * Skipped (status ok, "skipped") without IC2 Classic. Only in smoke mode.
 */
final class LegacySmokeIc2Classic {
    private LegacySmokeIc2Classic() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();

    /** True when the Classic set is what's loaded (its detection mod "ic2-classic-spmod" exists nowhere else). */
    static boolean loaded() { return LegacyStatus.snapshot().containsKey("ic2-classic-spmod"); }

    static final int TICKS = 600;
    private static Object generator, macerator;
    private static BlockPos genPos;

    // CompactSolars with Classic: an LV array beside a BatBox gives EU in daylight, none at night (clock: tick 0 noon, tick 180 midnight)
    private static Object batbox, covered;
    private static double[] solarStored = new double[6]; // batbox at 80, 180, 260, 360; covered batbox at 80, 180

    private static void solarsStart(ServerLevel level) {
        if (BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("compactsolars", "compact_solar_block")).isEmpty()) return;
        BlockPos b = new BlockPos(704, level.getMaxY() - 6, 704);
        level.setChunkForced(b.getX() >> 4, b.getZ() >> 4, true);
        LegacySmokeMachines.command(level.getServer(), "time set 6000");
        LegacySmokeMachines.command(level.getServer(), "weather clear 6000");
        for (var p : BlockPos.betweenClosed(b.offset(-1, -1, -1), b.offset(4, 8, 6))) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        for (var p : BlockPos.betweenClosed(b.offset(-1, -1, -1), b.offset(4, -1, 6))) level.setBlock(p, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        var solar = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("compactsolars", "compact_solar_block"));
        var sl = (legacybridge.v1122.net.minecraft.item.ItemBlock) solar.legacy();
        LegacySmokeMachines.place(level, b, solar, sl, 0);
        batbox = place(level, b.east(), "blockelectric", 0);
        LegacySmokeMachines.place(level, b.south(4), solar, sl, 0); // the same pair under stone: no sky, no power
        level.setBlock(b.south(4).above(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        covered = place(level, b.south(4).east(), "blockelectric", 0);
    }

    private static double stored(Object te) throws ReflectiveOperationException {
        return ((Number) LegacySmokeMachines.slot(te, "energy")).doubleValue();
    }

    private static void solarsTick(ServerLevel level, int t) throws ReflectiveOperationException {
        if (batbox == null) return;
        int k = t == 80 ? 0 : t == 180 ? 1 : t == 260 ? 2 : t == 360 ? 3 : -1;
        if (k < 0) return;
        solarStored[k] = stored(batbox);
        if (k < 2) solarStored[4 + k] = stored(covered);
        if (t == 180) LegacySmokeMachines.command(level.getServer(), "time set 18000");
    }

    private static String solarsFinish() {
        if (batbox == null) return null;
        double day = (solarStored[1] - solarStored[0]) / 100, night = (solarStored[3] - solarStored[2]) / 100, cov = solarStored[5] - solarStored[4];
        RESULT.put("compactsolars", "LV array beside a BatBox: day " + day + " EU/t, night " + night + " EU/t, covered " + cov + " EU");
        return Math.abs(day - 8) <= 0.4 && night == 0 && cov == 0 ? null : "compactsolars power";
    }

    static BlockPos at(ServerLevel level) { return new BlockPos(0, level.getMaxY() - 8, 4); }

    /** Registered items of a mod id, with their English names (the items register through the bridge like any other). */
    private static String items(String namespace) {
        StringBuilder sb = new StringBuilder();
        for (var item : BuiltInRegistries.ITEM) {
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(namespace) || !(item instanceof LegacyBridgeItem b)) continue;
            sb.append(id.getPath()).append(" (");
            for (var sub : LegacyContent.subItems(b.legacy())) sb.append(LegacyStacks.toModern(sub).getHoverName().getString()).append("; ");
            sb.append(") ");
        }
        return sb.toString();
    }

    /** Both mods' items are there, named (no raw "item." keys), and the Gravisuit set includes the ones named in the task. */
    private static String gravisuitItems() {
        String all = items("gravisuit");
        RESULT.put("gravisuitItems", all);
        for (String id : new String[] {"gravisuit", "advanceddrill", "advancedlappack", "vajra", "gravitool"})
            if (!all.contains(id + " (")) return "missing gravisuit:" + id;
        for (var b : LegacyRegistration.bridgedItems()) // the mod's own answer: a raw key is shown as words
            if (b.legacy().getRegistryName().toString().startsWith("gravisuit:") && new legacybridge.v1122.net.minecraft.item.ItemStack(b.legacy()).func_82833_r().matches("(item|tile)\\..*")) return "unnamed " + b.legacy().getRegistryName();
        return all.contains("item.") || all.contains("gravisuit.") || all.contains("tile.") ? "unnamed gravisuit item" : null;
    }

    /** A generator with coal beside a macerator with iron ore, placed the legacy way (as LegacySmokeMachines does for Experimental). */
    static boolean start(ServerLevel level) {
        try {
            BlockPos gpos = at(level), mpos = gpos.east();
            genPos = gpos;
            level.setChunkForced(gpos.getX() >> 4, gpos.getZ() >> 4, true);
            generator = place(level, gpos, "blockgenerator", 0);
            macerator = place(level, mpos, "blockmachinelv", 3);
            RESULT.put("generatorTileEntity", String.valueOf(generator));
            RESULT.put("maceratorTileEntity", String.valueOf(macerator));
            if (generator == null || macerator == null) return false;
            put(generator, 1, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, 8));
            put(macerator, 0, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150366_p), 4));
            return true;
        } catch (Throwable t) {
            RESULT.put("error", t.toString());
            LegacyBridgeMod.LOG.error("SMOKE ic2classic: setup failed", t);
            return false;
        }
    }

    static net.minecraft.world.level.block.Block blockOf(String itemName) { return ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", itemName))).getBlock(); }

    static Object place(ServerLevel level, BlockPos pos, String itemName, int meta) {
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", itemName));
        return LegacySmokeMachines.place(level, pos, item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), meta);
    }

    static final Class<?> STACK = legacybridge.v1122.net.minecraft.item.ItemStack.class;

    /** Classic's own inventory API (IHasInventory), called by reflection: the mod's classes live in another loader. */
    static Object call(Object te, String name, Class<?>[] types, Object... args) throws ReflectiveOperationException {
        for (Class<?> c = te.getClass(); c != null; c = c.getSuperclass()) {
            try { var m = c.getDeclaredMethod(name, types); m.setAccessible(true); return m.invoke(te, args); } catch (NoSuchMethodException ignored) { }
        }
        throw new NoSuchMethodException(name + " on " + te.getClass());
    }

    /** Puts the stack into the first empty slot that accepts it (IHasInventory.canInsert). */
    static void put(Object te, int from, legacybridge.v1122.net.minecraft.item.ItemStack stack) throws ReflectiveOperationException {
        int n = (Integer) call(te, "getSlotCount", new Class<?>[0]);
        for (int i = from; i < n; i++) {
            var cur = (legacybridge.v1122.net.minecraft.item.ItemStack) call(te, "getStackInSlot", new Class<?>[] {int.class}, i);
            if (cur.func_190926_b() && (Boolean) call(te, "canInsert", new Class<?>[] {int.class, STACK}, i, stack)) { call(te, "setStackInSlot", new Class<?>[] {int.class, STACK}, i, stack); return; }
        }
        throw new IllegalStateException("no slot accepts " + stack + " in " + te);
    }

    static String contents(Object te) throws ReflectiveOperationException {
        StringBuilder sb = new StringBuilder();
        int n = (Integer) call(te, "getSlotCount", new Class<?>[0]);
        for (int i = 0; i < n; i++) {
            var st = (legacybridge.v1122.net.minecraft.item.ItemStack) call(te, "getStackInSlot", new Class<?>[] {int.class}, i);
            if (!st.func_190926_b()) sb.append(i).append('=').append(st).append(' ');
        }
        return sb.toString();
    }

    private static final String[] RECIPE_TARGETS = {"gravisuit:advanceddrill", "gravisuit:vajra", "gravisuit:gravitool", "gravisuit:gravisuit", "ic2:blockgenerator", "ic2:blockmachinelv"};

    /** A few Classic and Gravisuit recipes (IC2's own AdvRecipe classes) craft their item in the modern grid: each ingredient's first choice. */
    private static String recipes(ServerLevel level) {
        Map<String, String> out = new LinkedHashMap<>();
        boolean ok = true;
        for (String target : RECIPE_TARGETS) {
            String got = "no recipe";
            for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues()) {
                if (!(o instanceof legacybridge.v1122.net.minecraft.item.crafting.IRecipe r)) continue;
                var res = r.func_77571_b();
                if (res == null || res.func_190926_b() || !LegacySmokeRecipes.stackName(LegacyStacks.toModern(res)).startsWith(target + "@")) continue;
                try { got = LegacySmokeRecipes.craft(level, LegacySmokeRecipes.grid(r), null); } catch (RuntimeException | ReflectiveOperationException e) { got = "error " + e; }
                if (got.startsWith(target + "@")) break;
            }
            boolean crafted = got.startsWith(target + "@");
            ok &= crafted;
            out.put(target, crafted ? "ok" : got);
        }
        RESULT.put("recipes", out.toString());
        return ok ? null : "recipes";
    }

    /** The macerator's window opens for a player through Classic's own container (ContainerIC2) with the machine's slots, the ore left and the output in them. */
    private static String window(ServerLevel level) {
        var lpos = ((legacybridge.v1122.net.minecraft.tileentity.TileEntity) macerator).func_174877_v();
        BlockPos pos = new BlockPos(lpos.func_177958_n(), lpos.func_177956_o(), lpos.func_177952_p());
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        var lp = LegacyMenus.player(fake);
        var legacy = LegacyMenus.container(macerator, lp);
        if (legacy == null) return "window: no legacy container";
        var menu = new LegacyMenu(0, fake.getInventory(), legacy, lp.field_71071_by, pos, () -> {});
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < menu.machineSlots; i++) if (!menu.slots.get(i).getItem().isEmpty()) sb.append(i).append('=').append(menu.slots.get(i).getItem()).append(' ');
        RESULT.put("window", menu.slots.size() + " slots (" + menu.machineSlots + " machine), filled: " + sb);
        return menu.machineSlots >= 3 && menu.slots.size() >= menu.machineSlots + 36 && sb.toString().contains("iron_ore") && sb.toString().contains("itemmisc") ? null : "window: slots";
    }

    /** The Gravisuit chestplate takes EU through IC2 Classic's charge API, and a player wears it (right-click equips; armour slot reads it back). */
    private static String suit(ServerLevel level) throws ReflectiveOperationException {
        // IC2 Classic's own charging API (the generator charges only tier 1; the chestplate is tier 3)
        var st = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("gravisuit", "gravisuit"))).legacy());
        Class<?> api = Class.forName("ic2.api.item.ElectricItem", true, macerator.getClass().getClassLoader());
        Object manager = api.getField("manager").get(null);
        double put = (Double) manager.getClass().getMethod("charge", STACK, double.class, int.class, boolean.class, boolean.class).invoke(manager, st, 1_000_000d, 3, true, false);
        RESULT.put("suitChargedBy", String.valueOf(put));
        var tag = st.func_77978_p();
        double charge = tag == null ? 0 : tag.func_74769_h("charge");
        RESULT.put("suitCharge", charge + " tag " + tag + " stack " + st);
        if (!(charge > 0)) return "suit not charged";
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        fake.getInventory().clearContent();
        for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) fake.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
        var modern = LegacyStacks.toModern(st);
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, modern);
        var item = modern.getItem();
        modern.use(level, fake, net.minecraft.world.InteractionHand.MAIN_HAND);
        var worn = fake.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        RESULT.put("suitWorn", String.valueOf(worn));
        return worn.is(item) ? null : "suit not equipped by use";
    }

    private static net.minecraft.world.item.ItemStack charged(String id, double charge) {
        var legacy = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("gravisuit", id))).legacy());
        var nbt = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        nbt.func_74780_a("charge", charge);
        legacy.func_77982_d(nbt);
        return LegacyStacks.toModern(legacy);
    }

    /** IC2 Classic's server-side key state of a player (PlayerHandler), as the client's key packet would set it. */
    private static void keys(Object lp, boolean on, String... names) throws ReflectiveOperationException {
        Object kb = Class.forName("ic2.core.IC2", true, macerator.getClass().getClassLoader()).getField("keyboard").get(null);
        Object handler = kb.getClass().getMethod("getHandler", Class.forName("legacybridge.v1122.net.minecraft.entity.player.EntityPlayer")).invoke(kb, lp);
        for (String n : names) handler.getClass().getField(n).setBoolean(handler, on);
    }

    private static String keyDebug(Object lp) throws ReflectiveOperationException {
        Object kb = Class.forName("ic2.core.IC2", true, macerator.getClass().getClassLoader()).getField("keyboard").get(null);
        return String.valueOf(kb.getClass().getMethod("isModeSwitchKeyDown", Class.forName("legacybridge.v1122.net.minecraft.entity.player.EntityPlayer")).invoke(kb, lp));
    }

    private static String nbt(net.minecraft.world.item.ItemStack st) { var t = LegacyStacks.toLegacy(st).func_77978_p(); return String.valueOf(t); }

    /** The advanced drill switches mode on a shift-right-click and digs stone on charge, the vajra breaks stone on charge, the gravisuit chestplate's flight keys grant flight. */
    private static String behaviour(ServerLevel level) throws ReflectiveOperationException {
        BlockPos base = new BlockPos(0, level.getMaxY() - 30, 40);
        level.setChunkForced(base.getX() >> 4, base.getZ() >> 4, true);
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        fake.getInventory().clearContent();
        fake.snapTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0, 0);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        StringBuilder out = new StringBuilder();
        // drill: mode switch
        var drill = charged("advanceddrill", 100000);
        fake.setItemInHand(hand, drill);
        String before = nbt(drill);
        var lp = LegacyMenus.player(fake);
        keys(lp, true, "modeSwitchKeyDown");
        fake.getMainHandItem().use(level, fake, hand);
        var res = fake.getMainHandItem().use(level, fake, hand);
        RESULT.put("drillUseResult", String.valueOf(res) + " held " + nbt(fake.getMainHandItem()) + " handler " + keyDebug(lp));
        keys(lp, false, "modeSwitchKeyDown");
        String after = nbt(fake.getMainHandItem());
        out.append("drill mode ").append(before).append(" -> ").append(after).append("; ");
        boolean ok = !before.equals(after);
        // drill and vajra dig a block
        for (String id : new String[] {"advanceddrill", "vajra"}) {
            BlockPos at = base.east(id.equals("vajra") ? 4 : 2);
            level.setBlock(at, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            var tool = charged(id, 100000);
            fake.setItemInHand(hand, tool);
            fake.snapTo(at.getX() + 0.5, at.getY() + 1, at.getZ() + 3.5, 180F, 0F);
            boolean broke = fake.gameMode.destroyBlock(at);
            boolean air = level.getBlockState(at).isAir();
            double left = charge(fake.getMainHandItem());
            out.append(id).append(" broke ").append(air).append(" (").append(broke).append(") charge 100000 -> ").append(left).append("; ");
            ok &= air && left < 100000;
        }
        fake.setItemInHand(hand, net.minecraft.world.item.ItemStack.EMPTY);
        // flight: the chestplate on, every key IC2 Classic's keyboard knows held, one armour tick
        fake.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, charged("gravisuit", 10_000_000));
        keys(lp, true, "altKeyDown", "boostKeyDown", "forwardKeyDown", "modeSwitchKeyDown", "jumpKeyDown", "toggleKeyDown");
        for (int i = 0; i < 5; i++) fake.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).inventoryTick(level, fake, net.minecraft.world.entity.EquipmentSlot.CHEST);
        keys(lp, false, "altKeyDown", "boostKeyDown", "forwardKeyDown", "modeSwitchKeyDown", "jumpKeyDown", "toggleKeyDown");
        boolean legacyFly = lp.field_71075_bZ.field_75101_c || lp.field_71075_bZ.field_75100_b;
        double dy = fake.getDeltaMovement().y;
        boolean fly = fake.getAbilities().mayfly || fake.getAbilities().flying || legacyFly || dy > 0;
        out.append("legacy allowFlying ").append(lp.field_71075_bZ.field_75101_c).append(" dy ").append(dy).append("; ");
        out.append("flight mayfly ").append(fake.getAbilities().mayfly).append(" flying ").append(fake.getAbilities().flying);
        RESULT.put("behaviour", out.toString());
        fake.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.item.ItemStack.EMPTY);
        return ok && fly ? null : "behaviour";
    }

    private static int meta(net.minecraft.world.item.ItemStack st) { return LegacyContent.metaOf(st); }

    /** Gravitool: the mode key cycles wrench, hoe, treetap, screwdriver; hoe tills, screwdriver turns a machine, wrench (sneak) picks it up. Advanced lappack charges an item in the inventory; the advanced jetpack lifts and spends EU. */
    private static String gravisuitMore(ServerLevel level) throws ReflectiveOperationException {
        BlockPos base = new BlockPos(0, level.getMaxY() - 30, 70);
        level.setChunkForced(base.getX() >> 4, base.getZ() >> 4, true);
        for (var p : BlockPos.betweenClosed(base.offset(-3, -2, -3), base.offset(8, 6, 3))) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        for (var p : BlockPos.betweenClosed(base.offset(-3, -1, -3), base.offset(8, -1, 3))) level.setBlock(p, net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 3);
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        fake.getInventory().clearContent();
        fake.snapTo(base.getX() + 0.5, base.getY(), base.getZ() + 0.5, 0, 0);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        var lp = LegacyMenus.player(fake);
        StringBuilder out = new StringBuilder();
        boolean ok = true;
        // modes
        fake.setItemInHand(hand, charged("gravitool", 100000));
        StringBuilder modes = new StringBuilder("" + meta(fake.getMainHandItem()));
        keys(lp, true, "modeSwitchKeyDown");
        for (int i = 0; i < 4; i++) { fake.getMainHandItem().use(level, fake, hand); modes.append(">").append(meta(fake.getMainHandItem())); }
        keys(lp, false, "modeSwitchKeyDown");
        out.append("gravitool modes ").append(modes).append("; ");
        ok &= modes.toString().equals("0>1>2>3>0");
        // hoe (meta 1): till the grass
        BlockPos soil = base.east(2).below();
        var tool = charged("gravitool", 100000);
        var legacyTool = LegacyStacks.toLegacy(tool);
        legacyTool.func_77964_b(1);
        tool = LegacyStacks.toModern(legacyTool);
        fake.setItemInHand(hand, tool);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(soil).add(0, 0.5, 0), net.minecraft.core.Direction.UP, soil, false);
        var r = fake.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(fake, hand, hit));
        boolean tilled = !level.getBlockState(soil).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
        out.append("hoe ").append(r).append(" ").append(level.getBlockState(soil).getBlock()).append(" charge ").append(charge(fake.getMainHandItem())).append("; ");
        ok &= tilled;
        // screwdriver (meta 3) turns a generator; wrench (meta 0, sneaking) picks it up
        BlockPos gp = base.east(5);
        level.setBlock(gp.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        Object gen = place(level, gp, "blockgenerator", 0);
        String f0 = String.valueOf(call(gen, "getFacing", new Class<?>[0]));
        legacyTool = LegacyStacks.toLegacy(charged("gravitool", 100000));
        legacyTool.func_77964_b(3);
        fake.setItemInHand(hand, LegacyStacks.toModern(legacyTool));
        hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(gp).add(0, 0.5, 0), net.minecraft.core.Direction.UP, gp, false);
        var ctx = new net.minecraft.world.item.context.UseOnContext(fake, hand, hit);
        var first = fake.getMainHandItem().onItemUseFirst(ctx);
        String f1 = String.valueOf(call(gen, "getFacing", new Class<?>[0]));
        out.append("screwdriver ").append(first).append(" facing ").append(f0).append(" -> ").append(f1).append("; ");
        legacyTool.func_77964_b(0);
        fake.setItemInHand(hand, LegacyStacks.toModern(legacyTool));
        fake.setShiftKeyDown(true);
        var first2 = fake.getMainHandItem().onItemUseFirst(new net.minecraft.world.item.context.UseOnContext(fake, hand, hit));
        fake.setShiftKeyDown(false);
        boolean picked = level.getBlockState(gp).isAir();
        out.append("wrench ").append(first2).append(" picked up ").append(picked).append("; ");
        // IC2 Classic's own BlockMultiID.rotateBlock returns false: its machines don't turn, so the screwdriver passes (as in the real mod)
        ok &= first == net.minecraft.world.InteractionResult.PASS && picked;
        // screwdriver on a vanilla block with a facing: Gravisuit's RotationHelper calls Forge's Block.rotateBlock (K23)
        BlockPos glaze = base.east(7);
        level.setBlock(glaze.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        var facing = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        level.setBlock(glaze, BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace("white_glazed_terracotta")).defaultBlockState().setValue(facing, net.minecraft.core.Direction.NORTH), 3);
        legacyTool = LegacyStacks.toLegacy(charged("gravitool", 100000));
        legacyTool.func_77964_b(3);
        fake.setItemInHand(hand, LegacyStacks.toModern(legacyTool));
        var screwHit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(glaze).add(0, 0.5, 0), net.minecraft.core.Direction.UP, glaze, false);
        var screwed = fake.getMainHandItem().onItemUseFirst(new net.minecraft.world.item.context.UseOnContext(fake, hand, screwHit));
        var turned = level.getBlockState(glaze).getValue(facing);
        out.append("screwdriver on glazed terracotta ").append(screwed).append(" north -> ").append(turned).append(" charge ").append(charge(fake.getMainHandItem())).append("; ");
        ok &= turned != net.minecraft.core.Direction.NORTH;
        // advanced lappack: charges an electric item in the inventory
        fake.getInventory().clearContent();
        fake.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, charged("advancedlappack", 10_000_000));
        fake.getInventory().setItem(0, charged("gravitool", 0));
        // Classic packs give EU to tools through ElectricItem.manager.chargeFromArmor (the drill and vajra call it when they run dry)
        Class<?> api = Class.forName("ic2.api.item.ElectricItem", true, macerator.getClass().getClassLoader());
        Object manager = api.getField("manager").get(null);
        lp = LegacyMenus.player(fake); // the legacy player reads its worn armour when it is made
        var legacyInv = LegacyStacks.toLegacy(fake.getInventory().getItem(0));
        manager.getClass().getMethod("chargeFromArmor", STACK, Class.forName("legacybridge.v1122.net.minecraft.entity.EntityLivingBase")).invoke(manager, legacyInv, lp);
        out.append("legacy tool after chargeFromArmor ").append(legacyInv.func_77978_p()).append(" worn ").append(lp.func_184582_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.CHEST).func_77978_p()).append("; ");
        fake.getInventory().setItem(0, LegacyStacks.toModern(legacyInv));
        fake.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, LegacyStacks.toModern(lp.func_184582_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.CHEST)));
        double pack = charge(fake.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST)), inv = charge(fake.getInventory().getItem(0));
        out.append("lappack 10000000 -> ").append(pack).append(", inventory gravitool 0 -> ").append(inv).append("; ");
        ok &= inv > 0 && pack < 10_000_000;
        // advanced electric jetpack: jump key lifts the player and spends EU
        fake.getInventory().clearContent();
        fake.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, charged("advancedelectricjetpack", 1_000_000));
        fake.snapTo(base.getX() + 0.5, 100, base.getZ() + 0.5, 0, 0); // the advanced jetpack stops lifting at its 256 block ceiling
        fake.setOnGround(false);
        fake.setDeltaMovement(0, 0, 0);
        double before = charge(fake.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST)), top = 0;
        keys(lp, true, "jumpKeyDown");
        for (int i = 0; i < 20; i++) { fake.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST).inventoryTick(level, fake, net.minecraft.world.entity.EquipmentSlot.CHEST); top = Math.max(top, Math.max(fake.getDeltaMovement().y, lp.field_70181_x)); }
        keys(lp, false, "jumpKeyDown");
        double after = charge(fake.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST));
        out.append("jetpack charge ").append(before).append(" -> ").append(after).append(" lift ").append(top).append("; ");
        ok &= after < before && top > 0;
        fake.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.item.ItemStack.EMPTY);
        fake.getInventory().clearContent();
        RESULT.put("gravisuitMore", out.toString());
        return ok ? null : "gravisuitMore";
    }

    static void tick(ServerLevel level, int t) {
        try { LegacySmokeIc2ClassicEnergy.tick(t); } catch (Throwable e) { RESULT.put("error", e.toString()); }
        try { solarsTick(level, t); } catch (Throwable e) { RESULT.put("error", e.toString()); LegacyBridgeMod.LOG.error("SMOKE ic2classic: solars tick failed", e); }
    }

    static void finish(ServerLevel level) {
        String fail = null;
        try {
            String gen = contents(generator), mac = contents(macerator);
            RESULT.put("generatorSlots", gen);
            for (String f : new String[] {"fuel", "storage", "addedToEnergyNet", "isActive", "production"}) RESULT.put("generator." + f, String.valueOf(LegacySmokeMachines.slot(generator, f)));
            for (String f : new String[] {"isActive", "progress", "addedToEnergyNet", "energy", "maxEnergy"}) { try { RESULT.put("macerator." + f, String.valueOf(LegacySmokeMachines.slot(macerator, f))); } catch (NoSuchFieldException e) { RESULT.put("macerator." + f, "(no field)"); } }
            RESULT.put("tickableTileEntities", String.valueOf(LegacyWorlds.get(level).field_175730_i.size()));
            RESULT.put("maceratorSlots", mac);
            // the macerator ate ore (input slot 0 below its 4) and holds something else; the generator burned coal (fuel slot 1 below its 8)
            boolean made = mac.startsWith("0=3x") && mac.split(" ").length > 1 && gen.contains("1=") && !gen.contains("1=8x");
            RESULT.put("maceratorMadeOutput", String.valueOf(made));
            if (!made) fail = "macerator produced nothing: " + mac;
            if (fail == null) fail = gravisuitItems();
            if (fail == null) fail = recipes(level);
            if (fail == null) fail = window(level);
            if (fail == null) fail = suit(level);
            if (fail == null) fail = behaviour(level);
            if (fail == null) fail = gravisuitMore(level);
            if (fail == null) fail = solarsFinish();
            if (fail == null) fail = LegacySmokeIc2ClassicEnergy.finish(level, RESULT);
        } catch (Throwable t) {
            fail = "error: " + t;
            LegacyBridgeMod.LOG.error("SMOKE ic2classic: finish failed", t);
        }
        RESULT.put("status", fail == null ? "ok" : fail);
    }

    static void run(ServerLevel level) {
        if (!loaded()) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: IC2 Classic not loaded"); return; }
        StringBuilder sb = new StringBuilder();
        for (var item : BuiltInRegistries.ITEM) {
            if (!(item instanceof LegacyBridgeBlockItem b) || !BuiltInRegistries.ITEM.getKey(item).getNamespace().equals("ic2")) continue;
            sb.append(BuiltInRegistries.ITEM.getKey(item).getPath()).append(": ");
            for (var v : LegacyContent.variants(b.legacy(), "ic2", BuiltInRegistries.ITEM.getKey(item).getPath())) sb.append(v.meta()).append('=').append(v.key()).append(", ");
            sb.append("\n");
        }
        RESULT.put("variants", sb.toString());
        if (!start(level)) { RESULT.put("status", "setup failed"); return; }
        try { LegacySmokeIc2ClassicEnergy.start(level); } catch (Throwable t) { RESULT.put("error", t.toString()); LegacyBridgeMod.LOG.error("SMOKE ic2classic: energy setup failed", t); }
        try { solarsStart(level); } catch (Throwable t) { RESULT.put("error", t.toString()); LegacyBridgeMod.LOG.error("SMOKE ic2classic: solars setup failed", t); }
    }
}
