package legacybridge.backend;

import legacybridge.v1122.net.minecraft.inventory.IInventory;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;

/**
 * OpenBlocks 1.8.1 (with OpenModsLib) through its own code: every block placed and its data saved, then the machines that need no
 * live player: breaker, placer and dropper on a redstone pulse, vacuum hopper, tank and bucket, sponge, bear trap, XP bottler and
 * enchanting table. Skipped (ok) without OpenBlocks. The area is cleared first (the smoke world is kept).
 */
final class LegacySmokeOpenBlocks {
    private LegacySmokeOpenBlocks() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final int X = 3200, Z = 2760, STEP = 8, SPOTS = 11;
    private static ServerLevel level;
    private static String failed;
    private static int ticks;
    private static Object breaker, placer, dropper, hopper, trap, bottler, table;
    private static net.minecraft.world.entity.Mob caught;
    private static double caughtX;
    private static ItemEntity lying;
    private static boolean slimeChunk;

    private interface Check { String run() throws Throwable; }

    private static void step(String name, Check c) {
        try {
            String r = c.run();
            if (r != null) { RESULT.put(name + "Failed", r); if (failed == null) failed = name; }
        } catch (Throwable e) {
            RESULT.put(name + "Error", e.toString());
            LegacyBridgeMod.LOG.error("SMOKE openblocks: {} failed", name, e);
            if (failed == null) failed = name;
        }
    }

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("openblocks", path); }
    private static BlockPos spot(int i) { return new BlockPos(X + i * STEP, level.getMaxY() - 40, Z); }

    private static net.minecraft.server.level.ServerPlayer player(BlockPos p) {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0f16"), "[LegacyBridgeOpenBlocks]"));
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        fake.setPos(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
        return fake;
    }

    private static Object place(String name, BlockPos p) {
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id(name));
        return LegacySmokeMachines.place(level, p, item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), 0, player(p.south(2)));
    }

    private static IInventory inventory(Object te) throws ReflectiveOperationException { return (IInventory) call(te, "getInventory"); }
    private static ItemStack legacy(net.minecraft.world.item.Item i, int n) { return LegacyStacks.toLegacy(new net.minecraft.world.item.ItemStack(i, n)); }
    private static String contents(IInventory inv) {
        var sb = new StringBuilder();
        for (int i = 0; i < inv.func_70302_i_(); i++) {
            var s = inv.func_70301_a(i);
            if (!s.func_190926_b()) sb.append(i).append(':').append(s.func_190916_E()).append('x').append(s.func_77973_b().getRegistryName()).append(s.func_77948_v() ? "(enchanted) " : " ");
        }
        return sb.toString();
    }
    /** The block in front of a breaker or placer. */
    private static BlockPos front(Object te) throws ReflectiveOperationException {
        var p = ((legacybridge.v1122.net.minecraft.tileentity.TileEntity) te).func_174877_v();
        var f = (EnumFacing) call(te, "getFront");
        return new BlockPos(p.func_177958_n(), p.func_177956_o(), p.func_177952_p()).relative(Direction.from3DDataValue(f.ordinal()));
    }
    /** A redstone block beside it, not in front. */
    private static void power(Object te) throws ReflectiveOperationException {
        var p = ((legacybridge.v1122.net.minecraft.tileentity.TileEntity) te).func_174877_v();
        var at = new BlockPos(p.func_177958_n(), p.func_177956_o(), p.func_177952_p());
        level.setBlockAndUpdate(at.west().equals(front(te)) ? at.east() : at.west(), Blocks.REDSTONE_BLOCK.defaultBlockState());
    }

    static void run(ServerLevel l) {
        if (BuiltInRegistries.ITEM.getOptional(id("tank")).isEmpty()) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: OpenBlocks not loaded"); return; }
        level = l;
        for (int cx = (X - 5) >> 4; cx <= (X + SPOTS * STEP) >> 4; cx++) for (int cz = (Z - 5) >> 4; cz <= (Z + 5) >> 4; cz++) level.setChunkForced(cx, cz, true);
    }

    private static boolean ready() {
        for (int x = X - 5; x <= X + SPOTS * STEP; x += STEP) for (int dz = -5; dz <= 5; dz += 10) {
            var p = new BlockPos(x, 0, Z + dz);
            if (!level.isPositionEntityTicking(p) || !level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.pack(p))) return false;
        }
        return true;
    }

    private static void setup() {
        for (int i = 0; i < SPOTS; i++) {
            for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(spot(i)).inflate(STEP))) if (!(e instanceof net.minecraft.world.entity.player.Player)) e.discard();
            for (var p : BlockPos.betweenClosed(spot(i).offset(-3, -1, -4), spot(i).offset(4, 4, 4)))
                level.setBlock(p, (p.getY() < spot(i).getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
        }
        step("everyBlock", () -> { // one after the other in the same place
            int placed = 0, saved = 0;
            var bad = new java.util.ArrayList<String>();
            for (var b : LegacyRegistration.bridgedItems()) {
                if (!b.id().getNamespace().equals("openblocks") || !(b.modern() instanceof LegacyBridgeBlockItem)) continue;
                var at = spot(0);
                for (var p : BlockPos.betweenClosed(at.offset(-1, 0, -1), at.offset(1, 2, 1))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                var p = player(at.south(2));
                p.setItemInHand(InteractionHand.MAIN_HAND, LegacyContent.stack(b.modern(), 0));
                p.gameMode.useItemOn(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atBottomCenterOf(at), Direction.UP, at.below(), false));
                if (level.getBlockState(at).isAir()) { // it goes on a wall (XP shower)
                    level.setBlockAndUpdate(at.north(), Blocks.STONE.defaultBlockState());
                    p.gameMode.useItemOn(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(at).add(0, 0, -0.5), Direction.SOUTH, at.north(), false));
                }
                if (level.getBlockState(at).isAir()) { bad.add(b.id().getPath() + " not placed"); continue; }
                placed++;
                if (level.getBlockEntity(at) instanceof LegacyBridgeBlockEntity be && be.legacy() != null)
                    try { be.legacy().func_189515_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()); be.legacy().func_189517_E_(); saved++; }
                    catch (RuntimeException | LinkageError e) { bad.add(b.id().getPath() + " not saved: " + e); }
            }
            RESULT.put("everyBlock", placed + " blocks placed, " + saved + " with a tile entity that saves");
            level.setBlockAndUpdate(spot(0), Blocks.AIR.defaultBlockState());
            return bad.isEmpty() && saved > 15 ? null : bad.toString();
        });
        step("chestLoot", () -> { // OpenBlocks adds its glasses on LootTableLoadEvent: 1 in 5 dungeon chests
            var table = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(
                    net.minecraft.core.registries.Registries.LOOT_TABLE, Identifier.parse("minecraft:chests/simple_dungeon")));
            var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO)
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
            int with = 0;
            for (int i = 0; i < 500; i++) {
                var loot = table.getRandomItems(params);
                if (loot.stream().anyMatch(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).equals(id("technicolor_glasses")))) with++;
            }
            RESULT.put("chestLoot", with + " of 500 dungeon chests hold OpenBlocks' glasses");
            return with > 50 && with < 160 ? null : "expected about 100: " + with;
        });
        step("paintCanBar", () -> {
            var can = LegacyStacks.toModern((ItemStack) ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("paint_can"))).legacy().getClass()
                    .getMethod("createStack", int.class, int.class).invoke(null, 0xFF0000, 10));
            boolean visible = can.getItem().isBarVisible(can);
            RESULT.put("paintCanBar", "a third full: bar " + visible + ", width " + can.getItem().getBarWidth(can) + " of 13");
            return visible && can.getItem().getBarWidth(can) > 0 && can.getItem().getBarWidth(can) < 13 ? null : "no part-full bar";
        });
        step("armorSlot", () -> {
            var bag = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(id("sleeping_bag")));
            var p = player(spot(0));
            return bag.canEquip(net.minecraft.world.entity.EquipmentSlot.CHEST, p) && !bag.canEquip(net.minecraft.world.entity.EquipmentSlot.HEAD, p) ? null : "the sleeping bag's armour slot rule";
        });
        step("itemFluids", () -> { // as a modern pipe or machine reaches into the item
            // each in a slot, as a machine holds it: ItemAccess.forStack can't turn one item into another
            java.util.function.Function<String, net.neoforged.neoforge.transfer.access.ItemAccess> slot = path -> net.neoforged.neoforge.transfer.access.ItemAccess.forHandlerIndex(net.neoforged.neoforge.transfer.item.VanillaContainerWrapper.of(new net.minecraft.world.SimpleContainer(new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(id(path))))), 0);
            var tank = slot.apply("tank");
            var in = tank.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.ITEM);
            var bucket = slot.apply("xp_bucket");
            var out = bucket.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.ITEM);
            if (in == null || out == null) return "no fluid handler: tank " + in + ", bucket " + out;
            var water = net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.WATER);
            var xp = out.getResource(0);
            int filled, drained;
            try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) {
                filled = in.insert(0, water, 1000, tx);
                drained = xp.isEmpty() ? 0 : out.extract(0, xp, 1000, tx);
                tx.commit();
            }
            RESULT.put("itemFluids", "tank item took " + filled + " mB and holds " + in.getAmountAsInt(0) + "; XP bucket gave " + drained + " of " + xp.getFluid() + " and is now " + bucket.getResource().getItem());
            return filled == 1000 && in.getAmountAsInt(0) == 1000 && drained == 1000 && bucket.getResource().getItem() == Items.BUCKET ? null : "fluid in items";
        });
        step("slimalyzerSetup", () -> { // lying on the ground it switches itself to whether this is a slime chunk
            var at = spot(10);
            boolean slime = net.minecraft.world.level.levelgen.WorldgenRandom.seedSlimeChunk(at.getX() >> 4, at.getZ() >> 4, level.getSeed(), 987234911L).nextInt(10) == 0;
            var stack = legacy(BuiltInRegistries.ITEM.getValue(id("slimalyzer")), 1);
            var tag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
            tag.func_74757_a("Active", !slime);
            stack.func_77982_d(tag);
            lying = new ItemEntity(level, at.getX() + 0.5, at.getY() + 0.2, at.getZ() + 0.5, LegacyStacks.toModern(stack));
            slimeChunk = slime;
            level.addFreshEntity(lying);
            return null;
        });
        step("breakerSetup", () -> { breaker = place("block_breaker", spot(1)); level.setBlockAndUpdate(front(breaker), Blocks.COBBLESTONE.defaultBlockState()); return null; });
        step("placerSetup", () -> {
            placer = place("block_placer", spot(2));
            level.setBlockAndUpdate(front(placer), Blocks.AIR.defaultBlockState());
            inventory(placer).func_70299_a(0, legacy(Items.COBBLESTONE, 5));
            return null;
        });
        step("dropperSetup", () -> { dropper = place("item_dropper", spot(3).above(2)); inventory(dropper).func_70299_a(0, legacy(Items.APPLE, 5)); return null; });
        step("hopperSetup", () -> {
            hopper = place("vacuum_hopper", spot(4));
            var it = new ItemEntity(level, spot(4).getX() + 2.5, spot(4).getY() + 0.2, spot(4).getZ() + 0.5, new net.minecraft.world.item.ItemStack(Items.DIAMOND, 3));
            level.addFreshEntity(it);
            // three orbs worth 7, two of them in one entity as today's game merges them
            for (int i = 0; i < 3; i++) net.minecraft.world.entity.ExperienceOrb.awardWithDirection(level, new Vec3(spot(4).getX() + (i == 2 ? -1.5 : 2.5), spot(4).getY() + 0.2, spot(4).getZ() + 0.5), Vec3.ZERO, 7);
            return null;
        });
        step("tank", () -> {
            var te = place("tank", spot(5));
            var p = player(spot(5).south(2));
            p.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(Items.WATER_BUCKET));
            p.gameMode.useItemOn(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(spot(5)).add(0, 0, 0.5), Direction.SOUTH, spot(5), false));
            int in = (int) call(field(te, "tank"), "getFluidAmount");
            RESULT.put("tank", in + " mB after a water bucket, hand holds " + p.getMainHandItem());
            return in == 1000 && p.getMainHandItem().is(Items.BUCKET) ? null : "the bucket did not go into the tank";
        });
        step("sponge", () -> {
            var at = spot(6);
            for (var p : BlockPos.betweenClosed(at.offset(-2, 0, -2), at.offset(2, 0, 2))) if (!p.equals(at)) level.setBlock(p, Blocks.WATER.defaultBlockState(), 2);
            place("sponge", at);
            return null;
        });
        step("trapSetup", () -> {
            trap = place("beartrap", spot(7));
            caught = EntityTypes.PIG.create(level, EntitySpawnReason.COMMAND);
            caught.snapTo(spot(7).getX() + 0.5, spot(7).getY(), spot(7).getZ() + 0.5, 0F, 0F);
            level.addFreshEntity(caught);
            return null;
        });
        step("bottlerSetup", () -> {
            bottler = place("xp_bottler", spot(8));
            inventory(bottler).func_70299_a(0, legacy(Items.GLASS_BOTTLE, 2));
            int n = (int) call(field(bottler, "tank"), "fill", new FluidStack(FluidRegistry.getFluid("xpjuice"), 1000), true);
            return n > 0 ? null : "the bottler took no liquid XP";
        });
        step("tableSetup", () -> {
            table = place("auto_enchantment_table", spot(9));
            for (int dz = -1; dz <= 1; dz++) for (int dy = 0; dy <= 1; dy++) level.setBlockAndUpdate(spot(9).offset(2, dy, dz), Blocks.BOOKSHELF.defaultBlockState());
            inventory(table).func_70299_a(0, legacy(Items.DIAMOND_SWORD, 1));
            inventory(table).func_70299_a(2, legacy(Items.LAPIS_LAZULI, 3));
            call(field(table, "tank"), "fill", new FluidStack(FluidRegistry.getFluid("xpjuice"), 100000), true);
            return null;
        });
    }

    static void tick() {
        if (level == null || ticks == 0 && !ready()) return;
        if (ticks == 0) setup();
        if (ticks == 20) for (Object te : new Object[]{breaker, placer, dropper}) if (te != null) step("power", () -> {
            if (te == dropper) level.setBlockAndUpdate(spot(3).above(2).west(), Blocks.REDSTONE_BLOCK.defaultBlockState()); else power(te);
            return null;
        });
        if (ticks == 60 && caught != null) { caughtX = caught.getX(); caught.push(0.8, 0.2, 0); }
        ticks++;
    }

    static void finish() {
        if (level == null) { RESULT.putIfAbsent("status", "ok"); return; }
        if (ticks < 100) { RESULT.put("status", "failed: the test area was not ready in time (" + ticks + " ticks)"); return; }
        step("breaker", () -> { boolean gone = level.getBlockState(front(breaker)).isAir(); RESULT.put("breaker", "block in front broken: " + gone); return gone ? null : "a powered breaker broke nothing"; });
        step("placer", () -> { var s = level.getBlockState(front(placer)); RESULT.put("placer", "in front: " + s + ", left " + contents(inventory(placer))); return s.is(Blocks.COBBLESTONE) ? null : "a powered placer placed nothing"; });
        step("dropper", () -> {
            int n = level.getEntitiesOfClass(ItemEntity.class, new AABB(spot(3)).inflate(3), e -> e.getItem().is(Items.APPLE)).size();
            RESULT.put("dropper", n + " apples below, left " + contents(inventory(dropper)));
            return n > 0 ? null : "a powered dropper dropped nothing";
        });
        step("hopper", () -> { String in = contents(inventory(hopper)); RESULT.put("hopper", "holds " + in); return in.contains("diamond") ? null : "the vacuum hopper picked nothing up"; });
        step("hopperXp", () -> { // OpenBlocks: 20 mB for a point
            int in = (int) call(field(hopper, "tank"), "getFluidAmount");
            int left = level.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, new AABB(spot(4)).inflate(4)).size();
            RESULT.put("hopperXp", in + " mB from 21 points, " + left + " orbs left");
            return in == 420 && left == 0 ? null : "expected 420 mB and no orbs";
        });
        step("sponge", () -> {
            int water = 0;
            for (var p : BlockPos.betweenClosed(spot(6).offset(-2, 0, -2), spot(6).offset(2, 0, 2))) if (level.getBlockState(p).is(Blocks.WATER)) water++;
            RESULT.put("sponge", water + " water blocks left of 24");
            return water == 0 ? null : "the sponge left water";
        });
        step("slimalyzer", () -> {
            var tag = LegacyStacks.toLegacy(lying.getItem()).func_77978_p();
            RESULT.put("slimalyzer", "slime chunk " + slimeChunk + ", the dropped one says " + (tag != null && tag.func_74767_n("Active")));
            return tag != null && tag.func_74767_n("Active") == slimeChunk ? null : "a dropped slimalyzer does not tick";
        });
        step("trap", () -> {
            boolean shut = (boolean) call(trap, "isShut");
            RESULT.put("trap", "shut " + shut + ", the pig moved " + Math.abs(caught.getX() - caughtX) + " when pushed");
            return shut && Math.abs(caught.getX() - caughtX) < 0.3 ? null : "the bear trap does not hold a pig";
        });
        step("bottler", () -> { String in = contents(inventory(bottler)); RESULT.put("bottler", "holds " + in); return in.contains("experience_bottle") ? null : "no bottle was filled"; });
        step("table", () -> { String in = contents(inventory(table)); RESULT.put("table", "holds " + in + ", power " + call(field(table, "availablePower"), "get") + " of " + call(field(table, "powerLimit"), "get") + ", " + call(field(table, "tank"), "getFluidAmount") + " mB"); return in.contains("(enchanted)") ? null : "the sword was not enchanted"; });
        RESULT.put("status", failed == null ? "ok" : "failed: " + failed);
    }
}
