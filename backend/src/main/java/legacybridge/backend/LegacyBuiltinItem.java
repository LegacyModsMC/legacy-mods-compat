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
        var quads = draw(legacy);
        if (!quads.isEmpty()) DREW.add(legacy.func_77973_b());
        state.appendModelIdentityElement(this);
        state.appendModelIdentityElement(legacy.func_77973_b());
        state.appendModelIdentityElement(legacy.func_77960_j());
        var layer = state.newLayer();
        layer.setExtents(() -> { var v = new java.util.ArrayList<org.joml.Vector3fc>(); DRAW.getExtents(v::add); return v.toArray(org.joml.Vector3fc[]::new); });
        layer.setUsesBlockLight(true);
        layer.setLocalTransform(transform);
        layer.setItemTransform(transforms.getTransform(context));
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
            else if (tile != null) legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher.field_147556_a
                    .func_147549_a((legacybridge.v1122.net.minecraft.tileentity.TileEntity) tile.getDeclaredConstructor().newInstance(), 0, 0, 0, 0F);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            if (FAILED.add(item.getClass().getName())) LegacyBridgeMod.LOG.error("legacy item renderer of {} failed (logged once)", item.getClass().getName(), e);
        } finally {
            quads = LegacyWorldRender.end();
        }
        return quads;
    }
}
