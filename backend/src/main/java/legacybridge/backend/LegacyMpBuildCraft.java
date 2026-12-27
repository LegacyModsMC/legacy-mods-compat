package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.Map;

/**
 * Multiplayer, BuildCraft by a real client (play test of 10 Dec): Land Marks linked by a right-click, a quarry placed against
 * them takes their area and drops them (1.12.2 TileQuarry.onPlacedBy), so the client's lasers go; then the wrench turns an
 * engine between two pipes and the client sees it turn. Steps run t ticks after the other checks; skipped without BuildCraft.
 */
final class LegacyMpBuildCraft {
    private LegacyMpBuildCraft() {}

    static final BlockPos MARK = LegacyMultiplayerTest.BASE.offset(14, 0, 10), QUARRY = MARK.west(), ENGINE = MARK.offset(0, 0, 8);
    static final BlockPos[] MARKS = {MARK, MARK.east(4), MARK.south(4)};
    static final int LENGTH = 100;

    static boolean loaded() { return BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("buildcraftbuilders", "quarry")); }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        if (t == 0) {
            for (var p : BlockPos.betweenClosed(MARK.offset(-4, -1, -2), MARK.offset(6, 3, 12))) l.setBlock(p, p.getY() < MARK.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
            for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(MARK).inflate(14))) e.discard();
            for (var p : MARKS) place(sp, p, "buildcraftcore", "marker_volume");
            hand(sp, net.minecraft.world.item.ItemStack.EMPTY);
            face(sp);
        }
        if (t == 20) {
            out.put("bcMarkerConnected", String.valueOf(LegacySmokeBuildCraftParts.call(te(sp, MARK), "max")));
            face(sp); // again: the chickens' last check turns the camera about now, and a quarry looks for its markers behind the way you face
            hand(sp, stack("buildcraftbuilders", "quarry"));
        }
        if (t == 45) {
            var left = new ArrayList<String>();
            for (var p : MARKS) if (!l.getBlockState(p).isAir()) left.add(p.toShortString());
            out.put("bcMarkersLeft", left);
            out.put("bcQuarry", String.valueOf(l.getBlockState(QUARRY).getBlock()));
        }
        if (t == 55) {
            var bc = legacy("buildcraftcore", "engine").getClass().getClassLoader();
            var pipe = (legacybridge.v1122.net.minecraft.item.Item) Class.forName("buildcraft.transport.BCTransportItems", true, bc).getField("pipeItemWood").get(null);
            place(sp, ENGINE.west(), pipe);
            place(sp, ENGINE.east(), pipe);
            Object engine = place(sp, ENGINE, "buildcraftcore", "engine");
            LegacySmokeBuildCraftParts.call(engine, "rotateIfInvalid");
            out.put("bcEngineBefore", String.valueOf(LegacySmokeMachines.slot(engine, "currentDirection")));
            hand(sp, stack("buildcraftcore", "wrench"));
            sp.connection.teleport(ENGINE.getX() + 0.5, ENGINE.getY(), ENGINE.getZ() - 1.5, 0F, 45F); // north of it, looking south and down
        }
        if (t == 80) out.put("bcEngineAfter", String.valueOf(LegacySmokeMachines.slot(te(sp, ENGINE), "currentDirection")));
    }

    /** West of the quarry spot, looking east at the marker. */
    private static void face(ServerPlayer sp) { sp.connection.teleport(QUARRY.getX() - 1.5, MARK.getY(), MARK.getZ() + 0.5, -90F, 30F); }

    static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) throws Throwable {
        String held = BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).getPath();
        if (t >= 10 && t < 20 && !out.containsKey("bcMarkerClick") && mc.player.getMainHandItem().isEmpty())
            out.put("bcMarkerClick", click(mc, MARK, MARK));
        if (t >= 25 && t < 45 && !out.containsKey("bcQuarryPlace") && held.equals("quarry"))
            out.put("bcQuarryPlace", click(mc, QUARRY.below(), QUARRY));
        if (t >= 50 && !out.containsKey("bcClientMarkers")) {
            var world = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71441_e;
            var bc = legacy("buildcraftbuilders", "quarry").getClass().getClassLoader();
            Object cache = LegacySmokeBuildCraftParts.call(Class.forName("buildcraft.core.marker.VolumeCache", true, bc).getField("INSTANCE").get(null), "getSubCache", world);
            out.put("bcClientMarkers", String.valueOf(LegacySmokeBuildCraftParts.call(cache, "getAllMarkers")));
        }
        if (t >= 62 && t < 80 && !out.containsKey("bcWrenchClick") && held.equals("wrench"))
            out.put("bcWrenchClick", click(mc, ENGINE, ENGINE));
        if (t >= 85 && !out.containsKey("bcEngineClient")) out.put("bcEngineClient", String.valueOf(LegacySmokeMachines.slot(clientTe(ENGINE), "currentDirection")));
    }

    /** A right-click on the top of `on`, through the client's own path (it sends the packet); what `at` is afterwards. */
    private static String click(net.minecraft.client.Minecraft mc, BlockPos on, BlockPos at) {
        var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(on).add(0, 0.5, 0), Direction.UP, on, false);
        return mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit) + " " + mc.level.getBlockState(at).getBlock();
    }

    private static Object place(ServerPlayer sp, BlockPos pos, String ns, String path) { return place(sp, pos, legacy(ns, path)); }

    private static Object place(ServerPlayer sp, BlockPos pos, legacybridge.v1122.net.minecraft.item.Item legacy) {
        var item = (LegacyBridgeBlockItem) LegacyRegistration.modernItem(legacy);
        sp.level().setBlock(pos, item.getBlock().defaultBlockState(), 3);
        LegacyMachines.placeLegacy(sp.level(), pos, Direction.UP, (legacybridge.v1122.net.minecraft.item.ItemBlock) legacy, new legacybridge.v1122.net.minecraft.item.ItemStack(legacy), sp);
        return te(sp, pos);
    }

    private static legacybridge.v1122.net.minecraft.item.Item legacy(String ns, String path) {
        return ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ns, path))).legacy();
    }

    private static Object te(ServerPlayer sp, BlockPos p) { return LegacyWorlds.get(sp.level()).func_175625_s(legacy(p)); }

    private static Object clientTe(BlockPos p) { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71441_e.func_175625_s(legacy(p)); }

    private static legacybridge.v1122.net.minecraft.util.math.BlockPos legacy(BlockPos p) { return new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()); }

    private static net.minecraft.world.item.ItemStack stack(String ns, String path) { return new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ns, path))); }

    private static void hand(ServerPlayer sp, net.minecraft.world.item.ItemStack s) { sp.setItemInHand(InteractionHand.MAIN_HAND, s); }

}
