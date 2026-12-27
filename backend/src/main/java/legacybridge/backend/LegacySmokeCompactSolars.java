package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.charge;

/**
 * CompactSolars 5.0.18 (docs/COMPACTSOLARS-COMPLETION.md), through its own code: each array tier makes its EU/t in
 * daylight into an IC2 storage block (and through a cable), none at night or when covered; its window takes and charges
 * a battery; a worn solar hat charges the chestplate; every array and hat crafts. Day from tick 0, night from tick 180
 * (the server's clock is set by command and put back to noon at tick 360). Skipped (ok) without CompactSolars.
 */
final class LegacySmokeCompactSolars {
    private LegacySmokeCompactSolars() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    static final String[] STORAGE = {"ic2.te.batbox", "ic2.te.mfe", "ic2.te.mfsu"};
    static final int[] OUTPUT = {8, 64, 512}; // EU/t, CompactSolarType
    private static final BlockPos BASE = new BlockPos(704, 0, 704); // y from the world's top: open sky
    private static final int DAY_FROM = 80, DAY_TO = 180, NIGHT_FROM = 260, NIGHT_TO = 360;

    private static ServerLevel level;
    private static final Object[] storages = new Object[5]; // LV, MV, HV, covered LV, LV through a cable
    private static final double[][] stored = new double[5][4];
    private static final double[] chest = new double[4];
    private static Object charger;
    private static net.minecraft.server.level.ServerPlayer wearer;
    private static net.minecraft.server.level.ServerPlayer wearerHv; // HV hat over a nano chestplate (i131: IC2's quantum suit is tier 4, the hat charges tier 3 at most, so quantum never charges, as in 1.12.2)
    private static int ticks;
    private static String failed;

    static void run(ServerLevel l) {
        if (BuiltInRegistries.ITEM.getOptional(id("compact_solar_block")).isEmpty()) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: CompactSolars not loaded"); return; }
        level = l;
        try {
            level.setChunkForced(BASE.getX() >> 4, BASE.getZ() >> 4, true);
            LegacySmokeMachines.command(level.getServer(), "time set 6000");
            LegacySmokeMachines.command(level.getServer(), "weather clear 6000");
            failed = recipes();
            arrays();
            String w = window();
            if (failed == null) failed = w;
            hat();
        } catch (Throwable t) {
            error(t);
        }
    }

