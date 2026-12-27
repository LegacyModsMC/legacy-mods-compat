// Started as a GENERATED STUB by tools/stubgen; render is Forge 1.12.2's FastTESR.render (BuildCraft's engines draw this way).
package legacybridge.v1122.net.minecraftforge.client.model.animation;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class FastTESR<T> extends legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer {
    public FastTESR() {}

    /** Forge: one block-format quad buffer on the block atlas, filled by renderTileEntityFast. */
    @Override
    public void func_192841_a(legacybridge.v1122.net.minecraft.tileentity.TileEntity te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {
        var tess = legacybridge.v1122.net.minecraft.client.renderer.Tessellator.func_178181_a();
        var buffer = tess.func_178180_c();
        func_147499_a(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap.field_110575_b);
        buffer.func_181668_a(7, legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176600_a); // GL_QUADS
        renderTileEntityFast(te, x, y, z, partialTicks, destroyStage, alpha, buffer);
        buffer.func_178969_c(0, 0, 0);
        tess.func_78381_a();
    }

    public void renderTileEntityFast(legacybridge.v1122.net.minecraft.tileentity.TileEntity p0, double p1, double p2, double p3, float p4, int p5, float p6, legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder p7) {}
}
