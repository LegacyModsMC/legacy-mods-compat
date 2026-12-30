package legacybridge.v1122.net.minecraftforge.client.model;

/** Forge: one texture in the shape of another (a container's fluid). shortcut: the transform isn't applied */
public final class ItemTextureQuadConverter {
    private ItemTextureQuadConverter() {}
    public static java.util.List convertTexture(legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format, legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation transform, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite template,
            legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, float z, legacybridge.v1122.net.minecraft.util.EnumFacing facing, int color) {
        return legacybridge.facade.client.LegacyBucketModel.shaped(template, sprite, color, format, z, z, facing);
    }
}
