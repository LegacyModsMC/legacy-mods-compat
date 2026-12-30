package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;

/**
 * Thaumcraft 6.1.BETA26 and Baubles 1.5.2 through their own code (docs/THAUMCRAFT-COMPLETION.md): its blocks and items are in the
 * registries, aspects are registered on vanilla items, a Thaumcraft ring and amulet equip into a fake player's Baubles inventory
 * (and are refused in the wrong slot), and Thaumcraft's world generator puts its ores into fresh chunks (read in finish(), after
 * the world generator's ticks) and its greatwood and silverwood tree generators grow trees. Skipped (ok) without Thaumcraft.
 */
final class LegacySmokeThaumcraft {
    private LegacySmokeThaumcraft() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static ServerLevel level;
    private static ClassLoader cl;
    private static String failed;

    private interface Check { String run() throws Throwable; }

    private static void step(String name, Check c) {
        try {
            String r = c.run();
            if (r != null) { RESULT.put(name + "Failed", r); if (failed == null) failed = name; }
        } catch (Throwable t) {
            Throwable c0 = t;
            while (c0.getCause() != null && (c0 instanceof java.lang.reflect.InvocationTargetException || c0 instanceof ExceptionInInitializerError)) c0 = c0.getCause();
            RESULT.put(name + "Error", c0.toString());
            LegacyBridgeMod.LOG.error("SMOKE thaumcraft: {} failed", name, c0);
            if (failed == null) failed = name;
        }
    }

    private static final java.util.List<long[]> FORCED = new java.util.ArrayList<>();

    /** Forces a chunk for this run only: forced chunks are saved with the world and would otherwise pile up (each run loads them all). */
    private static void force(int cx, int cz) { level.setChunkForced(cx, cz, true); FORCED.add(new long[]{cx, cz}); }

    private static Class<?> cls(String n) throws ClassNotFoundException { return Class.forName(n, true, cl); }

