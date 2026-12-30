package legacybridge.v1122.net.minecraftforge.client.model;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList;
import legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite;
import legacybridge.v1122.net.minecraft.util.EnumFacing;

/** Forge: a model that answers as another one does, for a subclass to change in part. */
@SuppressWarnings({"unchecked", "rawtypes"})
public abstract class BakedModelWrapper<T extends IBakedModel> implements IBakedModel {
    public final IBakedModel originalModel;
    public BakedModelWrapper(IBakedModel original) { originalModel = original; }
    @Override public java.util.List func_188616_a(IBlockState state, EnumFacing side, long rand) { return originalModel.func_188616_a(state, side, rand); }
    @Override public boolean func_177555_b() { return originalModel.func_177555_b(); }
    @Override public boolean isAmbientOcclusion(IBlockState state) { return originalModel.isAmbientOcclusion(state); }
    @Override public boolean func_177556_c() { return originalModel.func_177556_c(); }
    @Override public boolean func_188618_c() { return originalModel.func_188618_c(); }
    @Override public TextureAtlasSprite func_177554_e() { return originalModel.func_177554_e(); }
    @Override public ItemCameraTransforms func_177552_f() { return originalModel.func_177552_f(); }
    @Override public ItemOverrideList func_188617_f() { return originalModel.func_188617_f(); }
    @Override public org.apache.commons.lang3.tuple.Pair handlePerspective(ItemCameraTransforms.TransformType type) { return originalModel.handlePerspective(type); }
}
