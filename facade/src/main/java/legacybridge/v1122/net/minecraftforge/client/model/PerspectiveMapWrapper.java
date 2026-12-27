// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PerspectiveMapWrapper implements legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel {
    /** shortcut: a model state's per-perspective parts aren't read (empty map: callers fall back to their defaults) */
    public static com.google.common.collect.ImmutableMap getTransforms(legacybridge.v1122.net.minecraftforge.common.model.IModelState p0) { return com.google.common.collect.ImmutableMap.of(); }
    public static com.google.common.collect.ImmutableMap getTransforms(legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms p0) {
        var b = com.google.common.collect.ImmutableMap.builder();
        for (var t : legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType.values())
            b.put(t, legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation.blockCenterToCorner(new legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation(p0.func_181688_b(t))));
        return b.build();
    }
    /** The model and its transform for that perspective (null: none) */
    public static org.apache.commons.lang3.tuple.Pair handlePerspective(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel p0, com.google.common.collect.ImmutableMap p1, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p2) {
        Object t = p1 == null ? null : p1.get(p2);
        return org.apache.commons.lang3.tuple.Pair.of(p0, t instanceof legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation tr ? tr.getMatrix() : null);
    }
    protected PerspectiveMapWrapper() {}
    // ---- added by tools/stubgen --merge
    private legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel parent;
    /** The parent model, held per perspective with those transforms (shortcut: the transforms aren't applied; the modern game holds items its own way) */
    public PerspectiveMapWrapper(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel p0, com.google.common.collect.ImmutableMap p1) { parent = p0; }
    @Override public java.util.List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState s, legacybridge.v1122.net.minecraft.util.EnumFacing f, long r) { return parent.func_188616_a(s, f, r); }
    @Override public boolean func_177555_b() { return parent.func_177555_b(); }
    @Override public boolean func_177556_c() { return parent.func_177556_c(); }
    @Override public boolean func_188618_c() { return parent.func_188618_c(); }
    @Override public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_177554_e() { return parent.func_177554_e(); }
    @Override public legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList func_188617_f() { return parent.func_188617_f(); }
    public boolean isAmbientOcclusion(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return parent != null && parent.func_177555_b(); }
    // ---- added by tools/stubgen --merge
    public static org.apache.commons.lang3.tuple.Pair handlePerspective(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel p0, legacybridge.v1122.net.minecraftforge.common.model.IModelState p1, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p2) {
        legacybridge.facade.Stub.hit("PerspectiveMapWrapper.handlePerspective(Lnet/minecraft/client/renderer/block/model/IBakedModel;Lnet/minecraftforge/common/model/IModelState;Lnet/minecraft/client/renderer/block/model/ItemCameraTransforms$TransformType;)Lorg/apache/commons/lang3/tuple/Pair;");
        return null;
    }
}
