package legacybridge.backend;

import com.mojang.blaze3d.vertex.PoseStack;
import legacybridge.facade.client.LegacyWorldRender;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Client: the items, blocks and the game's own mobs a legacy tile entity renderer drew beside its quads (LegacyWorldRender), as the game draws them. */
final class LegacyDrawn {
    private record Item(ItemStackRenderState state, LegacyWorldRender.Item of) {}
    private record Block(BlockModelRenderState state, LegacyWorldRender.Block of) {}
    private record Mob(EntityRenderState state, LegacyWorldRender.Mob of) {}
    static final LegacyDrawn NONE = new LegacyDrawn();
    private final List<Item> items = new ArrayList<>();
    private final List<Block> blocks = new ArrayList<>();
    private final List<Mob> mobs = new ArrayList<>();
    /** The game's mob for one a mod keeps to draw (a trophy's). */
    private static final Map<Object, Entity> STAND_INS = new com.google.common.collect.MapMaker().weakKeys().makeMap();

    private static final java.util.Set<Object> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    boolean isEmpty() { return items.isEmpty() && blocks.isEmpty() && mobs.isEmpty(); }
    int size() { return items.size() + blocks.size() + mobs.size(); }

    /** What was drawn since LegacyWorldRender.begin (call after end). */
    static LegacyDrawn take() {
        var items = LegacyWorldRender.items();
        var blocks = LegacyWorldRender.blocks();
        var mobs = LegacyWorldRender.mobs();
        if (items.isEmpty() && blocks.isEmpty() && mobs.isEmpty()) return NONE;
        var mc = Minecraft.getInstance();
        var out = new LegacyDrawn();
        for (var i : items) {
            var stack = LegacyStacks.toModern((legacybridge.v1122.net.minecraft.item.ItemStack) i.stack());
            if (stack.isEmpty()) continue;
            var state = new ItemStackRenderState();
            mc.getItemModelResolver().updateForTopItem(state, stack, LegacyEntityRenderer.display(i.transform()), mc.level, null, 0);
            out.items.add(new Item(state, i));
        }
        for (var b : blocks) {
            var modern = NeoForgeWorldAccess.modernState((legacybridge.v1122.net.minecraft.block.state.IBlockState) b.state());
            if (modern == null) continue;
            var state = new BlockModelRenderState();
            mc.getBlockModelResolver().update(state, modern, net.minecraft.client.renderer.entity.TntRenderer.BLOCK_DISPLAY_CONTEXT);
            out.blocks.add(new Block(state, b));
        }
        for (var m : mobs) {
            var e = (legacybridge.v1122.net.minecraft.entity.Entity) m.entity();
            var modern = STAND_INS.computeIfAbsent(e, k -> {
                var kind = LegacyMobView.kindOf(e);
                var made = kind == null ? null : kind.create(mc.level, net.minecraft.world.entity.EntitySpawnReason.LOAD);
                if (made instanceof net.minecraft.world.entity.item.ItemEntity i && e instanceof legacybridge.v1122.net.minecraft.entity.item.EntityItem l) i.setItem(LegacyStacks.toModern(l.func_92059_d()));
                if (made != null) made.setId(Integer.MAX_VALUE - STAND_INS.size()); // it never joins the world, which gives them; some renderers ask
                return made == null ? new net.minecraft.world.entity.Marker(net.minecraft.world.entity.EntityTypes.MARKER, mc.level) : made; // a marker draws nothing
            });
            modern.setYRot(e.field_70177_z); modern.yRotO = e.field_70126_B;
            modern.setXRot(e.field_70125_A); modern.xRotO = e.field_70127_C;
            modern.tickCount = e.field_70173_aa;
            if (modern instanceof net.minecraft.world.entity.LivingEntity living) {
                living.yBodyRot = living.yBodyRotO = m.yaw();
                living.yHeadRot = living.yHeadRotO = e instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l ? l.field_70759_as : m.yaw();
            }
            try {
                var state = mc.getEntityRenderDispatcher().extractEntity(modern, m.partialTicks());
                state.shadowRadius = 0;
                out.mobs.add(new Mob(state, m));
            } catch (RuntimeException ex) { // not a reason to stop the game
                if (FAILED.add(modern.getType())) LegacyBridgeMod.LOG.error("{} inside a legacy renderer can't be drawn (logged once)", modern.getType(), ex);
            }
        }
        return out;
    }

    void submit(PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera, int light) {
        for (var i : items) at(pose, i.of.matrix(), () -> i.state.submit(pose, collector, i.of.light() >= 0 ? i.of.light() : light, OverlayTexture.NO_OVERLAY, 0));
        for (var b : blocks) at(pose, b.of.matrix(), () -> b.state.submit(pose, collector, b.of.light() >= 0 ? b.of.light() : light, OverlayTexture.NO_OVERLAY, 0));
        for (var m : mobs) at(pose, m.of.matrix(), () -> {
            m.state.lightCoords = m.of.light() >= 0 ? m.of.light() : light;
            Minecraft.getInstance().getEntityRenderDispatcher().submit(m.state, camera, 0, 0, 0, pose, collector);
        });
    }

    private static void at(PoseStack pose, float[] m, Runnable draw) {
        pose.pushPose();
        pose.mulPose(new org.joml.Matrix4f(m[0], m[4], m[8], m[12], m[1], m[5], m[9], m[13], m[2], m[6], m[10], m[14], m[3], m[7], m[11], m[15]));
        draw.run();
        pose.popPose();
    }
}
