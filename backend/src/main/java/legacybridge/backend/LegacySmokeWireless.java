package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.LinkedHashMap;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.call;

/**
 * Wireless Redstone CBE on Forge Multipart through their own items: a transmitter and a receiver put on stone by a player, on one
 * frequency; redstone beside the transmitter lights a lamp beside the receiver, and taking it away puts the lamp out. Two stone
 * covers share one block, and the parts are saved. A glowstone cover lights its cell while it is there, and a jammer near the
 * transmitter stops it sending until the mod un-jams it. Skipped (ok) without Wireless Redstone.
 */
final class LegacySmokeWireless {
    private LegacySmokeWireless() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final BlockPos SEND = new BlockPos(3204, 200, 2904), RECEIVE = SEND.east(16), COVERS = SEND.south(6), GLOW = SEND.south(12), JAMMER = SEND.west(3);
    private static int jammedAt, relitAt;
    private static final int FREQ = 4321;
    private static ServerLevel level;
    private static String failed;
    private static int ticks;

    private interface Check { String run() throws Throwable; }

    private static void step(String name, Check c) {
        String r;
        try { r = c.run(); } catch (Throwable e) { LegacyBridgeMod.LOG.error("SMOKE wireless: {} failed", name, e); r = e.toString(); }
        if (r != null) { RESULT.put(name + "Failed", r); if (failed == null) failed = name; }
    }

