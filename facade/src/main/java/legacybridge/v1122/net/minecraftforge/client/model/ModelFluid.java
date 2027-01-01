package legacybridge.v1122.net.minecraftforge.client.model;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;

/** Forge's fluid block model. It has no faces of its own here: the game draws the bridge's fluids itself. */
public class ModelFluid implements IModel {
    private legacybridge.v1122.net.minecraftforge.fluids.Fluid fluid;
    public ModelFluid(legacybridge.v1122.net.minecraftforge.fluids.Fluid p0) { fluid = p0; }
    protected ModelFluid() {}
    @SuppressWarnings("unchecked")
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel bake(legacybridge.v1122.net.minecraftforge.common.model.IModelState p0, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat p1, java.util.function.Function p2) {
        return new BakedItemModel(ImmutableList.of(), (legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite) p2.apply(fluid.getStill()), ImmutableMap.of(), legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemOverrideList.field_188022_a);
    }
}
