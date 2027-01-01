package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.world.level.LightLayer;

/**
 * Multiplayer, the ChickenBones set as a player uses it: Translocators (placed on chests and tanks, the filter window, the
 * settings by item, the crafting grid), ChickenChunks' loaders, Wireless Redstone (frequencies set in the windows, a lever,
 * the remote) and Forge Multipart's cut pieces; then log out and in again. Each check is out "bones:name" = "ok" or the
 * reason, on the server and on the client; both must say ok.
 */
final class LegacyMpBones {
    private LegacyMpBones() {}

    private static final BlockPos FLOOR = LegacyMultiplayerTest.BASE.offset(40, 0, 100);
    // where each thing stands (the cell above the floor)
    private static final BlockPos MOVE = at(-9, 0), POUR = at(-3, 0), GRID = at(2, 0), LOADER = at(7, 0), SPOT = at(10, 0),
            SEND = at(-7, 8), RECV = at(-3, 8), OTHER = at(0, 8), PARTS = at(5, 8), BENCH = at(9, 8), JAMMER = at(0, -20), GLOW = at(12, 8);

    // when each station starts, in the part's ticks
    private static final int ITEMS = 40, FLUID = ITEMS + 340, CRAFT = FLUID + 200, CHUNKS = CRAFT + 140, WIRELESS = CHUNKS + 400,
            HANDS = WIRELESS + 440, MICRO = HANDS + 340, AGAIN = MICRO + 420;
    static final int LENGTH = AGAIN + 470;

    static boolean loaded() {
        for (String id : new String[] {"translocators:translocator_part", "chickenchunks:chunk_loader", "wrcbe:wireless_logic", "microblockcbe:saw_stone", "buildcraftfactory:tank"})
            if (!BuiltInRegistries.ITEM.containsKey(Identifier.parse(id))) return false;
        return true;
    }

    private static BlockPos at(int x, int z) { return FLOOR.offset(x, 1, z); }
    private static net.minecraft.world.item.Item item(String id) { return BuiltInRegistries.ITEM.getValue(Identifier.parse(id)); }
    private static net.minecraft.world.level.block.Block block(String id) { return BuiltInRegistries.BLOCK.getValue(Identifier.parse(id)); }
    private static ItemStack meta(String id, int meta, int n) { var s = LegacyContent.stack(item(id), meta); s.setCount(n); return s; }
    private static String name(ItemStack s) { return s.isEmpty() ? "empty" : BuiltInRegistries.ITEM.getKey(s.getItem()).getPath(); }
    private static int legacyMeta(ItemStack s) { return s.isEmpty() ? -1 : LegacyStacks.toLegacy(s).func_77960_j(); }
    private static void check(Map<String, Object> out, String name, boolean ok, String why) { out.put("bones:" + name, ok ? "ok" : why); }

    private static Object tile(Level l, BlockPos at) { return l.getBlockEntity(at) instanceof LegacyBridgeBlockEntity be ? be.legacy() : null; }
    /** A field of the tile entity or the part, as text ("?" when it isn't there). */
    private static String of(Object o, String name) {
        try { return o == null ? "?" : String.valueOf(field(o, name)); }
        catch (ReflectiveOperationException e) { return "?"; }
    }
    /** The jammer zaps who stands near it after a random wait (about one run in four in this test), and a jammed player's remote does nothing: 1.12.2's rule, not what the remote's checks are about. */
    private static void unjam(ServerPlayer sp, Map<String, Object> out) throws ReflectiveOperationException {
        var type = Class.forName("codechicken.wirelessredstone.manager.RedstoneEther", true, ((LegacyBridgeItem) item("wrcbe:remote")).legacy().getClass().getClassLoader());
        var ether = type.getMethod("server").invoke(null);
        var jammed = type.getDeclaredField("jammedentities");
        jammed.setAccessible(true);
        var player = LegacyMenus.player(sp);
        out.put("bones jammed before the remote", String.valueOf(((Map<?, ?>) jammed.get(ether)).remove(player))); // above 0: it was
        ether.getClass().getMethod("jamEntity", legacybridge.v1122.net.minecraft.entity.EntityLivingBase.class, boolean.class).invoke(ether, player, false); // tells the client too
    }

