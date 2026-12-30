// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockModelRenderer {
    /** renderModel */
    public boolean func_178267_a(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, legacybridge.v1122.net.minecraft.util.math.BlockPos p3, legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder p4, boolean p5) { return func_187493_a(p0, p1, p2, p3, p4, p5, 0L); }
    protected BlockModelRenderer() {}
    static final BlockModelRenderer LEGACY_BRIDGE = new BlockModelRenderer();
    // ---- added by tools/stubgen --merge
    public void func_178262_a(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel p0, float p1, float p2, float p3, float p4) {
        // renderModelBrightnessColor: the model's quads as an entity renderer draws them, with the block atlas bound
        var buffer = Tessellator.func_178181_a().func_178180_c();
        buffer.func_181668_a(7, legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176599_b);
        for (int side = 0; side <= 6; side++)
            for (Object q : p0.func_188616_a(null, side == 6 ? null : legacybridge.v1122.net.minecraft.util.EnumFacing.values()[side], 0L)) buffer.func_178981_a(((legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad) q).func_178209_a());
        Tessellator.func_178181_a().func_78381_a();
    }
    // ---- added by tools/stubgen --merge
    /**
     * renderModel with a random seed: the model's quads into the buffer at the block's place, tinted and lit; whether there were any.
     * shortcut: one light for the whole block and no corner shadows (the game shades by each quad's direction); add smooth light if a mod's model looks flat.
     */
    public boolean func_187493_a(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, legacybridge.v1122.net.minecraft.util.math.BlockPos p3, legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder p4, boolean p5, long p6) {
        int light = p2.func_185889_a(p0, p3);
        boolean any = false;
        for (int i = 0; i <= 6; i++) {
            var side = i == 6 ? null : legacybridge.v1122.net.minecraft.util.EnumFacing.values()[i];
            if (side != null && p5 && !p2.func_185894_c(p0, p3, side)) continue;
            for (Object o : p1.func_188616_a(p2, side, p6)) {
                var q = (legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad) o;
                int tint = q.func_178212_b() ? legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_184125_al().func_186724_a(p2, p0, p3, q.func_178211_c()) : -1;
                p4.legacyBridgeQuad(q, p3.func_177958_n(), p3.func_177956_o(), p3.func_177952_p(), 0xFF000000 | tint, light);
                any = true;
            }
        }
        return any;
    }
}