    static void run(ServerLevel l) {
        var table = BuiltInRegistries.BLOCK.getOptional(Identifier.fromNamespaceAndPath("thaumcraft", "arcane_workbench")).orElse(null);
        if (!(table instanceof LegacyBridgeBlock lb)) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: Thaumcraft not loaded"); return; }
        level = l;
        // chunks a former run forced here and never released (the world keeps them)
        for (long packed : level.getForceLoadedChunks().toLongArray()) {
            int x = net.minecraft.world.level.ChunkPos.getX(packed), z = net.minecraft.world.level.ChunkPos.getZ(packed);
            if ((x >= 68 && x <= 112 && z >= 68 && z <= 112) || (z >= 300 && z <= 330 && x >= 300 && x <= 340) || (x >= 560 && x <= 620 && z >= 555 && z <= 575)) level.setChunkForced(x, z, false);
        }
        cl = lb.legacy().getClass().getClassLoader();
        step("registries", LegacySmokeThaumcraft::registries);
        step("smelting", () -> { // Thaumcraft adds its ore smelting in init through GameRegistry.addSmelting(Block...) (any metadata)
            StringBuilder bad = new StringBuilder();
            for (String[] pair : new String[][]{{"ore_cinnabar", "quicksilver"}, {"ore_amber", "amber"}}) {
                var ore = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", pair[0])));
                var in = new net.minecraft.world.item.crafting.SingleRecipeInput(ore);
                var got = level.getServer().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.SMELTING, in, level)
                        .map(h -> BuiltInRegistries.ITEM.getKey(h.value().assemble(in).getItem()).getPath()).orElse("none");
                if (!got.equals(pair[1])) bad.append(pair[0]).append(" smelts to ").append(got).append("; ");
            }
            RESULT.put("smelting", bad.length() == 0 ? "cinnabar ore -> quicksilver, amber ore -> amber" : bad.toString());
            return bad.length() == 0 ? null : bad.toString();
        });
        step("aspects", LegacySmokeThaumcraft::aspects);
        step("baubles", LegacySmokeThaumcraft::baubles);
        step("undyingCharm", LegacySmokeThaumcraft::undyingCharm);
        step("travellerStats", LegacySmokeThaumcraft::travellerStats);
        step("trees", LegacySmokeThaumcraft::trees);
        step("research", LegacySmokeThaumcraft::research);
        step("crucibleRecipe", LegacySmokeThaumcraft::crucibleRecipe);
        step("arcaneSetup", () -> { // the aura of a chunk is made by the world generator, which runs over the following ticks; the crafting is checked in finish()
            benchTile = placeBlock("arcane_workbench", 1700, 1700);
            benchPos = lastPos;
            for (int dx = 0; dx <= 1; dx++) for (int dz = 0; dz <= 1; dz++) force((benchPos.getX() >> 4) + dx, (benchPos.getZ() >> 4) + dz);
            return benchTile == null ? "no arcane workbench tile entity" : null;
        });
        step("researchTable", LegacySmokeThaumcraft::researchTable);
        step("thaumometer", LegacySmokeThaumcraft::thaumometer);
        step("naturalTrees", LegacySmokeThaumcraft::naturalTrees);
        step("magicalForest", LegacySmokeThaumcraft::magicalForest);
        step("mobSetup", LegacySmokeThaumcraft::mobSetup);
        step("aiSetup", LegacySmokeThaumcraft::aiSetup);
        step("golemSetup", LegacySmokeThaumcraft::golemSetup);
        step("taintSetup", LegacySmokeThaumcraft::taintSetup);
        step("wandSetup", LegacySmokeThaumcraft::wandSetup);
        step("pathSetup", LegacySmokeThaumcraft::pathSetup);
        step("clickSetup", LegacySmokeThaumcraft::clickSetup);
        step("taintMobSetup", LegacySmokeThaumcraft::taintMobSetup);
        step("focalManipulator", LegacySmokeThaumcraft::focalManipulator);
        step("spa", LegacySmokeThaumcraft::spa);
        step("mobAttacks", LegacySmokeThaumcraft::mobAttacks);
        step("zombies", LegacySmokeThaumcraft::zombies);
        step("silverwoodSoil", LegacySmokeThaumcraft::silverwoodSoil);
    }

    // ---- 16. the focal manipulator: startCraft takes the player's levels and crystals, and refuses (taking nothing) without the levels
    private static String focalManipulator() throws Throwable {
        Object te = placeBlock("wand_workbench", 1724, 1700);
        if (te == null) return "no focal manipulator tile entity";
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e07"), "[LegacyBridgeFocal]"));
        fake.setExperienceLevels(10);
        var p = LegacyMenus.player(fake);
        call(te, "func_70299_a", 0, stackOf("focus_1"));
        var data = new java.util.HashMap<Integer, Object>();
        var needed = new java.util.HashMap<Object, Integer>();
        for (String n : new String[]{"FocusMediumRoot", "casters.foci.FocusMediumTouch", "casters.foci.FocusEffectFire"}) {
            Object node = cls(n.contains(".") ? "thaumcraft.common.items." + n : "thaumcraft.api.casters." + n).getConstructor().newInstance();
            learn(p, (String) call(node, "getResearch"));
            Object element = cls("thaumcraft.common.tiles.crafting.FocusElementNode").getConstructor().newInstance();
            element.getClass().getField("node").set(element, node);
            data.put(data.size(), element);
            Object aspect = call(node, "getAspect");
            if (aspect != null) needed.merge(aspect, 1, Integer::sum);
        }
        te.getClass().getField("data").set(te, data);
        var crystals = new java.util.ArrayList<legacybridge.v1122.net.minecraft.item.ItemStack>();
        for (var need : needed.entrySet()) {
            var crystal = (legacybridge.v1122.net.minecraft.item.ItemStack) call(cls("thaumcraft.api.ThaumcraftApiHelper"), "makeCrystal", need.getKey(), need.getValue());
            crystals.add(crystal.func_77946_l());
            p.field_71071_by.field_70462_a.set(8 + crystals.size(), crystal); // not the held slot: player() copies the real hand over it
        }
        fake.setExperienceLevels(0);
        LegacyMenus.player(fake);
        boolean poor = (boolean) call(te, "startCraft", 0, p);
        float poorVis = te.getClass().getField("vis").getFloat(te);
        int kept = carried(p, crystals);
        fake.setExperienceLevels(10);
        LegacyMenus.player(fake);
        boolean rich = (boolean) call(te, "startCraft", 0, p);
        int cost = te.getClass().getField("xpCost").getInt(te);
        float vis = te.getClass().getField("vis").getFloat(te);
        int left = carried(p, crystals);
        level.setBlock(lastPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        RESULT.put("focalManipulator", "with 0 levels started " + poor + " (crystals kept " + kept + " of " + crystals.size() + "); with 10 levels started " + rich + ", levels now " + fake.experienceLevel + " (cost " + cost + "), vis to draw " + vis + ", crystal kinds still carried " + left);
        if (poor || poorVis != 0 || kept != crystals.size() || crystals.isEmpty()) return "0 levels was not refused cleanly: " + RESULT.get("focalManipulator");
        return rich && cost > 0 && fake.experienceLevel == 10 - cost && vis > 0 && left == 0 ? null : "crafting did not start and take the levels: " + RESULT.get("focalManipulator");
    }

    private static int carried(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p, java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> crystals) throws Throwable {
        int n = 0;
        for (var c : crystals) if ((boolean) call(cls("thaumcraft.common.lib.utils.InventoryUtils"), "isPlayerCarryingAmount", p, c, false)) n++;
        return n;
    }

    // ---- 17. the arcane spa ticks with an empty tank (null tank info once stopped it) and, filled with water, pours it out
    private static String spa() throws Throwable {
        Object te = placeBlock("spa", 1732, 1700);
        if (te == null) return "no spa tile entity";
        BlockPos pos = lastPos;
        for (var p : BlockPos.betweenClosed(pos.offset(-2, -1, -2), pos.offset(2, -1, 2))) level.setBlock(p, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
        for (var p : BlockPos.betweenClosed(pos.offset(-2, 1, -2), pos.offset(2, 2, 2))) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        for (int i = 0; i < 81; i++) call(te, "func_73660_a"); // it acts every 40th tick; mix (bath salts) is on at first
        call(te, "toggleMix");
        for (int i = 0; i < 81; i++) call(te, "func_73660_a");
        var tank = (legacybridge.v1122.net.minecraftforge.fluids.FluidTank) te.getClass().getField("tank").get(te);
        int filled = tank.fill(new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.WATER, 4000), true);
        for (int i = 0; i < 40; i++) call(te, "func_73660_a");
        boolean water = level.getBlockState(pos.above()).is(net.minecraft.world.level.block.Blocks.WATER);
        int left = tank.getFluidAmount();
        for (var p : BlockPos.betweenClosed(pos.offset(-2, 0, -2), pos.offset(2, 2, 2))) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        RESULT.put("spa", "ticked empty with and without mixing; filled " + filled + " mB, 40 ticks later water above " + water + ", tank " + left);
        return filled == 4000 && water && left == 3000 ? null : "the filled spa did not pour its water: " + RESULT.get("spa");
    }

    // ---- 18. attacks that read the difficulty (null once crashed them): the pech's bow and bite, the eldritch guardian's orb, blast and strike
    private static String mobAttacks() throws Throwable {
        var c = new BlockPos(4200 + 8, level.getMaxY() - 40, 4200 + 8);
        force(c.getX() >> 4, c.getZ() >> 4);
        clearEntities(c, 10);
        var pech = spawnMob("thaumcraft.common.entities.monster.EntityPech", c);
        var guardian = spawnMob("thaumcraft.common.entities.monster.EntityEldritchGuardian", c.offset(3, 0, 0));
        var target = spawnMob("thaumcraft.common.entities.monster.EntityPech", c.offset(0, 0, 3));
        if (pech == null || guardian == null || target == null) return "the attack test mobs did not spawn";
        var ranged = new Class<?>[]{legacybridge.v1122.net.minecraft.entity.EntityLivingBase.class, float.class};
        for (int type = 0; type < 3; type++) {
            call(pech, "setPechType", type);
            pech.getClass().getMethod("func_82196_d", ranged).invoke(pech, target, 1F);
        }
        for (int i = 0; i < 20; i++) guardian.getClass().getMethod("func_82196_d", ranged).invoke(guardian, target, 1F); // the orb most times, the blast now and then
        boolean bit = pech.func_70652_k(target);
        target.field_70172_ad = 0; // hurtResistantTime: the second hit must land to reach the difficulty roll
        boolean struck = guardian.func_70652_k(target);
        for (var mob : java.util.List.of(pech, guardian, target)) mob.func_70106_y();
        clearEntities(c, 16); // their arrows and orbs
        RESULT.put("mobAttacks", "pech bow/bite and guardian ranged attacks ran; melee hit: pech " + bit + ", guardian " + struck);
        return bit && struck ? null : "a melee attack did not land: " + RESULT.get("mobAttacks");
    }

    // ---- 15. K26: a knight on a stone floor must walk round a wall to a goal on its far side (A* path), and cannot see a pech behind the wall but sees it past the wall's end
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase walker;
    private static BlockPos pathGoal;
    private static String pathInfo;
    private static double pathStart;

    private static String pathSetup() throws Throwable {
        int x = 3400, z = 3400;
        force(x >> 4, z >> 4); force((x >> 4) + 1, z >> 4); force(x >> 4, (z >> 4) + 1); force((x >> 4) + 1, (z >> 4) + 1);
        var c = new BlockPos(x + 8, level.getMaxY() - 70, z + 8);
        clearEntities(c, 14);
        for (int dx = -10; dx <= 10; dx++) for (int dz = -10; dz <= 10; dz++) {
            level.setBlock(c.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
            for (int dy = 0; dy <= 4; dy++) level.setBlock(c.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        }
        for (int dz = -3; dz <= 3; dz++) for (int dy = 0; dy <= 2; dy++) level.setBlock(c.offset(0, dy, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2); // the wall
        walker = spawnMob("thaumcraft.common.entities.monster.cult.EntityCultistKnight", c.offset(-4, 0, 0));
        var behind = spawnMob("thaumcraft.common.entities.monster.EntityPech", c.offset(4, 0, 0));
        var past = spawnMob("thaumcraft.common.entities.monster.EntityPech", c.offset(4, 0, 10)); // beyond the wall's end: in sight
        if (walker == null || behind == null || past == null) return "the path test mobs did not spawn";
        boolean seesBehind = walker.func_70685_l(behind), seesPast = walker.func_70685_l(past);
        ((legacybridge.v1122.net.minecraft.entity.EntityLiving) walker).field_70714_bg.field_75782_a.clear(); // its own goals would replace the test path
        ((legacybridge.v1122.net.minecraft.entity.EntityLiving) walker).field_70715_bh.field_75782_a.clear();
        behind.func_70106_y(); past.func_70106_y(); // the knight would attack them and drop the test path
        pathGoal = c.offset(4, 0, 0);
        var nav = ((legacybridge.v1122.net.minecraft.entity.EntityLiving) walker).func_70661_as();
        var path = nav.func_75488_a(pathGoal.getX() + 0.5, pathGoal.getY(), pathGoal.getZ() + 0.5);
        int len = path == null ? -1 : path.func_75874_d();
        boolean aroundWall = false;
        for (int i = 0; path != null && i < len; i++) if (Math.abs(path.func_75877_a(i).field_75838_c - c.getZ()) >= 4) aroundWall = true;
        nav.func_75492_a(pathGoal.getX() + 0.5, pathGoal.getY(), pathGoal.getZ() + 0.5, 1.0);
        pathStart = Math.hypot(walker.field_70165_t - pathGoal.getX() - 0.5, walker.field_70161_v - pathGoal.getZ() - 0.5);
        pathInfo = "path of " + len + " points (straight line 8), goes round the wall " + aroundWall + "; sees pech behind the wall " + seesBehind + ", past its end " + seesPast;
        if (len < 0) return "no path found (" + pathInfo + ")";
        if (!aroundWall || seesBehind || !seesPast) return pathInfo;
        return null;
    }

    private static String pathWalk() {
        if (walker == null) return "path was not set up";
        double d = Math.hypot(walker.field_70165_t - pathGoal.getX() - 0.5, walker.field_70161_v - pathGoal.getZ() - 0.5);
        RESULT.put("pathfinding", pathInfo + "; the knight walked from " + String.format("%.1f to %.1f", pathStart, d) + " blocks of the goal");
        return d < 3 ? null : "the knight did not reach the goal behind the wall";
    }

    // ---- 14b. the real right-click: the player holds a caster with a fire focus, ItemCaster.onItemRightClick takes vis from the chunk's aura (consumeVis) and casts
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase clickTarget;
    private static BlockPos clickPos;

    private static String clickSetup() throws Throwable {
        int x = 3800, z = 3800;
        force(x >> 4, z >> 4);
        clickPos = new BlockPos(x + 8, level.getMaxY() - 100, z + 13); // the player stands 2 blocks south: same chunk (its aura)
        clearEntities(clickPos, 10);
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 2; dz++) {
            level.setBlock(clickPos.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
            for (int dy = 0; dy <= 3; dy++) level.setBlock(clickPos.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        }
        clickTarget = spawnMob("thaumcraft.common.entities.monster.EntityPech", clickPos);
        if (clickTarget != null) ((legacybridge.v1122.net.minecraft.entity.EntityLiving) clickTarget).field_70714_bg.field_75782_a.clear();
        return clickTarget == null ? "the right-click target did not spawn" : null;
    }

    private static String wandClick() throws Throwable {
        if (clickTarget == null) return "right-click was not set up";
        var p = player();
        var world = LegacyWorlds.get(level);
        var pos = toLegacy(clickPos);
        var aura = cls("thaumcraft.api.aura.AuraHelper");
        Object pkg = cls("thaumcraft.api.casters.FocusPackage").getConstructor(legacybridge.v1122.net.minecraft.entity.EntityLivingBase.class).newInstance(p);
        call(pkg, "addNode", cls("thaumcraft.api.casters.FocusMediumRoot").getConstructor().newInstance());
        call(pkg, "addNode", cls("thaumcraft.common.items.casters.foci.FocusMediumTouch").getConstructor().newInstance());
        call(pkg, "addNode", cls("thaumcraft.common.items.casters.foci.FocusEffectFire").getConstructor().newInstance());
        call(pkg, "setComplexity", 3);
        var focus = stackOf("focus_1");
        call(cls("thaumcraft.common.items.casters.ItemFocus"), "setPackage", focus, pkg);
        var wand = stackOf("caster_basic");
        call(wand.func_77973_b(), "setFocus", wand, focus);
        p.func_184611_a(legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND, wand);
        call(aura, "addVis", world, pos, 100F);
        float visBefore = ((Number) call(aura, "getVis", world, pos)).floatValue();
        float cost = ((Number) call(focus.func_77973_b(), "getVisCost", focus)).floatValue();
        p.func_70012_b(clickTarget.field_70165_t, clickTarget.field_70163_u, clickTarget.field_70161_v - 2, 0F, 20F);
        float hp = clickTarget.func_110143_aJ();
        var res = (legacybridge.v1122.net.minecraft.util.ActionResult<?>) wand.func_77973_b().func_77659_a(world, p, legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
        float visAfter = ((Number) call(aura, "getVis", world, pos)).floatValue();
        RESULT.put("wandClick", "right-click result " + (res == null ? null : res.func_188397_a()) + ", vis " + visBefore + " -> " + visAfter + " (focus cost " + cost + "), pech health " + hp + " -> " + clickTarget.func_110143_aJ() + ", burning " + clickTarget.func_70027_ad());
        if (res == null || visAfter >= visBefore) return "the right-click took no vis from the aura";
        return clickTarget.func_70027_ad() || clickTarget.func_110143_aJ() < hp ? null : "the right-click cast did nothing to the target";
    }

    // ---- 14. wands and foci: a focus is crafted from a package (touch medium + fire effect), stored in its NBT and read back, put into a caster, and the package is cast at a pech
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase wandTarget;

    private static String wandSetup() throws Throwable {
        int x = 3200, z = 3200;
        force(x >> 4, z >> 4);
        var c = new BlockPos(x + 8, level.getMaxY() - 90, z + 8); // a stone floor in the sky: the ground here may be water, slope or trees
        clearEntities(c, 10);
        for (int dx = -5; dx <= 5; dx++) for (int dz = -5; dz <= 5; dz++) {
            level.setBlock(c.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
            for (int dy = 0; dy <= 3; dy++) level.setBlock(c.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        }
        wandTarget = spawnMob("thaumcraft.common.entities.monster.EntityPech", c);
        if (wandTarget != null) ((legacybridge.v1122.net.minecraft.entity.EntityLiving) wandTarget).field_70714_bg.field_75782_a.clear(); // it must stand still
        return wandTarget == null ? "the wand target did not spawn" : null;
    }

    private static legacybridge.v1122.net.minecraft.item.ItemStack stackOf(String path) {
        var item = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", path));
        return new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) item).legacy());
    }

    private static String wands() throws Throwable {
        if (wandTarget == null) return "wands were not set up";
        var p = player();
        var pkgClass = cls("thaumcraft.api.casters.FocusPackage");
        Object pkg = pkgClass.getConstructor(legacybridge.v1122.net.minecraft.entity.EntityLivingBase.class).newInstance(p);
        call(pkg, "addNode", cls("thaumcraft.api.casters.FocusMediumRoot").getConstructor().newInstance()); // the focus table starts every package with the root
        call(pkg, "addNode", cls("thaumcraft.common.items.casters.foci.FocusMediumTouch").getConstructor().newInstance());
        call(pkg, "addNode", cls("thaumcraft.common.items.casters.foci.FocusEffectFire").getConstructor().newInstance());
        call(pkg, "setComplexity", 3);
        var focus = stackOf("focus_1");
        call(cls("thaumcraft.common.items.casters.ItemFocus"), "setPackage", focus, pkg);
        Object back = call(cls("thaumcraft.common.items.casters.ItemFocus"), "getPackage", focus);
        int nodes = back == null ? -1 : ((java.util.List<?>) field(back, "nodes")).size();
        var wand = stackOf("caster_basic");
        call(wand.func_77973_b(), "setFocus", wand, focus);
        var wandFocus = call(wand.func_77973_b(), "getFocus", wand);
        float cost = ((Number) call(focus.func_77973_b(), "getVisCost", focus)).floatValue();
        // cast: the fake player stands two blocks short of the pech, looking at it; the touch medium traces from the player's eyes
        p.func_70012_b(wandTarget.field_70165_t, wandTarget.field_70163_u, wandTarget.field_70161_v - 2, 0F, 20F); // eyes 1.62 up, looking 20 degrees down: at the pech's chest
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(wandTarget.field_70165_t, wandTarget.field_70163_u, wandTarget.field_70161_v, wandTarget.field_70165_t, wandTarget.field_70163_u, wandTarget.field_70161_v).inflate(10, 12, 10)))
            if (e instanceof LegacyBridgeEntity b && b.legacy() != wandTarget) e.discard(); // mobs of earlier runs load a tick after setup cleared the area, and the touch trace takes the nearest
        float hp = wandTarget.func_110143_aJ();
        call(cls("thaumcraft.api.casters.FocusEngine"), "castFocusPackage", p, back);
        RESULT.put("wands", "focus package stored and read back with " + nodes + " nodes, caster holds focus " + (wandFocus != null) + ", vis cost " + cost + "; the pech at " + String.format("%.1f,%.1f,%.1f", wandTarget.field_70165_t, wandTarget.field_70163_u, wandTarget.field_70161_v) + " aged " + wandTarget.field_70173_aa + " dead " + wandTarget.field_70128_L + ", the player at " + String.format("%.1f,%.1f,%.1f", p.field_70165_t, p.field_70163_u, p.field_70161_v) + "; fire effect on a pech: health " + hp + " -> " + wandTarget.func_110143_aJ() + ", burning " + wandTarget.func_70027_ad());
        if (nodes < 3) return "the focus package did not survive its NBT round trip";
        if (wandFocus == null) return "the caster did not keep its focus";
        return wandTarget.func_70027_ad() || wandTarget.func_110143_aJ() < hp ? null : "the fire focus did nothing to the target";
    }

    // ---- 13b. taint mobs: breaking taint feature blocks makes taint crawlers (BlockTaintFeature.breakBlock, 1 in 3); they tick, and one told to attack a pech bites it through its own melee goal
    private static BlockPos crawlPos;
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase crawlTarget;
    private static legacybridge.v1122.net.minecraft.entity.EntityLiving biter;
    private static int crawlersMade;
    private static float crawlHp;

    private static java.util.List<legacybridge.v1122.net.minecraft.entity.EntityLivingBase> crawlers() throws Throwable {
        var list = new java.util.ArrayList<legacybridge.v1122.net.minecraft.entity.EntityLivingBase>();
        var c = cls("thaumcraft.common.entities.monster.tainted.EntityTaintCrawler");
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(crawlPos).inflate(14, 8, 14))) {
            if (e instanceof LegacyBridgeEntity b && c.isInstance(b.legacy())) list.add((legacybridge.v1122.net.minecraft.entity.EntityLivingBase) b.legacy());
        }
        return list;
    }

    private static String taintMobSetup() throws Throwable {
        int x = 4000, z = 4000;
        for (int cx = -1; cx <= 1; cx++) for (int cz = -1; cz <= 1; cz++) force((x >> 4) + cx, (z >> 4) + cz); // all of the floor
        crawlPos = new BlockPos(x + 8, level.getMaxY() - 110, z + 8);
        clearEntities(crawlPos, 14);
        for (int dx = -10; dx <= 10; dx++) for (int dz = -10; dz <= 10; dz++) {
            level.setBlock(crawlPos.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
            boolean rim = Math.max(Math.abs(dx), Math.abs(dz)) == 10; // a bite pushes: without a rim the pech goes over the edge
            for (int dy = 0; dy <= 3; dy++) level.setBlock(crawlPos.offset(dx, dy, dz), (rim ? net.minecraft.world.level.block.Blocks.GLASS : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2);
        }
        crawlTarget = spawnMob("thaumcraft.common.entities.monster.EntityPech", crawlPos.offset(4, 0, 0));
        if (crawlTarget == null) return "the crawler target did not spawn";
        ((legacybridge.v1122.net.minecraft.entity.EntityLiving) crawlTarget).field_70714_bg.field_75782_a.clear();
        ((legacybridge.v1122.net.minecraft.entity.EntityLiving) crawlTarget).field_70715_bh.field_75782_a.clear();
        crawlHp = crawlTarget.func_110143_aJ();
        var feature = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "taint_feature")).defaultBlockState();
        for (int i = -8; i <= 8; i++) for (int j = -2; j <= 2; j += 2) { // 51 blocks: each one breaks into a crawler with chance 1 in 3
            var p = crawlPos.offset(i, 0, j - 6);
            level.setBlock(p, feature, 2);
            level.destroyBlock(p, false);
        }
        biter = (legacybridge.v1122.net.minecraft.entity.EntityLiving) spawnMob("thaumcraft.common.entities.monster.tainted.EntityTaintCrawler", crawlPos.offset(2, 0, 0)); // two blocks from the pech
        if (biter == null) return "the biting crawler did not spawn";
        biter.func_70624_b(crawlTarget); // setAttackTarget: the crawler's own melee goal does the biting
        return null;
    }

    private static String taintMobs() throws Throwable {
        if (crawlTarget == null) return "taint mobs were not set up";
        var made = crawlers();
        crawlersMade = made.size() - 1; // all but the one that was spawned to bite
        int maxAge = 0;
        for (var c : made) maxAge = Math.max(maxAge, c.field_70173_aa);
        float hp = crawlTarget.func_110143_aJ();
        RESULT.put("taintMobs", crawlersMade + " crawlers came out of 51 broken taint features (" + made.size() + " alive with the biter), oldest ticked " + maxAge + "; the pech at " + String.format("%.1f,%.1f,%.1f", crawlTarget.field_70165_t, crawlTarget.field_70163_u, crawlTarget.field_70161_v) + " aged " + crawlTarget.field_70173_aa + " (spot " + crawlPos + "); the one set on a pech: health " + crawlHp + " -> " + hp);
        if (crawlersMade < 1) return "no taint crawler came out of 51 broken taint features";
        if (maxAge < 100) return "the taint crawlers did not tick";
        return hp < crawlHp ? null : "no taint crawler bit the pech: the biter " + biter + (biter.field_70128_L ? " is gone" : "") + ", ticked " + biter.field_70173_aa + ", target " + biter.func_70638_az(); // seen once in 150 (22 Dec), cause unknown
    }

    // ---- 13. taint: a taint seed (flux polluter) ticks; its TaintHelper.spreadFibres puts taint fibres on the ground around it (counted in finish())
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase seed;
    private static BlockPos seedPos;
    private static float fluxBefore;

    private static int taintBlocks() {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(seedPos.offset(-12, -8, -12), seedPos.offset(12, 8, 12)))
            if (BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath().startsWith("taint_")) n++;
        return n;
    }

    private static String taintSetup() throws Throwable {
        int x = 3000, z = 3000;
        force(x >> 4, z >> 4); force((x >> 4) + 1, z >> 4); force(x >> 4, (z >> 4) + 1); force((x >> 4) + 1, (z >> 4) + 1);
        seedPos = new BlockPos(x + 8, level.getMaxY() - 60, z + 8); // a stone floor in the sky: the ground here may be an ocean
        for (int dx = -10; dx <= 10; dx++) for (int dz = -10; dz <= 10; dz++) {
            level.setBlock(seedPos.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
            for (int dy = 0; dy <= 3; dy++) level.setBlock(seedPos.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        }
        // every run adds 40 flux to this kept spot: at 138 a flux rift opened beside the seed and swallowed it (30 Dec). Start clean, last run's rift and seed gone
        level.getEntitiesOfClass(LegacyBridgeEntity.class, new net.minecraft.world.phys.AABB(seedPos).inflate(24)).forEach(net.minecraft.world.entity.Entity::discard);
        call(cls("thaumcraft.api.aura.AuraHelper"), "drainFlux", LegacyWorlds.get(level), toLegacy(seedPos), 10000F, false);
        fluxBefore = ((Number) call(cls("thaumcraft.api.aura.AuraHelper"), "getFlux", LegacyWorlds.get(level), toLegacy(seedPos))).floatValue();
        call(cls("thaumcraft.api.aura.AuraHelper"), "polluteAura", LegacyWorlds.get(level), toLegacy(seedPos), 40F, false); // flux: the spread rate follows the chunk's flux
        seed = spawnMob("thaumcraft.common.entities.monster.tainted.EntityTaintSeed", seedPos);
        return seed == null ? "the taint seed did not spawn" : null;
    }

    private static legacybridge.v1122.net.minecraft.util.math.BlockPos toLegacy(BlockPos p) { return new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()); }

    private static String taint() throws Throwable {
        if (seed == null) return "taint was not set up";
        float flux = ((Number) call(cls("thaumcraft.api.aura.AuraHelper"), "getFlux", LegacyWorlds.get(level), toLegacy(seedPos))).floatValue();
        int taint = taintBlocks();
        RESULT.put("taint", "seed ticks " + seed.field_70173_aa + " (alive " + !seed.field_70128_L + "), flux " + fluxBefore + " -> " + flux + ", taint blocks around it " + taint + " (fibre, rock, soil...), floor under the seed now " + level.getBlockState(seedPos.below()).getBlock());
        if (seed.field_70128_L || seed.field_70173_aa < 100) return "the taint seed was removed or did not tick (" + LegacySmokeChickens.state(seed) + ")";
        return taint > 0 ? null : "no taint spread from the seed";
    }

    // ---- 12. golems: an EntityThaumcraftGolem with parts joins the level, ticks (checked in finish()) and carries an item
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase golem;

    private static String golemSetup() throws Throwable {
        // a fresh spot per run: ingots of earlier runs load after clearEntities and merge with the test's (the seal then never sees its item)
        int x = 3600 + 16 * (int) (System.currentTimeMillis() / 1000 % 5000), z = 3600;
        force(x >> 4, z >> 4); force((x >> 4) + 1, z >> 4); force(x >> 4, (z >> 4) + 1); force((x >> 4) + 1, (z >> 4) + 1);
        var c = new BlockPos(x + 8, level.getMaxY() - 80, z + 8); // a stone floor in the sky (the ground here may be an ocean)
        clearEntities(c, 12);
        for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++) {
            level.setBlock(c.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
            for (int dy = 0; dy <= 4; dy++) level.setBlock(c.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        }
        var world = LegacyWorlds.get(level);
        var e = (legacybridge.v1122.net.minecraft.entity.EntityLivingBase) cls("thaumcraft.common.golems.EntityThaumcraftGolem").getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
        // as ItemGolemPlacer: parts, owner flag and valid spawn (an unplaced golem removes itself on its first tick)
        Object props = cls("thaumcraft.common.golems.GolemProperties").getConstructor().newInstance();
        call(props, "setMaterial", ((Object[]) call(cls("thaumcraft.api.golems.parts.GolemMaterial"), "getMaterials"))[0]);
        call(props, "setHead", ((Object[]) call(cls("thaumcraft.api.golems.parts.GolemHead"), "getHeads"))[0]);
        call(props, "setArms", ((Object[]) call(cls("thaumcraft.api.golems.parts.GolemArm"), "getArms"))[0]);
        call(e, "setProperties", props);
        call(e, "setValidSpawn");
        call(e, "setOwned", true);
        e.func_70012_b(c.getX() + 0.5, c.getY(), c.getZ() + 0.5, 0F, 0F);
        if (!world.func_72838_d(e)) return "the golem did not spawn";
        golem = e;
        golemCarried = (Boolean) call(e, "isCarrying", new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151043_k));
        golemHeld = (legacybridge.v1122.net.minecraft.item.ItemStack) call(e, "holdItem", new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151043_k, 3));
        golemCarriedAtStart = golemCarryCount(null);
        call(e, "dropItem", new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151043_k, 3)); // hands empty again for the pickup
        // a pickup seal on a stone block five blocks away, and an item lying next to it: the golem's own AI should fetch it
        var sealBlock = c.offset(5, 0, 0);
        level.setBlock(sealBlock, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
        var seal = call(cls("thaumcraft.common.golems.seals.SealHandler"), "getSeal", "thaumcraft:pickup");
        // seals now come back with the chunk (aura/chunk data load, K24): clear the one an earlier run left here
        var sealPos = cls("thaumcraft.api.golems.seals.SealPos").getConstructor(legacybridge.v1122.net.minecraft.util.math.BlockPos.class, legacybridge.v1122.net.minecraft.util.EnumFacing.class).newInstance(new legacybridge.v1122.net.minecraft.util.math.BlockPos(sealBlock.getX(), sealBlock.getY(), sealBlock.getZ()), legacybridge.v1122.net.minecraft.util.EnumFacing.WEST);
        if (call(cls("thaumcraft.common.golems.seals.SealHandler"), "getSealEntity", 0, sealPos) != null) call(cls("thaumcraft.common.golems.seals.SealHandler"), "removeSealEntity", world, sealPos, true);
        golemSealed = (Boolean) call(cls("thaumcraft.common.golems.seals.SealHandler"), "addSealEntity", world, new legacybridge.v1122.net.minecraft.util.math.BlockPos(sealBlock.getX(), sealBlock.getY(), sealBlock.getZ()), legacybridge.v1122.net.minecraft.util.EnumFacing.WEST, seal, player()); // on the post's side: its search box is the post's own layer, where an item on the floor lies
        // leftover ingots of earlier runs can load after clearEntities: clear the seal's area again right before the test drop
        for (var old : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(sealBlock).inflate(8))) old.discard();
        var item = new legacybridge.v1122.net.minecraft.entity.item.EntityItem(world, sealBlock.getX() - 0.5, sealBlock.getY() + 0.5, sealBlock.getZ() + 0.5, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151042_j, 2));
        item.func_70016_h(0, 0, 0); // no 1.12 random toss: a drifting ingot can roll out of the seal's one-block area (the old golems flake)
        world.func_72838_d(item);
        golemItem = item;
        golemStart = Math.hypot(e.field_70165_t - sealBlock.getX() - 0.5, e.field_70161_v - sealBlock.getZ() - 0.5);
        golemGoal = new legacybridge.v1122.net.minecraft.util.math.BlockPos(sealBlock.getX(), sealBlock.getY(), sealBlock.getZ());
        return null;
    }
    private static legacybridge.v1122.net.minecraft.entity.item.EntityItem golemItem;
    private static boolean golemSealed;
    private static int golemCarriedAtStart;
    private static legacybridge.v1122.net.minecraft.util.math.BlockPos golemGoal;
    private static double golemStart;
    private static boolean golemCarried;
    private static legacybridge.v1122.net.minecraft.item.ItemStack golemHeld;

    private static int golemCarryCount(legacybridge.v1122.net.minecraft.item.Item only) throws Throwable {
        int carried = 0;
        for (Object o : (java.util.List<?>) call(golem, "getCarrying")) if (o instanceof legacybridge.v1122.net.minecraft.item.ItemStack st && !st.func_190926_b() && (only == null || st.func_77973_b() == only)) carried += st.func_190916_E();
        return carried;
    }

    private static String golems() throws Throwable {
        if (golem == null) return "golem was not set up";
        int carried = golemCarryCount(legacybridge.v1122.net.minecraft.init.Items.field_151042_j);
        var props = call(golem, "getProperties");
        double d = Math.hypot(golem.field_70165_t - golemGoal.func_177958_n() - 0.5, golem.field_70161_v - golemGoal.func_177952_p() - 0.5);
        RESULT.put("golems", "bridged " + bridgedMob(golem) + ", ticks " + golem.field_70173_aa + ", health " + golem.func_110143_aJ() + ", material " + field(call(props, "getMaterial"), "key") + ", holdItem kept " + golemCarriedAtStart + " gold"
                + "; world ticks seen by Thaumcraft " + ((java.util.Map<?, ?>) field(cls("thaumcraft.common.lib.events.ServerEvents"), "serverTicks")) + "; pickup seal placed " + golemSealed + ", golem tasks queued in the dimension " + ((java.util.Map<?, ?>) call(cls("thaumcraft.common.golems.tasks.TaskHandler"), "getTasks", 0)).size() + ", golem walked from " + String.format("%.1f to %.1f", golemStart, d) + " blocks of the seal (tasks made by the world tick alone), carries " + carried + " iron ingots, ingot item entities left lying near the seal " + level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(golemGoal.func_177958_n() - 4, golemGoal.func_177956_o() - 4, golemGoal.func_177952_p() - 4, golemGoal.func_177958_n() + 5, golemGoal.func_177956_o() + 5, golemGoal.func_177952_p() + 5)).size());
        try {
            var se = call(cls("thaumcraft.common.golems.seals.SealHandler"), "getSealEntity", 0, cls("thaumcraft.api.golems.seals.SealPos").getConstructor(legacybridge.v1122.net.minecraft.util.math.BlockPos.class, legacybridge.v1122.net.minecraft.util.EnumFacing.class).newInstance(golemGoal, legacybridge.v1122.net.minecraft.util.EnumFacing.WEST));
            var items = new StringBuilder();
            for (var it : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(golemGoal.func_177958_n() - 6, golemGoal.func_177956_o() - 2, golemGoal.func_177952_p() - 6, golemGoal.func_177958_n() + 6, golemGoal.func_177956_o() + 3, golemGoal.func_177952_p() + 6))) items.append(it.getItem()).append(String.format("@%.2f,%.2f,%.2f ground %s; ", it.getX(), it.getY(), it.getZ(), it.onGround()));
            RESULT.put("golemsDbg", "seal " + (se != null) + (se == null ? "" : " delay " + field(field(se, "seal"), "delay") + " itemEntities " + field(field(se, "seal"), "itemEntities")) + "; golem at " + golem.field_70165_t + "," + golem.field_70163_u + "," + golem.field_70161_v + " seal block " + golemGoal + "; items " + items);
        } catch (Throwable t) { RESULT.put("golemsDbg", t.toString()); }
        if (!bridgedMob(golem) || golem.field_70173_aa < 5) return "the golem was removed or did not tick";
        if (golemCarriedAtStart != 3) return "the golem does not carry what it was given";
        if (!golemSealed) return "the seal was not placed";
        return d < 3 || carried > 0 /* got it and walked on */ ? null : "the golem did not walk to the pickup seal's item (walked " + String.format("%.1f -> %.1f", golemStart, d) + ", carries " + carried + ")";
    }

    // ---- 10. a wisp and pechs through Thaumcraft's own entity classes: they join the level, tick (checked in finish()), and a pech killed by a player drops its loot table
    private static final java.util.List<legacybridge.v1122.net.minecraft.entity.EntityLivingBase> pechs = new java.util.ArrayList<>();
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase wisp;
    private static BlockPos mobPos;

    /** The smoke world persists: mobs and items an earlier run left at a test spot would take part in this run. */
    private static void clearEntities(BlockPos c, int r) {
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(c).inflate(r, 12, r))) if (!(e instanceof net.minecraft.world.entity.player.Player)) e.discard();
    }

    // multiplayer: an idle arcane bore told "digging" (its own entity state 16), a research toast on the client
    private static legacybridge.v1122.net.minecraft.entity.Entity mpBore;
    private static void mpClasses() { cl = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("thaumcraft", "thaumometer"))).legacy().getClass().getClassLoader(); }
    static boolean mpStateSpawn(net.minecraft.server.level.ServerLevel l, BlockPos p) throws ReflectiveOperationException {
        mpClasses();
        var w = LegacyWorlds.get(l);
        mpBore = (legacybridge.v1122.net.minecraft.entity.Entity) cls("thaumcraft.common.entities.construct.EntityArcaneBore").getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(w);
        mpBore.func_70012_b(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0F, 0F);
        mpBore.getClass().getMethod("setValidSpawn").invoke(mpBore); // without it Thaumcraft removes it at once
        return w.func_72838_d(mpBore);
    }
    static String mpStateSend() { mpBore.field_70170_p.func_72960_a(mpBore, (byte) 16); return ", bore state 16"; }
    static boolean mpDigging(Object bore) {
        try { var f = bore.getClass().getDeclaredField("clientDigging"); f.setAccessible(true); return f.getBoolean(bore); }
        catch (ReflectiveOperationException e) { return false; }
    }
    static legacybridge.v1122.net.minecraft.client.gui.toasts.IToast mpToast() {
        mpClasses();
        try {
            var entry = cls("thaumcraft.api.research.ResearchCategories").getMethod("getResearch", String.class).invoke(null, "FIRSTSTEPS");
            return (legacybridge.v1122.net.minecraft.client.gui.toasts.IToast) cls("thaumcraft.client.gui.ResearchToast").getConstructor(cls("thaumcraft.api.research.ResearchEntry")).newInstance(entry);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase spawnMob(String cn, BlockPos p) throws Throwable {
        var world = LegacyWorlds.get(level);
        var e = (legacybridge.v1122.net.minecraft.entity.EntityLivingBase) cls(cn).getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
        e.func_70012_b(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0F, 0F);
        return world.func_72838_d(e) ? e : null;
    }

    /** Its three zombies are made and join the level with their own health, speed and size. */
    private static String zombies() throws Throwable {
        var at = new BlockPos(2200, level.getMaxY() - 40, 2216);
        force(at.getX() >> 4, at.getZ() >> 4);
        var found = new StringBuilder();
        String bad = null;
        float[] health = {25F, 60F, 30F};
        String[] names = {"EntityBrainyZombie", "EntityGiantBrainyZombie", "EntityInhabitedZombie"};
        for (int i = 0; i < 3; i++) {
            var z = (legacybridge.v1122.net.minecraft.entity.monster.EntityZombie) spawnMob("thaumcraft.common.entities.monster." + names[i], at.offset(i * 3, 0, 0));
            if (z == null) return names[i] + " did not spawn";
            var speed = z.func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111263_d).func_111126_e();
            found.append(names[i]).append(" health ").append(z.func_110143_aJ()).append(" speed ").append(speed).append(" width ").append(z.field_70130_N).append("; ");
            if (z.func_110143_aJ() != health[i] || Math.abs(speed - 0.23) > 0.001 || z.field_70130_N < 0.59F) bad = names[i] + ": wrong health, speed or size";
            z.func_70106_y();
        }
        RESULT.put("zombies", found.toString());
        return bad;
    }

    /** A silverwood grows on every soil a mod's own canSustainPlant judges by plant type (the Aether's grass failed on a sapling without one). */
    private static String silverwoodSoil() throws Throwable {
        var types = new StringBuilder();
        String[][] want = {{"sapling", "Plains"}, {"wheat", "Crop"}, {"deadbush", "Desert"}, {"waterlily", "Water"}, {"red_mushroom", "Cave"}, {"nether_wart", "Nether"}, {"tallgrass", "Plains"}};
        for (String[] w : want) {
            var b = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft", w[0]));
            Object got = b instanceof legacybridge.v1122.net.minecraftforge.common.IPlantable p ? p.getPlantType(null, null) : "no plant";
            if (!String.valueOf(got).equals(w[1])) types.append(w[0]).append(" is ").append(got).append("; ");
        }
        if (!types.isEmpty()) return types.toString();
        var grass = BuiltInRegistries.BLOCK.getOptional(Identifier.fromNamespaceAndPath("aether_legacy", "aether_grass")).orElse(null);
        if (!(grass instanceof LegacyBridgeBlock g)) return null; // no Aether
        var pos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(2200, 200, 2230);
        force(2200 >> 4, 2230 >> 4);
        for (var p : BlockPos.betweenClosed(2190, 200, 2220, 2210, 225, 2240)) level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        var w = LegacyWorlds.get(level);
        w.func_180501_a(pos, g.legacy().func_176223_P(), 2);
        var gen = cls("thaumcraft.common.world.objects.WorldGenSilverwoodTrees");
        Object tree = gen.getConstructor(boolean.class, int.class, int.class).newInstance(false, 7, 4);
        boolean grew = (boolean) gen.getMethod("func_180709_b", legacybridge.v1122.net.minecraft.world.World.class, java.util.Random.class, legacybridge.v1122.net.minecraft.util.math.BlockPos.class).invoke(tree, w, new java.util.Random(3), pos.func_177984_a());
        String trunk = BuiltInRegistries.BLOCK.getKey(level.getBlockState(new BlockPos(2200, 203, 2230)).getBlock()).toString();
        RESULT.put("silverwoodSoil", "on the Aether's grass: grew " + grew + ", trunk " + trunk);
        return grew && trunk.contains("silverwood") ? null : "no silverwood on the Aether's grass";
    }

    private static String mobSetup() throws Throwable {
        mobPos = new BlockPos(2200, level.getMaxY() - 40, 2200);
        force(mobPos.getX() >> 4, mobPos.getZ() >> 4);
        for (int i = 0; i < 10; i++) {
            var pech = spawnMob("thaumcraft.common.entities.monster.EntityPech", mobPos.offset(i % 5, 0, i / 5));
            if (pech == null) return "a pech did not spawn";
            pechs.add(pech);
        }
        wisp = spawnMob("thaumcraft.common.entities.monster.EntityWisp", mobPos.offset(0, 4, 0));
        return wisp == null ? "the wisp did not spawn" : null;
    }

    // ---- 10b. mob AI goals: a cultist knight given a NearestAttackableTarget goal on pechs finds one, walks to it and hits it; the hit pech's HurtByTarget makes the knight its revenge target and its AttackRanged goal takes aim
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase knight, aiPech;
    private static double aiStartDist;

    private static String aiSetup() throws Throwable {
        int x = 2300, z = 2300;
        force(x >> 4, z >> 4);
        int y = level.getMaxY() - 40; // own stone floor in open air: a fresh world's random terrain (cliffs, water) broke the walk
        clearEntities(new BlockPos(x, y, z), 12);
        for (int dx = -4; dx <= 10; dx++) for (int dz = -4; dz <= 4; dz++) for (int dy = -1; dy <= 3; dy++)
            level.setBlockAndUpdate(new BlockPos(x + dx, y + dy, z + dz), (dy < 0 ? net.minecraft.world.level.block.Blocks.STONE : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState());
        knight = spawnMob("thaumcraft.common.entities.monster.cult.EntityCultistKnight", new BlockPos(x, y, z));
        aiPech = spawnMob("thaumcraft.common.entities.monster.EntityPech", new BlockPos(x + 6, y, z));
        if (knight == null || aiPech == null) return "the knight or pech did not spawn";
        var kn = (legacybridge.v1122.net.minecraft.entity.EntityLiving) knight;
        kn.field_70715_bh.func_75776_a(0, new legacybridge.v1122.net.minecraft.entity.ai.EntityAINearestAttackableTarget(
                (legacybridge.v1122.net.minecraft.entity.EntityCreature) knight, cls("thaumcraft.common.entities.monster.EntityPech"), 1, false, false, null));
        ((legacybridge.v1122.net.minecraft.entity.EntityLiving) aiPech).func_70624_b(knight); // the pech's AttackRanged goal now takes aim
        aiStartDist = knight.func_70032_d(aiPech);
        return null;
    }

    private static String ai() {
        var kn = (legacybridge.v1122.net.minecraft.entity.EntityLiving) knight;
        double dist = knight.func_70032_d(aiPech);
        boolean targeted = kn.func_70638_az() == aiPech, revenge = aiPech.func_70643_av() == knight, hurt = aiPech.func_110143_aJ() < aiPech.func_110138_aP();
        RESULT.put("ai", "knight targets pech " + targeted + ", distance " + String.format("%.1f -> %.1f", aiStartDist, dist) + ", pech hurt " + hurt + ", pech's revenge target is the knight " + revenge
                + ", pech health " + aiPech.func_110143_aJ() + "/" + aiPech.func_110138_aP() + ", knight health " + knight.func_110143_aJ() + "/" + knight.func_110138_aP());
        if (!targeted && !hurt) return "the knight never targeted the pech (NearestAttackableTarget)";
        if (dist >= aiStartDist && !hurt) return "the knight did not walk towards the pech";
        return hurt && !revenge ? "the hit pech did not get the knight as its revenge target" : null;
    }

    // ---- 11. infusion altar: pedestals, pillars, a matrix and essentia jars are placed; the matrix finds the recipe from the pedestals' items, draws essentia from the jars and replaces the centre item (ticked by hand)
    private static Object placeId(BlockPos pos, String id) throws Throwable {
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", id));
        return LegacySmokeMachines.place(level, pos, item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), 0);
    }

    private static legacybridge.v1122.net.minecraft.item.ItemStack firstStack(Object ingredient) throws Throwable {
        var st = (legacybridge.v1122.net.minecraft.item.ItemStack[]) call(ingredient, "func_193365_a");
        var c = st[0].func_77946_l();
        if (c.func_77960_j() == 32767) c.func_77964_b(0);
        return c;
    }

    private static String infusion() throws Throwable {
        Class<?> irc = cls("thaumcraft.api.crafting.InfusionRecipe");
        Object best = null;
        int bestN = 99;
        for (Object r : ((Map<?, ?>) call(cls("thaumcraft.api.ThaumcraftApi"), "getCraftingRecipes")).values()) {
            if (!irc.isInstance(r) || !(call(r, "getRecipeOutput") instanceof legacybridge.v1122.net.minecraft.item.ItemStack)) continue;
            var comps = (java.util.List<?>) call(r, "getComponents");
            var al = call(r, "getAspects");
            boolean fits = comps.size() <= 8 && ((Object[]) call(al, "getAspects")).length <= 8;
            for (Object a : (Object[]) call(al, "getAspects")) fits &= ((Number) call(al, "getAmount", a)).intValue() <= 120;
            if (fits && comps.size() < bestN) { best = r; bestN = comps.size(); }
        }
        if (best == null) return "no usable infusion recipe";
        var p = player();
        learn(p, (String) call(best, "getResearch"));
        int x = 2504, z = 2504, y = level.getMaxY() - 40;
        force(x >> 4, z >> 4);
        var m = new BlockPos(x, y, z);
        for (int dx = -8; dx <= 8; dx++) for (int dz = -8; dz <= 8; dz++) for (int dy = -3; dy <= 3; dy++) level.setBlock(m.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        var centre = placeId(m.below(2), "pedestal_ancient");
        for (int[] c : new int[][]{{1, 1}, {-1, 1}, {1, -1}, {-1, -1}}) placeId(m.offset(c[0], -2, c[1]), "pillar_ancient");
        call(centre, "func_70299_a", 0, firstStack(call(best, "getRecipeInput")));
        int[][] ring = {{-3, 0}, {3, 0}, {0, 3}, {0, -3}, {3, 3}, {-3, 3}, {3, -3}, {-3, -3}};
        var comps = (java.util.List<?>) call(best, "getComponents");
        for (int i = 0; i < comps.size(); i++) call(placeId(m.offset(ring[i][0], -2, ring[i][1]), "pedestal_ancient"), "func_70299_a", 0, firstStack(comps.get(i)));
        var al = call(best, "getAspects");
        int j = 0;
        StringBuilder aspectsText = new StringBuilder();
        for (Object a : (Object[]) call(al, "getAspects")) {
            Object jar = placeId(m.offset(-4 + 2 * (j % 5), -2, 5 + 2 * (j / 5)), "jar_normal");
            call(jar, "addToContainer", a, 250);
            aspectsText.append(call(a, "getTag")).append(' ').append(call(al, "getAmount", a)).append(' ');
            j++;
        }
        Object matrix = placeId(m, "infusion_matrix");
        var out = (legacybridge.v1122.net.minecraft.item.ItemStack) call(best, "getRecipeOutput");
        boolean valid = (Boolean) call(matrix, "validLocation");
        matrix.getClass().getField("active").setBoolean(matrix, true); // the caster's right click does this before craftingStart
        call(matrix, "craftingStart", p);
        boolean started = (Boolean) field(matrix, "crafting");
        int ticks = 0;
        while (ticks < 6000 && (Boolean) field(matrix, "crafting")) { call(matrix, "func_73660_a"); ticks++; }
        var result = (legacybridge.v1122.net.minecraft.item.ItemStack) call(centre, "func_70301_a", 0);
        boolean done = !result.func_190926_b() && result.func_77973_b() == out.func_77973_b();
        RESULT.put("infusion", "recipe for " + out.func_77973_b().getRegistryName() + " (" + comps.size() + " components, aspects " + aspectsText.toString().trim() + "): altar valid " + valid + ", crafting started " + started + ", ticked " + ticks + " (active " + field(matrix, "active") + ", crafting " + field(matrix, "crafting") + ", stability " + field(matrix, "stability") + ")"
                + ", centre now " + (result.func_190926_b() ? "empty" : result.func_77973_b().getRegistryName() + " x" + result.func_190916_E()));
        if (!valid) return "the altar's multiblock was not accepted";
        if (!started) return "crafting did not start (no matching recipe found from the pedestals?)";
        return done ? null : "the centre pedestal does not hold the infusion's result (essentia still wanted " + call(field(matrix, "recipeEssentia"), "visSize") + ", components still wanted " + field(matrix, "recipeIngredients") + ")";
    }

    /** Darkens the sky (11 = midnight) until the next tick sets it back; answers what it was. */
    private static int darken(int by) throws ReflectiveOperationException {
        var dark = net.minecraft.world.level.Level.class.getDeclaredField("skyDarken");
        dark.setAccessible(true);
        int was = dark.getInt(level);
        dark.setInt(level, by);
        return was;
    }

    // ---- 10c. natural spawns: Thaumcraft's own addSpawn list is read; a spawn entry for the local biome puts cultist knights on the ground near a point
    private static String naturalSpawns() throws Throwable {
        var all = legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeSpawns();
        long usable = all.stream().filter(s -> s.biomes().stream().anyMatch(b -> b instanceof legacybridge.v1122.net.minecraft.world.biome.BridgedBiome)).count();
        int x = 2400, z = 2400;
        force(x >> 4, z >> 4);
        var world = LegacyWorlds.get(level);
        var origin = new BlockPos(x + 8, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x + 8, z + 8), z + 8);
        for (int dx = -7; dx <= 7; dx++) for (int dz = -7; dz <= 7; dz++) level.setBlock(origin.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.SAND.defaultBlockState(), 2); // dry ground: the spot may be a pool
        var biome = world.func_180494_b(new legacybridge.v1122.net.minecraft.util.math.BlockPos(origin.getX(), origin.getY(), origin.getZ()));
        var entry = new legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.Spawn(cls("thaumcraft.common.entities.monster.cult.EntityCultistKnight"), 10, 2, 3, legacybridge.v1122.net.minecraft.entity.EnumCreatureType.AMBIENT, java.util.List.of(biome));
        int spawned = 0;
        // a knight wants the dark like any monster, and shares the pick with the biome's vanilla ones (10 in 525)
        int day = darken(11);
        try { for (int i = 0; i < 2000 && spawned == 0; i++) spawned += LegacySpawner.attempt(level, origin, java.util.List.of(entry), 2, 4); } finally { darken(day); }
        var near = new net.minecraft.world.phys.AABB(origin).inflate(16);
        var knight = LegacyBridgeEntity.typeOf(entry.type());
        int before = level.getEntities(knight, near, e -> true).size();
        LegacySpawner.attempt(level, origin, java.util.List.of(new legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.Spawn(entry.type(), 10, 2, 3, entry.kind(), java.util.List.of())), 2, 4); // no biome: no knight (the biome's own mobs may come)
        int other = level.getEntities(knight, near, e -> true).size() - before;
        StringBuilder list = new StringBuilder();
        for (var sp : all) list.append(sp.type().getSimpleName()).append(" in ").append(sp.biomes().stream().map(b -> b == null ? "null" : String.valueOf(b.getRegistryName())).toList()).append("; ");
        RESULT.put("naturalSpawnList", list.toString());
        RESULT.put("naturalSpawns", all.size() + " spawn entries recorded by mods, " + usable + " name a modern biome; test entry for " + biome + " spawned " + spawned + ", entry without biomes spawned " + other + "; ground " + level.getBlockState(origin.below()) + " at " + origin.toShortString() + ", " + before + " knights there");
        if (spawned == 0) return "the spawner did not place a mob";
        if (all.stream().noneMatch(s -> s.type().getSimpleName().equals("EntityBrainyZombie") && s.biomes().stream().anyMatch(b -> b.getRegistryName().toString().equals("minecraft:plains")))) return "Thaumcraft's angry zombies are not set to spawn in plains";
        return other == 0 ? null : "an entry without biomes spawned";
    }

    private static boolean bridgedMob(Object legacy) {
        for (var e : level.getAllEntities()) if (e instanceof LegacyBridgeEntity b && b.legacy() == legacy) return true;
        return false;
    }

    private static String mobs() throws Throwable {
        if (pechs.isEmpty()) return "mobs were not set up";
        int bridged = 0, ticked = 0;
        for (var p : pechs) { if (bridgedMob(p)) bridged++; if (p.field_70173_aa > 5) ticked++; }
        boolean wispOk = wisp != null && bridgedMob(wisp) && wisp.field_70173_aa > 5;
        double fell = mobPos.getY() - pechs.get(0).field_70163_u;
        int walked = 0; // reported only: goals pick their moves at random
        for (int i = 0; i < pechs.size(); i++) if (Math.hypot(pechs.get(i).field_70165_t - (mobPos.getX() + 0.5 + i % 5), pechs.get(i).field_70161_v - (mobPos.getZ() + 0.5 + i / 5)) > 0.5) walked++;
        var table = level.getServer() == null ? null : LegacyWorlds.get(level).func_184146_ak().func_186521_a(new legacybridge.v1122.net.minecraft.util.ResourceLocation("thaumcraft", "pech"));
        var killer = player();
        var src = legacybridge.v1122.net.minecraft.util.DamageSource.func_76365_a(killer);
        net.minecraft.world.phys.AABB near = null; // where they landed: some fall far deeper than others
        for (var p : pechs) { var at = new net.minecraft.world.phys.AABB(p.field_70165_t, p.field_70163_u, p.field_70161_v, p.field_70165_t, p.field_70163_u, p.field_70161_v).inflate(4); near = near == null ? at : near.minmax(at); }
        int before = nuggets(near);
        for (var p : pechs) p.func_70097_a(src, 1000F);
        int dead = 0;
        for (var p : pechs) if (p.func_110143_aJ() <= 0F) dead++;
        int nuggets = nuggets(near) - before;
        RESULT.put("mobs", pechs.size() + " pechs: bridged " + bridged + ", ticked " + ticked + ", fell " + String.format("%.1f", fell) + " blocks, walked sideways " + walked + ", killed " + dead + ", landed at " + pechs.stream().map(p -> (int) p.field_70163_u).toList() + ", gold nuggets dropped " + nuggets
                + "; wisp ticking " + wispOk + (wisp == null ? "" : ", health " + wisp.func_110143_aJ() + "/" + wisp.func_110138_aP()) + "; loot table " + (table == null ? "none" : "found"));
        if (bridged != pechs.size() || ticked != pechs.size() || !wispOk) return "a mob was not bridged or did not tick";
        if (fell < 1) return "the pech did not fall (no physics)";
        return dead == pechs.size() && nuggets > 0 ? null : "killed " + dead + ", nuggets " + nuggets;
    }

    private static int nuggets(net.minecraft.world.phys.AABB box) {
        int n = 0;
        for (var item : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, box)) if (item.getItem().is(net.minecraft.world.item.Items.GOLD_NUGGET)) n += item.getItem().getCount();
        return n;
    }

    // ---- 1. blocks and items registered (the arcane workbench, the crucible, the thaumometer, salis mundus), and a crucible placed
    private static String registries() throws Throwable {
        StringBuilder out = new StringBuilder(), missing = new StringBuilder();
        for (String b : new String[]{"arcane_workbench", "crucible", "ore_amber", "ore_cinnabar", "log_greatwood", "log_silverwood"})
            if (BuiltInRegistries.BLOCK.getOptional(Identifier.fromNamespaceAndPath("thaumcraft", b)).isPresent()) out.append(b).append(' '); else missing.append(b).append(' ');
        Class<?> items = cls("thaumcraft.api.items.ItemsTC");
        for (String f : new String[]{"thaumometer", "salisMundus", "ringCloud", "amuletVis"}) {
            var item = (legacybridge.v1122.net.minecraft.item.Item) items.getField(f).get(null);
            var name = item == null ? null : item.getRegistryName();
            boolean in = name != null && BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath(name.func_110624_b(), name.func_110623_a())).isPresent();
            if (in) out.append(name).append(' '); else missing.append(f).append(' ');
        }
        // the crucible block places with its tile entity
        var cr = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "crucible"));
        BlockPos pos = new BlockPos(1100, level.getMaxY() - 40, 1100);
        force(pos.getX() >> 4, pos.getZ() >> 4);
        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        Object te = LegacySmokeMachines.place(level, pos, cr, (legacybridge.v1122.net.minecraft.item.ItemBlock) cr.legacy(), 0);
        out.append("crucible tile ").append(te == null ? "none" : te.getClass().getSimpleName());
        RESULT.put("registered", out.toString().trim() + (missing.length() == 0 ? "" : "; MISSING " + missing));
        if (missing.length() > 0) return "not registered: " + missing;
        return te != null && te.getClass().getSimpleName().equals("TileCrucible") ? null : "no crucible tile entity";
    }

    // ---- 2. aspects on vanilla items, from Thaumcraft's own tables
    private static String aspects() throws Throwable {
        Class<?> mgr = cls("thaumcraft.common.lib.crafting.ThaumcraftCraftingManager");
        Class<?> aspectCls = cls("thaumcraft.api.aspects.Aspect");
        StringBuilder out = new StringBuilder();
        String bad = null;
        Object[][] expect = {{"iron_ingot", "metallum"}, {"diamond", "vitreus"}, {"cobblestone", "terra"}};
        for (Object[] e : expect) {
            var stack = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_111206_d((String) e[0]));
            Object list = call(mgr, "getObjectTags", stack);
            Object a = call(aspectCls, "getAspect", e[1]);
            int amount = list == null ? 0 : ((Number) call(list, "getAmount", a)).intValue();
            out.append(e[0]).append(" -> ").append(e[1]).append(' ').append(amount).append(" (of ").append(list == null ? 0 : call(list, "size")).append(" aspects); ");
            if (amount <= 0 && bad == null) bad = e[0] + " has no " + e[1];
        }
        RESULT.put("aspects", out.toString().trim());
        return bad;
    }

    // ---- 3. a Thaumcraft ring and amulet equip into a fake player's Baubles inventory
    private static String baubles() throws Throwable {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e04"), "[LegacyBridgeBaubles]"));
        var lp = LegacyMenus.player(fake);
        Class<?> items = cls("thaumcraft.api.items.ItemsTC");
        var ring = new legacybridge.v1122.net.minecraft.item.ItemStack((legacybridge.v1122.net.minecraft.item.Item) items.getField("ringCloud").get(null));
        var amulet = new legacybridge.v1122.net.minecraft.item.ItemStack((legacybridge.v1122.net.minecraft.item.Item) items.getField("amuletVis").get(null));
        Object handler = call(cls("baubles.api.BaublesApi"), "getBaublesHandler", lp);
        if (handler == null) return "the player has no Baubles inventory (capability not attached)";
        int slots = ((Number) call(handler, "getSlots")).intValue();
        // Baubles slots: 0 amulet, 1-2 ring, 3 belt, 4 head, 5 body, 6 charm
        boolean ringOnAmulet = (boolean) call(handler, "isItemValidForSlot", 0, ring, lp);
        boolean ringOk = (boolean) call(handler, "isItemValidForSlot", 1, ring, lp);
        boolean amuletOk = (boolean) call(handler, "isItemValidForSlot", 0, amulet, lp);
        call(handler, "setStackInSlot", 1, ring);
        call(handler, "setStackInSlot", 0, amulet);
        var r = (legacybridge.v1122.net.minecraft.item.ItemStack) call(handler, "getStackInSlot", 1);
        var a = (legacybridge.v1122.net.minecraft.item.ItemStack) call(handler, "getStackInSlot", 0);
        // and it is the same inventory the next time it is asked for (saved with the player's capabilities)
        Object again = call(cls("baubles.api.BaublesApi"), "getBaublesHandler", lp);
        var r2 = (legacybridge.v1122.net.minecraft.item.ItemStack) call(again, "getStackInSlot", 1);
        RESULT.put("baubles", slots + " slots; ring valid in ring slot " + ringOk + ", in amulet slot " + ringOnAmulet + "; amulet valid in amulet slot " + amuletOk
                + "; equipped ring " + r.func_77973_b().getRegistryName() + ", amulet " + a.func_77973_b().getRegistryName() + "; read back " + r2.func_77973_b().getRegistryName());
        if (slots != 7) return "expected 7 bauble slots, got " + slots;
        if (!ringOk || ringOnAmulet || !amuletOk) return "slot validity wrong";
        return r.func_190926_b() || a.func_190926_b() || r2.func_190926_b() ? "the equipped baubles did not stay" : null;
    }

    /** The undying charm in its slot saves a dying player once (it also calls 1.12.2's totem advancement trigger). */
    private static String undyingCharm() throws Throwable {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e14"), "[LegacyBridgeCharm]"));
        var lp = LegacyMenus.player(fake);
        Object handler = call(cls("baubles.api.BaublesApi"), "getBaublesHandler", lp);
        call(handler, "setStackInSlot", 6, new legacybridge.v1122.net.minecraft.item.ItemStack((legacybridge.v1122.net.minecraft.item.Item) cls("thaumcraft.api.items.ItemsTC").getField("charmUndying").get(null)));
        var event = new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingDeathEvent(lp, legacybridge.v1122.net.minecraft.util.DamageSource.field_76377_j);
        cls("thaumcraft.common.lib.events.PlayerEvents").getMethod("onDeath", event.getClass()).invoke(null, event); // straight: the event bus would swallow an error
        var left = (legacybridge.v1122.net.minecraft.item.ItemStack) call(handler, "getStackInSlot", 6);
        return !event.isCanceled() ? "the player still dies" : !left.func_190926_b() ? "the charm isn't used up" : null;
    }

    /** Boots of the Traveller need four hidden pieces of research, given for the game's own movement statistics. */
    private static String travellerStats() throws Throwable {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e14"), "[LegacyBridgeCharm]"));
        var lp = LegacyMenus.player(fake);
        Object known = call(cls("thaumcraft.api.capabilities.ThaumcraftCapabilities"), "getKnowledge", lp);
        String[] keys = {"m_walker", "m_runner", "m_jumper", "m_swimmer"};
        for (String k : keys) call(known, "removeResearch", k);
        var check = cls("thaumcraft.common.config.ConfigResearch").getMethod("checkPeriodicStuff", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class);
        var stats = java.util.Map.of(net.minecraft.stats.Stats.WALK_ONE_CM, 160001, net.minecraft.stats.Stats.SPRINT_ONE_CM, 80001, net.minecraft.stats.Stats.JUMP, 501, net.minecraft.stats.Stats.WALK_ON_WATER_ONE_CM, 8001);
        stats.keySet().forEach(s -> fake.getStats().setValue(fake, net.minecraft.stats.Stats.CUSTOM.get(s), 0));
        check.invoke(null, lp);
        for (String k : keys) if ((boolean) call(known, "isResearchKnown", k)) return k + " known without moving";
        stats.forEach((s, n) -> fake.getStats().setValue(fake, net.minecraft.stats.Stats.CUSTOM.get(s), n));
        check.invoke(null, lp);
        for (String k : keys) if (!(boolean) call(known, "isResearchKnown", k)) return k + " not given";
        return null;
    }

    // ---- 4. the greatwood and silverwood tree generators grow trees on grass (Thaumcraft picks the spot by its 1.12.2 biome ids, which the bridge does not have, so the generators are called directly)
    private static String trees() throws Throwable {
        var w = LegacyWorlds.get(level);
        StringBuilder out = new StringBuilder();
        String bad = null;
        for (int k = 0; k < 2; k++) {
            String kind = k == 0 ? "WorldGenGreatwoodTrees" : "WorldGenSilverwoodTrees";
            int cx = 1200 + 8 * k, cz = 1200;
            BlockPos base = new BlockPos(cx * 16, 150, cz * 16); // 1.12.2 trees refuse to reach past y 256
            force(cx, cz);
            for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
                level.setBlock(base.offset(x, -1, z), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
                for (int y = 0; y < 40; y++) level.setBlock(base.offset(x, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            Class<?> g = cls("thaumcraft.common.world.objects." + kind);
            Object gen = k == 0 ? g.getConstructor(boolean.class, boolean.class).newInstance(false, true) : g.getConstructor(boolean.class, int.class, int.class).newInstance(false, 7, 4);
            boolean made = false;
            for (int seed = 0; seed < 20 && !made; seed++)
                made = (boolean) g.getMethod("func_180709_b", legacybridge.v1122.net.minecraft.world.World.class, java.util.Random.class, legacybridge.v1122.net.minecraft.util.math.BlockPos.class)
                        .invoke(gen, w, new java.util.Random(seed), new legacybridge.v1122.net.minecraft.util.math.BlockPos(base.getX() + 8, base.getY(), base.getZ() + 8));
            Map<String, Integer> counts = new TreeMap<>();
            for (BlockPos p : BlockPos.betweenClosed(base, base.offset(15, 39, 15))) {
                var id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock());
                if (id.getNamespace().equals("thaumcraft")) counts.merge(id.getPath(), 1, Integer::sum);
            }
            out.append(kind).append(' ').append(made).append(' ').append(counts).append("; ");
            if (!made || counts.isEmpty()) bad = kind + " grew nothing";
        }
        RESULT.put("trees", out.toString().trim());
        return bad;
    }

    private static legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player;

    private static legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player() {
        if (player == null) player = LegacyMenus.player(net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e05"), "[LegacyBridgeThaumaturge]")));
        return player;
    }

    /** The player completes a research entry after its parents (Thaumcraft refuses an entry whose parents are unknown). */
    private static void learn(Object lp, String key) throws Throwable {
        if (key == null || key.isEmpty()) return;
        if (key.contains("&&")) { for (String k : key.split("&&")) learn(lp, k); return; } // a compound key: every research
        key = key.split("@")[0];
        Object entry = call(cls("thaumcraft.api.research.ResearchCategories"), "getResearch", key);
        String[] parents = entry == null ? null : (String[]) call(entry, "getParentsStripped");
        if (parents != null) for (String parent : parents) if (!parent.equals(key)) learn(lp, parent);
        call(cls("thaumcraft.common.lib.research.ResearchManager"), "completeResearch", lp, key);
    }

    // ---- 5. research: the Thaumonomicon's categories and entries are parsed from Thaumcraft's JSON, and a player can complete an entry
    private static String research() throws Throwable {
        Map<?, ?> cats = (Map<?, ?>) field(cls("thaumcraft.api.research.ResearchCategories"), "researchCategories");
        int entries = 0;
        for (Object c : cats.values()) entries += ((Map<?, ?>) field(c, "research")).size();
        var p = player();
        Class<?> mgr = cls("thaumcraft.common.lib.research.ResearchManager"), caps = cls("thaumcraft.api.capabilities.ThaumcraftCapabilities");
        Object k = call(caps, "getKnowledge", p);
        if (k == null) return "the player has no knowledge capability";
        boolean before = (boolean) call(caps, "knowsResearchStrict", p, new String[]{"BASEAUROMANCY"});
        learn(p, "BASEAUROMANCY");
        boolean after = (boolean) call(caps, "knowsResearchStrict", p, new String[]{"BASEAUROMANCY"});
        RESULT.put("research", cats.size() + " categories " + cats.keySet() + ", " + entries + " entries; BASEAUROMANCY known before " + before + ", after completing " + after);
        return cats.isEmpty() || entries == 0 ? "no research parsed" : after ? null : "completing research did not stick";
    }

    // ---- 6. a crucible recipe is found from its aspects and catalyst once the player knows its research
    private static String crucibleRecipe() throws Throwable {
        Map<?, ?> all = (Map<?, ?>) call(cls("thaumcraft.api.ThaumcraftApi"), "getCraftingRecipes");
        Class<?> crc = cls("thaumcraft.api.crafting.CrucibleRecipe");
        var p = player();
        int n = 0, found = 0;
        String first = null, bad = null;
        for (Object r : all.values()) {
            if (!crc.isInstance(r)) continue;
            n++;
            Object cat = call(r, "getCatalyst");
            var stacks = (legacybridge.v1122.net.minecraft.item.ItemStack[]) call(cat, "func_193365_a");
            if (stacks.length == 0) continue;
            String key = (String) call(r, "getResearch");
            learn(p, key);
            Object hit = call(cls("thaumcraft.common.lib.crafting.ThaumcraftCraftingManager"), "findMatchingCrucibleRecipe", p, call(r, "getAspects"), stacks[0]);
            var out = (legacybridge.v1122.net.minecraft.item.ItemStack) call(r, "getRecipeOutput");
            if (hit != null) { found++; if (first == null) first = out.func_77973_b().getRegistryName() + " x" + out.func_190916_E(); }
            else if (bad == null) bad = out.func_77973_b().getRegistryName() + " (research " + key + ") not found";
        }
        RESULT.put("crucibleRecipes", n + " crucible recipes, " + found + " found by their aspects and catalyst; first " + first + (bad == null ? "" : "; e.g. missed " + bad));
        return n == 0 ? "no crucible recipes registered" : found < n ? found + " of " + n + " found: " + bad : null;
    }

    private static Object placeBlock(String name, int x, int z) throws Throwable {
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", name));
        BlockPos pos = new BlockPos(x, level.getMaxY() - 40, z);
        force(pos.getX() >> 4, pos.getZ() >> 4);
        level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        Object te = LegacySmokeMachines.place(level, pos, item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), 0);
        lastPos = pos;
        return te;
    }
    private static BlockPos lastPos, benchPos;
    private static Object benchTile;

    // ---- 7. the arcane workbench: its window opens, and the shaped arcane recipe lays its result in the result slot
    private static String arcaneWorkbench() throws Throwable {
        Object te = benchTile;
        if (te == null) return "no arcane workbench tile entity";
        BlockPos pos = benchPos;
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e05"), "[LegacyBridgeThaumaturge]"));
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        boolean opened = LegacyMenus.open(fake, pos, net.minecraft.core.Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(pos));
        var lp = player();
        var win = lp.field_71070_bA;
        String winName = win == null ? "none" : win.getClass().getSimpleName();
        if (!opened || !winName.equals("ContainerArcaneWorkbench")) return "window: opened " + opened + ", container " + winName;
        // the first arcane recipe that costs no crystals and whose research the player completes
        Class<?> arc = cls("thaumcraft.api.crafting.ShapedArcaneRecipe");
        Object chosen = null;
        int shaped = 0;
        var pool = new java.util.ArrayList<Object>(((Map<?, ?>) call(cls("thaumcraft.api.ThaumcraftApi"), "getCraftingRecipes")).values());
        pool.addAll(legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValuesCollection());
        for (Object r : pool) {
            if (!arc.isInstance(r)) continue;
            shaped++;
            if (chosen == null && ((Number) call(r, "getRecipeWidth")).intValue() <= 3 && ((Number) call(r, "getRecipeHeight")).intValue() <= 3) chosen = r;
        }
        Map<String, Integer> kinds = new TreeMap<>();
        for (Object r : pool) kinds.merge(r.getClass().getSimpleName(), 1, Integer::sum);
        RESULT.put("thaumcraftRecipeKinds", kinds.toString());
        if (chosen == null) return "no shaped arcane recipe of 3x3 or less among " + shaped;
        String key = (String) call(chosen, "getResearch");
        learn(lp, key);
        var grid = (legacybridge.v1122.net.minecraft.inventory.InventoryCrafting) field(te, "inventoryCraft");
        int w = ((Number) call(chosen, "getRecipeWidth")).intValue();
        var ings = (java.util.List<?>) call(chosen, "func_192400_c");
        for (int i = 0; i < ings.size(); i++) {
            var st = (legacybridge.v1122.net.minecraft.item.ItemStack[]) call(ings.get(i), "func_193365_a");
            if (st.length > 0) grid.func_70299_a((i / w) * 3 + i % w, st[0].func_77946_l());
        }
        Object crystals = call(chosen, "getCrystals");
        if (crystals != null) {
            Class<?> aspectCls = cls("thaumcraft.api.aspects.Aspect");
            var primals = (java.util.List<?>) call(aspectCls, "getPrimalAspects");
            for (int i = 0; i < primals.size(); i++) {
                int amount = ((Number) call(crystals, "getAmount", primals.get(i))).intValue();
                if (amount > 0) grid.func_70299_a(9 + i, (legacybridge.v1122.net.minecraft.item.ItemStack) call(cls("thaumcraft.api.ThaumcraftApiHelper"), "makeCrystal", primals.get(i), amount));
            }
        }
        var found = call(cls("thaumcraft.common.lib.crafting.ThaumcraftCraftingManager"), "findMatchingArcaneRecipe", grid, lp);
        var direct = (legacybridge.v1122.net.minecraft.item.ItemStack) call(cls("thaumcraft.common.lib.crafting.ThaumcraftCraftingManager"), "findMatchingArcaneRecipeResult", grid, lp);
        var w0 = LegacyWorlds.get(level);
        var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
        Class<?> aura = cls("thaumcraft.common.world.aura.AuraHandler");
        var lchunk = level.getChunkAt(pos);
        boolean pending = lchunk.getData(LegacyWorldGen.PENDING);
        boolean hadAura = call(aura, "getAuraChunk", 0, pos.getX() >> 4, pos.getZ() >> 4) != null;
        StringBuilder auras = new StringBuilder();
        for (var e : ((Map<?, ?>) field(aura, "auras")).entrySet()) auras.append("dim ").append(e.getKey()).append(": ").append(((Map<?, ?>) call(e.getValue(), "getAuraChunks")).size()).append(" aura chunks; ");
        RESULT.put("auraWorlds", auras + "workbench dimension " + w0.field_73011_w.getDimension() + ", chunk " + (pos.getX() >> 4) + "," + (pos.getZ() >> 4));
        if (!hadAura) { // a chunk saved by an earlier run: Thaumcraft restores its aura from ChunkDataEvent.Load, which the bridge does not post (K24)
            call(aura, "generateAura", w0.func_175726_f(lpos), new java.util.Random(1));
            hadAura = call(aura, "getAuraChunk", 0, pos.getX() >> 4, pos.getZ() >> 4) != null;
            RESULT.put("auraRegenerated", "true");
        }
        float visBefore = (float) call(aura, "getVis", w0, lpos);
        call(aura, "addVis", w0, lpos, 2000f); // the recipe's vis comes from the chunk's aura
        float visAfter = (float) call(aura, "getVis", w0, lpos);
        win.func_75130_a(grid); // onCraftMatrixChanged
        var result = ((legacybridge.v1122.net.minecraft.inventory.InventoryCraftResult) field(win, "craftResult")).func_70301_a(0);
        var want = (legacybridge.v1122.net.minecraft.item.ItemStack) call(chosen, "func_77571_b");
        RESULT.put("arcaneWorkbench", "window " + winName + "; recipe for " + want.func_77973_b().getRegistryName() + " (research " + key + ", " + ings.size() + " ingredients) found " + (found != null) + " (result " + (direct == null || direct.func_190926_b() ? "empty" : direct.func_77973_b().getRegistryName()) + "); chunk generated " + !pending + ", aura chunk " + hadAura + ", vis " + visBefore + " -> " + visAfter + ", result slot " + (result == null || result.func_190926_b() ? "empty" : result.func_77973_b().getRegistryName() + " x" + result.func_190916_E()));
        win.func_75134_a(lp);
        lp.field_71070_bA = lp.field_71069_bz;
        if (found == null) return "findMatchingArcaneRecipe found nothing for the recipe's own ingredients";
        return result == null || result.func_190926_b() ? "result slot stayed empty" : null;
    }

    // ---- 8. the research table opens its window
    private static String researchTable() throws Throwable {
        Object te = placeBlock("research_table", 1708, 1700);
        if (te == null) return "no research table tile entity";
        BlockPos pos = lastPos;
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e05"), "[LegacyBridgeThaumaturge]"));
        fake.setPos(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5);
        boolean opened = LegacyMenus.open(fake, pos, net.minecraft.core.Direction.UP, net.minecraft.world.phys.Vec3.atCenterOf(pos));
        var lp = player();
        var win = lp.field_71070_bA;
        RESULT.put("researchTable", "tile " + te.getClass().getSimpleName() + ", opened " + opened + ", container " + (win == null ? "none" : win.getClass().getSimpleName() + " with " + win.field_75151_b.size() + " slots"));
        if (win != null) { win.func_75134_a(lp); lp.field_71070_bA = lp.field_71069_bz; }
        return opened && win != lp.field_71069_bz && win != null ? null : "the research table window did not open";
    }

    // ---- 8b. using the thaumometer on a block scans it, once per kind
    private static String thaumometer() throws Throwable {
        placeBlock("ore_cinnabar", 1716, 1700);
        BlockPos pos = lastPos;
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e06"), "[LegacyBridgeScanner]"));
        var p = LegacyMenus.player(fake);
        var stack = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "thaumometer")));
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
        fake.snapTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, 0F, 90F); // on the ore, looking straight down
        Class<?> scans = cls("thaumcraft.api.research.ScanningManager");
        Object at = toLegacy(pos);
        boolean before = (boolean) call(scans, "isThingStillScannable", p, at);
        stack.use(level, fake, net.minecraft.world.InteractionHand.MAIN_HAND);
        boolean after = (boolean) call(scans, "isThingStillScannable", p, at);
        RESULT.put("thaumometer", "ore scannable before " + before + ", after " + after);
        return before && !after ? null : "scanning the ore did not count: " + RESULT.get("thaumometer");
    }

    // ---- 8c. using it on a vanilla mob or a dropped item teaches the player that kind and gives observation points; other queries still see no vanilla mob
    private static String thaumometerMobs() throws Throwable {
        int x = 1716, y = level.getMaxY() - 40, z = 1703; // the ore's chunk: forced since server start, so it holds entities by now
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0e06"), "[LegacyBridgeScanner]"));
        var stack = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("thaumcraft", "thaumometer")));
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
        for (BlockPos b : BlockPos.betweenClosed(x - 2, y, z, x + 2, y + 3, z + 6)) level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos b : BlockPos.betweenClosed(x - 2, y - 1, z, x + 2, y - 1, z + 6)) level.setBlock(b, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
        var area = new net.minecraft.world.phys.AABB(new BlockPos(x, y, z)).inflate(12);
        var cow = net.minecraft.world.entity.EntityTypes.COW.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        var golem = net.minecraft.world.entity.EntityTypes.IRON_GOLEM.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND); // renamed since 1.12.2; "f_golem" goes by its class
        var item = new net.minecraft.world.entity.item.ItemEntity(level, 0, 0, 0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND));
        var bad = new StringBuilder();
        var seen = new TreeMap<String, String>();
        for (var target : new net.minecraft.world.entity.Entity[]{cow, golem, item}) {
            String[] keys = target == cow ? new String[]{"!Cow", "!effect.speed"} : target == golem ? new String[]{"!VillagerGolem", "f_golem"} : new String[]{"!minecraft:diamond0"};
            for (var old : level.getEntities((net.minecraft.world.entity.Entity) null, area)) old.discard();
            target.snapTo(x + 0.5, y, z + 4.5, 0F, 0F);
            level.addFreshEntity(target);
            if (target == cow) cow.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SPEED, 1200));
            fake.snapTo(x + 0.5, y, z + 0.5, 0F, target == item ? 20F : 0F); // four blocks away, facing it
            var p = LegacyMenus.player(fake);
            String before = known(p, keys);
            int points = observations(p);
            Object aimed = call(cls("thaumcraft.common.lib.utils.EntityUtils"), "getPointedEntity", LegacyWorlds.get(level), p, 1.0, 9.0, 0F, true);
            String saw = "aimed at " + aimed + ", target in the world " + level.getEntities((net.minecraft.world.entity.Entity) null, area).contains(target);
            stack.use(level, fake, net.minecraft.world.InteractionHand.MAIN_HAND);
            String after = known(p, keys);
            int gained = observations(p) - points;
            seen.put(String.join("+", keys), before + " -> " + after + ", observation points +" + gained);
            if (before.contains("true") || after.contains("false") || gained <= 0) bad.append(String.join("+", keys)).append(' ').append(before).append(" -> ").append(after).append(" points +").append(gained).append(" (").append(saw).append("); ");
            if (target != item) {
                var box = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(area.minX, area.minY, area.minZ, area.maxX, area.maxY, area.maxZ);
                var others = LegacyWorlds.get(level).func_72839_b(p, box);
                if (others.size() != 1) bad.append("an ordinary query sees ").append(others).append(" (want the mob, once); ");
            }
            if (target.isRemoved()) bad.append("the target is gone; ");
            target.discard();
        }
        RESULT.put("thaumometerMobs", seen.toString());
        return bad.length() == 0 ? null : bad.toString();
    }

    private static String known(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p, String... keys) throws Throwable {
        var out = new java.util.ArrayList<Object>();
        for (String k : keys) out.add(call(cls("thaumcraft.api.capabilities.ThaumcraftCapabilities"), "knowsResearchStrict", p, new String[]{k}));
        return out.toString();
    }

    /** The player's raw observation points over all research categories. */
    private static int observations(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) throws Throwable {
        Object k = call(cls("thaumcraft.api.capabilities.ThaumcraftCapabilities"), "getKnowledge", p);
        Object type = field(cls("thaumcraft.api.capabilities.IPlayerKnowledge$EnumKnowledgeType"), "OBSERVATION");
        int n = 0;
        for (Object c : ((Map<?, ?>) field(cls("thaumcraft.api.research.ResearchCategories"), "researchCategories")).values()) n += ((Number) call(k, "getKnowledgeRaw", type, c)).intValue();
        return n;
    }

    // ---- 9b. Thaumcraft's own biome is in the overworld (K25): found by the game's locate, decorated by Thaumcraft, and its Pechs and Wisps spawn there
    private static String magicalForest() throws Throwable {
        var id = Identifier.fromNamespaceAndPath("thaumcraft", "magical_forest");
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, id);
        long started = System.nanoTime();
        var found = level.findClosestBiome3d(h -> h.is(key), new BlockPos(20000, 64, 20000), 12800, 64, 64); // far out: the world is kept between runs, and chunks made before the biome existed never get it
        if (found == null) return "no Magical Forest within 12800 blocks of 20000,20000";
        // the middle of the area found, so that whole chunks are inside it
        BlockPos at = found.getFirst();
        int cx = at.getX() >> 4, cz = at.getZ() >> 4;
        for (int x = cx - 3; x <= cx + 3; x++) for (int z = cz - 3; z <= cz + 3; z++) { force(x, z); level.getChunk(x, z); }
        for (int i = 0; i < 60; i++) LegacyWorldGen.tick(level);
        Map<String, Integer> counts = new TreeMap<>();
        int columns = 0, surface = 0;
        BlockPos inside = null;
        for (int x = (cx - 2) * 16; x < (cx + 3) * 16; x++) for (int z = (cz - 2) * 16; z < (cz + 3) * 16; z++) {
            columns++;
            int top = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (!level.getBiome(new BlockPos(x, top, z)).is(key)) continue;
            surface++;
            if (inside == null || level.getBlockState(new BlockPos(x, top - 1, z)).is(net.minecraft.world.level.block.Blocks.GRASS_BLOCK)) inside = new BlockPos(x, top, z);
            for (int y = 60; y < Math.min(level.getMaxY(), top + 30); y++) {
                var st = level.getBlockState(new BlockPos(x, y, z));
                String n = BuiltInRegistries.BLOCK.getKey(st.getBlock()).toString();
                if (n.startsWith("thaumcraft:log_") || n.startsWith("thaumcraft:leaves") || n.contains("shimmerleaf") || n.contains("vishroom") || n.contains("mushroom") || n.equals("minecraft:oak_log") || n.equals("minecraft:mossy_cobblestone")
                        || n.equals("minecraft:short_grass") || st.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS)) counts.merge(n, 1, Integer::sum);
            }
        }
        if (inside == null) return "located at " + at + " but no surface column has the biome";
        var world = LegacyWorlds.get(level);
        var legacy = world.func_180494_b(new legacybridge.v1122.net.minecraft.util.math.BlockPos(inside.getX(), inside.getY(), inside.getZ()));
        boolean own = legacy == field(cls("thaumcraft.common.world.biomes.BiomeHandler"), "MAGICAL_FOREST");
        int number = legacybridge.v1122.net.minecraft.world.biome.Biome.func_185362_a(legacy);
        boolean roundTrip = legacybridge.v1122.net.minecraft.world.biome.Biome.func_150568_d(number) == legacy;
        // its own spawn lists: monsters need the dark, so the sky is darkened as at midnight for these tries (the next tick sets it back)
        int mobs = 0, day = darken(11), light = level.getMaxLocalRawBrightness(inside);
        try { for (int i = 0; i < 2000 && mobs == 0; i++) mobs += LegacySpawner.attempt(level, inside, java.util.List.of(), true, 2, 8); } finally { darken(day); }
        RESULT.put("magicalForest", "found at " + at.toShortString() + " in " + (System.nanoTime() - started) / 1_000_000 + " ms; " + surface + " of " + columns + " columns; blocks " + counts + "; legacy biome is Thaumcraft's own " + own + ", number " + number + " maps back " + roundTrip
                + "; own mobs spawned " + mobs + (LegacySpawner.emptied(legacy) ? " from its lists as they were before a spawner mod emptied them" : "") + " (light " + light + ", difficulty " + level.getDifficulty() + ")");
        if (!own || !roundTrip) return "World.getBiome does not give Thaumcraft's own biome";
        if (surface < 100) return "only " + surface + " columns of the biome around the place found";
        int grown = counts.entrySet().stream().filter(e -> e.getKey().contains("log")).mapToInt(Map.Entry::getValue).sum();
        if (grown < 20) return "the biome's trees did not grow: " + counts;
        if (counts.keySet().stream().noneMatch(k -> k.contains("vishroom"))) return "no vishrooms grew by the trees: " + counts;
        if (!counts.containsKey("minecraft:short_grass")) return "no grass grew: " + counts;
        return mobs > 0 ? null : "none of the biome's own mobs (Pech, Wisp) spawned in the dark";
    }

    // ---- 9. Thaumcraft's own world generator (it picks the trees by the bridge's biome numbers) grows greatwood and silverwood in forests
    private static final int GROUND = 170;
    private static String naturalTrees() throws Throwable {
        Class<?> gen = cls("thaumcraft.common.world.ThaumcraftWorldGenerator");
        var w = LegacyWorlds.get(level);
        Map<String, Integer> counts = new TreeMap<>();
        int forests = 0, yes = 0;
        for (int i = 0; i < 60 && forests < 8; i++) {
            BlockPos p = new BlockPos(9000 + i * 96, 100, 9000);
            force(p.getX() >> 4, p.getZ() >> 4);
            if (!level.getBiome(p).is(net.minecraft.tags.BiomeTags.IS_FOREST)) continue;
            forests++;
            int cx = p.getX() >> 4, cz = p.getZ() >> 4;
            for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) force(cx + dx, cz + dz);
            // level grass high over the forest: the trees of earlier runs left holes in the natural ground (the world is kept)
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos((cx - 1) * 16, GROUND - 2, (cz - 1) * 16), new BlockPos((cx + 2) * 16 - 1, GROUND + 60, (cz + 2) * 16 - 1)))
                level.setBlock(q, (q.getY() < GROUND ? net.minecraft.world.level.block.Blocks.DIRT : q.getY() == GROUND ? net.minecraft.world.level.block.Blocks.GRASS_BLOCK : net.minecraft.world.level.block.Blocks.AIR).defaultBlockState(), 2);
            if (!level.getBiome(p.atY(GROUND + 1)).is(net.minecraft.tags.BiomeTags.IS_FOREST)) return "the biome above the forest is " + level.getBiome(p.atY(GROUND + 1)).unwrapKey();
            // until each has grown (the generator says yes by a chance the biome sets)
            boolean great = false, silver = false;
            for (int k = 0; k < 1000 && !(great && silver); k++) {
                if (!great && (boolean) call(gen, "generateGreatwood", w, new java.util.Random(k), cx, cz)) { great = true; yes++; }
                if (!silver) silver = (boolean) call(gen, "generateSilverwood", w, new java.util.Random(k + 1000), cx, cz);
            }
            for (BlockPos q : BlockPos.betweenClosed(new BlockPos((cx - 1) * 16, GROUND - 2, (cz - 1) * 16), new BlockPos((cx + 2) * 16 - 1, GROUND + 60, (cz + 2) * 16 - 1))) {
                var id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(q).getBlock());
                if (id.getNamespace().equals("thaumcraft") && id.getPath().startsWith("log_")) counts.merge(id.getPath(), 1, Integer::sum);
            }
            if (counts.containsKey("log_greatwood") && counts.containsKey("log_silverwood")) break;
        }
        RESULT.put("naturalTrees", forests + " forest chunks, greatwood generator said yes " + yes + " times; logs grown: " + counts);
        if (forests == 0) return "no forest biome found";
        return counts.containsKey("log_greatwood") && counts.containsKey("log_silverwood") ? null : "greatwood/silverwood missing: " + counts;
    }

    // ---- K24: a chunk's aura goes through ChunkDataEvent.Save into the legacy saved data, and comes back through Load when the chunk is read from disk
    private static String chunkData() throws Throwable {
        if (benchPos == null) return "no bench chunk";
        int cx = benchPos.getX() >> 4, cz = benchPos.getZ() >> 4;
        Class<?> aura = cls("thaumcraft.common.world.aura.AuraHandler");
        Object before = call(aura, "getAuraChunk", 0, cx, cz);
        if (before == null) return "no aura chunk to save";
        short base = ((Number) call(before, "getBase")).shortValue();
        var chunk = level.getChunk(cx, cz);
        var bus = net.neoforged.neoforge.common.NeoForge.EVENT_BUS;
        bus.post(new net.neoforged.neoforge.event.level.ChunkDataEvent.Save(chunk, level, net.minecraft.world.level.chunk.storage.SerializableChunkData.copyOf(level, chunk)));
        var stored = LegacyWorlds.get(level).getPerWorldStorage().func_75742_a(LegacyChunkData.class, LegacyChunkData.NAME + "_" + (cx >> 5) + "_" + (cz >> 5)); // its region's file
        boolean saved = stored != null && ((legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) stored.func_189551_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound())).func_74764_b(cx + "," + cz);
        call(aura, "removeAuraChunk", 0, cx, cz);
        boolean gone = call(aura, "getAuraChunk", 0, cx, cz) == null;
        bus.post(new net.neoforged.neoforge.event.level.ChunkEvent.Load(chunk, false)); // as a chunk read from disk
        Object after = call(aura, "getAuraChunk", 0, cx, cz);
        short base2 = after == null ? -1 : ((Number) call(after, "getBase")).shortValue();
        RESULT.put("chunkData", "chunk " + cx + "," + cz + ": saved " + saved + ", aura removed " + gone + ", aura after load " + (after != null) + ", base " + base + " -> " + base2);
        if (!saved) return "the aura was not saved by ChunkDataEvent.Save";
        return after != null && base2 == base ? null : "the aura did not come back through ChunkDataEvent.Load";
    }

    /** After the world generator's ticks: Thaumcraft's own ores are in the fresh chunks LegacySmokeWorldGen generated. */
    static void finish() {
        if (level == null) { RESULT.putIfAbsent("status", "ok"); return; }
        step("arcaneWorkbench", LegacySmokeThaumcraft::arcaneWorkbench);
        step("chunkData", LegacySmokeThaumcraft::chunkData);
        step("thaumometerMobs", LegacySmokeThaumcraft::thaumometerMobs);
        step("mobs", LegacySmokeThaumcraft::mobs);
        step("ai", LegacySmokeThaumcraft::ai);
        step("naturalSpawns", LegacySmokeThaumcraft::naturalSpawns);
        step("infusion", LegacySmokeThaumcraft::infusion);
        step("golems", LegacySmokeThaumcraft::golems);
        step("taint", LegacySmokeThaumcraft::taint);
        step("wands", LegacySmokeThaumcraft::wands);
        step("wandClick", LegacySmokeThaumcraft::wandClick);
        step("taintMobs", LegacySmokeThaumcraft::taintMobs);
        step("pathfinding", LegacySmokeThaumcraft::pathWalk);
        step("worldgen", () -> {
            String chunk = LegacySmokeWorldGen.RESULT.get("chunk");
            if (chunk == null) return "no fresh chunk";
            int cx = Integer.parseInt(chunk.split(",")[0]), cz = Integer.parseInt(chunk.split(",")[1]);
            Map<String, Integer> counts = new TreeMap<>();
            for (BlockPos p : BlockPos.betweenClosed(new BlockPos(cx * 16, level.getMinY(), cz * 16), new BlockPos(cx * 16 + 31, 100, cz * 16 + 31))) {
                var id = BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock());
                if (id.getNamespace().equals("thaumcraft")) counts.merge(id.getPath(), 1, Integer::sum);
            }
            RESULT.put("thaumcraftBlocksInNewChunks", counts.toString());
            return counts.keySet().stream().anyMatch(k -> k.startsWith("ore_")) ? null : "no Thaumcraft ore in the fresh chunks";
        });
        RESULT.put("mobsRemoved", String.valueOf(LegacySmokeStrays.clear(level, FORCED))); // the world is kept between runs
        for (long[] c : FORCED) level.setChunkForced((int) c[0], (int) c[1], false);
        RESULT.put("status", failed == null ? "ok" : failed + " failed");
    }
}
