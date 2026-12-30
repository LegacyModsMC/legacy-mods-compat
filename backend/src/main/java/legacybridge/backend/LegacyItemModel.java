package legacybridge.backend;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.item.ItemStack;

/**
 * Client only: an item drawn by its mod's own model loader (D20 custom loaders, items): Forge's ICustomModelLoader model,
 * its override list asked for this very stack (IC2's fluid cell shows the fluid inside), its quads converted each time the
 * item is drawn. The generated item definition names it {"type": "legacybridge:legacy_custom", "look": "custom|..."}.
 * Held, dropped and GUI placement: vanilla's item/generated transforms, which 1.12.2's flat mod items inherited.
 * A model that gives its own 1.12.2 transforms (getItemCameraTransforms: BuildCraft's engines, drawn as angled blocks) uses those.
 */
final class LegacyItemModel implements ItemModel {
    static final net.minecraft.resources.Identifier GENERATED = net.minecraft.resources.Identifier.withDefaultNamespace("item/generated");
    static final net.minecraft.resources.Identifier TYPE = net.minecraft.resources.Identifier.parse(LegacyClientAssets.CUSTOM_TYPE);

    record Unbaked(String look) implements ItemModel.Unbaked {
        static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(Codec.STRING.fieldOf("look").forGetter(Unbaked::look)).apply(i, Unbaked::new));
        @Override public MapCodec<Unbaked> type() { return CODEC; }
        @Override public ItemModel bake(ItemModel.BakingContext context, org.joml.Matrix4fc transform) {
            return new LegacyItemModel(look, transform, context.blockModelBaker().getModel(GENERATED).getTopTransforms());
        }
        @Override public void resolveDependencies(Resolver resolver) { resolver.markDependency(GENERATED); }
    }

    static void register(net.neoforged.neoforge.client.event.RegisterItemModelsEvent e) {
        e.register(TYPE, Unbaked.CODEC);
        e.register(MESH_TYPE, Mesh.Unbaked.CODEC);
        e.register(OVERRIDES_TYPE, Overrides.Unbaked.CODEC);
    }

    static final net.minecraft.resources.Identifier OVERRIDES_TYPE = net.minecraft.resources.Identifier.fromNamespaceAndPath("legacybridge", "legacy_overrides");

    /** A model JSON's override list: the last override whose properties (the item's addPropertyOverride getters) all reach their values draws, as 1.12.2's ItemOverrideList. */
    static final class Overrides implements ItemModel {
        record Alt(java.util.Map<String, Float> predicates, ItemModel.Unbaked model) {
            static final Codec<Alt> CODEC = RecordCodecBuilder.create(i -> i.group(
                    Codec.unboundedMap(Codec.STRING, Codec.FLOAT).fieldOf("predicates").forGetter(Alt::predicates),
                    net.minecraft.client.renderer.item.ItemModels.CODEC.fieldOf("model").forGetter(Alt::model)).apply(i, Alt::new));
        }

        record Unbaked(ItemModel.Unbaked base, java.util.List<Alt> overrides) implements ItemModel.Unbaked {
            static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                    net.minecraft.client.renderer.item.ItemModels.CODEC.fieldOf("base").forGetter(Unbaked::base),
                    Alt.CODEC.listOf().fieldOf("overrides").forGetter(Unbaked::overrides)).apply(i, Unbaked::new));
            @Override public MapCodec<Unbaked> type() { return CODEC; }
            @Override public ItemModel bake(ItemModel.BakingContext context, org.joml.Matrix4fc transform) {
                return new Overrides(base.bake(context, transform), overrides.stream().map(o -> java.util.Map.entry(o.predicates(), o.model().bake(context, transform))).toList());
            }
            @Override public void resolveDependencies(Resolver resolver) { base.resolveDependencies(resolver); overrides.forEach(o -> o.model().resolveDependencies(resolver)); }
        }

        private final ItemModel base;
        private final java.util.List<java.util.Map.Entry<java.util.Map<String, Float>, ItemModel>> overrides;
        Overrides(ItemModel base, java.util.List<java.util.Map.Entry<java.util.Map<String, Float>, ItemModel>> overrides) { this.base = base; this.overrides = overrides; }

        @Override
        public void update(ItemStackRenderState state, ItemStack stack, net.minecraft.client.renderer.item.ItemModelResolver resolver, net.minecraft.world.item.ItemDisplayContext context,
                           net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.entity.ItemOwner owner, int seed) {
            var legacy = LegacyStacks.toLegacy(stack);
            ItemModel pick = base;
            if (legacy != null) for (int i = overrides.size() - 1; i >= 0; i--) {
                boolean all = true;
                for (var p : overrides.get(i).getKey().entrySet()) {
                    var getter = legacy.func_77973_b().func_185045_a(new legacybridge.v1122.net.minecraft.util.ResourceLocation(p.getKey()));
                    try { all &= getter != null && getter.func_185085_a(legacy, legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71441_e, holder(owner)) >= p.getValue(); }
                    catch (RuntimeException e) { all = false; }
                }
                if (all) { pick = overrides.get(i).getValue(); break; }
            }
            pick.update(state, stack, resolver, context, level, owner, seed);
        }
    }

    static final net.minecraft.resources.Identifier MESH_TYPE = net.minecraft.resources.Identifier.parse(LegacyClientAssets.MESH_TYPE);

    /** An item whose mod's mesh definition picks its model per stack: the models it can name, by their 1.12.2 location. */
    static final class Mesh implements ItemModel {
        record Unbaked(java.util.Map<String, ItemModel.Unbaked> models) implements ItemModel.Unbaked {
            static final MapCodec<Unbaked> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                    Codec.unboundedMap(Codec.STRING, net.minecraft.client.renderer.item.ItemModels.CODEC).fieldOf("models").forGetter(Unbaked::models)).apply(i, Unbaked::new));
            @Override public MapCodec<Unbaked> type() { return CODEC; }
            @Override public ItemModel bake(ItemModel.BakingContext context, org.joml.Matrix4fc transform) {
                var baked = new java.util.HashMap<String, ItemModel>();
                models.forEach((k, v) -> baked.put(k, v.bake(context, transform)));
                return new Mesh(baked);
            }
            @Override public void resolveDependencies(Resolver resolver) { models.values().forEach(m -> m.resolveDependencies(resolver)); }
        }

        private final java.util.Map<String, ItemModel> models;
        Mesh(java.util.Map<String, ItemModel> models) { this.models = models; }

        @Override
        public void update(ItemStackRenderState state, ItemStack stack, net.minecraft.client.renderer.item.ItemModelResolver resolver, net.minecraft.world.item.ItemDisplayContext context,
                           net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.entity.ItemOwner owner, int seed) {
            var legacy = LegacyStacks.toLegacy(stack);
            var mesh = legacy == null ? null : legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeMeshes().get(legacy.func_77973_b());
            if (mesh == null) return;
            Object mrl;
            try { mrl = mesh.func_178113_a(legacy); } catch (RuntimeException e) { return; }
            var model = mrl == null ? null : models.get(mrl.toString());
            if (model != null) model.update(state, stack, resolver, context, level, owner, seed);
        }
    }

    private final String look;
    private final org.joml.Matrix4fc transform;
    private final net.minecraft.client.resources.model.cuboid.ItemTransforms transforms;
    /** Stacks whose model threw (each logged once): one bad cover mustn't blank every other (Multipart's microblocks). */
    private final java.util.Set<String> failed = java.util.concurrent.ConcurrentHashMap.newKeySet();
    /** A resource reload makes a new model, so sprites never go stale. */
    private final LegacyLooks.KnownQuads known = new LegacyLooks.KnownQuads();

    LegacyItemModel(String look, org.joml.Matrix4fc transform, net.minecraft.client.resources.model.cuboid.ItemTransforms transforms) { this.look = look; this.transform = transform; this.transforms = transforms; }

    @Override
    public void update(ItemStackRenderState state, ItemStack stack, net.minecraft.client.renderer.item.ItemModelResolver resolver, net.minecraft.world.item.ItemDisplayContext context,
                       net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.entity.ItemOwner owner, int seed) {
        var legacyStack = LegacyStacks.toLegacy(stack);
        if (legacyStack == null) return;
        String kind = context + " " + legacyStack.func_77960_j() + " " + legacyStack.func_77978_p();
        if (failed.contains(kind)) return;
        try {
            var model = LegacyLooks.customModel(look);
            if (model == null) return;
            var mc = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x();
            var overrides = model.func_188617_f();
            var forStack = overrides == null ? model : overrides.handleItemState(model, legacyStack, mc.field_71441_e, holder(owner));
            if (forStack == null) forStack = model;
            if (forStack.func_188618_c()) { LegacyBuiltinItem.byModel(state, this, legacyStack, forStack, context, transform); return; }
            var own = ownTransform(forStack, context);
            org.joml.Matrix4f local = null;
            try { // always asked, as Forge did (iChunUtil's models remember the view); its matrix counts for a model that gives no camera transforms (Logistics Pipes' blocks)
                var placed = forStack.handlePerspective(legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.valueOf(context.name()));
                if (own == null) local = byPerspective(placed, context);
                if (local != null && placed.getLeft() instanceof legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel m) forStack = m;
            } catch (IllegalArgumentException newer) { } // views newer than 1.12.2 (on a shelf)
            var quads = new java.util.ArrayList<net.minecraft.client.resources.model.geometry.BakedQuad>();
            var colours = new it.unimi.dsi.fastutil.ints.IntArrayList();
            java.util.List<legacybridge.facade.client.LegacyWorldRender.Quad> drawn;
            var buffer = legacybridge.v1122.net.minecraft.client.renderer.Tessellator.func_178181_a().func_178180_c();
            legacybridge.facade.client.LegacyWorldRender.begin();
            buffer.func_181668_a(7, legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176599_b); // 1.12.2 was collecting the item's quads now; iChunUtil's models draw themselves by hand only then
            try {
                for (int i = 0; i < 7; i++)
                    quads.addAll(LegacyLooks.convert(forStack.func_188616_a(null, i < 6 ? legacybridge.v1122.net.minecraft.util.EnumFacing.values()[i] : null, 0L), com.mojang.blaze3d.platform.Transparency.TRANSLUCENT, colours, known.ifUseful()));
            } finally {
                buffer.func_178977_d();
                drawn = legacybridge.facade.client.LegacyWorldRender.end();
            }
            if (!drawn.isEmpty()) LegacyBuiltinItem.layer(state, this, legacyStack, drawn, local != null ? new org.joml.Matrix4f(local).mul(transform) : transform, own != null ? own : local != null ? net.minecraft.client.resources.model.cuboid.ItemTransform.NO_TRANSFORM : transforms.getTransform(context));
            state.appendModelIdentityElement(this);
            state.appendModelIdentityElement(legacyStack.func_77978_p() == null ? "" : legacyStack.func_77978_p().toString()); // re-drawn when the stack's data changes
            var layer = state.newLayer();
            layer.setQuads(ItemQuads.split(quads));
            layer.setUsesBlockLight((own != null || local != null) && gui3d(forStack)); // 1.12.2 lit 3D items (isGui3d) like blocks
            layer.setLocalTransform(local != null ? local.mul(transform) : transform);
            layer.setItemTransform(own != null ? own : local != null ? net.minecraft.client.resources.model.cuboid.ItemTransform.NO_TRANSFORM : transforms.getTransform(context));
            layer.tintLayers().addAll(colours);
        } catch (RuntimeException | LinkageError e) {
            if (failed.add(kind)) LegacyBridgeMod.LOG.error("legacy item model {} failed to draw {}; this one stays blank", look, kind, e);
        }
    }

    /** Who holds the stack, as 1.12.2 told the model (Portal Gun asks which hand); null for one nobody holds. */
    private static legacybridge.v1122.net.minecraft.entity.EntityLivingBase holder(net.minecraft.world.entity.ItemOwner owner) {
        return owner != null && owner.asLivingEntity() != null && LegacyBridgeEntity.riderOf(owner.asLivingEntity()) instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l ? l : null;
    }

    /** A handlePerspective answer as a local transform (1.12.2 applied the matrix, then centred the model), or null when it gives no matrix. */
    static org.joml.Matrix4f byPerspective(org.apache.commons.lang3.tuple.Pair<?, ?> placed, net.minecraft.world.item.ItemDisplayContext context) {
        var local = new org.joml.Matrix4f().translation(0.5F, 0.5F, 0.5F);
        return LegacyBuiltinItem.perspective(local, placed, context) ? local.translate(-0.5F, -0.5F, -0.5F) : null;
    }

    /** The 1.12.2 model's own transform for this view, or null when it gives none (or only the identity default). */
    static net.minecraft.client.resources.model.cuboid.ItemTransform ownTransform(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel model, net.minecraft.world.item.ItemDisplayContext context) {
        legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms all;
        try { all = model.func_177552_f(); } catch (RuntimeException | LinkageError e) { return null; }
        if (all == null || all == legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.field_178357_a) return null;
        legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType type;
        try { type = legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.valueOf(context.name()); }
        catch (IllegalArgumentException newer) { return null; } // views newer than 1.12.2 (on a shelf)
        var t = all.func_181688_b(type);
        if (t == null || isIdentity(t)) return null;
        // 1.12.2 stored translation already divided by 16, as today's ItemTransform does
        return new net.minecraft.client.resources.model.cuboid.ItemTransform(vec(t.field_178364_b, 0), vec(t.field_178365_c, 0), vec(t.field_178363_d, 1));
    }

    private static boolean isIdentity(legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemTransformVec3f t) {
        var r = t.field_178364_b; var tr = t.field_178365_c; var sc = t.field_178363_d;
        return (r == null || r.x == 0 && r.y == 0 && r.z == 0) && (tr == null || tr.x == 0 && tr.y == 0 && tr.z == 0) && (sc == null || sc.x == 1 && sc.y == 1 && sc.z == 1);
    }

    private static org.joml.Vector3f vec(legacybridge.v1122.org.lwjgl.util.vector.Vector3f v, float none) {
        return v == null ? new org.joml.Vector3f(none) : new org.joml.Vector3f(v.x, v.y, v.z);
    }

    private static boolean gui3d(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel model) {
        try { return model.func_177556_c(); } catch (RuntimeException | LinkageError e) { return true; }
    }
}
