package legacybridge.backend;

import legacybridge.v1122.net.minecraft.item.ItemStack;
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
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;

/**
 * Hatchery 2.2.2 through its own code: the game's own chickens breeding with the mod's behaviour (they drop a hatchery egg,
 * no chick), a rooster with seeds fertilising a hen, that egg hatching in a nest, a net catching a chicken and putting it in
 * a nesting pen (which then lays) or back on the ground, and the machines from feather to power and prize egg.
 * Long timers are set short by reflection. Skipped (ok) without Hatchery. The areas are cleared first (the smoke world is kept).
 */
final class LegacySmokeHatchery {
    private LegacySmokeHatchery() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final int Z = 2760;
    private static ServerLevel level;
    private static String failed;
    private static BlockPos breedPos, roosterPos, nestPos, penPos, freePos;
    private static Object nest, pen, shredder, mixer, generator, neighbour, eggMachine;
    private static String hatchedFrom;
    private static boolean started;
    private static final List<Chicken> NETTED = new java.util.ArrayList<>();

    private interface Check { String run() throws Throwable; }

    private static void step(String name, Check c) {
        try {
            String r = c.run();
            if (r != null) { RESULT.put(name + "Failed", r); if (failed == null) failed = name; }
        } catch (Throwable e) {
            RESULT.put(name + "Error", e.toString());
            LegacyBridgeMod.LOG.error("SMOKE hatchery: {} failed", name, e);
            if (failed == null) failed = name;
        }
    }

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("hatchery", path); }
    private static ItemStack stack(String name, int count) { return new ItemStack(((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(id(name))).legacy(), count, 0); }

    private static void setInt(Object target, String name, int v) throws ReflectiveOperationException {
        for (Class<?> k = target.getClass(); k != null; k = k.getSuperclass())
            try { var f = k.getDeclaredField(name); f.setAccessible(true); f.setInt(target, v); return; } catch (NoSuchFieldException e) { /* next superclass */ }
        throw new NoSuchFieldException(name);
    }

    /** An empty walled pen on stone. */
    private static BlockPos pen(int x) {
        BlockPos at = new BlockPos(x, level.getMaxY() - 40, Z);
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(at).inflate(8))) if (!(e instanceof net.minecraft.world.entity.player.Player)) e.discard();
        for (int dx = -4; dx <= 4; dx++) for (int dz = -4; dz <= 4; dz++) for (int dy = -1; dy <= 3; dy++) {
            boolean wall = dy < 0 || dy < 2 && (Math.abs(dx) == 4 || Math.abs(dz) == 4);
            level.setBlockAndUpdate(at.offset(dx, dy, dz), (wall ? Blocks.STONE : Blocks.AIR).defaultBlockState());
        }
        return at;
    }

    private static Chicken chicken(BlockPos p) {
        var c = EntityTypes.CHICKEN.create(level, EntitySpawnReason.COMMAND);
        c.snapTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0F, 0F);
        level.addFreshEntity(c);
        return c;
    }

    private static Object place(String name, BlockPos p) {
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id(name));
        return LegacySmokeMachines.place(level, p, item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), 0, player(p.south(2)));
    }

    private static net.minecraft.server.level.ServerPlayer player(BlockPos p) {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0f15"), "[LegacyBridgeHatchery]"));
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        fake.setPos(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
        return fake;
    }

    private static Object use(net.minecraft.server.level.ServerPlayer p, BlockPos on) {
        p.setShiftKeyDown(level.getBlockState(on).is(((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("pen"))).getBlock())); // else the pen opens its window, as in 1.12.2
        return p.gameMode.useItemOn(p, level, p.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(on).add(0, 0.5, 0), Direction.UP, on, false));
    }

    private static List<ItemEntity> eggs(BlockPos at) {
        var egg = BuiltInRegistries.ITEM.getValue(id("hatcheryegg"));
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(at).inflate(6), e -> e.getItem().is(egg));
    }

    static void run(ServerLevel l) {
        if (BuiltInRegistries.ITEM.getOptional(id("hatcheryegg")).isEmpty()) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: Hatchery not loaded"); return; }
        level = l;
        for (int x = 3000; x <= 3080; x += 20) force(x);
    }

    private static void force(int x) { for (int cx = (x - 5) >> 4; cx <= (x + 5) >> 4; cx++) for (int cz = (Z - 5) >> 4; cz <= (Z + 5) >> 4; cz++) level.setChunkForced(cx, cz, true); }

    /** Once the areas hold their entities: before that, those of the last run aren't cleared and new ones aren't found. */
    private static void setup() {
        step("breedSetup", () -> {
            breedPos = pen(3000);
            for (int i = 0; i < 2; i++) chicken(breedPos.offset(i, 0, 0)).setInLove(null);
            return null;
        });
        step("roosterSetup", () -> {
            roosterPos = pen(3020);
            chicken(roosterPos.east());
            var world = LegacyWorlds.get(level);
            var cl = stack("hatcheryegg", 1).func_77973_b().getClass().getClassLoader();
            var r = (legacybridge.v1122.net.minecraft.entity.Entity) Class.forName("com.gendeathrow.hatchery.entities.EntityRooster", true, cl).getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
            r.func_70012_b(roosterPos.getX() + 0.5, roosterPos.getY(), roosterPos.getZ() + 0.5, 0F, 0F);
            call(r, "setSeeds", 20);
            return world.func_72838_d(r) ? null : "the rooster did not spawn";
        });
        step("nestSetup", () -> { nestPos = pen(3040); nest = place("nest", nestPos); return nest == null ? "no nest" : null; });
        step("net", () -> {
            penPos = pen(3060);
            pen = place("pen", penPos);
            freePos = penPos.offset(2, -1, 2);
            var log = new StringBuilder();
            for (BlockPos to : new BlockPos[]{penPos, freePos}) {
                var p = player(penPos.offset(-2, 0, -2));
                var c = chicken(penPos.offset(-1, 0, -2));
                p.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(stack("animalnet", 1)));
                log.append("catch ").append(p.interactOn(c, InteractionHand.MAIN_HAND, c.position()));
                log.append(" release ").append(use(p, to)).append("; ");
                NETTED.add(c);
            }
            boolean held = call(pen, "storedEntity") != null;
            int free = level.getEntitiesOfClass(Chicken.class, new AABB(freePos.above()).inflate(1), e -> !NETTED.contains(e)).size();
            RESULT.put("net", log + "pen holds a chicken " + held + ", chickens on the ground " + free);
            if (held) setInt(pen, "TimetoNextEgg", 5);
            return held && free == 1 ? null : "the netted chickens did not arrive";
        });
        step("netKeeps", () -> { // a creature let out of a net is the one that went in, also one 1.12.2 never had
            var p = player(penPos.offset(-2, 0, -2));
            var sheep = EntityTypes.SHEEP.create(level, EntitySpawnReason.COMMAND);
            sheep.setColor(net.minecraft.world.item.DyeColor.PURPLE);
            sheep.setCustomName(net.minecraft.network.chat.Component.literal("Dolly"));
            var fox = EntityTypes.FOX.create(level, EntitySpawnReason.COMMAND);
            fox.setAge(-3000);
            var log = new StringBuilder();
            for (net.minecraft.world.entity.LivingEntity c : new net.minecraft.world.entity.LivingEntity[]{sheep, fox}) {
                BlockPos to = penPos.offset(c == sheep ? -2 : 2, -1, c == sheep ? 2 : -2);
                c.snapTo(penPos.getX() + 0.5, penPos.getY() + 1, penPos.getZ() - 1.5, 0F, 0F);
                level.addFreshEntity(c);
                p.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(stack("animalnet", 1)));
                p.interactOn(c, InteractionHand.MAIN_HAND, c.position());
                use(p, to);
                for (var out : level.getEntitiesOfClass(c.getClass(), new AABB(to.above()).inflate(0.5), e -> e != c))
                    log.append(out.getName().getString()).append(out instanceof net.minecraft.world.entity.animal.sheep.Sheep s ? " " + s.getColor() : " baby " + out.isBaby()).append("; ");
                c.discard();
            }
            RESULT.put("netKeeps", log.toString());
            return log.toString().equals("Dolly purple; Fox baby true; ") ? null : "expected Dolly purple; Fox baby true;";
        });
        step("machineSetup", () -> {
            BlockPos m = pen(3080);
            shredder = place("shredder", m.offset(-3, 0, 0));
            call(field(shredder, "inputInventory"), "setStackInSlot", 0, new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151008_G, 4));
            mixer = place("fertilizer_mixer", m.offset(-1, 0, 0));
            call(field(mixer, "inputInventory"), "setStackInSlot", 0, stack("chickenmanure", 4));
            call(field(mixer, "waterTank"), "fillInternal", new FluidStack(FluidRegistry.WATER, 4000), true);
            generator = place("digester_generator", m.offset(1, 0, 0));
            call(field(generator, "fertlizerTank"), "fillInternal", new FluidStack(FluidRegistry.getFluid("liquid_fertilizer"), 1000), true);
            neighbour = place("shredder", m.offset(1, 0, 1)); // gets no energy but the generator's
            var p = player(m.offset(2, 0, 2));
            p.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(stack("chicken_machine", 1))); // its own item sets both halves
            use(p, m.offset(3, -1, 0));
            eggMachine = LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(m.getX() + 3, m.getY(), m.getZ()));
            if (eggMachine == null) return "the egg machine was not placed";
            var in = field(eggMachine, "inputInventory");
            call(in, "setStackInSlot", field(eggMachine, "EggInSlot"), new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151110_aK, 64));
            call(in, "setStackInSlot", field(eggMachine, "PlasticInSlot"), stack("plastic", 16));
            return null;
        });
    }

    static void tick() {
        if (level == null) return;
        if (!started) {
            for (int x = 3000; x <= 3080; x += 20) for (int dx = -5; dx <= 5; dx += 10) for (int dz = -5; dz <= 5; dz += 10)
                if (!level.isPositionEntityTicking(new BlockPos(x + dx, 0, Z + dz)) || !level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.pack(new BlockPos(x + dx, 0, Z + dz)))) return;
            started = true;
            setup();
        }
        if (hatchedFrom == null && nest != null && breedPos != null) step("nestEgg", () -> { // the egg the two chickens made goes into the nest by hand
            var found = eggs(breedPos);
            if (found.isEmpty()) return null;
            var p = player(nestPos.west());
            p.setItemInHand(InteractionHand.MAIN_HAND, found.getFirst().getItem().copy());
            hatchedFrom = found.getFirst().getItem().getHoverName().getString() + ", put in: " + use(p, nestPos);
            setInt(nest, "hatchingTick", 300); // hatches when the next look, one in 80 ticks, takes it past 300
            return null;
        });
        for (Object te : new Object[]{shredder, mixer, eggMachine}) if (te != null)
            try { call(field(te, "energy"), "setEnergyStored", 5000); } catch (ReflectiveOperationException e) { RESULT.put("energyError", e.toString()); }
    }

    private static String contents(Object te, String inventory) throws ReflectiveOperationException {
        var inv = field(te, inventory);
        var sb = new StringBuilder();
        for (int i = 0; i < (int) call(inv, "getSlots"); i++) {
            var st = (ItemStack) call(inv, "getStackInSlot", i);
            if (!st.func_190926_b()) sb.append(st.func_190916_E()).append('x').append(st.func_77973_b().getRegistryName()).append(' ');
        }
        return sb.toString();
    }

    private static int stored(Object te) throws ReflectiveOperationException { return (int) call(call(te, "getCapability", legacybridge.v1122.net.minecraftforge.energy.CapabilityEnergy.ENERGY, legacybridge.v1122.net.minecraft.util.EnumFacing.UP), "getEnergyStored"); }

    static void finish() {
        if (level == null) { RESULT.putIfAbsent("status", "ok"); return; }
        if (!started) { RESULT.put("status", "failed: the test areas never loaded"); return; }
        step("breed", () -> {
            int chicks = level.getEntitiesOfClass(Chicken.class, new AABB(breedPos).inflate(6), Chicken::isBaby).size();
            RESULT.put("breed", "two of the game's chickens in love: egg " + hatchedFrom + ", chicks " + chicks);
            return hatchedFrom != null && hatchedFrom.startsWith("Chicken Egg,") && chicks == 0 ? null : "expected an item named Chicken Egg and no chick";
        });
        step("rooster", () -> {
            int n = eggs(roosterPos).size();
            RESULT.put("rooster", "a rooster with seeds and a hen: " + n + " hatchery eggs");
            return n > 0 ? null : "the rooster and the hen made no egg";
        });
        step("nest", () -> {
            var out = level.getEntitiesOfClass(Chicken.class, new AABB(nestPos).inflate(6));
            RESULT.put("nest", "chickens hatched " + out.size() + ", chicks " + out.stream().filter(Chicken::isBaby).count());
            return out.size() == 1 && out.getFirst().isBaby() ? null : "the egg in the nest did not hatch into one chick";
        });
        step("netted", () -> { // a mod's setDead reaches the real chicken at the end of the tick
            long left = NETTED.stream().filter(c -> !c.isRemoved()).count();
            RESULT.put("netted", NETTED.size() + " chickens netted, " + left + " still standing");
            return NETTED.size() == 2 && left == 0 ? null : "a netted chicken is still there";
        });
        step("pen", () -> {
            String in = contents(pen, "inventory");
            RESULT.put("pen", "holds " + call(pen, "storedEntity") + ", laid " + in);
            return in.isEmpty() ? "the chicken in the nesting pen laid nothing" : null;
        });
        step("machines", () -> {
            String shred = contents(shredder, "outputInventory"), prize = contents(eggMachine, "outputInventory");
            int mixed = (int) call(call(mixer, "getFertilizerTank"), "getFluidAmount"), made = stored(generator), pushed = stored(neighbour);
            RESULT.put("machines", "shredder " + shred + "| mixer " + mixed + " mB fertilizer | generator " + made + " RF, shredder beside it " + pushed + " RF | egg machine " + prize);
            if (shred.isEmpty()) return "the shredder made nothing";
            if (mixed <= 0) return "the mixer made no fertilizer";
            if (pushed <= 0) return "the generator powered no machine beside it";
            return prize.contains("prize_egg") ? null : "the egg machine made no prize egg";
        });
        RESULT.put("status", failed == null ? "ok" : "failed: " + failed);
    }

    // ---- showcase (-PshowcaseHatchery=true): SHOTS=10
    private static BlockPos showAt;
    private static net.minecraft.world.entity.Entity showRooster;
    /** Block, how far right of the middle and which row. */
    private static final Object[][] SHOW = {{"nest", -5, 0}, {"pen", -3, 0}, {"shredder", -1, 0}, {"fertilizer_mixer", 1, 0}, {"digester_generator", 3, 0}, {"feeder", -5, -3}, {"nursery_block", -3, -3}, {"manure_block", -1, -3}, {"fertilized_dirt", 1, -3}, {"shredder", 3, -3}};

    private static void put(Object te, String inventory, int slot, ItemStack st) throws ReflectiveOperationException { call(field(te, inventory), "setStackInSlot", slot, st); }

    static void showcaseScene(net.minecraft.server.level.ServerPlayer sp) {
        try {
            level = (ServerLevel) sp.level();
            showAt = (LegacyShowcase.center() != null ? LegacyShowcase.center() : sp.blockPosition()).offset(-30, 40, -30); // in the open: light
            for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, new AABB(showAt).inflate(16))) if (e != sp) e.discard();
            for (int dx = -9; dx <= 9; dx++) for (int dz = -7; dz <= 7; dz++) for (int dy = -1; dy <= 4; dy++)
                level.setBlock(showAt.offset(dx, dy, dz), (dy < 0 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 3);
            for (var b : SHOW) place((String) b[0], showAt.offset((int) b[1], 0, (int) b[2]));
            var fake = player(showAt.offset(5, 0, 2));
            fake.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(stack("chicken_machine", 1)));
            use(fake, showAt.offset(5, -1, 0));
            fake.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(stack("hatcheryegg", 1)));
            use(fake, showAt.offset(-5, 0, 0));
            call(show(1), "trySetEntity", LegacyMobView.of(chicken(showAt.offset(-3, 0, 0))));
            put(show(1), "inventory", 0, new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151008_G, 5));
            put(show(2), "inputInventory", 0, new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151008_G, 40));
            put(show(3), "inputInventory", 0, stack("chickenmanure", 30));
            call(field(show(3), "waterTank"), "fillInternal", new FluidStack(FluidRegistry.WATER, 4000), true);
            call(field(show(4), "fertlizerTank"), "fillInternal", new FluidStack(FluidRegistry.getFluid("liquid_fertilizer"), 3000), true);
            for (int i : new int[]{2, 3}) call(field(show(i), "energy"), "setEnergyStored", 5000);
            chicken(showAt.offset(-1, 0, 2));
            var world = LegacyWorlds.get(level);
            var r = (legacybridge.v1122.net.minecraft.entity.Entity) Class.forName("com.gendeathrow.hatchery.entities.EntityRooster", true, stack("hatcheryegg", 1).func_77973_b().getClass().getClassLoader()).getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(world);
            r.func_70012_b(showAt.getX() + 1.5, showAt.getY(), showAt.getZ() + 2.5, 0F, 0F);
            call(r, "setSeeds", 20);
            world.func_72838_d(r);
            showRooster = (net.minecraft.world.entity.Entity) r.legacyBridgeModern;
            for (String n : new String[]{"hatcheryegg", "prize_egg", "animalnet", "sprayer"}) {
                var it = new ItemEntity(level, showAt.getX() - 4 + 2.0 * java.util.List.of("hatcheryegg", "prize_egg", "animalnet", "sprayer").indexOf(n) + 0.5, showAt.getY(), showAt.getZ() + 3.5, LegacyStacks.toModern(stack(n, 1)), 0, 0, 0);
                it.setNeverPickUp();
                level.addFreshEntity(it);
            }
            sp.getAbilities().flying = true;
            sp.onUpdateAbilities();
            sp.connection.teleport(showAt.getX() + 0.5, showAt.getY() + 2.5, showAt.getZ() + 6.9, 180F, 25F);
        } catch (Throwable t) { LegacyBridgeMod.LOG.error("showcase: hatchery scene failed", t); }
    }

    private static Object show(int i) {
        var p = i < 0 ? showAt.offset(5, 0, 0) : showAt.offset((int) SHOW[i][1], 0, (int) SHOW[i][2]);
        return LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
    }

    /** 0-1: close-ups of the nest and pen, and of the rooster; then the windows of rooster, pen, shredder, mixer, generator and egg machine. */
    static void showcaseTurn(net.minecraft.server.level.ServerPlayer sp, int which) {
        try {
            LegacyMenus.closeLast(sp.getUUID());
            sp.closeContainer();
            if (which == 0) { sp.connection.teleport(showAt.getX() - 3.5, showAt.getY() + 0.2, showAt.getZ() + 2.6, 180F, 30F); return; }
            if (which == 1 || which == 2) {
                sp.connection.teleport(showRooster.getX(), showRooster.getY(), showRooster.getZ() + 1.8, 180F, 35F);
                sp.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY); // it opens to an empty hand or seeds only
                if (which == 2) LegacyBridgeMod.LOG.info("showcase: rooster clicked: {}", sp.interactOn(showRooster, InteractionHand.MAIN_HAND, showRooster.position()));
                return;
            }
            int i = new int[]{1, 2, 3, 4, -1}[which - 3];
            BlockPos at = i < 0 ? showAt.offset(5, 0, 0) : showAt.offset((int) SHOW[i][1], 0, (int) SHOW[i][2]);
            sp.connection.teleport(at.getX() + 0.5, at.getY() + 1.5, at.getZ() + 2.5, 180F, 35F);
            LegacyBridgeMod.LOG.info("showcase: window {} opened: {}", at, LegacyMenus.open(sp, at, Direction.UP, Vec3.atCenterOf(at)));
        } catch (Throwable t) { LegacyBridgeMod.LOG.error("showcase: hatchery window failed", t); }
    }
}
