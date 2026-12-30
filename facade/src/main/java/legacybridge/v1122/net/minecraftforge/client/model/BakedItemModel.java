package legacybridge.v1122.net.minecraftforge.client.model;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList;
import legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite;

/** Forge: a flat item's quads, its camera transforms and its overrides. */
@SuppressWarnings({"unchecked", "rawtypes"})
public class BakedItemModel implements IBakedModel {
    protected final ImmutableList quads;
    protected final TextureAtlasSprite particle;
    protected final ImmutableMap transforms;
    protected final ItemOverrideList overrides;
    public BakedItemModel(ImmutableList quads, TextureAtlasSprite particle, ImmutableMap transforms, ItemOverrideList overrides) {
        this.quads = quads; this.particle = particle; this.transforms = transforms; this.overrides = overrides;
    }
    @Override public java.util.List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.util.EnumFacing side, long rand) { return side == null ? quads : ImmutableList.of(); }
    @Override public boolean func_177555_b() { return true; }
    @Override public boolean func_177556_c() { return false; }
    @Override public boolean func_188618_c() { return false; }
    @Override public TextureAtlasSprite func_177554_e() { return particle; }
    @Override public ItemOverrideList func_188617_f() { return overrides; }
    @Override public org.apache.commons.lang3.tuple.Pair handlePerspective(ItemCameraTransforms.TransformType type) { return PerspectiveMapWrapper.handlePerspective(this, transforms, type); }
}
