package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.charge;

/**
 * Gravitation Suite 3.1.1 (docs/GRAVISUITE-COMPLETION.md): each item doing what a player uses it for, through GraviSuite's
 * own code. Skipped (status ok, "skipped") without GraviSuite. Only in smoke mode. Flight is checked by multiplayer.sh.
 */
final class LegacySmokeGraviSuite {
    private LegacySmokeGraviSuite() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    static final String[] ITEMS = {"advancedchainsaw", "advanceddrill", "advancedjetpack", "advancedlappack", "advancednanochestplate",
            "gravichestplate", "gravitool", "ultimatelappack", "vajra", "crafting"};
    private static final BlockPos BASE = new BlockPos(640, 0, 640); // y from the world's top; the smoke world is kept, so these spots are its own

    static void run(ServerLevel level) {
        if (BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("gravisuite", "vajra")).isEmpty()) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: GraviSuite not loaded"); return; }
        String failed = null;
        try {
            level.setChunkForced(BASE.getX() >> 4, BASE.getZ() >> 4, true);
            for (String f : new String[] {items(), recipes(level), drill(level), bigHoles(level), chainsaw(level), sheep(level), vajra(level), lappack(level), suits(level), gravitool(level)})
                if (failed == null) failed = f;
        } catch (Throwable t) {
            Throwable c = t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
            RESULT.put("error", c.toString());
            LegacyBridgeMod.LOG.error("SMOKE gravisuite: check failed", c);
            failed = "error";
        }
        RESULT.put("status", failed == null ? "ok" : failed + " failed");
    }

    static net.minecraft.world.item.Item gs(String id) { return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("gravisuite", id)); }

    static ItemStack charged(String id, double charge) {
        var legacy = new legacybridge.v1122.net.minecraft.item.ItemStack(((LegacyBridgeItem) gs(id)).legacy());
        var nbt = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        nbt.func_74780_a("charge", charge);
        legacy.func_77982_d(nbt);
        return LegacyStacks.toModern(legacy);
    }

    /** A GraviSuite tool mode (the drill's DrillMode, the gravitool's GraviToolMode) set on the stack by GraviSuite's own code. */
    static ItemStack withMode(ItemStack stack, String saver, String enumName, String mode) throws ReflectiveOperationException {
        var l = LegacyStacks.toLegacy(stack);
        Class<?> c = ((LegacyBridgeItem) stack.getItem()).legacy().getClass();
        Class<?> e = Class.forName(c.getName() + "$" + enumName, true, c.getClassLoader());
        Object value = null;
        for (Object o : e.getEnumConstants()) if (((Enum<?>) o).name().equals(mode)) value = o;
        c.getMethod(saver, legacybridge.v1122.net.minecraft.item.ItemStack.class, e).invoke(null, l, value);
        return LegacyStacks.toModern(l);
    }

    private static net.minecraft.server.level.ServerPlayer player(ServerLevel level, BlockPos at, float yaw, float pitch) {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        fake.getInventory().clearContent();
        for (var s : new EquipmentSlot[] {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) fake.setItemSlot(s, ItemStack.EMPTY);
        fake.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, yaw, pitch);
        return fake;
    }

    private static int dropped(ServerLevel level, BlockPos around, net.minecraft.world.item.Item item) {
        int n = 0;
        java.util.List<String> other = new java.util.ArrayList<>();
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(around).inflate(3))) {
            if (e.getItem().is(item)) n += e.getItem().getCount();
            else other.add(String.valueOf(e.getItem()));
            e.discard();
        }
        if (!other.isEmpty()) RESULT.merge("otherDrops", other.toString(), (a, b) -> a + " " + b);
        return n;
    }

    private static void clear(ServerLevel level, BlockPos from, BlockPos to) {
        for (var p : BlockPos.betweenClosed(from, to)) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
    }

    /** Every item is there, named from GraviSuite's language file (the crafting parts and gravitool modes too). */
    private static String items() {
        StringBuilder out = new StringBuilder();
        boolean ok = true;
        for (String id : ITEMS) {
            var item = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("gravisuite", id)).orElse(null);
            if (!(item instanceof LegacyBridgeItem b)) { out.append(id).append(" missing; "); ok = false; continue; }
            for (var sub : LegacyContent.subItems(b.legacy())) {
                String name = LegacyStacks.toModern(sub).getHoverName().getString();
                out.append(name).append(", ");
                if (sub.func_82833_r().startsWith("item.") || name.startsWith("item.") || name.contains("gravisuite.")) ok = false;
            }
        }
        RESULT.put("items", out.toString());
        // the colours of their names, by GraviSuite's own getRarity, and every other mod's: IC2's differ by variant, the Aether has its own
        String colours = new ItemStack(gs("vajra")).getRarity() + " " + new ItemStack(gs("advanceddrill")).getRarity();
        int variants = 0;
        for (var b : LegacyRegistration.bridgedItems()) for (var sub : LegacyContent.subItems(b.legacy())) {
            var m = LegacyStacks.toModern(sub);
            var shown = m.getHoverName().getStyle().getColor() != null ? m.getHoverName().getStyle().getColor() : net.minecraft.network.chat.TextColor.fromLegacyFormat(m.getRarity().color());
            var want = sub.func_77973_b().func_77613_e(new legacybridge.v1122.net.minecraft.item.ItemStack(b.legacy(), 1, sub.func_77960_j()));
            if (want != legacybridge.v1122.net.minecraft.item.EnumRarity.COMMON && !m.isEnchanted()) {
                variants++;
                if (!shown.equals(net.minecraft.network.chat.TextColor.fromLegacyFormat(net.minecraft.ChatFormatting.valueOf(want.field_77937_e.name())))) { colours += ", wrong: " + m; ok = false; }
            }
        }
        RESULT.put("colours", colours + ", items with a colour " + variants);
        ok &= colours.equals("EPIC UNCOMMON") && variants > 0;
        return ok ? null : "items";
    }

    /** Each item crafts from its GraviSuite recipe in the modern crafting grid (ingredients: each slot's first choice). */
    private static String recipes(ServerLevel level) {
        Map<String, String> out = new LinkedHashMap<>();
        boolean ok = true;
        for (String id : ITEMS) {
            String got = "no recipe";
            for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues()) {
                if (!(o instanceof legacybridge.v1122.net.minecraft.item.crafting.IRecipe r)) continue;
                var res = r.func_77571_b();
                if (res == null || res.func_190926_b() || !LegacySmokeRecipes.stackName(LegacyStacks.toModern(res)).startsWith("gravisuite:" + id + "@")) continue;
                try {
                    var grid = LegacySmokeRecipes.grid(r);
                    got = LegacySmokeRecipes.craft(level, grid, null);
                } catch (RuntimeException | ReflectiveOperationException e) { got = "error " + e; }
                if (got.startsWith("gravisuite:" + id + "@")) break;
            }
            boolean crafted = got.startsWith("gravisuite:" + id + "@");
            ok &= crafted;
            out.put(id, crafted ? "ok" : got);
        }
        RESULT.put("recipes", out.toString());
        return ok ? null : "recipes";
    }

    /** The advanced drill digs stone faster than IC2's drill and pays charge for it. */
    private static String drill(ServerLevel level) {
        var fake = player(level, BASE.atY(level.getMaxY() - 40), 0, 0);
        var drill = charged("advanceddrill", 100000);
        var stone = Blocks.STONE.defaultBlockState();
        float speed = drill.getDestroySpeed(stone);
        float ic2 = LegacySmokeIc2.charged("drill", 30000).getDestroySpeed(stone);
        fake.setItemInHand(InteractionHand.MAIN_HAND, drill);
        drill.mineBlock(level, stone, BASE.atY(level.getMaxY() - 41), fake);
        double after = charge(fake.getMainHandItem());
        RESULT.put("drill", "speed on stone " + speed + " (IC2 drill " + ic2 + "), charge 100000 -> " + after);
        return speed > ic2 && after < 100000 ? null : "drill";
    }

    /** "Big holes" mode: one block broken by a player digs out the 3x3 face around it, each block dropping and costing charge. */
    private static String bigHoles(ServerLevel level) throws ReflectiveOperationException {
        BlockPos center = BASE.offset(4, level.getMaxY() - 40, 0);
        clear(level, center.offset(-2, -2, -1), center.offset(2, 2, 4));
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) level.setBlock(center.offset(dx, dy, 0), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(center.offset(0, -2, 2), Blocks.STONE.defaultBlockState(), 3);
        dropped(level, center, net.minecraft.world.item.Items.COBBLESTONE);
        // standing south of the wall, looking north at its centre
        var fake = player(level, center.offset(0, -1, 2), 180F, 0F);
        fake.snapTo(center.getX() + 0.5, center.getY() - fake.getEyeHeight() + 0.5, center.getZ() + 2.5, 180F, 0F);
        fake.setItemInHand(InteractionHand.MAIN_HAND, withMode(charged("advanceddrill", 100000), "saveDrillMode", "DrillMode", "BIG_HOLES"));
        int seen = NeoForgeWorldAccess.BREAK_EFFECTS.get();
        boolean broke = fake.gameMode.destroyBlock(center);
        seen = NeoForgeWorldAccess.BREAK_EFFECTS.get() - seen;
        int gone = 0;
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) if (level.getBlockState(center.offset(dx, dy, 0)).isAir()) gone++;
        double after = charge(fake.getMainHandItem());
        int drops = dropped(level, center, net.minecraft.world.item.Items.COBBLESTONE);
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        RESULT.put("bigHoles", "destroyBlock (false: the drill broke them itself) " + broke + ", " + gone + "/9 of the face dug, " + drops + " cobblestone dropped, " + seen + " blocks' particles and sound, charge 100000 -> " + after);
        return gone == 9 && seen == 9 && drops == 9 && after < 100000 - 8 * 100 ? null : "bigHoles";
    }

    /** The advanced chainsaw cuts logs on charge, and shears leaves (they drop as leaves) by its own code. */
    private static String chainsaw(ServerLevel level) {
        BlockPos at = BASE.offset(8, level.getMaxY() - 40, 0);
        clear(level, at.offset(-1, 0, -1), at.offset(1, 2, 1));
        var fake = player(level, at.south(), 180F, 0F);
        var saw = charged("advancedchainsaw", 100000);
        float logSpeed = saw.getDestroySpeed(Blocks.OAK_LOG.defaultBlockState());
        fake.setItemInHand(InteractionHand.MAIN_HAND, saw);
        saw.mineBlock(level, Blocks.OAK_LOG.defaultBlockState(), at, fake);
        double afterLog = charge(fake.getMainHandItem());
        level.setBlock(at, Blocks.OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true), 3);
        dropped(level, at, net.minecraft.world.item.Items.OAK_LEAVES);
        fake.gameMode.destroyBlock(at);
        int leaves = dropped(level, at, net.minecraft.world.item.Items.OAK_LEAVES);
        double afterLeaves = charge(fake.getMainHandItem());
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        RESULT.put("chainsaw", "log speed " + logSpeed + ", charge 100000 -> " + afterLog + "; leaves cut: " + leaves + " oak leaves dropped, charge -> " + afterLeaves);
        return logSpeed > 1 && afterLog < 100000 && leaves == 1 && afterLeaves < afterLog ? null : "chainsaw";
    }

    /** A click with the advanced chainsaw shears a sheep once: wool drops, charge is paid. */
    private static String sheep(ServerLevel level) {
        BlockPos at = BASE.offset(8, level.getMaxY() - 40, 6);
        clear(level, at.offset(-1, 0, -1), at.offset(1, 2, 1));
        dropped(level, at, net.minecraft.world.item.Items.WOOL.white());
        var sheep = net.minecraft.world.entity.EntityTypes.SHEEP.create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        sheep.setNoAi(true);
        sheep.setColor(net.minecraft.world.item.DyeColor.WHITE);
        sheep.snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0F, 0F);
        level.addFreshEntity(sheep);
        var fake = player(level, at.south(), 180F, 0F);
        fake.setItemInHand(InteractionHand.MAIN_HAND, charged("advancedchainsaw", 100000));
        fake.interactOn(sheep, InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO);
        int wool = dropped(level, at, net.minecraft.world.item.Items.WOOL.white());
        double after = charge(fake.getMainHandItem());
        boolean sheared = sheep.isSheared();
        fake.interactOn(sheep, InteractionHand.MAIN_HAND, net.minecraft.world.phys.Vec3.ZERO);
        int again = dropped(level, at, net.minecraft.world.item.Items.WOOL.white());
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        sheep.discard();
        RESULT.put("sheep", "sheared " + sheared + ", " + wool + " wool, charge 100000 -> " + after + ", a second click: " + again + " wool");
        return sheared && wool >= 1 && wool <= 3 && after < 100000 && again == 0 ? null : "sheep";
    }

    /** The vajra breaks even obsidian at once, drops it and pays charge. */
    private static String vajra(ServerLevel level) {
        BlockPos at = BASE.offset(12, level.getMaxY() - 40, 0);
        clear(level, at.offset(-1, 0, -1), at.offset(1, 2, 1));
        level.setBlock(at, Blocks.OBSIDIAN.defaultBlockState(), 3);
        dropped(level, at, net.minecraft.world.item.Items.OBSIDIAN);
        var fake = player(level, at.south(), 180F, 0F);
        var vajra = charged("vajra", 3_000_000);
        float speed = vajra.getDestroySpeed(Blocks.OBSIDIAN.defaultBlockState());
        fake.setItemInHand(InteractionHand.MAIN_HAND, vajra);
        boolean harvest = fake.hasCorrectToolForDrops(Blocks.OBSIDIAN.defaultBlockState());
        boolean broke = fake.gameMode.destroyBlock(at);
        int obsidian = dropped(level, at, net.minecraft.world.item.Items.OBSIDIAN);
        double after = charge(fake.getMainHandItem());
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        float newer = Math.min(vajra.getDestroySpeed(Blocks.TUFF.defaultBlockState()), Math.min(vajra.getDestroySpeed(Blocks.DEEPSLATE.defaultBlockState()), vajra.getDestroySpeed(Blocks.DEEPSLATE_IRON_ORE.defaultBlockState())));
        RESULT.put("vajraNewerBlocks", "slowest of tuff, deepslate, deepslate iron ore: " + newer);
        if (newer < 50) return "vajra on blocks newer than 1.12: " + newer;
        RESULT.put("vajra", "speed on obsidian " + speed + ", right tool " + harvest + ", destroyBlock " + broke + ", block now " + BuiltInRegistries.BLOCK.getKey(level.getBlockState(at).getBlock()) + ", " + obsidian + " obsidian dropped, charge 3000000 -> " + after);
        return speed >= 50 && level.getBlockState(at).isAir() && obsidian == 1 && after < 3_000_000 ? null : "vajra";
    }

    /** A worn lappack powers an empty tool: IC2's drill mines on the lappack's charge. */
    private static String lappack(ServerLevel level) {
        StringBuilder out = new StringBuilder();
        boolean ok = true;
        for (String id : new String[] {"advancedlappack", "ultimatelappack"}) {
            var fake = player(level, BASE.atY(level.getMaxY() - 40), 0, 0);
            fake.setItemSlot(EquipmentSlot.CHEST, charged(id, 1_000_000));
            var drill = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "drill")));
            fake.setItemInHand(InteractionHand.MAIN_HAND, drill);
            drill.mineBlock(level, Blocks.STONE.defaultBlockState(), BASE.atY(level.getMaxY() - 41), fake);
            double pack = charge(fake.getItemBySlot(EquipmentSlot.CHEST));
            out.append(id).append(" 1000000 -> ").append(pack).append(" after an empty drill mined stone; ");
            if (!(pack < 1_000_000)) ok = false;
            fake.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        }
        RESULT.put("lappack", out.toString().trim());
        return ok ? null : "lappack";
    }

    /** The chestplates take part of a 10-point hit and pay charge (IC2's electric armour rules, GraviSuite's ratios). */
    private static String suits(ServerLevel level) {
        StringBuilder out = new StringBuilder();
        boolean ok = true;
        var fake = player(level, BASE.atY(level.getMaxY() - 40), 0, 0);
        for (String id : new String[] {"gravichestplate", "advancednanochestplate"}) {
            String r = LegacySmokeMachines.suitDamage(fake, "gravisuite", id, 1.0e7);
            out.append(id).append(": ").append(r).append("; ");
            if (!r.startsWith("damage left ") || r.startsWith("damage left 10.0") || r.contains("charge 1.0E7 ")) ok = false;
        }
        RESULT.put("suits", out.toString().trim());
        return ok ? null : "suits";
    }

    /** The gravitool: hoe mode tills dirt, wrench mode turns an IC2 machine. */
    private static String gravitool(ServerLevel level) throws ReflectiveOperationException {
        BlockPos dirt = BASE.offset(16, level.getMaxY() - 41, 0);
        clear(level, dirt.offset(-1, 1, -1), dirt.offset(3, 3, 1));
        level.setBlock(dirt, Blocks.DIRT.defaultBlockState(), 3);
        var fake = player(level, dirt.above().south(), 180F, 45F);
        var hoe = withMode(charged("gravitool", 300000), "saveToolMode", "GraviToolMode", "HOE");
        fake.setItemInHand(InteractionHand.MAIN_HAND, hoe);
        fake.gameMode.useItemOn(fake, level, hoe, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(dirt).add(0, 0.5, 0), Direction.UP, dirt, false));
        String tilled = String.valueOf(BuiltInRegistries.BLOCK.getKey(level.getBlockState(dirt).getBlock()));
        double afterHoe = charge(fake.getMainHandItem());

        var te = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "te"));
        var legacyItem = (legacybridge.v1122.net.minecraft.item.ItemBlock) te.legacy();
        BlockPos mac = dirt.offset(2, 1, 0);
        level.setBlock(mac.below(), Blocks.STONE.defaultBlockState(), 3);
        Object machine = LegacySmokeMachines.place(level, mac, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.macerator"));
        Object facingBefore = LegacyMenus.method(machine, "getFacing").invoke(machine);
        var wrench = withMode(charged("gravitool", 300000), "saveToolMode", "GraviToolMode", "WRENCH");
        fake.snapTo(mac.getX() + 0.5, mac.getY(), mac.getZ() + 2.5, 180F, 0F);
        fake.setItemInHand(InteractionHand.MAIN_HAND, wrench);
        // the wrench turns the machine to face the side it is used on (a macerator only faces sideways)
        fake.getMainHandItem().onItemUseFirst(new net.minecraft.world.item.context.UseOnContext(fake, InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(mac).add(0.5, 0, 0), Direction.EAST, mac, false)));
        Object now = level.getBlockEntity(mac) instanceof LegacyBridgeBlockEntity be && be.legacy() != null ? be.legacy() : null;
        Object facingAfter = now == null ? "gone" : LegacyMenus.method(now, "getFacing").invoke(now);
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        // treetap mode: a wet resin spot on IC2's rubber wood turns dry and drops resin; screwdriver mode turns a vanilla block that has a facing (BlockHorizontal)
        BlockPos log = dirt.offset(0, 1, 6), glaze = dirt.offset(2, 1, 6);
        clear(level, log.offset(-1, -1, -1), glaze.offset(1, 3, 3));
        level.setBlock(log.below(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(glaze.below(), Blocks.STONE.defaultBlockState(), 3);
        var rubber = (legacybridge.v1122.net.minecraft.block.Block) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("ic2:rubber_wood"));
        for (Object st : rubber.func_176194_O().func_177619_a())
            if (st.toString().contains("wet_south")) LegacyWorlds.get(level).func_175656_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(log.getX(), log.getY(), log.getZ()), (legacybridge.v1122.net.minecraft.block.state.IBlockState) st);
        String logBefore = String.valueOf(level.getBlockState(log));
        var tap = withMode(charged("gravitool", 300000), "saveToolMode", "GraviToolMode", "TREETAP");
        fake.snapTo(log.getX() + 0.5, log.getY(), log.getZ() + 2.5, 0F, 0F);
        fake.setItemInHand(InteractionHand.MAIN_HAND, tap);
        fake.gameMode.useItemOn(fake, level, tap, InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(log).add(0, 0, 0.5), Direction.SOUTH, log, false));
        String logAfter = String.valueOf(level.getBlockState(log));
        int resin = 0;
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(log).inflate(4))) { if (e.getItem().getHoverName().getString().toLowerCase(java.util.Locale.ROOT).contains("resin")) resin += e.getItem().getCount(); e.discard(); }
        double afterTap = charge(fake.getMainHandItem());
        level.setBlock(glaze, BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace("white_glazed_terracotta")).defaultBlockState().setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH), 3);
        var screw = withMode(charged("gravitool", 300000), "saveToolMode", "GraviToolMode", "SCREWDRIVER");
        fake.snapTo(glaze.getX() + 0.5, glaze.getY(), glaze.getZ() + 2.5, 0F, 0F);
        fake.setItemInHand(InteractionHand.MAIN_HAND, screw);
        fake.getMainHandItem().onItemUseFirst(new net.minecraft.world.item.context.UseOnContext(fake, InteractionHand.MAIN_HAND,
                new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(glaze).add(0, 0, 0.5), Direction.SOUTH, glaze, false)));
        var turned = level.getBlockState(glaze).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        double afterScrew = charge(fake.getMainHandItem());
        fake.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        // Forge's own Block.rotateBlock / getValidRotations (K23) on the same vanilla block: cycle its facing, four valid rotations
        var lw = LegacyWorlds.get(level);
        var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(glaze.getX(), glaze.getY(), glaze.getZ());
        var lblock = lw.func_180495_p(lpos).func_177230_c();
        var valid = lblock.getValidRotations(lw, lpos);
        boolean forgeTurned = lblock.rotateBlock(lw, lpos, legacybridge.v1122.net.minecraft.util.EnumFacing.UP);
        var forgeFacing = level.getBlockState(glaze).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING);
        RESULT.put("rotateBlock", "valid " + (valid == null ? null : valid.length) + ", rotateBlock " + forgeTurned + ", facing " + turned + " -> " + forgeFacing);
        if (valid == null || valid.length != 4 || !forgeTurned || forgeFacing == turned) return "Block.rotateBlock";
        RESULT.put("gravitoolTap", "rubber " + logBefore + " -> " + logAfter + ", resin " + resin + ", charge 300000 -> " + afterTap);
        RESULT.put("gravitoolScrew", "glazed terracotta facing north -> " + turned + ", charge 300000 -> " + afterScrew);
        if (logBefore.equals(logAfter) || resin < 1 || afterTap >= 300000) return "gravitool treetap";
        if (turned == Direction.NORTH || afterScrew >= 300000) return "gravitool screwdriver";
        RESULT.put("gravitool", "hoe on dirt -> " + tilled + " (charge 300000 -> " + afterHoe + "); wrench on a macerator facing " + facingBefore + " -> " + facingAfter);
        return tilled.equals("minecraft:farmland") && afterHoe < 300000 && !String.valueOf(facingAfter).equals(String.valueOf(facingBefore)) ? null : "gravitool";
    }
}
