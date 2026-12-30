package legacybridge.backend;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraftforge.common.ForgeHooks;
import legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent;
import legacybridge.v1122.net.minecraftforge.fml.relauncher.Side;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * 1.12.2's player tick (D20 player motion): Forge's PlayerTickEvent on both sides, and the player's motion and fall
 * distance shared with legacy code. Legacy code that pushes the player (IC2's jetpack, GraviSuite) writes motionX/Y/Z;
 * the client applies it, since players move themselves; the server applies it only when the code sets velocityChanged,
 * as 1.12.2. Worn armour also ticks on the client here (the server's ticks run in LegacyBridgeItem.inventoryTick).
 */
final class LegacyPlayerTick {
    private LegacyPlayerTick() {}
    /** Server thread: a client's packet is being handled, so what it says isn't to be trusted. */
    static boolean fromClient;

    static final net.minecraft.world.entity.EquipmentSlot[] WORN = {net.minecraft.world.entity.EquipmentSlot.FEET, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.HEAD};

    /** Server: also what tick handlers did to the worn and held stacks goes back (IC2's jetpack handler counts down a worn item's timer). */
    static void onServer(Player p, boolean start) {
        if (!(p instanceof net.minecraft.server.level.ServerPlayer sp)) return;
        var lp = LegacyMenus.player(sp);
        // in a fast fall mods take items from anywhere in the inventory (the Aether's parachute): the whole of it then goes there and back
        if (sp.getKnownMovement().y < -1) {
            var all = LegacyMenus.syncInventory(p, lp);
            try { tick(p, lp, Side.SERVER, start, false); } finally { LegacyMenus.applyInventory(p, lp, all, -1); }
            return;
        }
        var inv = lp.field_71071_by;
        var before = new legacybridge.v1122.net.minecraft.item.ItemStack[6];
        for (int i = 0; i < 4; i++) before[i] = stack(inv.field_70460_b.get(i)).func_77946_l();
        before[4] = stack(inv.field_70462_a.get(inv.field_70461_c)).func_77946_l();
        before[5] = stack(inv.field_184439_c.get(0)).func_77946_l();
        LegacyMenus.open(p, lp, before);
        try { tick(p, lp, Side.SERVER, start, false); } finally { LegacyMenus.close(lp, before); }
        if (start) LegacyMobView.commitShots();
        if (!start) reach(sp, lp);
        for (int i = 0; i < 4; i++) back(p.getItemBySlot(WORN[i]), before[i], stack(inv.field_70460_b.get(i)));
        back(p.getMainHandItem(), before[4], stack(inv.field_70462_a.get(inv.field_70461_c)));
        back(p.getOffhandItem(), before[5], stack(inv.field_184439_c.get(0)));
        // the real connection counts after this tick; only a mod's reset clears it, so a bare hover is still kicked
        if (!start && lp.field_71135_a.legacyBridgeTakeFlightReset() && sp.connection != null) sp.connection.resetFlyingTicks();
    }

    private static final net.minecraft.resources.Identifier REACH = net.minecraft.resources.Identifier.fromNamespaceAndPath("legacybridge", "legacy_reach");

    /** What a mod added to Forge 1.12.2's reach attribute (default 5) goes onto today's block and entity reach. */
    private static void reach(net.minecraft.server.level.ServerPlayer sp, EntityPlayer lp) {
        double extra = lp.func_110148_a(EntityPlayer.REACH_DISTANCE).func_111126_e() - 5.0;
        for (var attribute : java.util.List.of(net.minecraft.world.entity.ai.attributes.Attributes.BLOCK_INTERACTION_RANGE, net.minecraft.world.entity.ai.attributes.Attributes.ENTITY_INTERACTION_RANGE)) {
            var a = sp.getAttribute(attribute);
            var old = a.getModifier(REACH);
            if (extra == 0 ? old == null : old != null && old.amount() == extra) continue;
            if (extra == 0) a.removeModifier(REACH);
            else a.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(REACH, extra, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
        }
    }

    /**
     * A legacy task run on the server thread between ticks (a packet handler: ProjectE's armour key toggles NBT on the worn boots): what it did to
     * the players' worn and held stacks goes back to the real items, as after a tick handler.
     */
    static void withWriteBack(net.minecraft.server.MinecraftServer server, Runnable task) {
        var players = new java.util.ArrayList<>(server.getPlayerList().getPlayers());
        var snaps = new java.util.ArrayList<legacybridge.v1122.net.minecraft.item.ItemStack[]>();
        var cursors = new java.util.ArrayList<Runnable>();
        for (var sp : players) {
            var inv = LegacyMenus.player(sp).field_71071_by;
            var b = new legacybridge.v1122.net.minecraft.item.ItemStack[6];
            for (int i = 0; i < 4; i++) b[i] = stack(inv.field_70460_b.get(i)).func_77946_l();
            b[4] = stack(inv.field_70462_a.get(inv.field_70461_c)).func_77946_l();
            b[5] = stack(inv.field_184439_c.get(0)).func_77946_l();
            snaps.add(b);
            LegacyMenus.open(sp, LegacyMenus.existing(sp), b);
            cursors.add(LegacyMenu.holdCursor(sp, LegacyMenus.existing(sp)));
        }
        fromClient = true;
        try { task.run(); } finally {
            fromClient = false;
            cursors.forEach(Runnable::run);
            for (int n = 0; n < players.size(); n++) {
                var sp = players.get(n);
                var inv = LegacyMenus.existing(sp).field_71071_by; // not player(): that copies the real items in again, dropping what the task did
                var b = snaps.get(n);
                LegacyMenus.close(LegacyMenus.existing(sp), b);
                for (int i = 0; i < 4; i++) back(sp.getItemBySlot(WORN[i]), b[i], stack(inv.field_70460_b.get(i)));
                back(sp.getMainHandItem(), b[4], stack(inv.field_70462_a.get(inv.field_70461_c)));
                back(sp.getOffhandItem(), b[5], stack(inv.field_184439_c.get(0)));
            }
        }
    }

    private static legacybridge.v1122.net.minecraft.item.ItemStack stack(Object o) { return (legacybridge.v1122.net.minecraft.item.ItemStack) o; }

    static void back(net.minecraft.world.item.ItemStack modern, legacybridge.v1122.net.minecraft.item.ItemStack before, legacybridge.v1122.net.minecraft.item.ItemStack after) {
        if (!modern.isEmpty() && !before.func_190926_b()) LegacyBridgeItem.writeBack(modern, before, after);
    }

    /** The local player, from the client-only class. */
    static void tick(Player p, EntityPlayer lp, Side side, boolean start, boolean armour) {
        Vec3 m = p.getDeltaMovement();
        // the server doesn't move players: for a fast fall it gets the motion the client has after that step (the Aether opens a parachute below -2)
        if (side == Side.SERVER && p instanceof net.minecraft.server.level.ServerPlayer sp && !sp.onGround() && sp.getKnownMovement().y < -1)
            m = new Vec3(m.x, (sp.getKnownMovement().y - 0.08) * 0.98, m.z);
        float fall = (float) p.fallDistance;
        in(p, lp, m, fall);
        try {
            ForgeHooks.legacyBridgePost(new TickEvent.PlayerTickEvent(start ? TickEvent.Phase.START : TickEvent.Phase.END, lp, side));
            if (start && lp.field_71088_bW > 0) lp.field_71088_bW--; // timeUntilPortal, as 1.12.2's onEntityUpdate (the Aether's portal waits on it)
            // 1.12.2's EntityLivingBase.onUpdate posted LivingUpdateEvent each tick, after PlayerTickEvent START (the Aether runs its player logic from it)
            if (start) ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent(lp));
            if (start && side == Side.CLIENT) Client.tickOwn(lp);
            if (armour) for (var slot : new net.minecraft.world.entity.EquipmentSlot[] {net.minecraft.world.entity.EquipmentSlot.FEET, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.HEAD}) {
                var stack = p.getItemBySlot(slot);
                if (stack.getItem() instanceof LegacyBridgeItem item) item.clientArmorTick(stack, lp.field_70170_p, lp);
            }
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy player tick failed", e);
        }
        out(p, lp, m, fall, side == Side.CLIENT);
    }

    static void in(Player p, EntityPlayer lp, Vec3 m, float fall) {
        lp.field_70159_w = m.x; lp.field_70181_x = m.y; lp.field_70179_y = m.z;
        lp.field_70143_R = fall;
        lp.field_70122_E = p.onGround();
        var bb = p.getBoundingBox(); // its position is copied into the fields, so the box has to be too (the Aether's parachute hangs from it)
        lp.func_174826_a(new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(bb.minX, bb.minY, bb.minZ, bb.maxX, bb.maxY, bb.maxZ));
        lp.field_70173_aa = p.tickCount; // ticksExisted: the stand-in has no tick of its own (the Aether wears zanite every 400th)
        lp.field_70133_I = false;
        lp.field_70138_W = p.maxUpStep();
        lp.field_191988_bg = p.zza; lp.field_70702_br = p.xxa; // moveForward/moveStrafing: legacy boots act only while the player walks (Thaumcraft's Traveller boots)
        lp.legacyBridgeSneaking = sneaking(p);
        lp.legacyBridgeSprinting = p.isSprinting();
        if (lp instanceof legacybridge.facade.world.BridgedPlayer) lp.legacyBridgeEyeHeight = p.getEyeHeight();
        lp.legacyBridgeSpectator = p.isSpectator();
    }

    /** On a legacy mount the client's held key counts, not the flag the mount clears every tick (1.12.2 got it anew with each input packet). */
    static boolean sneaking(Player p) {
        return p instanceof net.minecraft.server.level.ServerPlayer sp && sp.getVehicle() instanceof LegacyBridgeEntity ? sp.getLastClientInput().shift() : p.isShiftKeyDown();
    }

    private static final net.minecraft.resources.Identifier STEP = net.minecraft.resources.Identifier.fromNamespaceAndPath("legacybridge", "step_height");

    /** What legacy code changed goes back to the modern player. */
    static void out(Player p, EntityPlayer lp, Vec3 m, float fall, boolean client) {
        if (lp.field_70143_R != fall) p.fallDistance = lp.field_70143_R;
        if (lp.field_70122_E && !p.onGround()) p.setOnGround(true); // stood on by legacy code (ProjectE's gem helmet walks on water): jumping works from there
        if (lp.field_70138_W != p.maxUpStep()) { // 1.12.2's stepHeight field is today's step height attribute (ProjectE's gem boots: step assist)
            var a = p.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.STEP_HEIGHT);
            if (a != null) {
                a.removeModifier(STEP);
                double add = lp.field_70138_W - a.getValue();
                if (add != 0) a.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(STEP, add, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
            }
        }
        boolean moved = lp.field_70159_w != m.x || lp.field_70181_x != m.y || lp.field_70179_y != m.z;
        if (moved && (client || lp.field_70133_I)) {
            p.setDeltaMovement(lp.field_70159_w, lp.field_70181_x, lp.field_70179_y);
            if (!client) p.syncVelocity = true; // sends the motion to the player itself (needsSync only tells the others)
        }
        lp.field_70133_I = false;
    }

    /** Separate class: the client's player classes exist only in the client. */
    static final class Client {
        /** Forge 1.12.2's InputUpdateEvent: how the Aether hears the jump key (gravitite jump, mounts).
         *  shortcut: what a mod writes back into the input is ignored; send it back if a mod steers the player that way. */
        static void input(net.neoforged.neoforge.client.event.MovementInputUpdateEvent e) {
            if (e.getEntity() != net.minecraft.client.Minecraft.getInstance().player) return;
            var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
            if (lp == null || lp.field_70170_p == null) return;
            if (lp.field_71158_b == null) lp.field_71158_b = new legacybridge.v1122.net.minecraft.util.MovementInput();
            var move = e.getInput().getMoveVector();
            lp.field_71158_b.field_78902_a = move.x;
            lp.field_71158_b.field_192832_b = move.y;
            lp.field_71158_b.field_78901_c = e.getInput().keyPresses.jump();
            lp.field_71158_b.field_78899_d = e.getInput().keyPresses.shift();
            try { ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.client.event.InputUpdateEvent(lp, lp.field_71158_b)); }
            catch (RuntimeException | LinkageError t) { LegacyBridgeMod.LOG.error("legacy input event failed", t); }
        }

        static void activate(Player p, LegacyBridgeBlock block, net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.BlockHitResult hit) {
            var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
            if (p != net.minecraft.client.Minecraft.getInstance().player || lp == null || lp.field_70170_p == null) return;
            var at = hit.getLocation();
            look(p, lp);
            try {
                block.legacy().func_180639_a(lp.field_70170_p, new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), block.legacyState(state), lp,
                        legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND, legacybridge.v1122.net.minecraft.util.EnumFacing.values()[hit.getDirection().ordinal()],
                        (float) (at.x - pos.getX()), (float) (at.y - pos.getY()), (float) (at.z - pos.getZ()));
            } catch (RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.error("client onBlockActivated of {} failed", block.legacy().getRegistryName(), e); }
            finally { lp.legacyBridgeGui = null; } // windows with slots are opened by the server
        }

        /** 1.12.2's player turned with the mouse; the copy is per tick, so a click takes the view as it is now (mods trace their own ray). */
        static void look(Player p, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp) {
            lp.field_70177_z = p.getYRot(); lp.field_70125_A = p.getXRot();
        }

        /** The client's own player as mods see it, looking where it looks now; null for anyone else. */
        static legacybridge.v1122.net.minecraft.entity.player.EntityPlayer looking(Player p) {
            var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
            if (p != net.minecraft.client.Minecraft.getInstance().player || lp == null || lp.field_70170_p == null) return null;
            look(p, lp);
            return lp;
        }

        /** Entities mods spawned on this client only: never drawn, ticked with the player. shortcut: capped at 64 */
        private static final java.util.List<legacybridge.v1122.net.minecraft.entity.Entity> OWN = new java.util.ArrayList<>();

        static void own(legacybridge.v1122.net.minecraft.entity.Entity e) { if (OWN.size() < 64) OWN.add(e); }

        /**
         * What the client itself spawned stands in for the server's picture of the same thing beside it: only it knows what it was made with
         * (the Aether's parachute is golden only there). shortcut: other players see the server's, so a golden parachute looks white to them.
         */
        static legacybridge.v1122.net.minecraft.entity.Entity ownNear(legacybridge.v1122.net.minecraft.entity.Entity e) {
            for (var own : OWN) if (own.getClass() == e.getClass() && !own.field_70128_L && own.field_70170_p == e.field_70170_p && own.func_70068_e(e) < 16) return own;
            return e;
        }

        static void tickOwn(EntityPlayer lp) {
            for (var e : new java.util.ArrayList<>(OWN)) {
                if (e.field_70170_p != lp.field_70170_p || e.field_70128_L) { OWN.remove(e); continue; }
                try { e.func_70071_h_(); }
                catch (RuntimeException | LinkageError ex) { OWN.remove(e); LegacyBridgeMod.LOG.error("client-side legacy entity {} failed to tick; dropped", e, ex); }
            }
        }

        private static net.minecraft.client.Minecraft mc() { return net.minecraft.client.Minecraft.getInstance(); }

        static void tick(Player p, boolean start) {
            if (p != net.minecraft.client.Minecraft.getInstance().player) return;
            var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
            if (lp == null || lp.field_70170_p == null) return; // no legacy client world yet
            // the previous tick's position, as 1.12.2 keeps it: without it the lasers/TESRs interpolate from a stale spot and jump with every frame's partial tick
            lp.func_145769_d(p.getId()); // the server knows this player by it (portal packets)
            lp.field_184239_as = p.getVehicle() instanceof LegacyBridgeEntity ride ? ride.legacy() : null; // ridingEntity (the Aether's moa jump counter)
            lp.legacyBridgeUuid = p.getUUID();
            lp.field_71068_ca = p.experienceLevel; lp.field_71067_cb = p.totalExperience; lp.field_71106_cc = p.experienceProgress; // Thaumcraft's focal manipulator shows the cost by it
            lp.func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111267_a).func_111128_a(p.getMaxHealth()); // Mantle's heart rows, Thaumcraft's low-health looks
            lp.func_70606_j(p.getHealth());
            lp.func_110149_m(p.getAbsorptionAmount()); // golden-apple hearts in Mantle's heart bar
            if (mc().gameMode != null) { // what 1.12.2's PlayerControllerMP told of the block being mined (Tinkers' extra cracks)
                var pc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71442_b;
                pc.field_78778_j = mc().gameMode.isDestroying() && mc().hitResult instanceof net.minecraft.world.phys.BlockHitResult;
                if (pc.field_78778_j) {
                    var at = ((net.minecraft.world.phys.BlockHitResult) mc().hitResult).getBlockPos();
                    pc.field_178895_c = new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX(), at.getY(), at.getZ());
                }
                pc.field_78770_f = pc.field_78778_j ? (mc().gameMode.getDestroyStage() + 1) / 10F : 0F;
            }
            lp.field_70142_S = lp.field_70169_q = p.xo; lp.field_70137_T = lp.field_70167_r = p.yo; lp.field_70136_U = lp.field_70166_s = p.zo;
            lp.func_70107_b(p.getX(), p.getY(), p.getZ()); // with the box: mods search around the client player (the Valkyrie lance picks its target there)
            lp.field_70177_z = p.getYRot(); lp.field_70125_A = p.getXRot();
            LegacyMenus.wearing(p, lp);
            lp.field_71075_bZ.field_75098_d = p.getAbilities().instabuild; // capabilities.isCreativeMode (the Aether's creative inventory button)
            // a fast fall: mods search the whole inventory on the client too (the Aether's parachute). shortcut: only then, the rest of the time it holds what is worn and held
            if (start && p.getDeltaMovement().y < -1.5) LegacyMenus.carrying(p, lp);
            var mc = net.minecraft.client.Minecraft.getInstance(); // inGameHasFocus: Baubles' key only opens its window when true
            legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71415_G = mc.gui.screen() == null; // shortcut: ignores OS window focus (pause-on-lost-focus opens a screen anyway)
            LegacyPlayerTick.tick(p, lp, Side.CLIENT, start, start);
            if (!start) { // 1.12.2 ticked the inventory on the client too (IC2's drill and chainsaw start and stop their sounds there)
                var main = p.getInventory().getNonEquipmentItems();
                int selected = p.getInventory().getSelectedSlot();
                for (int i = 0; i < main.size(); i++)
                    if (main.get(i).getItem() instanceof LegacyBridgeItem item) item.clientTick(main.get(i), lp.field_70170_p, lp, i, i == selected);
            }
        }
    }
}
