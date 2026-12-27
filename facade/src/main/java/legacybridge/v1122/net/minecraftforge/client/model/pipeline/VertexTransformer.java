package legacybridge.v1122.net.minecraftforge.client.model.pipeline;

/** Forge's vertex pipeline stage: passes everything to its parent consumer (a subclass changes what it puts). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class VertexTransformer implements legacybridge.v1122.net.minecraftforge.client.model.pipeline.IVertexConsumer {
    public legacybridge.v1122.net.minecraftforge.client.model.pipeline.IVertexConsumer parent;
    public VertexTransformer(legacybridge.v1122.net.minecraftforge.client.model.pipeline.IVertexConsumer p0) { parent = p0; }
    public void put(int p0, float[] p1) { parent.put(p0, p1); }
    @Override public legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat getVertexFormat() { return parent.getVertexFormat(); }
    @Override public void setQuadTint(int p0) { parent.setQuadTint(p0); }
    @Override public void setQuadOrientation(legacybridge.v1122.net.minecraft.util.EnumFacing p0) { parent.setQuadOrientation(p0); }
    @Override public void setApplyDiffuseLighting(boolean p0) { parent.setApplyDiffuseLighting(p0); }
    @Override public void setTexture(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite p0) { parent.setTexture(p0); }
    protected VertexTransformer() {}
}
