package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;

import java.util.LinkedHashMap;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;

/**
 * Chickens 6.0.4 + Roost 2.0.10 through their own code: the chicken registry and items, real chicken entities by type
 * (they join the level and tick), a chicken that lays its item when its egg timer runs out (Chickens' own onLivingUpdate),
 * and Roost's roost (a chicken item makes its drop; no seeds needed), collector (pulls that drop out) and breeder (two
 * chickens plus seeds make a chicken item). Timers are set short by reflection: the real ones run for minutes.
 * Skipped (ok) without Chickens + Roost. Fresh positions each run (the smoke world is kept).
 */
final class LegacySmokeChickens {
    private LegacySmokeChickens() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static ServerLevel level;
    private static ClassLoader cl;
    private static String failed;
    private static final java.util.List<long[]> FORCED = new java.util.ArrayList<>();

    private interface Check { String run() throws Throwable; }

    private static void step(String name, Check c) {
        try {
            String r = c.run();
            if (r != null) { RESULT.put(name + "Failed", r); if (failed == null) failed = name; }
        } catch (Throwable t) {
            Throwable e = t;
            while (e.getCause() != null && (e instanceof java.lang.reflect.InvocationTargetException || e instanceof ExceptionInInitializerError)) e = e.getCause();
            RESULT.put(name + "Error", e.toString());
            LegacyBridgeMod.LOG.error("SMOKE chickens: {} failed", name, e);
            if (failed == null) failed = name;
        }
    }

    private static Identifier id(String ns, String path) { return Identifier.fromNamespaceAndPath(ns, path); }
    private static Class<?> cls(String n) throws ClassNotFoundException { return Class.forName(n, true, cl); }

    private static void setInt(Object target, String name, int v) throws ReflectiveOperationException {
        for (Class<?> k = target.getClass(); k != null; k = k.getSuperclass())
            try { var f = k.getDeclaredField(name); f.setAccessible(true); f.setInt(target, v); return; } catch (NoSuchFieldException e) { /* next superclass */ }
        throw new NoSuchFieldException(name);
    }

    private static void force(int cx, int cz) { level.setChunkForced(cx, cz, true); FORCED.add(new long[]{cx, cz}); }

