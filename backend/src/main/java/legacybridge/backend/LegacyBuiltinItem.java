package legacybridge.backend;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import legacybridge.facade.client.LegacyWorldRender;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/**
 * Client: a 1.12.2 item whose model's parent is "builtin/entity" (mod chests, beds): drawn by its own
 * TileEntityItemStackRenderer or by the tile entity renderer it was registered with (ForgeHooksClient.registerTESRItemStack),
 * with the display transforms of its model file.
 */
final class LegacyBuiltinItem implements ItemModel {
    static final Identifier TYPE = Identifier.parse(LegacyClientAssets.BUILTIN_TYPE);
    private static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();

    private static final java.util.Set<Object> DREW = java.util.concurrent.ConcurrentHashMap.newKeySet();

    /** Whether this item's own renderer has drawn something (such an item has no particle sprite; 1.12.2 had none either). */
    static boolean drew(ItemStack stack) { var legacy = LegacyStacks.toLegacy(stack); return legacy != null && DREW.contains(legacy.func_77973_b()); }

    record Unbaked(String display) implements ItemModel.Unbaked {
        static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.STRING.fieldOf("display").forGetter(Unbaked::display)).apply(i, Unbaked::new));
        @Override public MapCodec<Unbaked> type() { return CODEC; }
        @Override public ItemModel bake(ItemModel.BakingContext context, org.joml.Matrix4fc transform) {
            return new LegacyBuiltinItem(transform, context.blockModelBaker().getModel(Identifier.parse(display)).getTopTransforms());
        }
        @Override public void resolveDependencies(Resolver resolver) { resolver.markDependency(Identifier.parse(display)); }
    }

    static void register(net.neoforged.neoforge.client.event.RegisterItemModelsEvent e) { e.register(TYPE, Unbaked.CODEC); }

    private final org.joml.Matrix4fc transform;
    private final net.minecraft.client.resources.model.cuboid.ItemTransforms transforms;

    private LegacyBuiltinItem(org.joml.Matrix4fc transform, net.minecraft.client.resources.model.cuboid.ItemTransforms transforms) {
        this.transform = transform;
        this.transforms = transforms;
    }

    private static final SpecialModelRenderer<List<LegacyWorldRender.Quad>> DRAW = new SpecialModelRenderer<>() {
        @Override public void submit(List<LegacyWorldRender.Quad> quads, PoseStack pose, SubmitNodeCollector collector, int light, int overlay, boolean foil, int outline) {
            if (quads != null) LegacyEntityRenderer.submitQuads(quads, pose, collector, light);
        }
        @Override public void getExtents(Consumer<org.joml.Vector3fc> out) {
            for (int i = 0; i < 8; i++) out.accept(new org.joml.Vector3f(i & 1, i >> 1 & 1, i >> 2 & 1));
        }
        @Override public List<LegacyWorldRender.Quad> extractArgument(ItemStack stack) { return null; }
    };

    @Override
    public void update(ItemStackRenderState state, ItemStack stack, net.minecraft.client.renderer.item.ItemModelResolver resolver, net.minecraft.world.item.ItemDisplayContext context,
                       net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.entity.ItemOwner owner, int seed) {
        var legacy = LegacyStacks.toLegacy(stack);
        if (legacy == null) return;
        layer(state, this, legacy, draw(legacy), transform, transforms.getTransform(context));
    }

    /**
     * An item whose model says "built in" (IBakedModel.isBuiltInRenderer: CodeChickenLib's IItemRenderer), drawn by the item
     * renderer the mod put in the game's place, or by the item's own renderer; placed as the model's handlePerspective says.
     */
    static void byModel(ItemStackRenderState state, Object identity, legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel model,
                        net.minecraft.world.item.ItemDisplayContext context, org.joml.Matrix4fc transform) {
        var local = new org.joml.Matrix4f().translation(0.5F, 0.5F, 0.5F); // the 1.12.2 renderers move the unit cube to the middle themselves
        legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType type;
        try { type = legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.valueOf(context.name()); }
        catch (IllegalArgumentException newer) { type = legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.FIXED; } // views newer than 1.12.2 (on a shelf)
        var placed = model.handlePerspective(type);
        if (placed != null && placed.getLeft() instanceof legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel m) model = m;
        perspective(local, placed, context);
        List<LegacyWorldRender.Quad> quads = List.of();
        LegacyWorldRender.begin();
        try {
            legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_175599_af().func_180454_a(stack, model);
        } finally {
            quads = LegacyWorldRender.end();
        }
        layer(state, identity, stack, quads, local.mul(transform), net.minecraft.client.resources.model.cuboid.ItemTransform.NO_TRANSFORM);
    }

    /** Multiplies in the matrix of a handlePerspective answer; false when it gives none. */
    static boolean perspective(org.joml.Matrix4f local, org.apache.commons.lang3.tuple.Pair<?, ?> placed, net.minecraft.world.item.ItemDisplayContext context) {
        float[] columns = placed == null ? null : legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation.legacyBridgeColumns(placed.getRight());
        if (columns == null) return false;
        var by = new org.joml.Matrix4f().set(columns);
        if (context.leftHand()) local.scale(-1, 1, 1).mul(by).scale(-1, 1, 1); // as Forge: the matrix is the right hand's
        else local.mul(by);
        return true;
    }

    static void layer(ItemStackRenderState state, Object identity, legacybridge.v1122.net.minecraft.item.ItemStack legacy, List<LegacyWorldRender.Quad> quads,
                              org.joml.Matrix4fc transform, net.minecraft.client.resources.model.cuboid.ItemTransform place) {
        if (!quads.isEmpty()) DREW.add(legacy.func_77973_b());
        state.appendModelIdentityElement(identity);
        state.appendModelIdentityElement(legacy.func_77973_b());
        state.appendModelIdentityElement(legacy.func_77960_j());
        state.appendModelIdentityElement(legacy.func_77978_p() == null ? "" : legacy.func_77978_p().toString()); // re-drawn when the stack's data changes
        var layer = state.newLayer();
        layer.setExtents(() -> { var v = new java.util.ArrayList<org.joml.Vector3fc>(); DRAW.getExtents(v::add); return v.toArray(org.joml.Vector3fc[]::new); });
        layer.setUsesBlockLight(true);
        layer.setLocalTransform(transform);
        layer.setItemTransform(place);
        layer.setupSpecialModel(DRAW, quads);
    }

    private static List<LegacyWorldRender.Quad> draw(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        var item = stack.func_77973_b();
        List<LegacyWorldRender.Quad> quads;
        LegacyWorldRender.begin();
        try {
            var own = item.legacyBridgeItemRenderer;
            Class<?> tile = legacybridge.v1122.net.minecraftforge.client.ForgeHooksClient.legacyBridgeTesrItem(item, stack.func_77960_j());
            if (own != null) own.func_192838_a(stack, 0F);
            else if (tile != null) { // as Forge: the class's renderer, no tile entity (OpenBlocks' trophies name classes that only stand for one)
                var r = legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher.field_147556_a.func_147546_a(tile);
                if (r != null) r.func_192841_a(null, 0, 0, 0, 0F, -1, 0F);
            }
        } catch (RuntimeException | LinkageError e) {
            if (FAILED.add(item.getClass().getName())) LegacyBridgeMod.LOG.error("legacy item renderer of {} failed (logged once)", item.getClass().getName(), e);
        } finally {
            quads = LegacyWorldRender.end();
        }
        return quads;
    }
}