    private static int parts(Level l, BlockPos at) {
        try { var te = tile(l, at); return te == null ? 0 : (int) call(call(te, "partList"), "size"); }
        catch (ReflectiveOperationException e) { return -1; }
    }
    private static Object part(Level l, BlockPos at, int i) {
        try { return parts(l, at) > i ? call(call(tile(l, at), "partList"), "apply", i) : null; }
        catch (ReflectiveOperationException e) { return null; }
    }
    /** The translocator on that side of the block (4 west, 5 east). */
    private static Object translocator(Level l, BlockPos at, int side) {
        for (int i = 0; i < parts(l, at); i++) if (of(part(l, at, i), "side").equals(String.valueOf(side))) return part(l, at, i);
        return null;
    }
    private static String filter(Object part) {
        try { return String.valueOf(((Object[]) field(part, "filters"))[0]); }
        catch (ReflectiveOperationException | RuntimeException e) { return "?"; }
    }
    private static int freq(Level l, BlockPos at) {
        try { var p = part(l, at, 0); return p == null ? -1 : (int) call(p, "getFreq"); }
        catch (ReflectiveOperationException e) { return -2; }
    }
    /** The one side a floor part takes its signal from, or gives it to: it depends on how it was put down. */
    private static BlockPos beside(Level l, BlockPos at) {
        try {
            var p = part(l, at, 0);
            var rotation = Class.forName("codechicken.lib.vec.Rotation", true, p.getClass().getClassLoader());
            var turn = rotation.getMethod("rotateSide", int.class, int.class);
            return at.relative(Direction.from3DDataValue((int) turn.invoke(null, call(p, "side"), call(p, "rotation"))));
        } catch (ReflectiveOperationException | RuntimeException e) { return at.north(); }
    }
    private static boolean lit(Level l, BlockPos at) { var s = l.getBlockState(at); return s.is(Blocks.REDSTONE_LAMP) && s.getValue(RedstoneLampBlock.LIT); }
    private static int water(Level l, BlockPos at) {
        var te = LegacyWorlds.get(l).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX(), at.getY(), at.getZ()));
        if (te == null) return -1;
        var h = (legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler) te.getCapability(legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
        var f = h == null ? null : h.drain(Integer.MAX_VALUE, false);
        return f == null ? 0 : f.amount;
    }
    private static int in(net.minecraft.world.Container c, net.minecraft.world.item.Item i) {
        int n = 0;
        for (int k = 0; k < c.getContainerSize(); k++) if (c.getItem(k).is(i)) n += c.getItem(k).getCount();
        return n;
    }

    private static String lamps(Level l) { return lit(l, beside(l, RECV)) + " " + lit(l, beside(l, OTHER)); }

    // ---- server ----
    private static int radiusChunks, squareChunks;
    /** Chunks other parts' machines were holding already (BuildCraft's quarry): not the loaders' doing. */
    private static final Set<String> others = new java.util.HashSet<>();

    /** The chunks around the loaders that today's game holds a mod's ticket for: what really keeps them running. */
    private static Set<String> forced(ServerLevel l) {
        var out = new java.util.TreeSet<String>();
        try {
            var type = field(NeoForgeWorldAccess.class, "LEGACY_FORCED");
            var tickets = (net.minecraft.world.level.TicketStorage) field(l.getChunkSource(), "ticketStorage");
            int cx = LOADER.getX() >> 4, cz = LOADER.getZ() >> 4;
            for (int x = cx - 12; x <= cx + 12; x++) for (int z = cz - 12; z <= cz + 12; z++)
                if (tickets.getTickets(net.minecraft.world.level.ChunkPos.pack(x, z)).stream().anyMatch(t -> t.getType() == type)) out.add(x + "," + z);
        } catch (ReflectiveOperationException e) { out.add(e.toString()); }
        out.removeAll(others);
        return out;
    }

    private static final Map<BlockPos, Integer> broken = new java.util.HashMap<>();
    /** Once, 130 ticks after that loader broke (ChickenChunks itself lets go of the chunks 100 ticks later), or at {@code latest} if it never did. */
    private static boolean released(ServerLevel l, BlockPos at, int t, int latest) {
        if (l.getBlockState(at).isAir()) broken.putIfAbsent(at, t);
        return t == Math.min(latest, broken.getOrDefault(at, latest) + 130);
    }

    private static void stand(ServerPlayer sp, BlockPos at, double dx, double dz, float pitch) {
        sp.connection.teleport(at.getX() + 0.5 + dx, at.getY(), at.getZ() + 0.5 + dz, 180F, pitch);
    }

    /** An empty bag but for these, from slot 0 on (0 is the hand). */
    private static void give(ServerPlayer sp, ItemStack... stacks) {
        sp.closeContainer();
        sp.getInventory().clearContent();
        sp.getInventory().setSelectedSlot(0);
        for (int i = 0; i < stacks.length; i++) sp.getInventory().setItem(i, stacks[i]);
    }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        if (t == 0) {
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            sp.removeAllEffects();
            sp.setHealth(20F);
            give(sp);
            // first a floor to arrive on: in a world this part hasn't run in yet the player fell to death before the rest was built
            for (var p : BlockPos.betweenClosed(GRID.offset(-2, -1, 0), GRID.offset(2, 2, 5)))
                l.setBlock(p, p.getY() < GRID.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            sp.resetFallDistance();
            stand(sp, GRID, 0, 3, 40F);
        }
        if (t == 15) { // the player is there, so the ground is loaded
            for (var area : new BlockPos[][] {{FLOOR.offset(-13, -1, -6), FLOOR.offset(14, 5, 12)}, {JAMMER.offset(-3, -2, -3), JAMMER.offset(3, 3, 5)}})
                for (var p : BlockPos.betweenClosed(area[0], area[1]))
                    l.setBlock(p, p.getY() <= FLOOR.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            for (var e : l.getEntities((net.minecraft.world.entity.Entity) null, new AABB(FLOOR).inflate(24), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
        }
        if (t == ITEMS) {
            l.setBlock(MOVE.west(), Blocks.CHEST.defaultBlockState(), 3);
            l.setBlock(MOVE.east(), Blocks.CHEST.defaultBlockState(), 3);
            var from = (ChestBlockEntity) l.getBlockEntity(MOVE.west());
            from.setItem(0, new ItemStack(Items.COBBLESTONE, 16)); // first, so the filter has to pass it over
            from.setItem(1, new ItemStack(Items.DIRT, 16));
            give(sp, meta("translocators:translocator_part", 0, 2), new ItemStack(Items.DIRT), new ItemStack(Items.GLOWSTONE_DUST, 2));
            stand(sp, MOVE, 0, 2, 30F);
        }
        int s = t - ITEMS;
        if (s == 70) check(out, "itemPlaced", parts(l, MOVE) == 2 && sp.getInventory().countItem(item("translocators:translocator_part")) == 0,
                parts(l, MOVE) + " parts, " + sp.getInventory().countItem(item("translocators:translocator_part")) + " left in the bag");
        if (s == 140) check(out, "itemFilter", filter(translocator(l, MOVE, 5)).contains("dirt"), "the eastern one's filter is " + filter(translocator(l, MOVE, 5)));
        if (s == 185) check(out, "itemSetting", of(translocator(l, MOVE, 4), "fast").equals("true") && sp.getInventory().countItem(Items.GLOWSTONE_DUST) == 1,
                "fast " + of(translocator(l, MOVE, 4), "fast") + ", glowstone " + sp.getInventory().countItem(Items.GLOWSTONE_DUST));
        if (s == 290 && l.getBlockEntity(MOVE.west()) instanceof ChestBlockEntity a && l.getBlockEntity(MOVE.east()) instanceof ChestBlockEntity b)
            check(out, "itemsMove", in(b, Items.DIRT) == 16 && in(b, Items.COBBLESTONE) == 0 && in(a, Items.COBBLESTONE) == 16,
                    "east has " + in(b, Items.DIRT) + " dirt, " + in(b, Items.COBBLESTONE) + " cobblestone; west " + in(a, Items.DIRT) + " dirt; eastern pin " + of(translocator(l, MOVE, 5), "invert_redstone"));

        if (t == FLUID) {
            var tank = ((LegacyBridgeBlock) block("buildcraftfactory:tank")).legacy().func_176223_P();
            for (var p : new BlockPos[] {POUR.west(), POUR.east()}) LegacyWorlds.get(l).func_175656_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()), tank);
            var h = (legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler) LegacyWorlds.get(l).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(POUR.getX() - 1, POUR.getY(), POUR.getZ()))
                    .getCapability(legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, null);
            h.fill(new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry.WATER, 2000), true);
            give(sp, meta("translocators:translocator_part", 1, 2));
            stand(sp, POUR, 0, 2, 30F);
        }
        if (t == FLUID + 110) check(out, "fluidsMove", parts(l, POUR) == 2 && water(l, POUR.east()) == 2000 && water(l, POUR.west()) == 0,
                parts(l, POUR) + " parts, west " + water(l, POUR.west()) + " mB, east " + water(l, POUR.east()) + " mB");

        if (t == CRAFT) {
            give(sp, ItemStack.EMPTY, new ItemStack(Items.OAK_LOG));
            stand(sp, GRID, 0, 1.6, 45F);
        }
        s = t - CRAFT;
        if (s == 55) check(out, "gridPlaced", l.getBlockState(GRID).is(block("translocators:craftinggrid")) && gridHolds(l).contains("log") && sp.getInventory().countItem(Items.OAK_LOG) == 0,
                l.getBlockState(GRID) + " holds " + gridHolds(l));
        if (s == 75) check(out, "gridTakenBack", sp.getInventory().countItem(Items.OAK_LOG) == 1 && !gridHolds(l).contains("log"), sp.getInventory().countItem(Items.OAK_LOG) + " logs in the bag, grid " + gridHolds(l));
        if (s == 130) check(out, "gridCrafts", sp.getInventory().countItem(Items.OAK_PLANKS) == 4 && sp.getInventory().countItem(Items.OAK_LOG) == 0,
                sp.getInventory().countItem(Items.OAK_PLANKS) + " planks, " + sp.getInventory().countItem(Items.OAK_LOG) + " logs, block " + l.getBlockState(GRID));

        if (t == CHUNKS) {
            others.clear();
            others.addAll(forced(l));
            give(sp, meta("chickenchunks:chunk_loader", 0, 1), meta("chickenchunks:chunk_loader", 1, 1), new ItemStack(Items.NETHERITE_PICKAXE));
            stand(sp, LOADER, 0, 2, 30F);
            sp.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.HASTE, 400, 4)); // the loader takes 67 ticks to mine without it, of the client's 90: too few to spare when it skips some
        }
        s = t - CHUNKS;
        if (s == 60) {
            radiusChunks = forced(l).size();
            check(out, "loaderPlaced", l.getBlockState(LOADER).is(block("chickenchunks:chunk_loader")) && radiusChunks >= 1,
                    l.getBlockState(LOADER) + ", forced " + forced(l) + " beside " + others);
        }
        if (s == 130) {
            squareChunks = forced(l).size();
            check(out, "loaderRadius", of(tile(l, LOADER), "radius").equals("5") && squareChunks > radiusChunks, "radius " + of(tile(l, LOADER), "radius") + ", forced " + radiusChunks + " -> " + forced(l));
        }
        if (s == 170) check(out, "loaderShape", !of(tile(l, LOADER), "shape").equals("Square") && forced(l).size() != squareChunks && forced(l).size() > 1,
                "shape " + of(tile(l, LOADER), "shape") + ", forced " + squareChunks + " -> " + forced(l));
        if (s == 210) stand(sp, SPOT, 0, 2, 30F);
        if (s == 260) check(out, "spotPlaced", l.getBlockState(SPOT).is(block("chickenchunks:chunk_loader")), "block " + l.getBlockState(SPOT));
        if (s == 270) stand(sp, LOADER, 0, 2, 30F);
        if (t > CHUNKS + 285 && released(l, LOADER, t, CHUNKS + 520)) check(out, "loaderReleases", l.getBlockState(LOADER).isAir() && forced(l).equals(Set.of((SPOT.getX() >> 4) + "," + (SPOT.getZ() >> 4))),
                "loader " + l.getBlockState(LOADER) + ", still forced " + forced(l) + " (the spot loader's alone is " + (SPOT.getX() >> 4) + "," + (SPOT.getZ() >> 4) + ")");

        if (t == WIRELESS) {
            var part = "wrcbe:wireless_logic";
            give(sp, meta(part, 0, 1), meta(part, 1, 2), meta(part, 2, 1));
            stand(sp, SEND, 0, 2, 30F);
        }
        s = t - WIRELESS;
        if (s == 50) stand(sp, RECV, 0, 2, 30F);
        if (s == 90) stand(sp, OTHER, 0, 2, 30F);
        if (s == 130) {
            check(out, "wirelessPlaced", parts(l, SEND) == 1 && parts(l, RECV) == 1 && parts(l, OTHER) == 1, "parts " + parts(l, SEND) + " " + parts(l, RECV) + " " + parts(l, OTHER));
            l.setBlock(beside(l, SEND), Blocks.LEVER.defaultBlockState().setValue(net.minecraft.world.level.block.LeverBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR), 3);
            stand(sp, SEND, 0, 2.6, 30F);
        }
        if (s == 180) stand(sp, RECV, 0, 2, 30F);
        if (s == 230) stand(sp, OTHER, 0, 2, 30F);
        if (s == 290) {
            check(out, "frequencies", freq(l, SEND) == 11 && freq(l, RECV) == 11 && freq(l, OTHER) == 23, "transmitter " + freq(l, SEND) + ", receivers " + freq(l, RECV) + " and " + freq(l, OTHER));
            stand(sp, SEND, 0, 2.6, 30F);
        }
        if (s == 292) for (var p : new BlockPos[] {RECV, OTHER}) l.setBlock(beside(l, p), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        if (s == 300) check(out, "unlit", lamps(l).equals("false false"), "a lamp is lit before the lever: " + lamps(l));
        if (s == 350) check(out, "leverLights", lamps(l).equals("true false"), "lamps (same frequency, another) " + lamps(l) + ", lever at " + l.getBlockState(beside(l, SEND)));
        if (s == 390) check(out, "leverOff", lamps(l).equals("false false"), "the lamp stays lit");
        if (s == 395) stand(sp, JAMMER, 0, 2, 30F);
        if (s == 435) check(out, "jammerPlaced", parts(l, JAMMER) == 1, "parts " + parts(l, JAMMER) + ", block " + l.getBlockState(JAMMER));

        if (t == HANDS) {
            give(sp, new ItemStack(item("wrcbe:remote")), new ItemStack(item("wrcbe:sniffer")), new ItemStack(item("wrcbe:triangulator")));
            stand(sp, RECV, 0, 3, -20F);
        }
        if (t == HANDS + 5) unjam(sp, out); // out of the jammer's reach now
        s = t - HANDS;
        if (s == 75) check(out, "remoteFrequency", legacyMeta(sp.getInventory().getItem(0)) == 11, "remote's frequency " + legacyMeta(sp.getInventory().getItem(0)));
        if (s == 110) check(out, "remoteLights", lamps(l).equals("true false"), "lamps " + lamps(l));
        if (s == 150) check(out, "remoteOff", lamps(l).equals("false false"), "the lamp stays lit after the remote is let go");

        if (s == 240) give(sp, new ItemStack(item("wrcbe:map"))); // held: today's game paints the land on it
        if (s == 330) check(out, "mapLand", painted(l, sp.getMainHandItem()) > 300, // the floor floats in an empty world: only it and what stands on it paint
                 painted(l, sp.getMainHandItem()) + " painted points");

        if (t == MICRO) {
            l.setBlock(BENCH, Blocks.CRAFTING_TABLE.defaultBlockState(), 3);
            l.setBlock(PARTS.north(), Blocks.STONE.defaultBlockState(), 3);
            give(sp, ItemStack.EMPTY, new ItemStack(item("microblockcbe:saw_stone")), new ItemStack(Items.COBBLESTONE), new ItemStack(Items.NETHERITE_PICKAXE));
            stand(sp, BENCH, 0, 2, 30F);
        }
        s = t - MICRO;
        if (s == 345) { // a glowing part: a glowstone cover on the floor
            var cover = LegacySmokeWireless.legacy("microblockcbe", "microblock", 1);
            var tag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
            tag.func_74778_a("mat", "minecraft:glowstone");
            cover.func_77982_d(tag);
            LegacySmokeWireless.use(l, LegacyStacks.toModern(cover), GLOW.below(), Direction.UP);
        }
        if (s == 395) check(out, "glowingPart", parts(l, GLOW) == 1 && l.getBrightness(LightLayer.BLOCK, GLOW) > 0, parts(l, GLOW) + " parts, light " + l.getBrightness(LightLayer.BLOCK, GLOW));
        if (s == 130) check(out, "sawCuts", sp.getInventory().getItem(0).is(item("microblockcbe:microblock")) && legacyMeta(sp.getInventory().getItem(0)) == 2 && sp.getInventory().getItem(0).getCount() == 2,
                "in hand " + sp.getInventory().getItem(0).getCount() + " " + name(sp.getInventory().getItem(0)) + " " + legacyMeta(sp.getInventory().getItem(0)));
        if (s == 135) { sp.closeContainer(); stand(sp, PARTS, 0, 2, 30F); }
        if (s == 230) check(out, "coversPlaced", parts(l, PARTS) == 2 && sp.getInventory().countItem(item("microblockcbe:microblock")) == 1 /* the other slab */,
                parts(l, PARTS) + " parts, " + sp.getInventory().countItem(item("microblockcbe:microblock")) + " left");
        if (s == 340) check(out, "breakOne", parts(l, PARTS) == 1, parts(l, PARTS) + " parts");

        if (t == AGAIN) { give(sp, ItemStack.EMPTY, new ItemStack(Items.NETHERITE_PICKAXE)); stand(sp, MOVE, 0, 2, 30F); }
        s = t - AGAIN; // the client has logged out and in again before these
        if (s == 40) check(out, "rejoinParts", parts(l, MOVE) == 2 && parts(l, PARTS) == 1 && freq(l, SEND) == 11 && freq(l, OTHER) == 23 && l.getBlockState(SPOT).is(block("chickenchunks:chunk_loader")) && forced(l).size() == 1,
                "parts " + parts(l, MOVE) + " " + parts(l, PARTS) + ", frequencies " + freq(l, SEND) + " " + freq(l, OTHER) + ", forced " + forced(l));
        if (s == 120) stand(sp, SEND, 0, 2.6, 30F);
        if (s == 200) stand(sp, SPOT, 0, 2, 30F);
        if (t > AGAIN + 220 && released(l, SPOT, t, AGAIN + 460)) check(out, "spotReleases", l.getBlockState(SPOT).isAir() && forced(l).isEmpty(), "block " + l.getBlockState(SPOT) + ", forced " + forced(l));
    }

    /** How many points of the held map have land on them. */
    private static int painted(Level l, ItemStack held) {
        var stack = LegacyStacks.toLegacy(held);
        if (stack == null || !(stack.func_77973_b() instanceof legacybridge.v1122.net.minecraft.item.ItemMap map)) return -1;
        var data = map.func_77873_a(stack, LegacyWorlds.get(l));
        if (data == null) return -2;
        int n = 0;
        for (byte b : data.field_76198_e) if (b != 0) n++;
        return n;
    }

    private static String gridHolds(Level l) {
        try { var te = tile(l, GRID); return te == null ? "no tile" : java.util.Arrays.stream((Object[]) field(te, "items")).map(String::valueOf).filter(i -> !i.contains("air")).toList().toString(); }
        catch (ReflectiveOperationException e) { return e.toString(); }
    }

    // ---- client: only what a player can do (look, click, keys, the windows' own buttons) ----
    static final class Client {
        private Client() {}

        private static String shapeShown;

        /** What the client draws: BuildCraft sends a tank's changes to the smoothed copy it renders, not to the tank itself. */
        private static int seen(Level l, BlockPos at) {
            try {
                var te = tile(l, at);
                var f = te == null ? null : (legacybridge.v1122.net.minecraftforge.fluids.FluidStack) call(field(te, "smoothedTank"), "getFluidForRender");
                return f == null ? 0 : f.amount;
            } catch (ReflectiveOperationException e) { return -2; }
        }

        static void client(Minecraft mc, int t, Map<String, Object> out) throws Throwable {
            var p = mc.player;
            if (p == null || mc.level == null || t < ITEMS) return;
            if (t == ITEMS || t == FLUID || t == CRAFT || t == CHUNKS || t == WIRELESS || t == HANDS || t == MICRO || t == AGAIN) p.getInventory().setSelectedSlot(0);
            if (t < FLUID) items(mc, t - ITEMS, out);
            else if (t < CRAFT) fluid(mc, t - FLUID, out);
            else if (t < CHUNKS) craft(mc, t - CRAFT, out);
            else if (t < WIRELESS) chunks(mc, t - CHUNKS, out);
            else if (t < HANDS) wireless(mc, t - WIRELESS, out);
            else if (t < MICRO) hands(mc, t - HANDS, out);
            else if (t < AGAIN) micro(mc, t - MICRO, out);
            else again(mc, t - AGAIN, out);
        }

        private static void items(Minecraft mc, int s, Map<String, Object> out) {
            var p = mc.player;
            var onWest = new Vec3(MOVE.getX(), MOVE.getY() + 0.5, MOVE.getZ() + 0.5); // the chests' faces toward the gap between them
            var onEast = onWest.add(1, 0, 0);
            if (s == 20) sneak(mc, true);
            if (s == 30) click(mc, MOVE.west(), Direction.EAST, onWest);
            if (s == 40) click(mc, MOVE.east(), Direction.WEST, onEast);
            if (s == 50) sneak(mc, false);
            if (s == 65) shot(mc, "translocators-on-chests");
            // the eastern plate (its edge, beside the pin): the filter window. Both still send, so nothing moves yet.
            if (s == 75) p.getInventory().setSelectedSlot(8);
            var plate = new Vec3(MOVE.getX() + 0.95, MOVE.getY() + 0.3, MOVE.getZ() + 0.6);
            if (s == 85) click(mc, MOVE, Direction.SOUTH, plate);
            if (s == 110) LegacyMpOpenBlocks.Client.move(mc, "minecraft:dirt", 0); // a filter slot keeps a copy and leaves the stack with the player
            if (s == 130) {
                var f = p.containerMenu.slots.get(0).getItem();
                check(out, "itemFilter", mc.gui.screen() instanceof LegacyScreen && f.is(Items.DIRT), "screen " + mc.gui.screen() + ", filter slot " + name(f));
                shot(mc, "translocator-filter-window");
            }
            if (s == 135) p.closeContainer();
            // glowstone dust on the western one: fast
            if (s == 150) p.getInventory().setSelectedSlot(2);
            if (s == 160) click(mc, MOVE, Direction.SOUTH, new Vec3(MOVE.getX() + 0.05, MOVE.getY() + 0.3, MOVE.getZ() + 0.6));
            if (s == 185) check(out, "itemSetting", of(translocator(mc.level, MOVE, 4), "fast").equals("true"), "fast " + of(translocator(mc.level, MOVE, 4), "fast"));
            // an empty hand on the eastern pin turns it round: now it takes, and only dirt
            if (s == 195) p.getInventory().setSelectedSlot(8);
            if (s == 205) click(mc, MOVE, Direction.SOUTH, new Vec3(MOVE.getX() + 0.845, MOVE.getY() + 0.5, MOVE.getZ() + 0.6));
            if (s == 235) shot(mc, "translocators-moving");
            if (s == 290) click(mc, MOVE.east(), Direction.UP, Vec3.atCenterOf(MOVE.east()).add(0, 0.37, 0)); // look into the chest it fills
            if (s == 315) {
                int dirt = 0, cobble = 0;
                for (int i = 0; i < 27 && i < p.containerMenu.slots.size(); i++) {
                    var st = p.containerMenu.slots.get(i).getItem();
                    if (st.is(Items.DIRT)) dirt += st.getCount();
                    if (st.is(Items.COBBLESTONE)) cobble += st.getCount();
                }
                check(out, "itemsMove", p.containerMenu != p.inventoryMenu && dirt == 16 && cobble == 0, "the eastern chest shows " + dirt + " dirt, " + cobble + " cobblestone");
                check(out, "itemPlaced", parts(mc.level, MOVE) == 2, parts(mc.level, MOVE) + " parts");
                p.closeContainer();
            }
        }

        private static void fluid(Minecraft mc, int s, Map<String, Object> out) {
            if (s == 15) sneak(mc, true);
            if (s == 25) click(mc, POUR.west(), Direction.EAST, new Vec3(POUR.getX(), POUR.getY() + 0.5, POUR.getZ() + 0.5));
            if (s == 33) click(mc, POUR.east(), Direction.WEST, new Vec3(POUR.getX() + 1, POUR.getY() + 0.5, POUR.getZ() + 0.5));
            if (s == 40) sneak(mc, false);
            if (s == 50) mc.player.getInventory().setSelectedSlot(8);
            if (s == 58) click(mc, POUR, Direction.SOUTH, new Vec3(POUR.getX() + 0.845, POUR.getY() + 0.5, POUR.getZ() + 0.6));
            if (s == 75) shot(mc, "translocators-on-tanks");
            if (s == 190) check(out, "fluidsMove", parts(mc.level, POUR) == 2 && seen(mc.level, POUR.east()) == 2000 && seen(mc.level, POUR.west()) == 0,
                    parts(mc.level, POUR) + " parts, west " + seen(mc.level, POUR.west()) + " mB, east " + seen(mc.level, POUR.east()) + " mB");
        }

        private static void craft(Minecraft mc, int s, Map<String, Object> out) {
            var p = mc.player;
            var floor = new Vec3(GRID.getX() + 0.5, GRID.getY(), GRID.getZ() + 0.5);
            var middle = floor.add(0, 0.008, 0);
            if (s == 15) aim(mc, floor);
            if (s == 22) press(mc, "key.craftingGrid", true);
            if (s == 28) press(mc, "key.craftingGrid", false);
            if (s == 35) p.getInventory().setSelectedSlot(1);
            if (s == 42) click(mc, GRID, Direction.UP, middle); // the log into the middle
            if (s == 55) {
                check(out, "gridPlaced", mc.level.getBlockState(GRID).is(block("translocators:craftinggrid")) && gridHolds(mc.level).contains("log"), mc.level.getBlockState(GRID) + " holds " + gridHolds(mc.level));
                shot(mc, "crafting-grid");
                p.getInventory().setSelectedSlot(8);
            }
            if (s == 62) click(mc, GRID, Direction.UP, middle); // an empty hand takes it back
            if (s == 75) {
                check(out, "gridTakenBack", p.getInventory().countItem(Items.OAK_LOG) == 1 && !gridHolds(mc.level).contains("log"), p.getInventory().countItem(Items.OAK_LOG) + " logs, grid " + gridHolds(mc.level));
                int log = p.getInventory().findSlotMatchingItem(new ItemStack(Items.OAK_LOG));
                if (log >= 0 && log < 9) p.getInventory().setSelectedSlot(log);
            }
            if (s == 82) click(mc, GRID, Direction.UP, middle);
            if (s == 95) aim(mc, middle);
            if (s == 100) press(mc, "key.craftingGrid", true);
            if (s == 106) press(mc, "key.craftingGrid", false);
            if (s == 130) check(out, "gridCrafts", p.getInventory().countItem(Items.OAK_PLANKS) == 4, p.getInventory().countItem(Items.OAK_PLANKS) + " planks, grid " + mc.level.getBlockState(GRID));
        }

        private static void chunks(Minecraft mc, int s, Map<String, Object> out) {
            var p = mc.player;
            var top = new Vec3(LOADER.getX() + 0.5, LOADER.getY() + 0.1, LOADER.getZ() + 0.6);
            if (s == 20) click(mc, LOADER.below(), Direction.UP, Vec3.atCenterOf(LOADER.below()).add(0, 0.5, 0));
            if (s == 45) p.getInventory().setSelectedSlot(8);
            if (s == 50) click(mc, LOADER, Direction.UP, top);
            if (s == 75) {
                check(out, "loaderPlaced", mc.level.getBlockState(LOADER).is(block("chickenchunks:chunk_loader")) && mc.gui.screen() instanceof LegacyPlainScreen, "screen " + mc.gui.screen());
                shot(mc, "chunk-loader-window");
            }
            if (s == 80 || s == 90 || s == 100) button(mc, "+");
            if (s == 130) {
                check(out, "loaderRadius", of(tile(mc.level, LOADER), "radius").equals("5"), "radius " + of(tile(mc.level, LOADER), "radius"));
                button(mc, "Square"); // the shape button says the shape
            }
            if (s == 150) button(mc, "Show Lasers");
            if (s == 170) {
                shapeShown = of(tile(mc.level, LOADER), "shape");
                check(out, "loaderShape", !shapeShown.equals("Square") && !shapeShown.equals("?"), "shape " + shapeShown);
                shot(mc, "chunk-loader-window-changed");
            }
            if (s == 175) p.closeContainer();
            if (s == 177) mc.gui.setScreen(null);
            if (s == 200) shot(mc, "chunk-loader-lasers");
            if (s == 225) p.getInventory().setSelectedSlot(1);
            if (s == 235) click(mc, SPOT.below(), Direction.UP, Vec3.atCenterOf(SPOT.below()).add(0, 0.5, 0));
            if (s == 260) {
                check(out, "spotPlaced", mc.level.getBlockState(SPOT).is(block("chickenchunks:chunk_loader")), "block " + mc.level.getBlockState(SPOT));
                p.getInventory().setSelectedSlot(2);
            }
            if (s >= 290 && s < 380) dig(mc, LOADER, top);
            if (s == 380) release(mc);
            if (s == 385) check(out, "loaderReleases", mc.level.getBlockState(LOADER).isAir(), "block " + mc.level.getBlockState(LOADER));
        }

        /** The top of a wireless part's base, clear of its dish. */
        private static Vec3 base(BlockPos at) { return new Vec3(at.getX() + 0.5, at.getY() + 0.11, at.getZ() + 0.8); }
        private static void pull(Minecraft mc) { var at = beside(mc.level, SEND); click(mc, at, Direction.UP, new Vec3(at.getX() + 0.5, at.getY() + 0.12, at.getZ() + 0.5)); }

        private static void wireless(Minecraft mc, int s, Map<String, Object> out) throws Throwable {
            var p = mc.player;
            if (s == 20) place(mc, SEND);
            if (s == 65) p.getInventory().setSelectedSlot(1);
            if (s == 70) place(mc, RECV);
            if (s == 110) place(mc, OTHER);
            if (s == 120) p.getInventory().setSelectedSlot(8);
            // the transmitter's window: +10 and +1
            if (s == 150) click(mc, SEND, Direction.UP, base(SEND));
            if (s == 160) widget(mc, "+10");
            if (s == 164) widget(mc, "+1");
            if (s == 174) { shot(mc, "wireless-transmitter-window"); }
            if (s == 176) widget(mc, "close");
            if (s == 195) click(mc, RECV, Direction.UP, base(RECV));
            if (s == 205) widget(mc, "+10");
            if (s == 209) widget(mc, "+1");
            if (s == 219) widget(mc, "close");
            // the other receiver's by typing
            if (s == 245) click(mc, OTHER, Direction.UP, base(OTHER));
            if (s == 250 && of(gui(mc), "largeGui").equals("false")) widget(mc, "toggleSize"); // the small window has no text box; the mod remembers the choice
            if (s == 258) type(mc, "textboxfreq", "23");
            if (s == 264) widget(mc, "setFreq");
            if (s == 270) { shot(mc, "wireless-typed-window"); }
            if (s == 272) widget(mc, "close");
            if (s == 290) check(out, "wirelessPlaced", parts(mc.level, SEND) == 1 && parts(mc.level, RECV) == 1 && parts(mc.level, OTHER) == 1, "parts " + parts(mc.level, SEND) + " " + parts(mc.level, RECV) + " " + parts(mc.level, OTHER));
            if (s == 292) check(out, "frequencies", freq(mc.level, SEND) == 11 && freq(mc.level, RECV) == 11 && freq(mc.level, OTHER) == 23, "transmitter " + freq(mc.level, SEND) + ", receivers " + freq(mc.level, RECV) + " and " + freq(mc.level, OTHER));
            if (s == 300) check(out, "unlit", lamps(mc.level).equals("false false"), "a lamp is lit");
            if (s == 310) pull(mc);
            if (s == 345) shot(mc, "wireless-lever-on");
            if (s == 350) check(out, "leverLights", lamps(mc.level).equals("true false"), "lamps " + lamps(mc.level));
            if (s == 360) pull(mc);
            if (s == 390) check(out, "leverOff", lamps(mc.level).equals("false false"), "the lamp stays lit");
            if (s == 402) p.getInventory().setSelectedSlot(2);
            if (s == 410) place(mc, JAMMER);
            if (s == 435) { check(out, "jammerPlaced", parts(mc.level, JAMMER) == 1, "parts " + parts(mc.level, JAMMER)); shot(mc, "wireless-jammer"); }
        }

        private static void hands(Minecraft mc, int s, Map<String, Object> out) throws Throwable {
            var p = mc.player;
            // sneaking, the remote opens its frequency window
            if (s == 20) sneak(mc, true);
            if (s == 28) use(mc);
            if (s == 34) sneak(mc, false);
            if (s == 45) widget(mc, "+10");
            if (s == 49) widget(mc, "+1");
            if (s == 60) shot(mc, "wireless-remote-window");
            if (s == 62) widget(mc, "close");
            if (s == 75) check(out, "remoteFrequency", legacyMeta(p.getMainHandItem()) == 11, "remote's frequency " + legacyMeta(p.getMainHandItem()));
            if (s == 85) { use(mc); key(mc, mc.options.keyUse, true); } // held: it transmits
            if (s == 105) shot(mc, "wireless-remote-on");
            if (s == 110) check(out, "remoteLights", lamps(mc.level).equals("true false"), "lamps " + lamps(mc.level));
            if (s == 115) { key(mc, mc.options.keyUse, false); mc.gameMode.releaseUsingItem(p); }
            if (s == 150) check(out, "remoteOff", lamps(mc.level).equals("false false"), "the lamp stays lit");
            if (s == 160) p.getInventory().setSelectedSlot(1);
            if (s == 170) use(mc);
            if (s == 190) {
                check(out, "snifferWindow", window(mc).contains("GuiWirelessSniffer"), "window " + window(mc));
                shot(mc, "wireless-sniffer-window");
            }
            if (s == 192) mc.gui.setScreen(null);
            if (s == 195) p.getInventory().setSelectedSlot(2);
            if (s == 202) sneak(mc, true);
            if (s == 210) use(mc);
            if (s == 216) sneak(mc, false);
            if (s == 230) {
                check(out, "triangulatorWindow", window(mc).contains("GuiRedstoneWireless"), "window " + window(mc));
                shot(mc, "wireless-triangulator-window");
                var icon = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R().func_110572_b("wrcbe:triang_0");
                check(out, "triangulatorIcon", LegacyClientAssets.paintsItself("wrcbe:triang_0") && java.util.Arrays.stream(icon.func_147965_a(0)[0]).anyMatch(c -> c != 0), "it never painted itself");
            }
            if (s == 232) mc.gui.setScreen(null);
            if (s == 238) p.getInventory().setSelectedSlot(0); // where the server puts the map
            if (s == 300) p.setXRot(55F); // looking down: the held map comes up
            if (s >= 315 && s <= 334 && !"ok".equals(out.get("bones:mapLand"))) { // any tick of it: the server, sometimes some ticks ahead, takes the map at 340
                check(out, "mapLand", painted(mc.level, p.getMainHandItem()) > 300, painted(mc.level, p.getMainHandItem()) + " painted points");
                if (s == 334 || "ok".equals(out.get("bones:mapLand"))) shot(mc, "wireless-map");
            }
        }

        private static void micro(Minecraft mc, int s, Map<String, Object> out) {
            var p = mc.player;
            if (s == 20) click(mc, BENCH, Direction.SOUTH, new Vec3(BENCH.getX() + 0.5, BENCH.getY() + 0.5, BENCH.getZ() + 1));
            // the saw above the block: two slabs; the saw above a slab: two covers
            if (s == 40) { LegacyMpOpenBlocks.Client.move(mc, "microblockcbe:saw_stone", 2); LegacyMpOpenBlocks.Client.move(mc, "minecraft:cobblestone", 5); }
            if (s == 55) { shot(mc, "saw-recipe"); slot(mc, 0, 0, ContainerInput.QUICK_MOVE); }
            if (s == 70) { // one of the two slabs back under the saw
                var menu = p.containerMenu;
                for (int i = 10; i < menu.slots.size(); i++) if (name(menu.getSlot(i).getItem()).equals("microblock")) {
                    slot(mc, i, 0, ContainerInput.PICKUP);
                    slot(mc, 5, 1, ContainerInput.PICKUP);
                    slot(mc, i, 0, ContainerInput.PICKUP);
                    break;
                }
            }
            if (s == 100) shot(mc, "saw-covers");
            if (s == 105) slot(mc, 0, 0, ContainerInput.SWAP); // the covers to hotbar slot 1
            if (s == 130) check(out, "sawCuts", p.getInventory().getItem(0).is(item("microblockcbe:microblock")) && legacyMeta(p.getInventory().getItem(0)) == 2 && p.getInventory().getItem(0).getCount() == 2,
                    "hotbar " + p.getInventory().getItem(0).getCount() + " " + name(p.getInventory().getItem(0)) + " " + legacyMeta(p.getInventory().getItem(0)));
            if (s == 132) { p.closeContainer(); p.getInventory().setSelectedSlot(0); }
            var floor = new Vec3(PARTS.getX() + 0.5, PARTS.getY(), PARTS.getZ() + 0.5);
            if (s == 170) click(mc, PARTS.north(), Direction.SOUTH, new Vec3(PARTS.getX() + 0.5, PARTS.getY() + 0.5, PARTS.getZ())); // on the wall behind
            if (s == 195) click(mc, PARTS.below(), Direction.UP, floor); // and on the floor: the same block space
            if (s == 230) { check(out, "coversPlaced", parts(mc.level, PARTS) == 2, parts(mc.level, PARTS) + " parts"); shot(mc, "covers-two-in-one-block"); }
            if (s == 235) p.getInventory().setSelectedSlot(3);
            if (s == 250) { // one click: a cover breaks at once
                var on = floor.add(0, 0.1, 0.1);
                aim(mc, on);
                mc.gameMode.startDestroyBlock(PARTS, Direction.UP);
                mc.gameMode.stopDestroyBlock();
            }
            if (s == 340) { check(out, "breakOne", parts(mc.level, PARTS) == 1, parts(mc.level, PARTS) + " parts"); shot(mc, "covers-one-left"); }
            if (s == 395) check(out, "glowingPart", mc.level.getBrightness(LightLayer.BLOCK, GLOW) > 0, "light " + mc.level.getBrightness(LightLayer.BLOCK, GLOW) + ", parts " + parts(mc.level, GLOW));
        }

        private static void again(Minecraft mc, int s, Map<String, Object> out) throws Throwable {
            var p = mc.player;
            if (s == 5) {
                var server = mc.getCurrentServer();
                LegacyMultiplayerTest.Client.leaving();
                mc.disconnectFromWorld(net.minecraft.client.multiplayer.ClientLevel.DEFAULT_QUIT_MESSAGE);
                net.minecraft.client.gui.screens.ConnectScreen.startConnecting(new net.minecraft.client.gui.screens.TitleScreen(), mc,
                        net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(server.ip), server, false, null);
                return;
            }
            if (s == 40) check(out, "rejoinParts", parts(mc.level, MOVE) == 2 && parts(mc.level, PARTS) == 1 && of(translocator(mc.level, MOVE, 4), "fast").equals("true")
                            && freq(mc.level, SEND) == 11 && freq(mc.level, OTHER) == 23 && mc.level.getBlockState(SPOT).is(block("chickenchunks:chunk_loader")),
                    "parts " + parts(mc.level, MOVE) + " " + parts(mc.level, PARTS) + ", fast " + of(translocator(mc.level, MOVE, 4), "fast") + ", frequencies " + freq(mc.level, SEND) + " " + freq(mc.level, OTHER) + ", spot " + mc.level.getBlockState(SPOT));
            if (s == 45) p.getInventory().setSelectedSlot(8);
            if (s == 55) click(mc, MOVE, Direction.SOUTH, new Vec3(MOVE.getX() + 0.95, MOVE.getY() + 0.3, MOVE.getZ() + 0.6));
            if (s == 90) {
                var f = p.containerMenu.slots.get(0).getItem();
                check(out, "rejoinFilter", mc.gui.screen() instanceof LegacyScreen && f.is(Items.DIRT), "screen " + mc.gui.screen() + ", filter slot " + name(f));
                shot(mc, "rejoin-filter-window");
                p.closeContainer();
            }
            if (s == 150) click(mc, SEND, Direction.UP, base(SEND));
            if (s == 180) {
                check(out, "rejoinFrequencyWindow", window(mc).contains("GuiRedstoneWireless") && of(gui(mc), "selectedfreq").equals("11"), "window " + window(mc) + " shows " + of(gui(mc), "selectedfreq"));
                shot(mc, "rejoin-transmitter-window");
            }
            if (s == 182) mc.gui.setScreen(null);
            if (s == 215) p.getInventory().setSelectedSlot(1);
            if (s >= 225 && s < 315 && !mc.level.getBlockState(SPOT).isAir()) dig(mc, SPOT, new Vec3(SPOT.getX() + 0.5, SPOT.getY() + 0.1, SPOT.getZ() + 0.6));
            if (s >= 225 && (s >= 315 || mc.level.getBlockState(SPOT).isAir())) release(mc);
            if (s == 322) check(out, "spotReleases", mc.level.getBlockState(SPOT).isAir(), "block " + mc.level.getBlockState(SPOT) + ", mouse grabbed " + mc.mouseHandler.isMouseGrabbed()
                    + ", screen " + mc.gui.screen() + ", looking at " + (mc.hitResult instanceof BlockHitResult h ? h.getBlockPos().subtract(SPOT) + " from it" : mc.hitResult) + ", selected " + p.getInventory().getSelectedSlot());
        }

        private static String window(Minecraft mc) {
            return mc.gui.screen() instanceof LegacyPlainScreen s ? s.legacyGuiName() : mc.gui.screen() instanceof LegacyScreen l ? String.valueOf(l.legacyGuiName()) : String.valueOf(mc.gui.screen());
        }
        private static Object gui(Minecraft mc) { return mc.gui.screen() instanceof LegacyPlainScreen s ? s.gui() : null; }

        private static void key(Minecraft mc, net.minecraft.client.KeyMapping k, boolean down) { net.minecraft.client.KeyMapping.set(k.getKey(), down); }
        private static void sneak(Minecraft mc, boolean down) { key(mc, mc.options.keyShift, down); }
        /** A mod's own key, pressed on the keyboard. */
        private static void press(Minecraft mc, String mapping, boolean down) {
            for (var k : mc.options.keyMappings) if (k.getName().equals(mapping))
                mc.keyboardHandler.keyPress(mc.getWindow().handle(), down ? 1 : 0, new KeyEvent(k.getKey().getValue(), 0, 0));
        }

        /** Look at that point and tell the server so at once: the mods trace the ray themselves. */
        private static void aim(Minecraft mc, Vec3 on) {
            var p = mc.player;
            p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, on);
            mc.getConnection().send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(p.getYRot(), p.getXRot(), p.onGround(), p.horizontalCollision));
        }
        private static void click(Minecraft mc, BlockPos at, Direction face, Vec3 on) {
            aim(mc, on);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(on, face, at, false));
        }
        /** Put what is in hand on the floor there. */
        private static void place(Minecraft mc, BlockPos at) { click(mc, at.below(), Direction.UP, Vec3.atCenterOf(at.below()).add(0, 0.5, 0)); }
        private static void use(Minecraft mc) { mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); }

        private static void dig(Minecraft mc, BlockPos at, Vec3 on) {
            if (mc.level.getBlockState(at).isAir()) { release(mc); return; }
            mc.mouseHandler.grabMouse();
            aim(mc, on);
            key(mc, mc.options.keyAttack, true);
        }
        private static void release(Minecraft mc) { key(mc, mc.options.keyAttack, false); }

        private static void slot(Minecraft mc, int slot, int button, ContainerInput how) {
            mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, slot, button, how, mc.player);
        }

        private static void mouse(net.minecraft.client.gui.screens.Screen screen, double x, double y) {
            var e = new net.minecraft.client.input.MouseButtonEvent(x, y, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0));
            screen.mouseClicked(e, false);
            screen.mouseReleased(e);
        }

        /** A 1.12.2 button of the open window, by what it says. */
        private static void button(Minecraft mc, String label) {
            if (!(mc.gui.screen() instanceof LegacyPlainScreen screen)) return;
            var said = new java.util.ArrayList<String>();
            for (Object o : (java.util.List<?>) ((legacybridge.v1122.net.minecraft.client.gui.GuiScreen) screen.gui()).field_146292_n) {
                var b = (legacybridge.v1122.net.minecraft.client.gui.GuiButton) o;
                said.add(b.field_146126_j);
                if (label.equals(b.field_146126_j)) { mouse(screen, b.field_146128_h + b.field_146120_f / 2.0, b.field_146129_i + b.field_146121_g / 2.0); return; }
            }
            LegacyBridgeMod.LOG.error("MP bones: no button {} among {}", label, said);
        }

        /** CodeChickenLib's window: a widget by its action, clicked where it is drawn. */
        private static void widget(Minecraft mc, String action) throws ReflectiveOperationException {
            if (!(mc.gui.screen() instanceof LegacyPlainScreen screen)) return;
            var gui = screen.gui();
            for (Object w : (java.util.List<?>) field(gui, "widgets")) {
                if (!of(w, "actionCommand").equals(action)) continue;
                click(screen, gui, w);
                return;
            }
            LegacyBridgeMod.LOG.error("MP bones: no widget {} in {}", action, gui.getClass().getName());
        }

        private static void click(net.minecraft.client.gui.screens.Screen screen, Object gui, Object w) throws ReflectiveOperationException {
            mouse(screen, (int) field(gui, "guiLeft") + (int) field(w, "x") + (int) field(w, "width") / 2.0, (int) field(gui, "guiTop") + (int) field(w, "y") + (int) field(w, "height") / 2.0);
        }

        /** Click the text box, rub out what is there, type the number and press Enter. */
        private static void type(Minecraft mc, String box, String digits) throws ReflectiveOperationException {
            if (!(mc.gui.screen() instanceof LegacyPlainScreen screen)) return;
            var gui = screen.gui();
            click(screen, gui, field(gui, box));
            for (int i = 0; i < 6; i++) screen.keyPressed(new KeyEvent(42, 0, 0)); // Backspace
            for (char c : digits.toCharArray()) {
                screen.keyPressed(new KeyEvent(c == '0' ? 39 : 29 + c - '0', 0, 0));
                screen.charTyped(new net.minecraft.client.input.CharacterEvent(c));
            }
            screen.keyPressed(new KeyEvent(40, 0, 0)); // Enter
        }

        private static void shot(Minecraft mc, String name) {
            mc.gui.hud.getChat().clearMessages(false);
            mc.gui.toastManager().clear();
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "bones-" + name + ".png", mc.gameRenderer.mainRenderTarget(), 1, m -> {});
        }
    }
}