    /** Stone floor with open air above, in chunks kept ticking for this run: every one the floor reaches, or a mob that walks over a chunk border freezes there (K30). */
    private static BlockPos arena(int x, int z) {
        for (int cx = (x - 6) >> 4; cx <= (x + 8) >> 4; cx++) for (int cz = (z - 6) >> 4; cz <= (z + 6) >> 4; cz++) force(cx, cz);
        int y = level.getMaxY() - 40;
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(x, y, z, x, y, z).inflate(10, 8, 10))) if (!(e instanceof net.minecraft.world.entity.player.Player)) e.discard();
        for (int dx = -6; dx <= 8; dx++) for (int dz = -6; dz <= 6; dz++) for (int dy = -1; dy <= 3; dy++) {
            level.removeBlockEntity(new BlockPos(x + dx, y + dy, z + dz)); // the last run's henhouse would drop its 576 ingots
            level.setBlockAndUpdate(new BlockPos(x + dx, y + dy, z + dz), (dy < 0 ? net.minecraft.world.level.block.Blocks.STONE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState());
        }
        return new BlockPos(x, y, z);
    }

    private static Object chickenType(String entityName) throws Throwable {
        Class<?> reg = cls("com.setycz.chickens.registry.ChickensRegistry");
        for (Object o : (java.util.Collection<?>) call(reg, "getItems")) if (call(o, "getEntityName").equals(entityName)) return o;
        return null;
    }

    private static String regName(Object type) throws Throwable { return String.valueOf(call(type, "getRegistryName")); }

    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase spawn(String entityName, BlockPos p) throws Throwable {
        var type = chickenType(entityName);
        if (type == null) return null;
        var world = LegacyWorlds.get(level);
        var e = (legacybridge.v1122.net.minecraft.entity.EntityLivingBase) cls("com.setycz.chickens.entity.EntityChickensChicken").getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
        call(e, "setChickenType", regName(type));
        e.func_70012_b(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0F, 0F);
        return world.func_72838_d(e) ? e : null;
    }

    private static boolean bridged(Object legacy) {
        for (var e : level.getAllEntities()) if (e instanceof LegacyBridgeEntity b && b.legacy() == legacy) return true;
        return false;
    }

    private static final String[] NAMES = {"WhiteChicken", "IronChicken", "BlackChicken", "RedstoneChicken", "DiamondChicken"};
    private static final java.util.List<legacybridge.v1122.net.minecraft.entity.EntityLivingBase> chickens = new java.util.ArrayList<>();
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase layer;
    private static Object layType;
    private static BlockPos layPos, roostPos, collectorPos, breederPos;
    private static Object roost, collector, breeder;
    private static net.minecraft.world.item.Item layItem;
    private static ClassLoader roostCl;

    static void run(ServerLevel l) {
        if (BuiltInRegistries.ITEM.getOptional(id("chickens", "spawn_egg")).isEmpty()) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: Chickens not loaded"); return; }
        level = l;
        cl = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(id("chickens", "spawn_egg"))).legacy().getClass().getClassLoader();
        step("registry", LegacySmokeChickens::registry);
        step("spawnSetup", () -> {
            BlockPos a = arena(2600, 2600);
            for (int i = 0; i < NAMES.length; i++) {
                var c = spawn(NAMES[i], a.offset(i, 0, 0));
                if (c == null) return NAMES[i] + " did not spawn";
                chickens.add(c);
                starts.add(new double[]{c.field_70165_t, c.field_70161_v});
            }
            layPos = a.offset(0, 0, 4);
            layer = spawn("IronChicken", layPos);
            layType = chickenType("IronChicken");
            if (layer == null) return "the laying chicken did not spawn";
            setInt(layer, "field_70887_j", 5); // egg timer: lays 4 ticks later
            var stack = (legacybridge.v1122.net.minecraft.item.ItemStack) call(layType, "createLayItem");
            layItem = LegacyStacks.toModern(stack).getItem();
            return null;
        });
        step("aiSetup", LegacySmokeChickens::aiSetup);
        step("catcherSetup", LegacySmokeChickens::catcherSetup);
        if (BuiltInRegistries.ITEM.getOptional(id("roost", "chicken")).isPresent()) step("roostSetup", LegacySmokeChickens::roostSetup);
        else RESULT.put("roost", "not loaded");
        if (roostCl != null) step("emcSetup", LegacySmokeChickens::emcSetup);
        step("henSetup", LegacySmokeChickens::henSetup);
        step("eggSetup", LegacySmokeChickens::eggSetup);
        step("analyzerLiquidEgg", LegacySmokeChickens::analyzerAndLiquidEgg);
    }

    // ---- henhouse: a chicken near it lays into it, hay is used (1.12.2); eggs: thrown coloured egg and spawn egg make chickens
    private static Object henhouse;
    private static BlockPos henPos, eggPos;
    private static final int EGGS = 8; // thrown per colour
    private static final java.util.List<Object[]> eggs = new java.util.ArrayList<>(); // {name, expected type, entity count before}

    private static legacybridge.v1122.net.minecraft.item.ItemStack legacyStack(String name, int count, int meta) {
        return new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(id("chickens", name))).legacy(), count, meta);
    }

    private static String henSetup() throws Throwable {
        henPos = arena(2800, 2600);
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("chickens", "henhouse"));
        henhouse = LegacySmokeMachines.place(level, henPos, item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), 0);
        if (henhouse == null) return "the henhouse has no tile entity";
        call(field(henhouse, "slots"), "setStackInSlot", 0, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150407_cf), 8));
        var hen = spawn("IronChicken", henPos.offset(3, 0, 3));
        if (hen == null) return "the henhouse's chicken did not spawn";
        setInt(hen, "field_70887_j", 5);
        return null;
    }

    /** Right-click each block as a player (onBlockActivated -> openGui -> IGuiHandler), then build the client screen and draw it into a recorder. */
    private static String windows() throws Throwable {
        if (roostCl == null) return "Roost not loaded";
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        var lp = LegacyMenus.player(fake);
        Object[][] blocks = {{"roost", roostPos, "roost:textures/gui"}, {"breeder", breederPos, "roost:textures/gui"}, {"collector", collectorPos, "minecraft:textures/gui/container"}, {"henhouse", henPos, "chickens:textures/gui"}};
        StringBuilder sb = new StringBuilder();
        String bad = null;
        for (var b : blocks) {
            var pos = (BlockPos) b[1];
            String name = (String) b[0], r;
            try {
                lp.field_71070_bA = lp.field_71069_bz;
                boolean used = LegacyMenus.open(fake, pos, net.minecraft.core.Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(pos));
                var c = lp.field_71070_bA;
                var w = LegacyMenus.lastWindow(fake.getUUID());
                var te = LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()));
                var g = c == lp.field_71069_bz || w == null ? null : LegacyMenus.clientGui(te, lp, LegacyWorlds.get(level), pos, (String) w[0], (Integer) w[1]);
                if (!(g instanceof legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer gui)) r = "no window (used " + used + ", container " + c.getClass().getSimpleName() + ", screen " + g + ")";
                else {
                    var calls = LegacySmokeMachines.drawCalls(gui);
                    long tex = calls.stream().filter(x -> x.startsWith("blit " + b[2])).count(), text = calls.stream().filter(x -> x.startsWith("text ")).count(), items = calls.stream().filter(x -> x.equals("item")).count();
                    r = gui.getClass().getSimpleName() + " " + gui.getXSize() + "x" + gui.getYSize() + ", " + c.field_75151_b.size() + " slots, blits " + tex + ", texts " + text + ", items drawn " + items;
                    var first = ((legacybridge.v1122.net.minecraft.inventory.Slot) c.field_75151_b.get(0)).func_75211_c();
                    r += ", first slot " + (first == null || first.func_190926_b() ? "empty" : first.func_77973_b().getRegistryName());
                    if (tex == 0 || text == 0 || name.equals("roost") && !r.contains("roost:chicken")) r = "BAD " + r; // the roost window must show its chicken
                    RESULT.put("window_" + name + "_calls", String.join(" | ", calls.subList(0, Math.min(calls.size(), 24))));
                }
            } catch (Throwable t) {
                Throwable e = t instanceof java.lang.reflect.InvocationTargetException i ? i.getCause() : t;
                LegacyBridgeMod.LOG.error("SMOKE chickens: window {} failed", name, e);
                r = "BAD threw " + e;
            } finally { LegacyMenus.closeLast(fake.getUUID()); }
            if (r.startsWith("no window") || r.startsWith("BAD")) bad = (bad == null ? "" : bad + "; ") + name + ": " + r;
            sb.append(name).append(": ").append(r).append("; ");
        }
        RESULT.put("windows", sb.toString());
        return bad;
    }

    // ---- Analyzer right-clicked on a chicken marks its stats analysed; the liquid egg (right-click on a block) places its fluid
    private static String analyzerAndLiquidEgg() throws Throwable {
        var pos = arena(2880, 2640);
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0f14"), "[LegacyBridgeAnalyzer]"));
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        fake.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        var c = spawn("IronChicken", pos.offset(2, 0, 0));
        if (c == null || !(c.legacyBridgeModern instanceof net.minecraft.world.entity.Entity target)) return "the chicken to analyse did not spawn or is not bridged";
        call(c, "setStatsAnalyzed", false);
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, LegacyStacks.toModern(legacyStack("analyzer", 1, 0)));
        var r = fake.interactOn(target, net.minecraft.world.InteractionHand.MAIN_HAND, target.position());
        boolean analysed = (Boolean) call(c, "getStatsAnalyzed");
        // the liquid egg: looking straight down at the floor, one egg per liquid (the registry's ids 0 and 1: water and lava)
        fake.setXRot(90F);
        var placed = new java.util.ArrayList<String>();
        for (int meta = 0; meta < 2; meta++) {
            var at = pos.offset(-3 - meta * 2, 0, 0);
            fake.setPos(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            var egg = LegacyStacks.toModern(legacyStack("liquid_egg", 1, meta));
            fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, egg);
            var res = egg.use(level, fake, net.minecraft.world.InteractionHand.MAIN_HAND);
            placed.add(meta + ": " + res + " -> " + BuiltInRegistries.BLOCK.getKey(level.getBlockState(at).getBlock()));
        }
        RESULT.put("analyzerLiquidEgg", "analyzer on an iron chicken: " + r + ", analysed " + analysed + "; liquid eggs " + placed);
        if (!analysed) return "the analyzer did not mark the chicken as analysed";
        String all = String.join(" ", placed);
        return all.contains("water") && all.contains("lava") ? null : "the liquid eggs did not place water and lava: " + placed;
    }

    private static String eggSetup() throws Throwable {
        eggPos = arena(2800, 2640);
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) if (Math.abs(dx) == 5 || Math.abs(dz) == 5) for (int dy = 0; dy <= 2; dy++)
            level.setBlockAndUpdate(eggPos.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()); // a pen: the one redstone chicken could walk out of the counted box
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0c08"), "[LegacyBridgeEggs]"));
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        fake.setPos(eggPos.getX() + 0.5, eggPos.getY(), eggPos.getZ() + 0.5);
        fake.setXRot(90F); // the egg is thrown at the floor and breaks at once
        var egg = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(id("chickens", "colored_egg"))).legacy();
        var hatch = new java.util.Random() { @Override public int nextInt(int n) { return n == 8 ? 0 : 1; } }; // the mod's 1 in 8 comes up, its 1 in 32 for four chickens doesn't
        for (int meta : new int[]{0, 15}) {
            String want = (String) call(egg, "getChickenType", legacyStack("colored_egg", 1, meta));
            var r = new StringBuilder();
            for (int i = 0; i < EGGS; i++) {
                var st = LegacyStacks.toModern(legacyStack("colored_egg", 1, meta));
                fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, st);
                if (i == 0) r.append(st.use(level, fake, net.minecraft.world.InteractionHand.MAIN_HAND)); else st.use(level, fake, net.minecraft.world.InteractionHand.MAIN_HAND);
                var thrown = NeoForgeWorldAccess.LAST_SPAWNED; // the level doesn't list it yet
                if (thrown == null || !thrown.legacy().getClass().getName().endsWith("EntityColoredEgg")) return "no egg was thrown: " + thrown;
                thrown.legacy().field_70146_Z = hatch;
            }
            eggs.add(new Object[]{EGGS + " coloured eggs dye " + meta + " " + r, want});
        }
        var se = legacyStack("spawn_egg", 1, 0);
        call(cls("com.setycz.chickens.item.ItemSpawnEgg"), "applyEntityIdToItemStack", se, new legacybridge.v1122.net.minecraft.util.ResourceLocation(regName(chickenType("RedstoneChicken"))));
        var ms = LegacyStacks.toModern(se);
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ms);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(eggPos.below()).add(0, 0.5, 0), net.minecraft.core.Direction.UP, eggPos.below(), false);
        var r = ms.useOn(new net.minecraft.world.item.context.UseOnContext(level, fake, net.minecraft.world.InteractionHand.MAIN_HAND, ms, hit));
        eggs.add(new Object[]{"spawn egg redstone " + r + " (stack " + ms.getCount() + " after)", regName(chickenType("RedstoneChicken"))});
        // dispensers (Chickens' DispenseColorEgg / DispenseLiquidEgg), away from the hatching area: a coloured egg is thrown, a water egg places water
        for (int i = 0; i < 2; i++) {
            BlockPos d = eggPos.offset(i * 3, 1, 12);
            level.setBlock(d.west(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3); // the world is kept between runs: power it afresh
            level.setBlock(d.east(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            level.setBlock(d, net.minecraft.world.level.block.Blocks.DISPENSER.defaultBlockState().setValue(net.minecraft.world.level.block.DispenserBlock.FACING, net.minecraft.core.Direction.EAST), 3);
            if (level.getBlockEntity(d) instanceof net.minecraft.world.level.block.entity.DispenserBlockEntity db) db.setItem(0, LegacyStacks.toModern(i == 0 ? legacyStack("colored_egg", 1, 0) : legacyStack("liquid_egg", 1, 0)));
            level.setBlock(d.west(), net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        }
        return null;
    }

    // ---- 1.12.2 mob AI (EntityChicken's goals): wander (the five above), panic after a hit, breed in love mode
    private static final java.util.List<double[]> starts = new java.util.ArrayList<>();
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase panicker;
    private static double[] panicStart;
    private static String panicSeen;
    private static double panicMoved = -1;
    private static double panicWalked;
    private static BlockPos breedPos;

    private static String aiSetup() throws Throwable {
        BlockPos a = arena(2600, 2640);
        panicker = spawn("WhiteChicken", a);
        var attacker = spawn("WhiteChicken", a.offset(-5, 0, -5));
        if (panicker == null || attacker == null) return "the panic chickens did not spawn";
        panicStart = new double[]{panicker.field_70165_t, panicker.field_70161_v};
        boolean hit = panicker.func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.func_76358_a(attacker), 0.5F);
        if (!hit || panicker.func_70643_av() != attacker) return "the hit did not count (hit " + hit + ", revenge target " + panicker.func_70643_av() + ")";
        // a wander/panic spot straight above: nothing to walk to, so the walk must end (it used to go on for ever)
        attacker.field_70122_E = true;
        var nav = ((legacybridge.v1122.net.minecraft.entity.EntityLiving) attacker).func_70661_as();
        nav.func_75492_a(attacker.field_70165_t, attacker.field_70163_u + 4, attacker.field_70161_v, 1.0);
        nav.func_75501_e();
        if (!nav.func_75500_f()) return "a walk to a spot straight above never ends";
        breedPos = arena(2640, 2640);
        for (int dx = -4; dx <= 5; dx++) for (int dz = -4; dz <= 4; dz++) for (int dy = 0; dy <= 1; dy++) // a pen: parents and chick used to wander off the edge before the count
            if (dx == -4 || dx == 5 || Math.abs(dz) == 4) level.setBlockAndUpdate(breedPos.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        for (int i = 0; i < 2; i++) {
            var c = spawn("WhiteChicken", breedPos.offset(i, 0, 0));
            if (c == null) return "a breeding chicken did not spawn";
            ((legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal) c).func_146082_f(null); // love mode, as when fed seeds
        }
        return null;
    }

    // ---- Roost's Chicken Catcher used on live chickens, the caught items stacking, and a chicken item placed on a block
    private static final java.util.List<legacybridge.v1122.net.minecraft.entity.EntityLivingBase> caught = new java.util.ArrayList<>();
    private static BlockPos catchPos, placePos;
    private static net.minecraft.server.level.ServerPlayer catcher;
    private static final StringBuilder catcherLog = new StringBuilder();
    private static String placeResult;
    private static net.minecraft.resources.Identifier chickenId;

    /** Spawns a chickens chicken of a type with stats, and catches it with the catcher. */
    private static void catchOne(String type, int gain, int growth, int strength) throws Throwable {
        var c = spawn(type, catchPos);
        if (c == null) throw new IllegalStateException(type + " to catch did not spawn");
        call(c, "setStatsAnalyzed", true); call(c, "setGain", gain); call(c, "setGrowth", growth); call(c, "setStrength", strength);
        var target = c.legacyBridgeModern instanceof net.minecraft.world.entity.Entity m ? m : null; // set when the chicken joined; getAllEntities lags a tick
        if (target == null) throw new IllegalStateException(type + " to catch is not bridged");
        caught.add(c);
        var r = catcher.interactOn(target, net.minecraft.world.InteractionHand.MAIN_HAND, target.position()); // the mob's own interact first, then the item's
        catcherLog.append(type).append(' ').append(r).append(", ");
    }

    private static String catcherSetup() throws Throwable {
        var item = BuiltInRegistries.ITEM.getOptional(id("roost", "catcher"));
        if (item.isEmpty()) { RESULT.put("catcher", "skipped: Roost not loaded"); return null; }
        chickenId = id("roost", "chicken");
        catchPos = arena(2760, 2600);
        placePos = catchPos.offset(5, 0, 0);
        catcher = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e13"), "[LegacyBridgeCatcher]"));
        catcher.setPos(catchPos.getX() + 1.5, catchPos.getY(), catchPos.getZ() + 0.5);
        catcher.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(item.get()));
        catchOne("IronChicken", 3, 4, 5);
        catchOne("GoldChicken", 2, 6, 7);
        catchOne("IronChicken", 3, 4, 5); // same type and stats as the first: stacks with it
        catchOne("IronChicken", 1, 1, 1); // same type, other stats: its own stack (Roost's NBT differs; 1.12.2 stacked by NBT too)
        return null;
    }

    /** Later (the dropped items exist by then): the caught items go into the player's inventory, then one chicken item is placed on a block. */
    private static void collectAndPlace() throws Throwable {
        for (var e : level.getEntitiesOfClass(ItemEntity.class, new AABB(catchPos).inflate(8, 5, 8))) {
            var st = e.getItem();
            if (!BuiltInRegistries.ITEM.getKey(st.getItem()).equals(chickenId)) continue;
            e.discard(); // picked up by hand: a fake player doesn't collect
            catcher.getInventory().add(st.copy());
        }
        // place one: right-click a block with the first (iron 3/4/5) chicken item
        net.minecraft.world.item.ItemStack held = net.minecraft.world.item.ItemStack.EMPTY;
        for (int i = 0; i < catcher.getInventory().getContainerSize(); i++) {
            var st = catcher.getInventory().getItem(i);
            if (st.getItem() == BuiltInRegistries.ITEM.getValue(chickenId) && st.getCount() == 2) { held = st; catcher.getInventory().setItem(i, net.minecraft.world.item.ItemStack.EMPTY); break; }
        }
        if (held.isEmpty()) { placeResult = "no 2-stack of iron chicken items to place"; return; }
        int before = held.getCount();
        catcher.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, held);
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(placePos.below()).add(0, 0.5, 0), net.minecraft.core.Direction.UP, placePos.below(), false);
        var r = held.useOn(new net.minecraft.world.item.context.UseOnContext(level, catcher, net.minecraft.world.InteractionHand.MAIN_HAND, held, hit));
        placeResult = r + ", stack " + before + " -> " + catcher.getMainHandItem().getCount();
        var spawned = NeoForgeWorldAccess.LAST_SPAWNED; // the entity lookup lags a tick behind a spawn
        if (spawned != null && spawned.legacy().getClass().getName().endsWith("EntityChickensChicken")) { var l = spawned.legacy();
            placeResult += "; entity " + call(l, "getChickenTypeInternal") + " gain " + call(l, "getGain") + " growth " + call(l, "getGrowth") + " strength " + call(l, "getStrength"); }
    }

    private static double moved(legacybridge.v1122.net.minecraft.entity.Entity e, double[] start) { return Math.hypot(e.field_70165_t - start[0], e.field_70161_v - start[1]); }

    // ---- a real setup: a roost with a chicken -> pipe -> a ProjectEX EMC link owned by a player, which turns the drops into EMC.
    private static final java.util.List<Object> dropTiles = new java.util.ArrayList<>();
    private static final java.util.List<BlockPos> dropPos = new java.util.ArrayList<>();
    private static net.minecraft.server.level.ServerPlayer hopperOwner, bcOwner;
    private static Object hopperLink, bcLink;
    private static boolean bcPipes;
    private static ClassLoader exCl;

    private static Object makeLink(BlockPos pos, net.minecraft.server.level.ServerPlayer owner) throws Throwable {
        var lk = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("projectex", "personal_link"));
        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        var te = LegacySmokeMachines.place(level, pos, lk, (legacybridge.v1122.net.minecraft.item.ItemBlock) lk.legacy(), 0, owner);
        var cap = Class.forName("moze_intel.projecte.api.ProjectEAPI", true, exCl).getField("KNOWLEDGE_CAPABILITY").get(null);
        var kp = LegacyMenus.player(owner).getCapability((legacybridge.v1122.net.minecraftforge.common.capabilities.Capability) cap, null);
        call(kp, "setEmc", 0L);
        return te;
    }

    private static long ownerEmc(net.minecraft.server.level.ServerPlayer owner) throws Throwable {
        var cap = Class.forName("moze_intel.projecte.api.ProjectEAPI", true, exCl).getField("KNOWLEDGE_CAPABILITY").get(null);
        return ((Number) call(LegacyMenus.player(owner).getCapability((legacybridge.v1122.net.minecraftforge.common.capabilities.Capability) cap, null), "getEmc")).longValue();
    }

    private static Object droppingRoost(BlockPos pos) throws Throwable {
        Object r = place("roost", pos);
        if (!(boolean) call(r, "putChickenIn", chickenItem("IronChicken"))) throw new IllegalStateException("roost refused the chicken");
        dropTiles.add(r); dropPos.add(pos);
        return r;
    }

    private static String emcSetup() throws Throwable {
        if (BuiltInRegistries.ITEM.getOptional(id("projectex", "personal_link")).isEmpty()) { RESULT.put("emcLink", "skipped: ProjectEX not loaded"); return null; }
        exCl = ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("projectex", "personal_link"))).legacy().getClass().getClassLoader();
        // A: vanilla hopper under the roost, EMC link under the hopper
        BlockPos a = arena(2680, 2600);
        hopperOwner = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e11"), "[LegacyBridgeChickenEMC1]"));
        hopperLink = makeLink(a, hopperOwner);
        level.setBlock(a.above(), net.minecraft.world.level.block.Blocks.HOPPER.defaultBlockState(), 3);
        droppingRoost(a.above(2));
        // B: roost | wooden pipe + engine | stone pipes | link
        BlockPos b = arena(2720, 2600);
        bcOwner = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e12"), "[LegacyBridgeChickenEMC2]"));
        // Roost only hands out its output through its bottom face (the other faces expose the seed slot too), so the pipe sits under the roost
        bcLink = makeLink(b.east(3), bcOwner);
        droppingRoost(b.above());
        bcPipes = LegacySmokeBuildCraftParts.pipeChain(b, b.west(), 2);
        return null;
    }

    private static String registry() throws Throwable {
        int types = ((java.util.Collection<?>) call(cls("com.setycz.chickens.registry.ChickensRegistry"), "getItems")).size();
        StringBuilder missing = new StringBuilder();
        for (String n : new String[]{"spawn_egg", "colored_egg", "liquid_egg", "analyzer", "henhouse", "henhouse_birch"})
            if (BuiltInRegistries.ITEM.getOptional(id("chickens", n)).isEmpty()) missing.append(n).append(' ');
        boolean entity = BuiltInRegistries.ENTITY_TYPE.keySet().stream().anyMatch(k -> k.getNamespace().equals("chickens"));
        RESULT.put("registry", types + " chicken types, entity type registered " + entity + (missing.length() == 0 ? "" : ", missing items " + missing));
        if (types < 20) return "only " + types + " chicken types";
        if (missing.length() > 0) return "missing items: " + missing;
        return entity ? null : "no chickens: entity type";
    }

    private static Object place(String name, BlockPos pos) {
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("roost", name));
        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        return LegacySmokeMachines.place(level, pos, item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), 0);
    }

    private static legacybridge.v1122.net.minecraft.item.ItemStack chickenItem(String entityName) throws Throwable {
        Object data = call(cls("com.timwoodcreates.roost.data.DataChicken"), "getDataFromName", regName(chickenType(entityName)));
        return (legacybridge.v1122.net.minecraft.item.ItemStack) call(data, "buildChickenStack");
    }

    private static String roostSetup() throws Throwable {
        roostCl = ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("roost", "roost"))).legacy().getClass().getClassLoader();
        BlockPos a = arena(2640, 2600);
        roostPos = a; collectorPos = a.offset(2, 0, 0); breederPos = a.offset(5, 0, 0);
        roost = place("roost", roostPos);
        collector = place("collector", collectorPos);
        breeder = place("breeder", breederPos);
        if (roost == null || collector == null || breeder == null) return "a Roost tile entity is missing: roost " + (roost != null) + ", collector " + (collector != null) + ", breeder " + (breeder != null);
        var seeds = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151014_N, 64);
        boolean in = (boolean) call(roost, "putChickenIn", chickenItem("IronChicken"));
        var inv = (legacybridge.v1122.net.minecraft.inventory.IInventory) roost;
        var b = (legacybridge.v1122.net.minecraft.inventory.IInventory) breeder;
        b.func_70299_a(0, chickenItem("WhiteChicken"));
        b.func_70299_a(1, chickenItem("WhiteChicken"));
        b.func_70299_a(2, seeds.func_77946_l());
        RESULT.put("roostSetup", "chicken put in roost " + in + ", roost size " + inv.func_70302_i_() + ", breeder size " + b.func_70302_i_());
        return in ? null : "putChickenIn refused the chicken item";
    }

    /** Called every server tick of the machines run. */
    static void tick(int n) {
        if (level == null || failed != null) return;
        try {
            // path walked, not distance from the start: panic re-picks random spots (up to 5 away), which can land near the start
            if (n <= 40 && panicker != null) { panicWalked += moved(panicker, panicStart); panicStart = new double[]{panicker.field_70165_t, panicker.field_70161_v}; }
            if (n == 40 && panicker != null) panicMoved = panicWalked;
            if (n == 40 && panicker != null) panicSeen = String.format("walked %.2f blocks in the 40 ticks after the hit (it ticked %d times), revenge target %s", panicWalked, panicker.field_70173_aa, panicker.func_70643_av() != null);
            if (n == 60 && roost != null) { // after the tiles saw their chickens: make the drop due
                for (Object te : new Object[]{roost, breeder}) { setInt(te, "timeUntilNextDrop", 5); setInt(te, "timeElapsed", 0); }
                for (Object te : dropTiles) { setInt(te, "timeUntilNextDrop", 5); setInt(te, "timeElapsed", 0); }
            }
        } catch (Throwable t) { RESULT.put("tickError", t.toString()); }
    }

    private static int count(legacybridge.v1122.net.minecraft.inventory.IInventory inv, String path) {
        int n = 0;
        for (int i = 0; i < inv.func_70302_i_(); i++) {
            var s = inv.func_70301_a(i);
            if (s != null && !s.func_190926_b() && String.valueOf(s.func_77973_b().getRegistryName()).equals(path)) n += s.func_190916_E();
        }
        return n;
    }


    // ---- natural spawns (Chickens' own addSpawn list through LegacySpawner) and save/reload of type + stats
    private static net.minecraft.nbt.CompoundTag save(net.minecraft.world.level.block.entity.BlockEntity be) {
        var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
        be.saveWithFullMetadata(out);
        return out.buildResult();
    }

    private static String naturalSpawns() throws Throwable {
        Class<?> chicken = cls("com.setycz.chickens.entity.EntityChickensChicken");
        var mine = legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeSpawns().stream().filter(sp -> sp.type() == chicken).toList();
        if (mine.isEmpty()) return "Chickens recorded no addSpawn entry";
        long usable = mine.get(0).biomes().stream().filter(b -> b instanceof legacybridge.v1122.net.minecraft.world.biome.BridgedBiome).count();
        var type = LegacyBridgeEntity.typeOf(chicken);
        int made = 0, typed = 0, tries = 0;
        var kinds = new java.util.TreeSet<String>();
        // the real entries, real biome lists; a few spots until one is a biome Chickens spawns in at a lit surface
        for (int spot = 0; spot < 12 && made == 0; spot++) {
            int x = 3000 + spot * 200, z = 3000;
            force(x >> 4, z >> 4);
            var origin = new BlockPos(x + 8, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + 8, z + 8), z + 8);
            for (int i = 0; i < 40 && made == 0; i++, tries++) made += LegacySpawner.attempt(level, origin, mine, 2, 4);
            if (made > 0 && NeoForgeWorldAccess.LAST_SPAWNED != null && NeoForgeWorldAccess.LAST_SPAWNED.legacy() != null) { // the entity list lags a tick: the last one spawned
                String t = String.valueOf(call(NeoForgeWorldAccess.LAST_SPAWNED.legacy(), "getChickenTypeInternal"));
                kinds.add(t);
                if (!t.isEmpty() && !t.equals("null")) typed++;
            }
        }
        RESULT.put("naturalSpawns", "Chickens' addSpawn entry names " + mine.get(0).biomes().size() + " biomes (" + usable + " modern): " + made + " chickens spawned in " + tries + " attempts, " + "; the last one has chicken type " + kinds);
        if (made == 0) return "the spawner placed no chicken";
        return typed > 0 ? null : "natural chickens spawned without a type (onInitialSpawn not called?)";
    }

    private static String saveReload() throws Throwable {
        BlockPos a = arena(2700, 2600);
        var c = spawn("GoldChicken", a);
        if (c == null) return "no chicken to save";
        call(c, "setStatsAnalyzed", true); call(c, "setGain", 4); call(c, "setGrowth", 7); call(c, "setStrength", 9);
        var m = (net.minecraft.world.entity.Entity) c.legacyBridgeModern;
        var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
        m.saveWithoutId(out);
        var tag = out.buildResult();
        var copy = net.minecraft.world.entity.EntityType.create(m.getType(), net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), tag), level, net.minecraft.world.entity.EntitySpawnReason.LOAD).orElse(null);
        if (!(copy instanceof LegacyBridgeEntity b) || b.legacy() == null) return "the chicken did not load back: " + tag;
        var l = b.legacy();
        String got = call(l, "getChickenTypeInternal") + " gain " + call(l, "getGain") + " growth " + call(l, "getGrowth") + " strength " + call(l, "getStrength") + " analysed " + call(l, "getStatsAnalyzed");
        RESULT.put("chickenSaveReload", "gold chicken gain 4 growth 7 strength 9 analysed, saved and loaded in a new entity: " + got);
        if (!got.equals(regName(chickenType("GoldChicken")) + " gain 4 growth 7 strength 9 analysed true")) return "type or stats lost: " + got;

        // a chicken item: Roost's NBT stats ride the modern CUSTOM_DATA and come back through the stack codec (what a chest or inventory save does)
        var stack = chickenItem("IronChicken");
        stack.func_77978_p().func_74768_a("Gain", 3); stack.func_77978_p().func_74768_a("Growth", 4); stack.func_77978_p().func_74768_a("Strength", 5);
        var ops = level.registryAccess().createSerializationContext(net.minecraft.nbt.NbtOps.INSTANCE);
        var enc = net.minecraft.world.item.ItemStack.CODEC.encodeStart(ops, LegacyStacks.toModern(stack)).getOrThrow();
        var back = LegacyStacks.toLegacy(net.minecraft.world.item.ItemStack.CODEC.parse(ops, enc).getOrThrow());
        String item = back.func_77973_b().getRegistryName() + " " + back.func_77978_p();
        RESULT.put("chickenItemSaveReload", "iron chicken item gain 3 growth 4 strength 5 through the stack codec: " + item);
        var bt = back.func_77978_p();
        if (bt == null || bt.func_74762_e("Gain") != 3 || bt.func_74762_e("Growth") != 4 || bt.func_74762_e("Strength") != 5) return "chicken item stats lost: " + item;

        // a Roost holding that chicken: block entity saved, the block replaced by a fresh entity loaded from the data
        BlockPos rp = a.offset(3, 0, 0);
        var r = place("roost", rp);
        if (r == null || !(boolean) call(r, "putChickenIn", stack)) return "the roost took no chicken";
        var be = level.getBlockEntity(rp);
        var rtag = save(be);
        level.removeBlock(rp, false);
        var fresh = net.minecraft.world.level.block.entity.BlockEntity.loadStatic(rp, be.getBlockState(), rtag, level.registryAccess());
        level.setBlock(rp, be.getBlockState(), 2);
        level.removeBlockEntity(rp);
        level.setBlockEntity(fresh);
        if (((LegacyBridgeBlockEntity) fresh).legacy() == null) fresh.onLoad();
        var te = ((LegacyBridgeBlockEntity) fresh).legacy();
        if (te == null) return "the roost did not come back from its data";
        var held = ((legacybridge.v1122.net.minecraft.inventory.IInventory) te).func_70301_a(0);
        String roostGot = held == null || held.func_190926_b() ? "empty" : held.func_77973_b().getRegistryName() + " " + held.func_77978_p();
        RESULT.put("roostSaveReload", "roost with an iron chicken 3/4/5, block entity saved to data and loaded as a new one: slot 0 " + roostGot);
        var ht = held == null ? null : held.func_77978_p();
        return ht != null && ht.func_74762_e("Gain") == 3 && ht.func_74762_e("Growth") == 4 && ht.func_74762_e("Strength") == 5 && roostGot.contains("roost:chicken") ? null : "the roost lost its chicken or its stats: " + roostGot;
    }

    static void finish() {
        if (level == null) { RESULT.putIfAbsent("status", "ok"); return; }
        step("chickens", () -> {
            int bridged = 0, ticked = 0;
            StringBuilder s = new StringBuilder();
            for (var c : chickens) {
                if (bridged(c)) bridged++;
                if (c.field_70173_aa > 5) ticked++; else RESULT.put("chickenNotTicking", c.getClass().getSimpleName() + " age " + c.field_70173_aa + " health " + ((legacybridge.v1122.net.minecraft.entity.EntityLivingBase) c).func_110143_aJ());
                s.append(call(c, "getTier")).append(' ');
            }
            RESULT.put("chickens", chickens.size() + " chickens (" + String.join(",", NAMES) + "): bridged " + bridged + ", ticked " + ticked + ", tiers " + s);
            return bridged == chickens.size() && ticked == chickens.size() ? null : "a chicken was not bridged or did not tick";
        });
        step("wander", () -> {
            int n = 0; double max = 0;
            for (int i = 0; i < chickens.size(); i++) { double d = moved(chickens.get(i), starts.get(i)); if (d >= 1.0) n++; max = Math.max(max, d); }
            RESULT.put("wander", String.format("%d of %d chickens moved 1+ blocks from their spawn in the run (furthest %.2f)", n, chickens.size(), max));
            return n > 0 ? null : "no chicken wandered"; // tolerant: each one starts a wander about once per 18 s
        });
        step("panic", () -> {
            if (panicker == null) return "no panic chicken";
            RESULT.put("panic", panicSeen == null ? "not measured" : panicSeen);
            return panicMoved >= 2.0 ? null : "the hit chicken did not run within 40 ticks"; // no knockback here (the hit goes straight to the 1.12 code); panic at 1.4x speed walks several blocks
        });
        step("breed", () -> {
            int adults = 0, babies = 0;
            for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(breedPos).inflate(10, 6, 10)))
                if (e instanceof LegacyBridgeEntity b && b.legacy() instanceof legacybridge.v1122.net.minecraft.entity.EntityAgeable ag) { if (ag.func_70631_g_()) babies++; else adults++; }
            RESULT.put("breed", "two white chickens in love mode: " + adults + " adults, " + babies + " babies nearby");
            if (BuiltInRegistries.ITEM.getOptional(id("hatchery", "hatcheryegg")).isPresent()) { // Hatchery makes every chicken drop its egg instead of a chick
                long eggs = level.getEntitiesOfClass(ItemEntity.class, new AABB(breedPos).inflate(10, 6, 10), e -> BuiltInRegistries.ITEM.getKey(e.getItem().getItem()).getNamespace().equals("hatchery")).size();
                RESULT.put("breed", RESULT.get("breed") + ", " + eggs + " Hatchery eggs");
                return eggs > 0 && babies == 0 ? null : "with Hatchery the chickens in love should drop its egg and no baby";
            }
            return babies > 0 ? null : "the chickens in love made no baby";
        });
        if (catcher != null) step("catcher", () -> {
            collectAndPlace();
            int gone = 0;
            for (var c : caught) if (!bridged(c)) gone++;
            var inv = new java.util.ArrayList<String>();
            int slots = 0, total = 0, ironA = 0;
            for (var st : catcher.getInventory()) if (BuiltInRegistries.ITEM.getKey(st.getItem()).equals(chickenId)) {
                slots++; total += st.getCount();
                var l = LegacyStacks.toLegacy(st);
                inv.add(st.getCount() + "x " + (l == null ? "?" : l.func_77978_p()));
                if (st.getCount() == 2) ironA++; // the 3/4/5 iron stack was taken for placing: 1 left
            }
            RESULT.put("catcher", "used on 4 chickens (" + catcherLog + "): gone " + gone + "/" + caught.size() + ", inventory " + slots + " stacks " + inv);
            if (gone != caught.size()) return "a caught chicken entity is still there";
            // after placing one: iron A 1, gold 1, iron B 1 = 3 stacks of 1, none merged across types or stats
            if (slots != 3 || total != 3) return "caught items did not stay apart by type and stats (expected 3 stacks, 3 items after placing one)";
            return null;
        });
        if (catcher != null) step("catcherStack", () -> {
            RESULT.put("catcherStack", "Roost ItemChicken max stack 16, stats (Gain/Growth/Strength) in NBT; two iron 3/4/5 caught -> 2 in one stack (placed one: " + placeResult + ")");
            return placeResult != null && placeResult.contains("stack 2 -> 1") ? null : "the two same-stat chickens did not stack in the inventory";
        });
        if (catcher != null) step("chickenPlace", () -> {
            RESULT.put("chickenPlace", placeResult);
            return placeResult != null && placeResult.contains("stack 2 -> 1") && placeResult.contains("entity " + regName(chickenType("IronChicken")) + " gain 3 growth 4 strength 5") ? null : "placing a chicken item did not make that chicken with its stats and use one item";
        });
        step("naturalSpawns", LegacySmokeChickens::naturalSpawns);
        step("henhouse", () -> {
            var slots = field(henhouse, "slots");
            int hay = ((legacybridge.v1122.net.minecraft.item.ItemStack) call(slots, "getStackInSlot", 0)).func_190916_E(), items = 0, floor = 0;
            for (int i = 2; i < (int) call(slots, "getSlots"); i++) { var st = (legacybridge.v1122.net.minecraft.item.ItemStack) call(slots, "getStackInSlot", i); if (!st.func_190926_b() && LegacyStacks.toModern(st).getItem() == layItem) items += st.func_190916_E(); }
            var floorWhat = new StringBuilder();
            for (var e : level.getEntitiesOfClass(ItemEntity.class, new AABB(henPos).inflate(8, 4, 8))) { if (e.getItem().getItem() == layItem) floor += e.getItem().getCount(); floorWhat.append(e.getItem()).append(' '); }
            // the static lookup 1.12.2 chickens use: house found in range of a point, item taken, remainder returned
            var w = LegacyWorlds.get(level);
            var rest = (legacybridge.v1122.net.minecraft.item.ItemStack) call(cls("com.setycz.chickens.block.TileEntityHenhouse"), "pushItemStack", new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151042_j, 3), w, new legacybridge.v1122.net.minecraft.util.math.Vec3d(henPos.getX() + 3.5, henPos.getY(), henPos.getZ() + 3.5));
            RESULT.put("henhouse", "iron chicken 3 blocks from a henhouse with 8 hay: " + items + " items inside, " + floor + " on the floor, hay " + hay + " (8 at start), floor: " + floorWhat + ", direct push of 3 ingots left " + (rest == null ? "null" : rest.func_190916_E()));
            if (rest == null || rest.func_190916_E() != 0) return "the henhouse did not take a pushed item (static lookup of houses in range)";
            if (items < 1) return "the chicken's egg did not go into the henhouse";
            if (floor > 0) return "the chicken dropped its item on the floor although a henhouse was in range";
            return hay < 8 ? null : "the henhouse used no hay";
        });
        step("henhouseHayDirt", () -> { // 1.12.2: one hay bale = 100 items, a used-up bale leaves 1 dirt; no hay or a full house takes nothing
            var slots = field(henhouse, "slots");
            var w = LegacyWorlds.get(level);
            var at = new legacybridge.v1122.net.minecraft.util.math.Vec3d(henPos.getX() + 3.5, henPos.getY(), henPos.getZ() + 3.5);
            var hayItem = legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150407_cf);
            int n = (int) call(slots, "getSlots");
            java.util.function.IntFunction<Integer> push = count -> {
                try { return ((legacybridge.v1122.net.minecraft.item.ItemStack) call(cls("com.setycz.chickens.block.TileEntityHenhouse"), "pushItemStack", new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151042_j, count), w, at)).func_190916_E(); }
                catch (Throwable t) { throw new RuntimeException(t); }
            };
            java.util.function.IntFunction<String> slot = i -> {
                try { var st = (legacybridge.v1122.net.minecraft.item.ItemStack) call(slots, "getStackInSlot", i); return st.func_190926_b() ? "empty" : LegacyStacks.toModern(st).getItem() + "x" + st.func_190916_E(); }
                catch (Throwable t) { throw new RuntimeException(t); }
            };
            for (int i = 0; i < n; i++) call(slots, "setStackInSlot", i, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
            call(slots, "setStackInSlot", 0, new legacybridge.v1122.net.minecraft.item.ItemStack(hayItem, 1));
            setInt(henhouse, "energy", 0);
            int left100 = push.apply(64) + push.apply(36);
            String hay = slot.apply(0), dirt = slot.apply(1);
            int leftNoHay = push.apply(3);
            call(slots, "setStackInSlot", 0, new legacybridge.v1122.net.minecraft.item.ItemStack(hayItem, 8));
            for (int i = 2; i < n; i++) call(slots, "setStackInSlot", i, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151042_j, 64));
            int leftFull = push.apply(3);
            RESULT.put("henhouseHayDirt", "1 hay, 100 ingots pushed: left " + left100 + ", hay slot " + hay + ", dirt slot " + dirt + "; no hay, 3 pushed: left " + leftNoHay + "; full house, 3 pushed: left " + leftFull);
            if (left100 != 0) return "one hay bale did not take 100 items";
            if (!hay.equals("empty") || !dirt.contains("dirt") || !dirt.endsWith("x1")) return "the used-up hay bale did not turn into 1 dirt";
            if (leftNoHay != 3) return "the henhouse took items with no hay";
            return leftFull == 3 ? null : "a full henhouse took items";
        });
        step("smartChicken", () -> { // a book clicked on a vanilla chicken makes the mod's smart chicken of it
            BlockPos at = arena(2660, 2600);
            var hen = net.minecraft.world.entity.EntityTypes.CHICKEN.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
            hen.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0F, 0F);
            level.addFreshEntity(hen);
            var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
            fake.getInventory().clearContent();
            fake.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 2.5, 180F, 0F);
            fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BOOK));
            NeoForgeWorldAccess.LAST_SPAWNED = null;
            fake.interactOn(hen, net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO);
            fake.getInventory().clearContent();
            LegacyMobView.commit(hen);
            var smart = NeoForgeWorldAccess.LAST_SPAWNED instanceof LegacyBridgeEntity b ? String.valueOf(call(b.legacy(), "getChickenTypeInternal")) : "nothing";
            RESULT.put("smartChicken", "book on a chicken: became " + smart + ", the old one gone " + hen.isRemoved());
            return smart.contains("smart") && hen.isRemoved() ? null : "no smart chicken";
        });
        step("windows", LegacySmokeChickens::windows);
        step("dataSync", () -> { // the client copy of a chicken gets its type from the server's snapshot (it drew every chicken as the default type before)
            var src = chickens.get(1); // an iron chicken
            var copy = (legacybridge.v1122.net.minecraft.entity.EntityLivingBase) cls("com.setycz.chickens.entity.EntityChickensChicken").getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(LegacyWorlds.get(level));
            String before = String.valueOf(call(copy, "getChickenTypeInternal"));
            copy.func_184212_Q().legacyBridgeApply(src.func_184212_Q().legacyBridgeSnapshot());
            String after = String.valueOf(call(copy, "getChickenTypeInternal")), want = String.valueOf(call(src, "getChickenTypeInternal"));
            RESULT.put("dataSync", "a new chicken has type " + before + "; after the iron chicken's snapshot " + after + " (want " + want + ")");
            return after.equals(want) && !before.equals(want) ? null : "the data snapshot did not carry the chicken type";
        });
        step("eggs", () -> {
            StringBuilder sb = new StringBuilder();
            String bad = null;
            var seen = new java.util.ArrayList<String>();
            for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(eggPos).inflate(6, 4, 6)))
                if (e instanceof LegacyBridgeEntity b && b.legacy().getClass().getName().endsWith("EntityChickensChicken")) seen.add(String.valueOf(call(b.legacy(), "getChickenTypeInternal")));
            var wanted = new java.util.ArrayList<String>();
            for (var e : eggs) { sb.append(e[0]).append(" -> wants ").append(e[1]).append("; "); wanted.add((String) e[1]); }
            for (var w : wanted) if (!seen.contains(w)) bad = (bad == null ? "" : bad + ", ") + w + " missing";
            for (var w : wanted.subList(0, 2)) { int n = java.util.Collections.frequency(seen, w); if (n > 0 && n != EGGS) bad = (bad == null ? "" : bad + ", ") + n + " of " + EGGS + " " + w; }
            for (var t : seen) if (!wanted.contains(t)) bad = (bad == null ? "" : bad + ", ") + t + " is the wrong type";
            var all = new java.util.ArrayList<String>();
            for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(eggPos).inflate(6, 4, 6))) if (!(e instanceof net.minecraft.world.entity.player.Player)) all.add(e.getClass().getSimpleName() + (e instanceof LegacyBridgeEntity b ? "/" + b.legacy().getClass().getSimpleName() : ""));
            RESULT.put("eggs", sb + "chickens hatched " + seen + "; entities in range " + all.size());
            if (LegacyBridgeEntity.FAILED.stream().anyMatch(f -> f.endsWith("EntityColoredEgg:tick"))) return "a thrown egg crashed (it hit an animal: DamageSource.causeThrownDamage was null)";
            return bad == null ? null : "an egg made no chicken of its type: " + bad;
        });
        step("eggDispensers", () -> {
            var front = level.getBlockState(eggPos.offset(3, 1, 12).east());
            String disp = String.valueOf(LegacyDispense.DISPENSED);
            BlockPos d = eggPos.offset(3, 1, 12);
            var around = new StringBuilder();
            for (var dir : net.minecraft.core.Direction.values()) { var st = level.getBlockState(d.relative(dir)); if (!st.isAir()) around.append(dir).append('=').append(BuiltInRegistries.BLOCK.getKey(st.getBlock())).append(' '); }
            for (var e : level.getEntitiesOfClass(ItemEntity.class, new AABB(d).inflate(4))) around.append("item ").append(e.getItem()).append(' ');
            var ls = LegacyWorlds.get(level).func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(d.getX(), d.getY(), d.getZ()));
            RESULT.put("eggDispensers", "dispensed " + disp + "; in front of the liquid egg's dispenser: " + front + "; around: " + around + "; legacy state " + ls + " props " + ls.func_177227_a());
            if (!disp.contains("chickens:colored_egg 1->0")) return "the dispenser did not throw the coloured egg";
            if (!disp.contains("chickens:liquid_egg 1->")) return "the dispenser did not use the liquid egg";
            return front.getFluidState().is(net.minecraft.tags.FluidTags.WATER) ? null : "the liquid egg's dispenser placed no water";
        });
        if (roostCl != null) step("saveReload", LegacySmokeChickens::saveReload);
        step("laying", () -> {
            int n = 0;
            for (var e : level.getEntitiesOfClass(ItemEntity.class, new AABB(layPos).inflate(6, 4, 6))) if (e.getItem().getItem() == layItem) n += e.getItem().getCount();
            RESULT.put("laying", "iron chicken egg timer set to 5: " + n + " " + BuiltInRegistries.ITEM.getKey(layItem) + " on the floor, timer now " + (layer == null ? "?" : layer.getClass().getSimpleName() + " " + layer.field_70173_aa + " ticks"));
            return n > 0 ? null : "the chicken did not lay its item";
        });
        if (roost != null) {
            step("collectorDirect", () -> {
                var rp = new legacybridge.v1122.net.minecraft.util.math.BlockPos(roostPos.getX(), roostPos.getY(), roostPos.getZ());
                call(collector, "gatherItemAtPos", rp);
                var col = (legacybridge.v1122.net.minecraft.inventory.IInventory) collector;
                int n = 0; for (int i = 0; i < col.func_70302_i_(); i++) { var st = col.func_70301_a(i); if (st != null && !st.func_190926_b()) n += st.func_190916_E(); }
                RESULT.put("collectorDirect", "gatherItemAtPos on the roost: " + n + " items in the collector, slots of the roost for no side " + java.util.Arrays.toString((int[]) call(roost, "func_180463_a", (Object) null)));
                return null;
            });
            step("roost", () -> {
                var inv = (legacybridge.v1122.net.minecraft.inventory.IInventory) roost;
                var col = (legacybridge.v1122.net.minecraft.inventory.IInventory) collector;
                int inRoost = 0, inCollector = 0;
                for (int i = 0; i < inv.func_70302_i_(); i++) { var st = inv.func_70301_a(i); if (st != null && !st.func_190926_b() && LegacyStacks.toModern(st).getItem() == layItem) inRoost += st.func_190916_E(); }
                for (int i = 0; i < col.func_70302_i_(); i++) { var st = col.func_70301_a(i); if (st != null && !st.func_190926_b() && LegacyStacks.toModern(st).getItem() == layItem) inCollector += st.func_190916_E(); }
                StringBuilder cc = new StringBuilder();
                for (int i = 0; i < col.func_70302_i_(); i++) { var st = col.func_70301_a(i); if (st != null && !st.func_190926_b()) cc.append(st.func_190916_E()).append('x').append(st.func_77973_b().getRegistryName()).append(' '); }
                RESULT.put("collectorContents", cc.toString());
                RESULT.put("roost", "iron chicken in a roost: " + inRoost + " iron in the roost, " + inCollector + " pulled into the collector, progress " + call(roost, "getProgress") + ", seed slots " + inv.func_70302_i_());
                return inRoost + inCollector > 0 ? null : "the roost made nothing";
            });
            step("collector", () -> !RESULT.getOrDefault("collectorContents", "").contains("iron_ingot") ? "the collector pulled no iron ingot out of the roost" : null);
            step("breeder", () -> {
                var b = (legacybridge.v1122.net.minecraft.inventory.IInventory) breeder;
                int kids = count(b, "roost:chicken");
                RESULT.put("breeder", "two white chickens + seeds: " + kids + " roost:chicken items in the breeder (2 are the parents)");
                return kids > 2 ? null : "the breeder made no chicken";
            });
        }
        if (hopperLink != null) {
            step("emcHopper", () -> {
                long emc = ownerEmc(hopperOwner);
                RESULT.put("emcHopper", "roost -> vanilla hopper -> EMC link: owner EMC " + emc + " (256 per iron ingot)");
                return emc >= 256 ? null : "the owner got no EMC through a vanilla hopper";
            });
            step("emcBuildCraftPipes", () -> {
                long emc = ownerEmc(bcOwner);
                RESULT.put("emcBuildCraftPipes", "roost -> BuildCraft wooden pipe + engine -> stone pipes -> EMC link: pipes placed " + bcPipes + ", owner EMC " + emc);
                return emc >= 256 ? null : "the owner got no EMC through BuildCraft pipes";
            });
        }
        RESULT.put("mobsRemoved", String.valueOf(LegacySmokeStrays.clear(level, FORCED))); // the world is kept between runs
        for (long[] c : FORCED) level.setChunkForced((int) c[0], (int) c[1], false);
        RESULT.put("status", failed == null ? "ok" : failed + " failed");
    }

    // ---- multiplayer test (LegacyMultiplayerTest): a real client right-clicks a chicken with the catcher and the analyzer, and works a Roost window
    private static Object mpRoost;
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase mpChicken;

    static void mpScene(net.minecraft.server.level.ServerPlayer sp, BlockPos roostAt) throws Throwable {
        level = sp.level();
        cl = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(id("chickens", "spawn_egg"))).legacy().getClass().getClassLoader();
        roostCl = ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("roost", "roost"))).legacy().getClass().getClassLoader();
        mpRoost = place("roost", roostAt);
    }

    /** A fresh iron chicken (stats not analysed) with the item in the player's hand; null if it did not spawn. */
    static String mpChicken(net.minecraft.server.level.ServerPlayer sp, BlockPos at, String item) throws Throwable {
        mpChicken = spawn("IronChicken", at);
        if (mpChicken == null) return "no chicken";
        call(mpChicken, "setStatsAnalyzed", false);
        sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, item.equals("catcher") ? new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(id("roost", "catcher"))) : LegacyStacks.toModern(legacyStack(item, 1, 0)));
        return null;
    }

    static boolean mpChickenGone() { return !bridged(mpChicken); }
    static boolean mpChickenAnalysed() throws Throwable { return (Boolean) call(mpChicken, "getStatsAnalyzed"); }

    /** The catcher drops the chicken item on the ground by the chicken (1.12 entityDropItem): the player walks over it, so it is picked up the vanilla way. */
    static void mpPickUp(net.minecraft.server.level.ServerPlayer sp, BlockPos at) {
        for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(at).inflate(4))) { it.setNoPickUpDelay(); it.playerTouch(sp); }
    }

    static int mpCount(net.minecraft.server.level.ServerPlayer sp, String ns, String path) {
        int n = 0;
        for (var st : sp.getInventory()) if (BuiltInRegistries.ITEM.getKey(st.getItem()).equals(id(ns, path))) n += st.getCount();
        return n;
    }

    /** Seeds for the player to put in the window; the roost's drop made due (as the smoke does) once the chicken is in. */
    static void mpSeeds(net.minecraft.server.level.ServerPlayer sp) {
        sp.getInventory().add(LegacyStacks.toModern(new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151014_N, 16)));
    }
    private static final legacybridge.v1122.net.minecraft.entity.EntityLivingBase[] mpParents = new legacybridge.v1122.net.minecraft.entity.EntityLivingBase[2];
    private static BlockPos mpBreedAt;

    /** Two adult white chickens at a and b, and 2 wheat seeds alone in the player's hand (breeding by hand). */
    static String mpBreedSpawn(net.minecraft.server.level.ServerPlayer sp, BlockPos a, BlockPos b) throws Throwable {
        mpParents[0] = spawn("WhiteChicken", a); mpParents[1] = spawn("WhiteChicken", b);
        if (mpParents[0] == null || mpParents[1] == null) return "a parent did not spawn";
        sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, LegacyStacks.toModern(new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151014_N, 2)));
        mpBreedAt = a;
        return null;
    }
    /** Why a mob may be out of the state a check wants. */
    static String state(legacybridge.v1122.net.minecraft.entity.EntityLivingBase e) {
        return "health " + e.func_110143_aJ() + ", at " + e.field_70165_t + " " + e.field_70163_u + " " + e.field_70161_v;
    }
    static String mpBreedInLove(net.minecraft.server.level.ServerPlayer sp) {
        return "seeds used " + (2 - sp.getMainHandItem().getCount()) + ", in love " + ((legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal) mpParents[0]).func_70880_s() + "/" + ((legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal) mpParents[1]).func_70880_s();
    }
    /** Hits a parent: its client copy must show it (entity state 2). */
    static String mpHurtParent() { return "hurt " + mpParents[0].func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.field_76377_j, 0.5F); }
    /** "type gain/growth/strength" of a baby chicken near the parents, or "none". Hatchery makes a pair lay an egg with the baby inside instead (its "Breeding gives Eggs"): "egg " and that baby. */
    static String mpBreedBaby(net.minecraft.server.level.ServerPlayer sp) throws Throwable {
        var egg = net.minecraft.core.registries.BuiltInRegistries.ITEM.getOptional(net.minecraft.resources.Identifier.fromNamespaceAndPath("hatchery", "hatcheryegg"));
        if (egg.isPresent()) {
            var found = new java.util.ArrayList<net.minecraft.world.item.ItemStack>(sp.getInventory().getNonEquipmentItems()); // the player may have picked it up
            for (var e : level.getEntitiesOfClass(ItemEntity.class, new AABB(mpBreedAt).inflate(12, 6, 12))) found.add(e.getItem());
            for (var st : found) if (st.is(egg.get())) return "egg " + LegacyStacks.toLegacy(st).func_77978_p().func_74775_l("storedEntity");
            return "none; " + parents();
        }
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(mpBreedAt).inflate(12, 6, 12)))
            if (e instanceof LegacyBridgeEntity b && b.legacy() instanceof legacybridge.v1122.net.minecraft.entity.EntityAgeable ag && ag.func_70631_g_() && ag != mpParents[0] && ag != mpParents[1])
                return call(ag, "getChickenTypeInternal") + " " + call(ag, "getGain") + "/" + call(ag, "getGrowth") + "/" + call(ag, "getStrength");
        return "none; " + parents();
    }
    /** An age above 0: they had their baby (and it went somewhere); no age and no love: something hit them. */
    private static String parents() {
        var out = new StringBuilder();
        for (var p : mpParents) { var a = (legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal) p; out.append("age ").append(a.func_70874_b()).append(", in love ").append(a.func_70880_s()).append(", ").append(state(a)).append("; "); }
        return out.toString();
    }
    /** The roost's timer set halfway (server progress 500 of 1000), so the client's progress bar has a value to receive before the drop. */
    static String mpRoostHalfway() throws Throwable {
        int due = (Integer) field(mpRoost, "timeUntilNextDrop");
        setInt(mpRoost, "timeElapsed", due / 2);
        return "due " + due;
    }
    static String mpRoostState(boolean makeDue) throws Throwable {
        if (makeDue) { setInt(mpRoost, "timeUntilNextDrop", 5); setInt(mpRoost, "timeElapsed", 0); }
        var inv = (legacybridge.v1122.net.minecraft.inventory.IInventory) mpRoost;
        var sb = new StringBuilder();
        for (int i = 0; i < inv.func_70302_i_(); i++) { var st = inv.func_70301_a(i); if (st != null && !st.func_190926_b()) sb.append(i).append('=').append(st.func_77973_b().getRegistryName()).append('x').append(st.func_190916_E()).append(' '); }
        return sb.toString();
    }

    // ---- showcase (-PshowcaseChickens=true): a row of chickens by type, then Roost's blocks with a chicken inside, and each window on the real client
    private static BlockPos showAt;
    private static final BlockPos[] SHOW = new BlockPos[4]; // roost, breeder, collector, henhouse

    static void showcaseScene(net.minecraft.server.level.ServerPlayer sp) {
        try {
            level = sp.level() instanceof ServerLevel l ? l : null;
            cl = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(id("chickens", "spawn_egg"))).legacy().getClass().getClassLoader();
            roostCl = ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("roost", "roost"))).legacy().getClass().getClassLoader();
            showAt = (LegacyShowcase.center() != null ? LegacyShowcase.center() : sp.blockPosition()).offset(-30, 0, -30).atY(200); // in the open: beside the ring it can be inside a hill
            for (var old : level.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(showAt).inflate(16))) old.discard();
            for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 4; dz++) level.setBlock(showAt.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
            String[] names = {"WhiteChicken", "BlackChicken", "IronChicken", "GoldChicken", "RedstoneChicken", "DiamondChicken", "LapisChicken", "CoalChicken", "LavaChicken"};
            for (int i = 0; i < names.length; i++) {
                var c = spawn(names[i], showAt.offset(i - 4, 0, 0));
                LegacyBridgeMod.LOG.info("showcase: {} spawned: {}", names[i], c != null);
            }
            String[] blocks = {"roost", "breeder", "collector"};
            for (int i = 0; i < 3; i++) SHOW[i] = showAt.offset(-4 + i * 2, 0, -5);
            var seeds = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151014_N, 32);
            roostPos = SHOW[0];
            Object r = place("roost", SHOW[0]), b = place("breeder", SHOW[1]);
            LegacyBridgeMod.LOG.info("showcase: roost tile {} breeder tile {} at {} state {}", r, b, SHOW[0], level.getBlockState(SHOW[0]));
            place("collector", SHOW[2]);
            call(r, "putChickenIn", chickenItem("IronChicken"));
            var bi = (legacybridge.v1122.net.minecraft.inventory.IInventory) b;
            bi.func_70299_a(0, chickenItem("WhiteChicken")); bi.func_70299_a(1, chickenItem("BlackChicken")); bi.func_70299_a(2, seeds);
            SHOW[3] = showAt.offset(2, 0, -5);
            var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("chickens", "henhouse"));
            var hen = LegacySmokeMachines.place(level, SHOW[3], item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), 0);
            var slots = field(hen, "slots");
            call(slots, "setStackInSlot", 0, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150407_cf), 20));
            call(slots, "setStackInSlot", 2, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151042_j, 12));
            sp.getAbilities().flying = true;
            sp.onUpdateAbilities();
            sp.connection.teleport(showAt.getX() + 0.5, showAt.getY() + 0.5, showAt.getZ() + 6.5, 180F, 12F);
        } catch (Throwable t) { LegacyBridgeMod.LOG.error("showcase: chickens scene failed", t); }
    }

    static void showcaseTurn(net.minecraft.server.level.ServerPlayer sp) { // close to the roost's front, looking slightly down at the chicken inside
        sp.connection.teleport(SHOW[0].getX() + 0.5, SHOW[0].getY() + 0.1, SHOW[0].getZ() + 2.2, 180F, 25F);
    }

    static void showcaseWindow(net.minecraft.server.level.ServerPlayer sp, int which) {
        try {
            LegacyMenus.closeLast(sp.getUUID());
            sp.closeContainer();
            sp.connection.teleport(SHOW[which].getX() + 0.5, SHOW[which].getY() + 2.2, SHOW[which].getZ() + 2.5, 180F, 35F);
            LegacyBridgeMod.LOG.info("showcase: window {} opened: {}", which, LegacyMenus.open(sp, SHOW[which], net.minecraft.core.Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(SHOW[which])));
        } catch (Throwable t) { LegacyBridgeMod.LOG.error("showcase: chickens window failed", t); }
    }
}
