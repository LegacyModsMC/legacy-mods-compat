package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Multiplayer, Portal Gun fired by a real client: the player stands between two stone walls holding the gun; the client holds the
 * attack button (blue) facing west, then the use button (orange) facing east. Portal Gun hears them through iChunUtil's key polling
 * (Mouse.isButtonDown) and sends its own key packet; the server shoots. Passes when each wall has a portal and the two are paired.
 * Then: a cow and a chest by the blue portal must be in the view through the orange one; a cow and a dropped item against the
 * blue portal must show up at the orange one on the client; the player walks west into the blue portal and comes out by the
 * orange one; the portal sounds are heard. The box is kept between runs, so its portals must still be paired after the reload.
 * Steps run t ticks after the other checks; skipped without Portal Gun.
 */
final class LegacyMpPortalGun {
    private LegacyMpPortalGun() {}

    static final BlockPos FLOOR = LegacyMultiplayerTest.BASE.offset(-20, 0, 14);
    static final int GAP = 14; // walls at x and x + GAP: out of reach, so the held attack button mines nothing
    static final int LENGTH = 300, WAIT = 40; // WAIT: the box loads and last run's portals pair again before it is rebuilt
    private static net.minecraft.world.entity.Entity cow, sentCow, sentItem;

    static boolean loaded() { return BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath("portalgun", "item_portalgun")); }

    private static void face(ServerPlayer sp, float yaw) { sp.connection.teleport(FLOOR.getX() + GAP / 2.0 + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, yaw, 0F); }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        if (t == 0) {
            l.setBlock(FLOOR.offset(GAP / 2, 0, 0), Blocks.STONE.defaultBlockState(), 2); // a new world has no box yet: the player fell to its death while waiting
            face(sp, 90F);
        }
        if (t == WAIT - 1) {
            if (l.getBlockState(FLOOR).is(Blocks.STONE)) { // a run before this one: its portals, read back from the saved world
                var kept = new java.util.HashMap<String, Object>();
                portals(sp, kept);
                out.put("pgKeptPortals", kept.get("pgPortals"));
                out.put("pgKept", Boolean.TRUE.equals(kept.get("pgPaired")));
            }
        }
        t -= WAIT;
        if (t == 0) {
            for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(FLOOR).inflate(GAP + 4), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
            for (BlockPos p : BlockPos.betweenClosed(FLOOR.offset(-1, 0, -3), FLOOR.offset(GAP + 1, 6, 3))) {
                int dx = p.getX() - FLOOR.getX();
                boolean solid = p.getY() == FLOOR.getY() || dx == 0 || dx == GAP;
                l.setBlock(p, solid ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            }
            for (BlockPos p : BlockPos.betweenClosed(FLOOR.offset(-1, 0, -3), FLOOR.offset(GAP + 1, 10, 3))) l.getChunkSource().getLightEngine().checkBlock(p); // the kept MP world had stale sky light here (8-13 under open sky): the screenshot came out dark
            l.setBlock(FLOOR.offset(2, 1, 0), Blocks.GOLD_BLOCK.defaultBlockState(), 2); // behind the player facing east: seen only through the orange portal (see-through check)
            sp.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.item.ItemStack.EMPTY);
            sp.setItemInHand(InteractionHand.OFF_HAND, net.minecraft.world.item.ItemStack.EMPTY); // iChunUtil: a two-handed item works only with the off hand empty (1.12.2 too)
            sp.getAbilities().flying = false;
            sp.onUpdateAbilities();
            face(sp, 90F); // west
            sp.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("portalgun", "item_portalgun"))));
            out.put("pgGiven", true);
        }
        if (t == 60) face(sp, -90F); // east, after the blue shot (the client fires once it sees the gun and faces west)
        if (t == 70) { // behind the player, by the blue portal: only the view through the orange portal shows them
            l.setBlock(FLOOR.offset(2, 2, 0), Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, net.minecraft.core.Direction.EAST), 2);
            cow = cow(l, 5, 1.4, 0F);
        }
        if (t == 140) {
            portals(sp, out);
            sp.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY); // put away: the player is kept for the next run
            cow.discard();
            l.setBlock(FLOOR.offset(2, 2, 0), Blocks.AIR.defaultBlockState(), 2);
            l.setBlock(FLOOR.offset(2, 1, 0), Blocks.AIR.defaultBlockState(), 2); // the gold block is in the way of the walk
            sentCow = cow(l, 1.45, 0.5, 90F); // flush against the blue portal (the wall's surface is at x 1)
            var item = new net.minecraft.world.entity.item.ItemEntity(l, FLOOR.getX() + 1.125, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 3), 0, 0, 0);
            item.setPickUpDelay(32767);
            l.addFreshEntity(item);
            sentItem = item;
            out.put("pgSent", sentCow.getId() + " " + item.getId());
        }
        if (t == 165) {
            out.put("pgSentX", String.format("cow %.1f item %.1f count %d", sentCow.getX() - FLOOR.getX(), sentItem.getX() - FLOOR.getX(), ((net.minecraft.world.entity.item.ItemEntity) sentItem).getItem().getCount()));
            sentCow.discard();
            sentItem.discard();
        }
        if (t == 175) sp.connection.teleport(FLOOR.getX() + 3.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, 90F, 0F); // facing the blue portal
        if (t == 240) out.put("pgWalkServer", String.format("%.1f", sp.getX() - FLOOR.getX()));
    }

    private static void portals(ServerPlayer sp, Map<String, Object> out) throws Throwable {
        var gun = (LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("portalgun", "item_portalgun"));
        ClassLoader cl = gun.legacy().getClass().getClassLoader();
        Class<?> base = Class.forName("me.ichun.mods.portalgun.common.tileentity.TilePortalBase", true, cl);
        Class<?> master = Class.forName("me.ichun.mods.portalgun.common.tileentity.TilePortalMaster", true, cl);
        Object west = null, east = null;
        List<String> found = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(FLOOR.offset(-1, 0, -3), FLOOR.offset(GAP + 1, 6, 3))) {
            if (!(sp.level().getBlockEntity(p) instanceof LegacyBridgeBlockEntity be) || !master.isInstance(be.legacy())) continue;
            for (Object pp : ((Map<?, ?>) base.getField("portals").get(be.legacy())).values()) {
                int dx = p.getX() - FLOOR.getX();
                found.add(dx + "," + (p.getY() - FLOOR.getY()) + "," + (p.getZ() - FLOOR.getZ()));
                if (dx <= 1) west = pp; else if (dx >= GAP - 1) east = pp;
            }
        }
        out.put("pgPortals", found.toString());
        if (west != null && east != null) {
            var pairOf = Class.forName("me.ichun.mods.ichunutil.common.module.worldportals.common.portal.WorldPortal", true, cl).getMethod("getPair");
            out.put("pgPaired", pairOf.invoke(west) == east && pairOf.invoke(east) == west);
        }
    }

    private static net.minecraft.world.entity.Entity cow(net.minecraft.server.level.ServerLevel l, double x, double z, float yaw) {
        var c = net.minecraft.world.entity.EntityTypes.COW.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        c.snapTo(FLOOR.getX() + x, FLOOR.getY() + 1, FLOOR.getZ() + z, yaw, 0F);
        c.setNoAi(true);
        l.addFreshEntity(c);
        return c;
    }

    static final class Client {
        private static int pressFrom = -1, shots;
        private static final java.util.Set<Integer> done = new java.util.HashSet<>();
        // zoom on (press, release), read, zoom off (press, release), read: real client ticks after each, as the synced clock can skip a whole press
        private static final int[] ZOOM_WAIT = {4, 11, 5, 4, 16, 0};
        private static int zoomStep, zoomDue, zoomUndrawn;
        private static boolean once(int t, int when) { return t >= when && done.add(when); }

        /**
         * Zoom (Portal Gun's key: middle mouse, = 26.3's pick-block button) on from t 80, then off, after both shots. The mod writes
         * GameSettings.fovSetting in its RenderTickEvent START; LegacyHud turns that into the frame's FOV. Also reads the crosshair
         * indicator's colours, which the server sends on request while the gun is held (the screenshot at t 130 shows it drawn).
         */
        private static void zoom(net.minecraft.client.Minecraft mc, int t, int clientTicks, Map<String, Object> out) {
            if (t < 80 || zoomStep >= ZOOM_WAIT.length || clientTicks < zoomDue) return;
            zoomDue = clientTicks + ZOOM_WAIT[zoomStep];
            var pick = mc.options.keyPickItem.getKey();
            switch (zoomStep++) {
                case 0 -> net.minecraft.client.KeyMapping.set(pick, true);
                case 3 -> { net.minecraft.client.KeyMapping.set(pick, true); LegacyMultiplayerTest.Client.RenderTickProbe.trace = new StringBuilder(); zoomUndrawn = LegacyMultiplayerTest.Client.RenderTickProbe.undrawn; }
                case 1 -> net.minecraft.client.KeyMapping.set(pick, false);
                case 4 -> net.minecraft.client.KeyMapping.set(pick, false);
                case 2 -> out.put("pgZoomIn", LegacyHud.fovOverride + "/" + mc.options.fov().get());
                default -> {}
            }
            if (zoomStep < ZOOM_WAIT.length) return;
            out.put("pgZoomFrames", String.valueOf(LegacyMultiplayerTest.Client.RenderTickProbe.trace));
            LegacyMultiplayerTest.Client.RenderTickProbe.trace = null;
            out.put("pgZoomOut", LegacyHud.fovOverride + "/" + mc.options.fov().get());
            try {
                var gun = (LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("portalgun", "item_portalgun"));
                Object h = Class.forName("me.ichun.mods.portalgun.common.PortalGun", true, gun.legacy().getClass().getClassLoader()).getField("eventHandlerClient").get(null);
                // the mod restores the fov only in a frame drawn during one certain tick: a client too slow to draw every tick can miss it (1.12.2 the same)
                out.put("pgZoomEnd", h.getClass().getField("zoom").get(h) + " " + (LegacyMultiplayerTest.Client.RenderTickProbe.undrawn - zoomUndrawn));
                List<String> found = new ArrayList<>();
                for (Object m : ((Map<?, ?>) h.getClass().getField("portalChannels").get(h)).values())
                    for (Object ind : ((Map<?, ?>) m).values()) {
                        Object info = ind.getClass().getField("info").get(ind);
                        found.add(Integer.toHexString(info.getClass().getField("colourA").getInt(info)) + "/" + Integer.toHexString(info.getClass().getField("colourB").getInt(info))
                                + " " + ind.getClass().getField("portalAAvailable").get(ind) + "/" + ind.getClass().getField("portalBAvailable").get(ind));
                    }
                out.put("pgIndicator", found.toString());
            } catch (ReflectiveOperationException e) { out.put("pgIndicator", e.toString()); }
        }

        /** Holds the attack (blue) then the use (orange) button for 4 real client ticks, each once the server has turned the player. */
        static void client(net.minecraft.client.Minecraft mc, int t, int clientTicks, Map<String, Object> out) {
            var o = mc.options;
            t -= WAIT;
            if (t < 0) return;
            boolean gun = BuiltInRegistries.ITEM.getKey(mc.player.getMainHandItem().getItem()).getPath().equals("item_portalgun");
            float yaw = net.minecraft.util.Mth.wrapDegrees(mc.player.getYRot());
            if (pressFrom < 0 && gun && (shots == 0 && Math.abs(yaw - 90) < 5 || shots == 1 && Math.abs(yaw + 90) < 5)) {
                var key = shots == 0 ? o.keyAttack : o.keyUse;
                net.minecraft.client.KeyMapping.set(key.getKey(), true);
                pressFrom = clientTicks;
                out.put("pgPress" + shots, "t " + t + " " + key.getName() + " (" + key.getKey().getName() + ") mouse down " + legacybridge.v1122.org.lwjgl.input.Mouse.isButtonDown(shots));
            }
            if (once(t, 0)) LegacySounds.SEEN.clear();
            if (once(t, 130)) { // facing the orange portal, both placed
                out.put("pgViews", LegacyPortalView.drawnNow());
                out.put("pgViewEntities", LegacyPortalView.entitiesNow() + " " + LegacyPortalView.blockEntitiesNow());
            }
            if (once(t, 160)) { // where the client has what was sent through
                var seen = new ArrayList<String>();
                for (var e : mc.level.entitiesForRendering())
                    if (e.getType() == net.minecraft.world.entity.EntityTypes.COW || e.getType() == net.minecraft.world.entity.EntityTypes.ITEM)
                        if (Math.abs(e.getZ() - FLOOR.getZ()) < 4 && Math.abs(e.getY() - FLOOR.getY() - 1) < 3 && e.getX() > FLOOR.getX() && e.getX() < FLOOR.getX() + GAP)
                            seen.add(String.format("%s %.1f", BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(), e.getX() - FLOOR.getX()));
                out.put("pgSentClient", seen.toString());
            }
            if (once(t, 185)) { // walk into the blue portal
                out.put("pgWalkFrom", String.format("%.1f", mc.player.getX() - FLOOR.getX()));
                net.minecraft.client.KeyMapping.set(o.keyUp.getKey(), true);
            }
            if (t > 185 && t < 235 && !out.containsKey("pgWalk") && mc.player.getX() > FLOOR.getX() + GAP / 2.0) {
                out.put("pgWalk", String.format("t %d x %.1f z %.1f yaw %.0f", t, mc.player.getX() - FLOOR.getX(), mc.player.getZ() - FLOOR.getZ(), net.minecraft.util.Mth.wrapDegrees(mc.player.getYRot())));
                net.minecraft.client.KeyMapping.set(o.keyUp.getKey(), false);
            }
            if (once(t, 235)) {
                net.minecraft.client.KeyMapping.set(o.keyUp.getKey(), false);
                out.put("pgWalkEnd", String.format("x %.1f", mc.player.getX() - FLOOR.getX()));
                out.put("pgSounds", LegacySounds.SEEN.stream().filter(x -> x.startsWith("portalgun:")).distinct().sorted().toList().toString());
            }
            zoom(mc, t, clientTicks, out);
            if (pressFrom >= 0 && clientTicks - pressFrom >= 4) {
                net.minecraft.client.KeyMapping.set((shots == 0 ? o.keyAttack : o.keyUse).getKey(), false);
                pressFrom = -1;
                shots++;
            }
        }
    }
}
