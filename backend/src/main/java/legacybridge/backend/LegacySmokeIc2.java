package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.LinkedHashMap;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.charge;
import legacybridge.v1122.net.minecraft.item.ItemBlock;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/**
 * IC2 checks for the last 5% (docs/IC2-COMPLETION.md), each through the path a player's setup takes. Skipped (status ok,
 * "skipped") without IC2. Only in smoke mode.
 */
final class LegacySmokeIc2 {
    private LegacySmokeIc2() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static ServerLevel level;
    private static BlockPos cableAt;
    private static Object cableBefore;
    private static int ticks;

    static void run(ServerLevel level) {
        var teItem = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("ic2", "te")).orElse(null);
        if (!(teItem instanceof LegacyBridgeBlockItem te)) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: IC2 not loaded"); return; }
        LegacySmokeIc2.level = level;
        String failed = null;
        try {
            cablesSetup(level, te);
            for (String f : new String[] {automation(level, te), luminator(level, te), weapons(), saberToggle(level), wrenchKeepsEnergy(level, te), toolCharge(level), chargePad(level, te), nanoSuit(level), quantumBoots(level), workbench(level, te), chestLoot(level), foam(level), crops(level)})
                if (failed == null) failed = f;
        } catch (Throwable t) {
            Throwable c = t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
            RESULT.put("error", c.toString());
            LegacyBridgeMod.LOG.error("SMOKE ic2: check failed", c);
            failed = "error";
        }
        RESULT.put("status", failed == null ? "ok" : failed + " failed");
    }

    /** A luminator switched on says its light changed (its own updateLight): the light engine gets 15, and 0 again when off. */
    private static String luminator(ServerLevel level, LegacyBridgeBlockItem te) throws ReflectiveOperationException {
        var legacyItem = (ItemBlock) te.legacy();
        BlockPos pos = new BlockPos(536, level.getMaxY() - 30, 536); // the automation check's forced chunk
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        Object lamp = LegacySmokeMachines.place(level, pos, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.luminator_flat"));
        var out = new StringBuilder();
        for (boolean on : new boolean[] {true, false}) {
            LegacyMenus.method(lamp, "setActive", boolean.class).invoke(lamp, on);
            LegacyMenus.method(lamp, "updateLight").invoke(lamp);
            out.append(level.getBlockState(pos).getLightEmission(level, pos)).append(' ');
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        RESULT.put("luminator", "light on, off: " + out.toString().trim());
        return out.toString().equals("15 0 ") ? null : "luminator";
    }

    /** The main-hand attack damage the game gives IC2's weapons (their own getAttributeModifiers, bridged). */
    private static String weapons() {
        StringBuilder out = new StringBuilder();
        boolean ok = true;
        for (String id : new String[] {"nano_saber", "chainsaw"}) {
            var item = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("ic2", id)).orElse(null);
            if (item == null) { out.append(id).append(" missing; "); ok = false; continue; }
            // charged: IC2 gives the chainsaw its damage only while it can pay for a hit
            var legacy = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) item).legacy());
            var nbt = new NBTTagCompound();
            nbt.func_74780_a("charge", 10000);
            legacy.func_77982_d(nbt);
            double damage = 0;
            for (var entry : LegacyStacks.toModern(legacy).getAttributeModifiers().modifiers())
                if (entry.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
                        && entry.slot().test(EquipmentSlot.MAINHAND)) damage += entry.modifier().amount();
            out.append(id).append(" +").append(damage).append(" attack damage; ");
            if (damage <= 0) ok = false;
        }
        RESULT.put("weapons", out.toString().trim());
        return ok ? null : "weapons";
    }

    /** Right-clicking a charged nano saber turns it on (NBT active, more damage) and again off: IC2's own onItemRightClick. */
    private static String saberToggle(ServerLevel level) {
        var fake = FakePlayerFactory.getMinecraft(level);
        var legacy = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) ic2("nano_saber")).legacy());
        var nbt = new NBTTagCompound();
        nbt.func_74780_a("charge", 10000);
        legacy.func_77982_d(nbt);
        fake.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(legacy));
        double off = damage(fake.getMainHandItem());
        fake.getMainHandItem().use(level, fake, InteractionHand.MAIN_HAND);
        var on = LegacyStacks.toLegacy(fake.getMainHandItem());
        boolean activeOn = on != null && on.func_77978_p() != null && on.func_77978_p().func_74767_n("active");
        double onDamage = damage(fake.getMainHandItem());
        fake.getMainHandItem().use(level, fake, InteractionHand.MAIN_HAND);
        var back = LegacyStacks.toLegacy(fake.getMainHandItem());
        boolean activeBack = back != null && back.func_77978_p() != null && back.func_77978_p().func_74767_n("active");
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        RESULT.put("saberToggle", "off +" + off + ", on active=" + activeOn + " +" + onDamage + ", again active=" + activeBack);
        return activeOn && onDamage > off && !activeBack ? null : "saberToggle";
    }

    private static double damage(ItemStack stack) {
        double d = 0;
        for (var entry : stack.getAttributeModifiers().modifiers())
            if (entry.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)
                    && entry.slot().test(EquipmentSlot.MAINHAND)) d += entry.modifier().amount();
        return d;
    }

    /** What a hopper or pipe does: coal in from above into a generator; a macerator's output out from below. */
    private static String automation(ServerLevel level, LegacyBridgeBlockItem te) throws ReflectiveOperationException {
        var legacyItem = (ItemBlock) te.legacy();
        BlockPos gen = new BlockPos(540, level.getMaxY() - 40, 540), mac = gen.east(2); // its own spot: the smoke world is kept
        level.setChunkForced(gen.getX() >> 4, gen.getZ() >> 4, true);
        level.setBlock(gen, Blocks.AIR.defaultBlockState(), 2);
        level.setBlock(mac, Blocks.AIR.defaultBlockState(), 2);
        Object generator = LegacySmokeMachines.place(level, gen, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.generator"));
        Object macerator = LegacySmokeMachines.place(level, mac, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.macerator"));

        var into = level.getCapability(Capabilities.Item.BLOCK, gen, Direction.UP);
        int inserted = 0;
        if (into != null) try (var tx = Transaction.openRoot()) {
            var coal = ItemResource.of(new ItemStack(Items.COAL));
            for (int i = 0; i < into.size() && inserted < 4; i++) inserted += into.insert(i, coal, 4 - inserted, tx);
            tx.commit();
        }
        Object fuel = LegacySmokeMachines.slot(generator, "fuelSlot");
        var fuelStack = (legacybridge.v1122.net.minecraft.item.ItemStack) fuel.getClass().getMethod("get").invoke(fuel);
        RESULT.put("hopperIntoGenerator", (into == null ? "no item capability" : "inserted " + inserted) + ", fuel slot " + fuelStack);

        Object out = LegacySmokeMachines.slot(macerator, "outputSlot");
        var dust = (legacybridge.v1122.net.minecraft.item.Item) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS
                .getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("ic2:dust"));
        out.getClass().getMethod("put", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(out, new legacybridge.v1122.net.minecraft.item.ItemStack(dust, 3, 0));
        var from = level.getCapability(Capabilities.Item.BLOCK, mac, Direction.DOWN);
        int extracted = 0;
        if (from != null) try (var tx = Transaction.openRoot()) {
            for (int i = 0; i < from.size(); i++) {
                var r = from.getResource(i);
                if (!r.isEmpty() && BuiltInRegistries.ITEM.getKey(r.getItem()).toString().equals("ic2:dust")) extracted += from.extract(i, r, 3, tx);
            }
            tx.commit();
        }
        RESULT.put("hopperFromMacerator", from == null ? "no item capability" : "extracted " + extracted + " dust");
        boolean ok = inserted == 4 && !fuelStack.func_190926_b() && extracted == 3;
        return ok ? null : "automation";
    }

    private static net.minecraft.world.item.Item ic2(String id) {
        return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", id));
    }

    static ItemStack charged(String id, double charge) {
        var legacy = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) ic2(id)).legacy());
        var nbt = new NBTTagCompound();
        nbt.func_74780_a("charge", charge);
        legacy.func_77982_d(nbt);
        return LegacyStacks.toModern(legacy);
    }

    /** UAT "wrench keeps energy": a BatBox holding 5000 EU, sneak-wrenched by a player, placed again from the item it dropped (IC2 keeps 80%: energyRetainedInStorageBlockDrops). */
    private static String wrenchKeepsEnergy(ServerLevel level, LegacyBridgeBlockItem te) throws ReflectiveOperationException {
        var legacyItem = (ItemBlock) te.legacy();
        BlockPos pos = new BlockPos(536, level.getMaxY() - 40, 536); // the automation check's forced chunk
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        Object box = LegacySmokeMachines.place(level, pos, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.batbox"));
        Object energy = LegacySmokeMachines.slot(box, "energy");
        energy.getClass().getMethod("addEnergy", double.class).invoke(energy, 5000.0);
        var fake = FakePlayerFactory.getMinecraft(level);
        fake.setGameMode(GameType.SURVIVAL);
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        fake.setShiftKeyDown(true);
        fake.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ic2("wrench")));
        var hit = new BlockHitResult(Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
        fake.getMainHandItem().onItemUseFirst(new UseOnContext(fake, InteractionHand.MAIN_HAND, hit));
        fake.setShiftKeyDown(false);
        ItemStack dropped = ItemStack.EMPTY;
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(2))) {
            if (e.getItem().getItem() == te) dropped = e.getItem().copy();
            e.discard();
        }
        String picked = "block now " + level.getBlockState(pos).getBlock() + ", dropped " + dropped;
        double stored = -1;
        if (!dropped.isEmpty() && level.getBlockState(pos).isAir()) {
            fake.setItemInHand(InteractionHand.MAIN_HAND, dropped.copy());
            fake.getMainHandItem().useOn(new UseOnContext(fake, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(pos.below()).add(0, 0.5, 0), Direction.UP, pos.below(), false)));
            var placed = level.getBlockEntity(pos) instanceof LegacyBridgeBlockEntity be ? be.legacy() : null;
            if (placed != null) stored = ((Number) LegacyMenus.method(placed, "getStored").invoke(placed)).doubleValue();
        }
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        RESULT.put("wrenchKeepsEnergy", picked + ", placed again holding " + stored + " of 5000 EU (IC2 keeps 4000)");
        return stored == 4000 ? null : "wrenchKeepsEnergy";
    }

    /** UAT "drill/chainsaw use charge": a charged drill mines stone, a charged chainsaw cuts a log; each loses charge. */
    private static String toolCharge(ServerLevel level) {
        var fake = FakePlayerFactory.getMinecraft(level);
        fake.setGameMode(GameType.SURVIVAL);
        BlockPos pos = new BlockPos(536, level.getMaxY() - 40, 538);
        StringBuilder out = new StringBuilder();
        boolean ok = true;
        for (var t : Map.of("drill", Blocks.STONE, "chainsaw", Blocks.OAK_LOG).entrySet()) {
            var tool = charged(t.getKey(), 30000);
            var state = t.getValue().defaultBlockState();
            float speed = tool.getDestroySpeed(state);
            fake.setItemInHand(InteractionHand.MAIN_HAND, tool);
            tool.mineBlock(level, state, pos, fake);
            double after = charge(fake.getMainHandItem());
            out.append(t.getKey()).append(" speed ").append(speed).append(", charge 30000 -> ").append(after).append("; ");
            if (!(after < 30000) || speed <= 1) ok = false;
        }
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        RESULT.put("toolCharge", out.toString().trim());
        return ok ? null : "toolCharge";
    }

    /** Standing on an MFSU charge pad charges what's in the bag, not only what's worn or held: the pad does it in its own tick. */
    private static String chargePad(ServerLevel level, LegacyBridgeBlockItem te) throws ReflectiveOperationException {
        var legacyItem = (ItemBlock) te.legacy();
        BlockPos pos = new BlockPos(536, level.getMaxY() - 40, 540);
        Object pad = LegacySmokeMachines.place(level, pos, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.chargepad_mfsu"));
        LegacyMenus.method(pad, "onLoaded").invoke(pad); // IC2 does this on the next world tick, and no machine ticks before it
        Object energy = LegacySmokeMachines.slot(pad, "energy");
        energy.getClass().getMethod("addEnergy", double.class).invoke(energy, 1.0e6);
        var fake = FakePlayerFactory.getMinecraft(level);
        fake.getInventory().setItem(20, charged("drill", 100));
        for (int i = 0; i < 4; i++) {
            level.getBlockState(pos).entityInside(level, pos, fake, net.minecraft.world.entity.InsideBlockEffectApplier.NOOP, true);
            LegacyWorlds.withTouching(level, ((legacybridge.v1122.net.minecraft.util.ITickable) pad)::func_73660_a);
        }
        double after = charge(fake.getInventory().getItem(20)), left = ((Number) LegacyMenus.method(pad, "getStored").invoke(pad)).doubleValue();
        fake.getInventory().setItem(20, ItemStack.EMPTY);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        RESULT.put("chargePad", "drill in the bag 100 -> " + after + " EU, pad 1000000 -> " + left);
        return after > 100 && Math.abs(1.0e6 - left - (after - 100)) < 1 ? null : "chargePad";
    }

    /** UAT "nano armour absorbs damage" (quantum: machines.suitDamage): a charged nano chestplate takes part of a 10-point hit and pays charge. */
    private static String nanoSuit(ServerLevel level) {
        String r = LegacySmokeMachines.suitDamage(FakePlayerFactory.getMinecraft(level), "nano_chestplate", 1.0e6);
        RESULT.put("nanoSuit", r);
        return r.startsWith("damage left ") && !r.startsWith("damage left 10.0") && !r.contains("charge 1000000.0 ") ? null : "nanoSuit";
    }

    /** Forge's LivingFallEvent reaches IC2: charged quantum boots on a player falling 20 blocks cancel NeoForge's fall (no damage) and pay charge. */
    private static String quantumBoots(ServerLevel level) {
        var fake = FakePlayerFactory.getMinecraft(level);
        var boots = new ItemStack(ic2("quantum_boots"));
        var l = LegacyStacks.toLegacy(boots);
        var nbt = new NBTTagCompound();
        nbt.func_74780_a("charge", 1.0e7);
        l.func_77982_d(nbt);
        fake.setItemSlot(EquipmentSlot.FEET, LegacyStacks.toModern(l));
        var event = net.neoforged.neoforge.common.CommonHooks.onLivingFall(fake, 20, 1F); // what LivingEntity.causeFallDamage calls
        var after = LegacyStacks.toLegacy(fake.getItemBySlot(EquipmentSlot.FEET));
        double charge = after == null || after.func_77978_p() == null ? -1 : after.func_77978_p().func_74769_h("charge");
        fake.setItemSlot(EquipmentSlot.FEET, ItemStack.EMPTY);
        RESULT.put("quantumBoots", "fall of 20 cancelled " + event.isCanceled() + ", boots charge 10000000.0 -> " + charge);
        return event.isCanceled() && charge < 1.0e7 ? null : "quantumBoots";
    }

    /** UAT "cables stay joined after reload": generator - cable - BatBox; the cable is reloaded at tick 20 (see tick). */
    private static void cablesSetup(ServerLevel level, LegacyBridgeBlockItem te) {
        var legacyItem = (ItemBlock) te.legacy();
        BlockPos gen = new BlockPos(532, level.getMaxY() - 40, 532);
        cableAt = gen.east();
        for (int i = 0; i < 3; i++) {
            level.setBlock(gen.east(i).below(), Blocks.STONE.defaultBlockState(), 3);
            level.setBlock(gen.east(i), Blocks.AIR.defaultBlockState(), 3);
        }
        LegacySmokeMachines.place(level, gen, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.generator"));
        LegacySmokeMachines.place(level, gen.east(2), te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.batbox"));
        var fake = FakePlayerFactory.getMinecraft(level);
        var cable = new ItemStack(ic2("cable"), 8);
        fake.setPos(cableAt.getX() + 0.5, cableAt.getY() + 1, cableAt.getZ() + 0.5);
        fake.setItemInHand(InteractionHand.MAIN_HAND, cable);
        cable.useOn(new UseOnContext(fake, InteractionHand.MAIN_HAND,
                new BlockHitResult(new Vec3(cableAt.getX() + 0.5, cableAt.getY(), cableAt.getZ() + 0.5), Direction.UP, cableAt.below(), false)));
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
    }

    private static Object connectivity() throws ReflectiveOperationException {
        return level.getBlockEntity(cableAt) instanceof LegacyBridgeBlockEntity be && be.legacy() != null ? LegacySmokeMachines.slot(be.legacy(), "connectivity") : null;
    }

    /** Vanilla chest loot rolled many times holds IC2's additions (1.12.2: Ic2Loot on LootTableLoadEvent), with their metadata. */
    private static String chestLoot(ServerLevel level) {
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, Identifier.parse("minecraft:chests/simple_dungeon"));
        var table = level.getServer().reloadableRegistries().getLootTable(key);
        var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO)
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        Map<String, Integer> found = new java.util.TreeMap<>();
        for (int i = 0; i < 500; i++)
            for (var stack : table.getRandomItems(params)) if (BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("ic2"))
                found.merge(BuiltInRegistries.ITEM.getKey(stack.getItem()) + "@" + LegacyContent.metaOf(stack), 1, Integer::sum);
        RESULT.put("chestLoot", "ic2 items in 500 dungeon chests: " + found);
        return found.keySet().stream().anyMatch(k -> k.startsWith("ic2:ingot@2") || k.startsWith("ic2:ingot@6")) ? null : "chestLoot"; // 1.12.2 ingot metas: copper 2, tin 6
    }

    /** UAT "industrial workbench crafts": a player puts two oak planks in its grid, sees four sticks, shift-clicks them out; the planks are used up. */
    private static String workbench(ServerLevel level, LegacyBridgeBlockItem te) throws ReflectiveOperationException {
        var legacyItem = (ItemBlock) te.legacy();
        BlockPos pos = new BlockPos(532, level.getMaxY() - 40, 536);
        level.setBlock(pos.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        Object bench = LegacySmokeMachines.place(level, pos, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.industrial_workbench"));
        var fake = FakePlayerFactory.getMinecraft(level);
        fake.setGameMode(GameType.SURVIVAL);
        fake.getInventory().clearContent();
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        var lp = LegacyMenus.player(fake);
        var menu = new LegacyMenu(0, fake.getInventory(), LegacySmokeMachines.container(bench, lp), lp.field_71071_by, pos, () -> {});
        java.util.List<Integer> grid = new java.util.ArrayList<>();
        int out = -1;
        for (int i = 0; i < menu.machineSlots; i++) { // IC2's own slot classes: $3 the 3x3 grid, $2 its result
            String c = LegacySmokeMachines.slot(menu.slots.get(i), "legacy").getClass().getName();
            if (c.endsWith("ContainerIndustrialWorkbench$3")) grid.add(i);
            else if (c.endsWith("ContainerIndustrialWorkbench$2")) out = i;
        }
        if (grid.size() != 9 || out < 0) { RESULT.put("workbench", "grid " + grid.size() + " slots, result slot " + out); return "workbench"; }
        menu.slots.get(grid.get(0)).set(new ItemStack(Items.OAK_PLANKS));
        menu.slots.get(grid.get(3)).set(new ItemStack(Items.OAK_PLANKS));
        String shown = String.valueOf(menu.slots.get(out).getItem());
        menu.quickMoveStack(fake, out);
        int sticks = 0, planksLeft = 0;
        for (var st : fake.getInventory().getNonEquipmentItems()) if (st.is(Items.STICK)) sticks += st.getCount();
        for (int g : grid) planksLeft += menu.slots.get(g).getItem().getCount();
        fake.getInventory().clearContent();
        RESULT.put("workbench", "result slot shows " + shown + ", player got " + sticks + " sticks, " + planksLeft + " planks left in the grid");
        return sticks == 4 && planksLeft == 0 ? null : "workbench";
    }

    /** UAT "construction foam places and hardens": a full CF sprayer used on a floor sprays foam; the foam hardens into a wall by random ticks (light-dependent chance). */
    private static String foam(ServerLevel level) {
        BlockPos floor = new BlockPos(528, level.getMaxY() - 41, 528);
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) {
            level.setBlock(floor.offset(dx, 0, dz), Blocks.STONE.defaultBlockState(), 3);
            for (int dy = 1; dy <= 4; dy++) level.setBlock(floor.offset(dx, dy, dz), Blocks.AIR.defaultBlockState(), 3);
        }
        var sprayer = LegacyContent.subItems(((LegacyBridgeItem) ic2("foam_sprayer")).legacy()).stream().map(LegacyStacks::toModern)
                .filter(st -> String.valueOf(LegacyStacks.toLegacy(st).func_77978_p()).contains("construction_foam")).findFirst().orElse(null);
        if (sprayer == null) { RESULT.put("foam", "no filled sprayer among " + LegacyContent.subItems(((LegacyBridgeItem) ic2("foam_sprayer")).legacy())); return "foam"; }
        var fake = FakePlayerFactory.getMinecraft(level);
        fake.setGameMode(GameType.SURVIVAL);
        fake.getInventory().clearContent();
        fake.snapTo(floor.getX() + 0.5, floor.getY() + 2, floor.getZ() + 2.5, 180F, 45F);
        fake.setItemInHand(InteractionHand.MAIN_HAND, sprayer);
        var hit = new BlockHitResult(Vec3.atCenterOf(floor).add(0, 0.5, 0), Direction.UP, floor, false);
        var used = fake.gameMode.useItemOn(fake, level, sprayer, InteractionHand.MAIN_HAND, hit);
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var foamBlock = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("ic2", "foam"));
        BlockPos foamAt = null;
        int sprayed = 0;
        for (var p : BlockPos.betweenClosed(floor.offset(-3, 1, -3), floor.offset(3, 4, 3))) if (level.getBlockState(p).is(foamBlock)) { sprayed++; if (foamAt == null) foamAt = p.immutable(); }
        String hardened = "nothing to harden";
        if (foamAt != null) {
            int n = 0;
            while (n < 50000 && level.getBlockState(foamAt).is(foamBlock)) { level.getBlockState(foamAt).randomTick(level, foamAt, level.getRandom()); n++; }
            hardened = "after " + n + " random ticks " + BuiltInRegistries.BLOCK.getKey(level.getBlockState(foamAt).getBlock());
        }
        RESULT.put("foam", "sprayer " + used.getClass().getSimpleName() + ", " + sprayed + " foam blocks; " + hardened);
        return sprayed > 0 && hardened.endsWith("ic2:wall") ? null : "foam";
    }

    /** UAT "crop sticks and seed bags": crop sticks placed on farmland (IC2's crop is an ic2:te variant), a seed bag right-clicked on them plants its crop. */
    private static String crops(ServerLevel level) {
        BlockPos at = new BlockPos(530, level.getMaxY() - 40, 540);
        level.setBlock(at.below(), Blocks.FARMLAND.defaultBlockState(), 3);
        level.setBlock(at, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(at.above(), Blocks.AIR.defaultBlockState(), 3);
        var fake = FakePlayerFactory.getMinecraft(level);
        fake.setGameMode(GameType.SURVIVAL);
        fake.getInventory().clearContent();
        fake.snapTo(at.getX() + 0.5, at.getY() + 1, at.getZ() + 2.5, 180F, 45F);
        var sticks = new ItemStack(ic2("crop_stick"), 4);
        fake.setItemInHand(InteractionHand.MAIN_HAND, sticks);
        fake.gameMode.useItemOn(fake, level, sticks, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(at.below()).add(0, 0.5, 0), Direction.UP, at.below(), false));
        String placed = String.valueOf(BuiltInRegistries.BLOCK.getKey(level.getBlockState(at).getBlock()));
        var bags = LegacyContent.subItems(((LegacyBridgeItem) ic2("crop_seed_bag")).legacy());
        Object crop = null;
        String bag = bags.isEmpty() ? "none" : String.valueOf(bags.get(0).func_77978_p());
        if (!bags.isEmpty()) {
            var seed = LegacyStacks.toModern(bags.get(0));
            fake.setItemInHand(InteractionHand.MAIN_HAND, seed);
            fake.gameMode.useItemOn(fake, level, seed, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
            if (level.getBlockEntity(at) instanceof LegacyBridgeBlockEntity be && be.legacy() != null)
                try { crop = LegacyMenus.method(be.legacy(), "getCrop").invoke(be.legacy()); } catch (ReflectiveOperationException e) { crop = e; }
        }
        fake.getInventory().clearContent();
        RESULT.put("crops", "sticks placed: " + placed + ", seed bag " + bag + " -> crop " + crop);
        return placed.equals("ic2:te") && crop != null && !(crop instanceof Throwable) ? null : "crops";
    }

    /** Every server tick until finish. Tick 20: the cable's block entity is saved, removed and loaded from its data, as a chunk reload does. */
    static void tick() {
        if (cableAt == null || ++ticks != 20) return;
        try {
            cableBefore = connectivity();
            var tag = level.getBlockEntity(cableAt).saveWithFullMetadata(level.registryAccess());
            level.removeBlockEntity(cableAt);
            var fresh = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(cableAt, level.getBlockState(cableAt), tag, level.registryAccess());
            level.setBlockEntity(fresh);
            if (fresh instanceof LegacyBridgeBlockEntity be && be.legacy() == null) be.onLoad();
        } catch (Throwable t) {
            RESULT.put("cableReload", "error: " + t);
        }
    }

    static void finish() {
        if (cableAt == null) return;
        try {
            Object after = connectivity();
            RESULT.putIfAbsent("cableReload", "joins (connectivity bits) before reload " + cableBefore + ", after " + after);
            boolean ok = cableBefore instanceof Byte b && b != 0 && b.equals(after);
            if (!ok && "ok".equals(RESULT.get("status"))) RESULT.put("status", "cableReload failed");
        } catch (Throwable t) {
            RESULT.put("cableReload", "error: " + t);
            RESULT.put("status", "cableReload failed");
        }
    }
}
