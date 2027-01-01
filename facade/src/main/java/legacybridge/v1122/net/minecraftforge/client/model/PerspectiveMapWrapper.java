package legacybridge.v1122.net.minecraftforge.client.model;

import com.google.common.collect.ImmutableMap;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation;
import org.apache.commons.lang3.tuple.Pair;

public class PerspectiveMapWrapper implements IBakedModel {
    /** shortcut: a model state's per-perspective parts aren't read (empty map: callers fall back to their defaults) */
    public static ImmutableMap getTransforms(legacybridge.v1122.net.minecraftforge.common.model.IModelState p0) { return ImmutableMap.of(); }
    public static ImmutableMap getTransforms(ItemCameraTransforms p0) {
        var b = ImmutableMap.builder();
        for (var t : ItemCameraTransforms.TransformType.values())
            b.put(t, TRSRTransformation.blockCenterToCorner(new TRSRTransformation(p0.func_181688_b(t))));
        return b.build();
    }
    /** The model and its transform for that perspective (null: none) */
    public static Pair handlePerspective(IBakedModel p0, ImmutableMap p1, ItemCameraTransforms.TransformType p2) {
        Object t = p1 == null ? null : p1.get(p2);
        return Pair.of(p0, t instanceof TRSRTransformation tr && !tr.isIdentity() ? TRSRTransformation.blockCornerToCenter(tr).getMatrix() : null);
    }
    protected PerspectiveMapWrapper() {}
    private IBakedModel parent;
    /** The parent model, held per perspective with those transforms (shortcut: the transforms aren't applied; the modern game holds items its own way) */
    public PerspectiveMapWrapper(IBakedModel p0, ImmutableMap p1) { parent = p0; }
    @Override public java.util.List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState s, legacybridge.v1122.net.minecraft.util.EnumFacing f, long r) { return parent.func_188616_a(s, f, r); }
    @Override public boolean func_177555_b() { return parent.func_177555_b(); }
    @Override public boolean func_177556_c() { return parent.func_177556_c(); }
    @Override public boolean func_188618_c() { return parent.func_188618_c(); }
    @Override public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_177554_e() { return parent.func_177554_e(); }
    @Override public legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList func_188617_f() { return parent.func_188617_f(); }
    public boolean isAmbientOcclusion(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return parent != null && parent.func_177555_b(); }
    public static Pair handlePerspective(IBakedModel p0, legacybridge.v1122.net.minecraftforge.common.model.IModelState p1, ItemCameraTransforms.TransformType p2) {
        Object t = p1.apply(java.util.Optional.of(p2)).orElse(null);
        return handlePerspective(p0, t == null ? null : ImmutableMap.of(p2, t), p2);
    }
}