    private static void error(Throwable t) {
        Throwable c = t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
        RESULT.put("error", c.toString());
        LegacyBridgeMod.LOG.error("SMOKE compactsolars: check failed", c);
        failed = "error";
        level = null;
    }

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("compactsolars", path); }

    private static BlockPos at(int dx, int dz) { return BASE.offset(dx, level.getMaxY() - 6, dz); }

    private static Object place(BlockPos pos, String namespace, String item, int meta) {
        var b = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(namespace, item));
        return LegacySmokeMachines.place(level, pos, b, (legacybridge.v1122.net.minecraft.item.ItemBlock) b.legacy(), meta);
    }

    private static int ic2Variant(String key) {
        var te = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "te"));
        return LegacySmokeMachines.variant(te.legacy(), key);
    }

    private static void clear(BlockPos from, BlockPos to) {
        for (var p : BlockPos.betweenClosed(from, to)) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
    }

    /** Arrays of each tier next to an IC2 storage block; an LV array under stone; an LV array feeding a BatBox through a copper cable. */
    private static void arrays() {
        clear(at(-1, -1).below(), at(14, 12).above(3));
        for (var p : BlockPos.betweenClosed(at(-1, -1).below(), at(14, 12).below())) level.setBlock(p, Blocks.STONE.defaultBlockState(), 3);
        for (int t = 0; t < 3; t++) {
            place(at(t * 4, 0), "compactsolars", "compact_solar_block", t);
            storages[t] = place(at(t * 4 + 1, 0), "ic2", "te", ic2Variant(STORAGE[t]));
        }
        place(at(0, 4), "compactsolars", "compact_solar_block", 0);
        level.setBlock(at(0, 4).above(), Blocks.STONE.defaultBlockState(), 3);
        storages[3] = place(at(1, 4), "ic2", "te", ic2Variant(STORAGE[0]));
        place(at(0, 8), "compactsolars", "compact_solar_block", 0);
        storages[4] = place(at(2, 8), "ic2", "te", ic2Variant(STORAGE[0]));
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        var cable = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "cable")), 8);
        BlockPos c = at(1, 8);
        fake.setPos(c.getX() + 0.5, c.getY() + 1, c.getZ() + 0.5);
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, cable);
        cable.useOn(new net.minecraft.world.item.context.UseOnContext(fake, net.minecraft.world.InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(new net.minecraft.world.phys.Vec3(c.getX() + 0.5, c.getY(), c.getZ() + 0.5), Direction.UP, c.below(), false)));
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        RESULT.put("cablePlaced", String.valueOf(BuiltInRegistries.BLOCK.getKey(level.getBlockState(c).getBlock())));
    }

    /** A player opens an LV array's own window (its IGuiHandler) and shift-clicks an empty RE-Battery into the charging slot. */
    private static String window() throws ReflectiveOperationException {
        BlockPos pos = at(0, 12);
        charger = place(pos, "compactsolars", "compact_solar_block", 0);
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0c01"), "[LegacyBridgeSolar]"));
        fake.getInventory().clearContent();
        fake.getInventory().setItem(0, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "re_battery"))));
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        boolean opened = LegacyMenus.open(fake, pos, Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(pos));
        var lp = LegacyMenus.player(fake);
        // a fake player shows no menu, so build the one a real player gets around the container the mod's gui handler made
        if (!opened || !(lp.field_71070_bA instanceof legacybridge.v1122.net.minecraft.inventory.Container legacy) || legacy == lp.field_71069_bz) { RESULT.put("window", "opened " + opened + ", container " + lp.field_71070_bA); return "window"; }
        var menu = new LegacyMenu(0, fake.getInventory(), legacy, lp.field_71071_by, pos, () -> {});
        int from = -1;
        for (int i = menu.machineSlots; i < menu.slots.size(); i++) if (!menu.slots.get(i).getItem().isEmpty()) from = i;
        if (from >= 0) menu.quickMoveStack(fake, from);
        var inSlot = (legacybridge.v1122.net.minecraft.item.ItemStack) LegacyMenus.method(charger, "func_70301_a", int.class).invoke(charger, 0);
        RESULT.put("window", menu.slots.size() + " slots (" + menu.machineSlots + " the array's), battery shift-clicked into the charging slot: " + inSlot);
        legacy.func_75134_a(lp);
        lp.field_71070_bA = lp.field_71069_bz;
        return inSlot.func_190926_b() ? "window" : null;
    }

    /** A player stands in the open wearing an LV solar hat over an empty BatPack (tier 1: IC2 charges no item of a higher tier than the source); ticked each server tick (see tick). */
    private static void hat() {
        BlockPos pos = at(8, 12);
        wearer = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0c02"), "[LegacyBridgeHat]"));
        wearer.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        wearer.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
        wearer.setItemSlot(EquipmentSlot.HEAD, new ItemStack(BuiltInRegistries.ITEM.getValue(id("solar_hat_low_voltage"))));
        wearer.setItemSlot(EquipmentSlot.CHEST, LegacySmokeIc2.charged("batpack", 0));
        BlockPos pos2 = at(10, 12);
        wearerHv = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0c03"), "[LegacyBridgeHatHv]"));
        wearerHv.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        wearerHv.snapTo(pos2.getX() + 0.5, pos2.getY(), pos2.getZ() + 0.5, 0, 0);
        wearerHv.setItemSlot(EquipmentSlot.HEAD, new ItemStack(BuiltInRegistries.ITEM.getValue(id("solar_hat_high_voltage"))));
        wearerHv.setItemSlot(EquipmentSlot.CHEST, LegacySmokeIc2.charged("nano_chestplate", 0));
    }

    /** Each array and each hat crafts from its own recipe (IC2's advanced recipes) in the modern grid. */
    private static String recipes() {
        Map<String, String> out = new LinkedHashMap<>();
        boolean ok = true;
        String[] want = {"compactsolars:compact_solar_block@0", "compactsolars:compact_solar_block@1", "compactsolars:compact_solar_block@2",
                "compactsolars:solar_hat_low_voltage@0", "compactsolars:solar_hat_medium_voltage@0", "compactsolars:solar_hat_high_voltage@0"};
        for (String w : want) {
            String got = "no recipe";
            for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues()) {
                if (!(o instanceof legacybridge.v1122.net.minecraft.item.crafting.IRecipe r)) continue;
                var res = r.func_77571_b();
                if (res == null || res.func_190926_b() || !LegacySmokeRecipes.stackName(LegacyStacks.toModern(res)).startsWith(w + "x")) continue;
                try { got = LegacySmokeRecipes.craft(level, LegacySmokeRecipes.grid(r), null); }
                catch (RuntimeException | ReflectiveOperationException e) { got = "error " + e; }
                if (got.startsWith(w + "x")) break;
            }
            boolean crafted = got.startsWith(w + "x");
            ok &= crafted;
            out.put(w, crafted ? "ok" : got);
        }
        RESULT.put("recipes", out.toString());
        return ok ? null : "recipes";
    }

    private static double storedIn(Object te) throws ReflectiveOperationException {
        return ((Number) LegacyMenus.method(te, "getStored").invoke(te)).doubleValue();
    }

    static void tick() {
        if (level == null || ticks > NIGHT_TO) return;
        ticks++;
        try {
            var hat = wearer.getItemBySlot(EquipmentSlot.HEAD);
            hat.getItem().inventoryTick(hat, level, wearer, EquipmentSlot.HEAD);
            var hatHv = wearerHv.getItemBySlot(EquipmentSlot.HEAD);
            hatHv.getItem().inventoryTick(hatHv, level, wearerHv, EquipmentSlot.HEAD);
            int k = ticks == DAY_FROM ? 0 : ticks == DAY_TO ? 1 : ticks == NIGHT_FROM ? 2 : ticks == NIGHT_TO ? 3 : -1;
            if (k < 0) return;
            for (int i = 0; i < storages.length; i++) stored[i][k] = storedIn(storages[i]);
            chest[k] = charge(wearer.getItemBySlot(EquipmentSlot.CHEST));
            if (k == 1) RESULT.put("hatHv", "HV hat charges a worn nano chestplate: 0 -> " + charge(wearerHv.getItemBySlot(EquipmentSlot.CHEST)) + " EU");
            if (k == 0) {
                var lp = LegacyMenus.player(wearer);
                var w = LegacyWorlds.get(level);
                var p = lp.func_180425_c();
                RESULT.put("hatSees", "item " + hat.getItem().getClass().getSimpleName() + ", at " + p + ", daytime " + w.func_72935_r() + ", sky above " + w.func_175678_i(p.func_177984_a())
                        + ", raining " + w.func_72896_J() + ", worn " + lp.field_71071_by.field_70460_b);
            }
            if (ticks == DAY_TO) {
                var battery = (legacybridge.v1122.net.minecraft.item.ItemStack) LegacyMenus.method(charger, "func_70301_a", int.class).invoke(charger, 0);
                var tag = battery.func_77978_p();
                RESULT.put("batteryCharge", String.valueOf(tag == null ? 0 : tag.func_74769_h("charge")));
                LegacySmokeMachines.command(level.getServer(), "time set 18000");
            }
            if (ticks == NIGHT_TO) LegacySmokeMachines.command(level.getServer(), "time set 6000");
        } catch (Throwable t) {
            error(t);
        }
    }

    static void finish() {
        if (level == null) { RESULT.putIfAbsent("status", failed == null ? "ok" : failed + " failed"); return; }
        String[] names = {"LV", "MV", "HV", "coveredLV", "cableLV"};
        StringBuilder out = new StringBuilder();
        boolean ok = true;
        for (int i = 0; i < names.length; i++) {
            double day = (stored[i][1] - stored[i][0]) / (DAY_TO - DAY_FROM), night = (stored[i][3] - stored[i][2]) / (NIGHT_TO - NIGHT_FROM);
            out.append(names[i]).append(" day ").append(day).append(" EU/t, night ").append(night).append("; ");
            boolean good = i < 3 ? Math.abs(day - OUTPUT[i]) <= OUTPUT[i] * 0.05 : i == 3 ? day == 0 : day > 0;
            if (!good || night != 0) ok = false;
        }
        RESULT.put("arrays", out.toString().trim());
        double hatDay = (chest[1] - chest[0]) / (DAY_TO - DAY_FROM), hatNight = (chest[3] - chest[2]) / (NIGHT_TO - NIGHT_FROM);
        RESULT.put("hat", "LV hat charges the worn BatPack: day " + hatDay + " EU/t, night " + hatNight + " EU/t");
        boolean hatOk = Math.abs(hatDay - OUTPUT[0]) <= 1 && hatNight == 0;
        if (failed == null && !(charge(wearerHv.getItemBySlot(EquipmentSlot.CHEST)) > 0)) failed = "hatHv";
        String battery = RESULT.getOrDefault("batteryCharge", "0");
        boolean charged = Double.parseDouble(battery) > 0;
        if (failed == null && !ok) failed = "arrays";
        if (failed == null && !hatOk) failed = "hat";
        if (failed == null && !charged) failed = "batteryCharge";
        RESULT.put("status", failed == null ? "ok" : failed + " failed");
    }
}