    /** Right-click on that face of the block, as a player standing by; what the item says. */
    private static Object use(ItemStack stack, BlockPos on, Direction face) { return use(level, stack, on, face); }
    static Object use(ServerLevel level, ItemStack stack, BlockPos on, Direction face) {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0f17"), "[LegacyBridgeWireless]"));
        fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        return use(fake, stack, on, face);
    }
    static Object use(net.minecraft.server.level.ServerPlayer fake, ItemStack stack, BlockPos on, Direction face) {
        fake.setPos(on.getX() + 0.5, on.getY() + 1, on.getZ() + 3.5);
        fake.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var at = Vec3.atCenterOf(on).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
        fake.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, at); // the covers look along the player's eyes themselves
        return stack.useOn(new UseOnContext(fake.level(), fake, InteractionHand.MAIN_HAND, stack, new BlockHitResult(at, face, on, false)));
    }

    static legacybridge.v1122.net.minecraft.item.ItemStack legacy(String ns, String path, int meta) {
        return new legacybridge.v1122.net.minecraft.item.ItemStack(LegacyStacks.toLegacy(new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ns, path)))).func_77973_b(), 1, meta);
    }

    /** A cut piece: its thickness in eighths plus 256 for a hollow one, 512 a corner, 768 an edge. */
    private static ItemStack cover(int shape, String material) {
        var cover = legacy("microblockcbe", "microblock", shape);
        var tag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        tag.func_74778_a("mat", material);
        cover.func_77982_d(tag);
        return LegacyStacks.toModern(cover);
    }

    /** The parts in that block (a Scala Seq), or null. */
    private static Object parts(BlockPos p) throws ReflectiveOperationException { return parts(level, p); }
    static Object parts(ServerLevel level, BlockPos p) throws ReflectiveOperationException {
        var te = LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
        return te == null ? null : call(te, "partList");
    }

    private static String device(BlockPos p, int meta) throws ReflectiveOperationException {
        level.setBlockAndUpdate(p.below(), Blocks.STONE.defaultBlockState());
        Object r = use(LegacyStacks.toModern(legacy("wrcbe", "wireless_logic", meta)), p.below(), Direction.UP);
        Object parts = parts(p);
        if (parts == null) return "using the item gave " + r + " and left " + level.getBlockState(p);
        if (meta < 2) call(call(parts, "head"), "setFreq", FREQ); // a jammer has none
        return null;
    }

    private static int lit() {
        int n = 0;
        for (var d : Direction.Plane.HORIZONTAL) { var s = level.getBlockState(RECEIVE.relative(d)); if (s.is(Blocks.REDSTONE_LAMP) && s.getValue(RedstoneLampBlock.LIT)) n++; }
        return n;
    }

    private static void beside(BlockPos p, net.minecraft.world.level.block.Block b) { for (var d : Direction.Plane.HORIZONTAL) level.setBlockAndUpdate(p.relative(d), b.defaultBlockState()); }

    /** Power for the transmitter (it takes it from the south, where the player stood) with nothing on the jammer's side: the mod's bolt zig-zags there and gives up if it clips a block. */
    private static void signal(net.minecraft.world.level.block.Block b) { for (var d : Direction.Plane.HORIZONTAL) if (d != Direction.WEST) level.setBlockAndUpdate(SEND.relative(d), b.defaultBlockState()); }

    static void run(ServerLevel l) {
        if (BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath("wrcbe", "wireless_logic")).isEmpty()) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: Wireless Redstone not loaded"); return; }
        level = l;
        for (int cx = (SEND.getX() - 4) >> 4; cx <= (RECEIVE.getX() + 4) >> 4; cx++) for (int cz = (SEND.getZ() - 4) >> 4; cz <= (GLOW.getZ() + 4) >> 4; cz++) level.setChunkForced(cx, cz, true);
    }

    static void tick() {
        if (level == null || ticks == 0 && !(level.isPositionEntityTicking(SEND) && level.isPositionEntityTicking(RECEIVE) && level.isPositionEntityTicking(COVERS))) return;
        if (ticks == 0) {
            if (level.getBlockEntity(COVERS) != null) step("reload", () -> { // the last run's covers: this world is kept
                Object back = parts(COVERS);
                RESULT.put("reload", String.valueOf(back));
                return back != null && (int) call(back, "size") == 2 ? null : "the last run's covers did not come back: " + back;
            });
            for (var p : BlockPos.betweenClosed(SEND.offset(-3, -1, -3), RECEIVE.offset(3, 3, 15))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16); // the smoke world is kept
            step("transmitter", () -> device(SEND, 0));
            step("unjamLast", () -> { unjam(); return null; }); // a run that stopped early leaves the spot jammed in the kept world
            step("receiver", () -> device(RECEIVE, 1));
            beside(RECEIVE, Blocks.REDSTONE_LAMP);
            step("covers", () -> {
                level.setBlockAndUpdate(COVERS.below(), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(COVERS.north(), Blocks.STONE.defaultBlockState());
                String r = "";
                for (int i = 0; i < 2; i++) { // on the floor, then on the wall behind: the same block
                    r += use(cover(1, "minecraft:cobblestone"), i == 0 ? COVERS.below() : COVERS.north(), i == 0 ? Direction.UP : Direction.SOUTH) + " ";
                }
                Object parts = parts(COVERS);
                RESULT.put("covers", r + parts);
                return parts != null && (int) call(parts, "size") == 2 ? null : "two covers do not share a block: " + r + parts;
            });
            step("glowPlaced", () -> {
                level.setBlockAndUpdate(GLOW.below(), Blocks.STONE.defaultBlockState());
                Object r = use(cover(1, "minecraft:glowstone"), GLOW.below(), Direction.UP);
                return parts(GLOW) != null ? null : "no glowstone cover: " + r;
            });
        }
        if (ticks == 20) { RESULT.put("before", lit() + " lamps lit"); if (lit() > 0) step("before", () -> "a lamp is lit without a signal"); signal(Blocks.REDSTONE_BLOCK); }
        if (ticks == 50) { RESULT.put("on", lit() + " lamps lit"); if (lit() == 0) step("on", () -> "a powered transmitter lights no lamp"); signal(Blocks.AIR); }
        if (ticks == 90) { RESULT.put("off", lit() + " lamps lit"); if (lit() > 0) step("off", () -> "the lamp stays lit"); }
        if (ticks == 40) { int light = light(); RESULT.put("glow", "a glowstone cover gives light " + light); if (light == 0) step("glow", () -> "no light from a glowing part"); level.setBlockAndUpdate(GLOW, Blocks.AIR.defaultBlockState()); }
        if (ticks == 60) { int light = light(); RESULT.put("glowGone", "without it " + light); if (light > 0) step("glowGone", () -> "the light stays"); }
        // a jammed transmitter cannot start sending (1.12.2 TransmitterPart.trySetState). The mod's bolt strikes 200 to 400 ticks
        // after the jammer is placed (and only with a clear line to it): wait for the strike, then switch the signal off and on
        if (ticks == 95) { signal(Blocks.REDSTONE_BLOCK); step("jammer", () -> device(JAMMER, 2)); }
        // the bolt zig-zags at random; one that clips a block is not tried again until the transmitter changes. So have the jammer
        // fire again (as its countdown does) if none has struck by now
        if (jammedAt == 0 && ticks >= 540 && ticks % 20 == 0) step("jamAgain", () -> {
            if (parts(JAMMER) == null) return "the jammer is gone";
            RESULT.putIfAbsent("jamAgain", "no strike by tick " + ticks + ", the mod's ether: " + ether());
            call(tile(JAMMER), "jamTile", tile(SEND)); // the block holding the parts is the mod's wireless tile
            return null;
        });
        if (ticks > 95 && jammedAt == 0) step("jamStrike", () -> {
            if ((boolean) call(call(parts(SEND), "head"), "disabled")) jammedAt = ticks;
            return null;
        });
        if (jammedAt > 0 && ticks == jammedAt + 2) signal(Blocks.AIR);
        if (jammedAt > 0 && ticks == jammedAt + 6) signal(Blocks.REDSTONE_BLOCK);
        if (jammedAt > 0 && ticks == jammedAt + 16) {
            RESULT.put("jammed", "struck " + (jammedAt - 95) + " ticks after the jammer; " + lit() + " lamps lit by the powered transmitter");
            if (lit() > 0) step("jammed", () -> "the jammer jams nothing");
            level.setBlockAndUpdate(JAMMER, Blocks.AIR.defaultBlockState());
            // the mod frees it when its own 60 s timeout ends, past this run: do what it does then (and leave nothing jammed in the kept world)
            step("unjam", () -> { unjam(); return null; });
        }
        if (jammedAt > 0 && ticks > jammedAt + 16 && relitAt == 0 && lit() > 0) {
            relitAt = ticks;
            RESULT.put("unjammed", "lamp lit " + (relitAt - jammedAt - 16) + " ticks after the mod's un-jam");
            signal(Blocks.AIR);
        }
        ticks++;
    }

    private static Object tile(BlockPos p) { return LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ())); }

    private static void unjam() throws ReflectiveOperationException {
        Object server = call(parts(SEND), "head").getClass().getClassLoader().loadClass("codechicken.wirelessredstone.manager.RedstoneEther").getMethod("server").invoke(null);
        for (var m : server.getClass().getMethods()) if (m.getName().equals("unjamTile")) m.invoke(server, LegacyWorlds.get(level), SEND.getX(), SEND.getY(), SEND.getZ()); // forgets the node
        call(call(parts(SEND), "head"), "unjamTile"); // and the device's own, as the timeout does
    }

    /** What the mod's own ether knows, for a failed jam. */
    private static String ether() throws ReflectiveOperationException {
        Object head = call(parts(SEND), "head");
        Object server = head.getClass().getClassLoader().loadClass("codechicken.wirelessredstone.manager.RedstoneEther").getMethod("server").invoke(null);
        var f = server.getClass().getSuperclass().getDeclaredField("ethers");
        f.setAccessible(true);
        var out = new StringBuilder("disabled " + call(head, "disabled") + ", jammer there " + (parts(JAMMER) != null));
        for (Object hash : ((Map<?, ?>) f.get(server)).values()) for (String n : new String[] {"jammerset", "jammednodes"}) {
            var g = hash.getClass().getDeclaredField(n);
            g.setAccessible(true);
            if (!String.valueOf(g.get(hash)).matches("\\[\\]|\\{\\}")) out.append(", ").append(n).append(' ').append(g.get(hash));
        }
        return out.toString();
    }

    private static int light() { return level.getBrightness(net.minecraft.world.level.LightLayer.BLOCK, GLOW); }

    static void finish() {
        if (level == null) { RESULT.putIfAbsent("status", "ok"); return; }
        if (ticks <= 560 && relitAt == 0) { RESULT.put("status", "failed: the test did not finish in time (" + ticks + " ticks)"); return; }
        if (relitAt == 0) step("unjammed", () -> jammedAt == 0 ? "the jammer never struck" : "no lamp after the mod's un-jam");
        step("save", () -> {
            var tag = level.getBlockEntity(COVERS).saveWithFullMetadata(level.registryAccess()).toString();
            RESULT.put("save", tag);
            return tag.contains("minecraft:cobblestone") ? null : "the covers are not in the saved block";
        });
        RESULT.put("status", failed == null ? "ok" : "failed: " + failed);
    }

    // ---- showcase (-PshowcaseWireless=true): SHOTS=4
    private static BlockPos showAt;

    /** The scene's ground, a second before the scene: a part placed in the same tick as the last run's is cleared would join it on the client, as in 1.12.2. */
    static void showcaseGround(net.minecraft.server.level.ServerPlayer sp) {
        level = (ServerLevel) sp.level();
        showAt = sp.blockPosition().offset(-30, 40, -30); // in the open: light
        for (int dx = -9; dx <= 9; dx++) for (int dz = -7; dz <= 7; dz++) for (int dy = -1; dy <= 4; dy++)
            level.setBlock(showAt.offset(dx, dy, dz), (dy < 0 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 3);
    }

    static void showcaseScene(net.minecraft.server.level.ServerPlayer sp) {
        try {
            for (int i = 0; i < 3; i++) device(showAt.offset(i * 2 - 5, 0, 0), i); // transmitter, receiver, jammer
            level.setBlockAndUpdate(showAt.offset(-5, 0, -1), Blocks.REDSTONE_BLOCK.defaultBlockState());
            level.setBlockAndUpdate(showAt.offset(-3, 0, -1), Blocks.REDSTONE_LAMP.defaultBlockState());
            String[] mats = {"minecraft:cobblestone", "minecraft:glass", "minecraft:gold_block", "minecraft:brick_block"};
            for (int m = 0; m < mats.length; m++) for (int k = 0; k < 4; k++) // slab, hollow, corner, edge
                use(cover(k * 256 + 1 + k % 2, mats[m]), showAt.offset(1 + 2 * m, -1, -2 * k + 1), Direction.UP);
            int n = 0;
            for (var id : BuiltInRegistries.ITEM.keySet()) if (id.getNamespace().equals("wrcbe") || id.getNamespace().equals("microblockcbe")) {
                var it = new net.minecraft.world.entity.item.ItemEntity(level, showAt.getX() - 7.5 + n++ * 1.1, showAt.getY(), showAt.getZ() + 3.5, id.getPath().equals("microblock") ? cover(1, mats[0]) : new ItemStack(BuiltInRegistries.ITEM.getValue(id)));
                it.setNeverPickUp();
                level.addFreshEntity(it);
            }
            sp.getAbilities().flying = true;
            sp.onUpdateAbilities();
            sp.connection.teleport(showAt.getX() + 0.5, showAt.getY() + 2.5, showAt.getZ() + 6.9, 180F, 25F);
        } catch (Throwable t) { LegacyBridgeMod.LOG.error("showcase: wireless scene failed", t); }
    }

    /** Close-ups of the devices and the cut pieces, then the transmitter's own window. */
    static void showcaseTurn(net.minecraft.server.level.ServerPlayer sp, int which) {
        if (which == 0) { sp.connection.teleport(showAt.getX() - 2.5, showAt.getY() + 1.2, showAt.getZ() + 3, 180F, 35F); return; }
        if (which == 1) { sp.connection.teleport(showAt.getX() + 4.5, showAt.getY() + 2, showAt.getZ() + 4.5, 180F, 35F); return; }
        var p = showAt.offset(-5, 0, 0);
        sp.connection.teleport(p.getX() + 0.5, p.getY(), p.getZ() + 2.2, 180F, 45F);
        sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        var at = Vec3.atBottomCenterOf(p).add(0, 0.1, 0);
        sp.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, at);
    }
}
