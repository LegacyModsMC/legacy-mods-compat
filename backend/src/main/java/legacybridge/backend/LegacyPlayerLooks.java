package legacybridge.backend;

import com.mojang.blaze3d.vertex.PoseStack;
import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager;
import legacybridge.v1122.net.minecraft.client.renderer.entity.RenderPlayer;
import legacybridge.v1122.net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

/**
 * Client: what 1.12.2 mods draw on players. Forge's RenderPlayerEvent.Pre (cancelling it hides the player), the layers mods
 * add to the player renderers (capes, wings, pendants, gloves) and Forge's RenderSpecificHandEvent (gloves in first person).
 * 1.12.2 code wants an AbstractClientPlayer: the local player's, or an EntityOtherPlayerMP kept here for each other player
 * (also listed in the client world's playerEntities, so a mod's packet finds them by entity id).
 */
final class LegacyPlayerLooks {
    private LegacyPlayerLooks() {}
    private static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    /** Layers that drew something (the showcase reports them). */
    static final java.util.Set<String> DRAWN = java.util.concurrent.ConcurrentHashMap.newKeySet();

    static void before(RenderPlayerEvent.Pre<?> e) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(e.getRenderState().id) instanceof net.minecraft.world.entity.player.Player p)) return;
        var lp = p == mc.player ? legacy() : OTHERS.get(p);
        if (lp == null) return;
        var event = new legacybridge.v1122.net.minecraftforge.client.event.RenderPlayerEvent.Pre(lp);
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event);
        if (event.isCanceled()) e.setCanceled(true);
    }

    private static legacybridge.v1122.net.minecraft.client.entity.EntityPlayerSP legacy() {
        var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
        return lp == null || lp.field_70170_p == null ? null : lp;
    }

    private static final java.util.Map<net.minecraft.world.entity.player.Player, legacybridge.v1122.net.minecraft.client.entity.EntityOtherPlayerMP> OTHERS = new java.util.HashMap<>();

    /** End of each client tick: one legacy player per other player here, and every player's positions for its cape. */
    static void tick(legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient world) {
        var mc = Minecraft.getInstance();
        var here = world == null || mc.level == null ? java.util.List.<net.minecraft.client.player.AbstractClientPlayer>of() : mc.level.players();
        OTHERS.entrySet().removeIf(e -> {
            boolean gone = !here.contains(e.getKey()) || e.getValue().field_70170_p != world;
            if (gone && e.getValue().field_70170_p != null) e.getValue().field_70170_p.field_73010_i.remove(e.getValue());
            return gone;
        });
        for (var p : here) {
            legacybridge.v1122.net.minecraft.client.entity.AbstractClientPlayer lp;
            if (p == mc.player) lp = legacy();
            else {
                var other = OTHERS.get(p);
                if (other == null) {
                    other = legacybridge.v1122.net.minecraft.client.entity.EntityOtherPlayerMP.legacyBridgeCreate(p.getGameProfile(), p.getId());
                    other.field_70170_p = world;
                    OTHERS.put(p, other);
                    @SuppressWarnings("unchecked") java.util.List<Object> list = world.field_73010_i;
                    list.add(other);
                }
                other.field_70177_z = p.getYRot(); other.field_70125_A = p.getXRot();
                other.legacyBridgeSneaking = p.isShiftKeyDown();
                lp = other;
            }
            if (lp != null) lp.legacyBridgeTrack(p.getX(), p.getY(), p.getZ(), p.onGround());
        }
    }

    /** The legacy player behind a drawn one; null for a mannequin. */
    static legacybridge.v1122.net.minecraft.client.entity.AbstractClientPlayer wearer(net.minecraft.client.renderer.entity.state.AvatarRenderState state) {
        var mc = Minecraft.getInstance();
        if (mc.level == null || !(mc.level.getEntity(state.id) instanceof net.minecraft.world.entity.player.Player p)) return null;
        return p == mc.player ? legacy() : OTHERS.get(p);
    }

    static void after(RenderPlayerEvent.Post<?> e) {
        var mc = Minecraft.getInstance();
        var state = e.getRenderState();
        if (mc.level == null || state.isSpectator || !(mc.level.getEntity(state.id) instanceof net.minecraft.world.entity.player.Player p)) return;
        var lp = p == mc.player ? legacy() : OTHERS.get(p);
        if (DRAWN.add("seen")) LegacyBridgeMod.LOG.info("legacy player layers: legacy player {}, {} layers", lp != null,
                ((RenderPlayer) RenderManager.LEGACY_BRIDGE.getSkinMap().get("default")).field_177097_h.size());
        if (lp == null) return;
        boolean slim = state.skin.model() == net.minecraft.world.entity.player.PlayerModelType.SLIM;
        var renderer = (RenderPlayer) RenderManager.LEGACY_BRIDGE.getSkinMap().get(slim ? "slim" : "default");
        if (renderer.field_177097_h.isEmpty()) return;
        float partial = e.getPartialTick();
        lp.legacyBridgeSkinType = slim ? "slim" : "default";
        lp.legacyBridgeSneaking = state.isCrouching;
        lp.field_70761_aq = lp.field_70760_ar = state.bodyRot;
        lp.field_70759_as = lp.field_70758_at = state.bodyRot + state.yRot; // head yaw and pitch, "previous" too: Baubles places goggles by them
        lp.field_70125_A = lp.field_70127_C = state.xRot;
        var model = renderer.func_177087_b();
        model.field_78117_n = state.isCrouching;
        model.field_78093_q = state.isPassenger;
        model.field_78095_p = p.getSwingAnimation(partial);
        float swing = state.walkAnimationPos, amount = state.walkAnimationSpeed, age = state.ageInTicks;
        LegacyWorldRender.begin();
        java.util.List<LegacyWorldRender.Quad> quads;
        try {
            model.func_78087_a(swing, amount, age, state.yRot, state.xRot, 0.0625F, lp);
            // 1.12.2's RenderLivingBase: turned to the body, flipped into model space (y down), the player a little smaller
            GlStateManager.func_179114_b(180F - state.bodyRot, 0F, 1F, 0F);
            GlStateManager.func_179152_a(-0.9375F, -0.9375F, 0.9375F);
            GlStateManager.func_179109_b(0F, -1.501F, 0F);
            for (Object o : renderer.field_177097_h) {
                var layer = (LayerRenderer) o;
                GlStateManager.func_179094_E();
                GlStateManager.func_179131_c(1F, 1F, 1F, 1F);
                try {
                    layer.func_177141_a(lp, swing, amount, partial, age, state.yRot, state.xRot, 0.0625F);
                } catch (RuntimeException | LinkageError x) {
                    if (FAILED.add(layer.getClass().getName())) LegacyBridgeMod.LOG.error("legacy player layer {} failed (logged once)", layer.getClass().getName(), x);
                }
                GlStateManager.func_179121_F();
            }
        } finally {
            quads = LegacyWorldRender.end();
        }
        if (!quads.isEmpty() && DRAWN.add(p == mc.player ? "layers" : "layers, other player")) LegacyBridgeMod.LOG.info("legacy player layers drew {} quads ({})", quads.size(), p == mc.player ? "own player" : "other player");
        LegacyEntityRenderer.submitQuads(quads, e.getPoseStack(), e.getSubmitNodeCollector(), state.lightCoords);
    }

    private static legacybridge.v1122.net.minecraft.item.ItemStack inHand(net.minecraft.world.item.ItemStack s) {
        var l = LegacyStacks.toLegacy(s);
        return l == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : l;
    }

    static void hand(RenderHandEvent e) {
        var lp = legacy();
        if (lp == null) return;
        var mc = Minecraft.getInstance();
        lp.legacyBridgeSkinType = mc.player.getSkin().model() == net.minecraft.world.entity.player.PlayerModelType.SLIM ? "slim" : "default";
        var legacy = LegacyStacks.toLegacy(e.getItemStack());
        var event = new legacybridge.v1122.net.minecraftforge.client.event.RenderSpecificHandEvent(
                e.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND ? legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND : legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND,
                e.getPartialTick(), e.getInterpolatedPitch(), e.getSwingProgress(), e.getEquipProgress(), legacy == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : legacy); // never null in 1.12.2
        var held = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_175597_ag(); // what 1.12.2 kept in hand: never null (CodeChickenLib's held maps read it)
        held.field_187467_d = inHand(mc.player.getMainHandItem());
        held.field_187468_e = inHand(mc.player.getOffhandItem());
        LegacyWorldRender.begin();
        java.util.List<LegacyWorldRender.Quad> quads;
        try {
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event);
        } finally {
            quads = LegacyWorldRender.end();
        }
        if (!quads.isEmpty() && DRAWN.add("hand")) LegacyBridgeMod.LOG.info("legacy hand event drew {} quads", quads.size());
        PoseStack pose = e.getPoseStack();
        LegacyEntityRenderer.submitQuads(quads, pose, e.getSubmitNodeCollector(), e.getPackedLight());
        if (event.isCanceled()) e.setCanceled(true);
    }
}
