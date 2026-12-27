package legacybridge.v1122.net.minecraftforge.client.model.pipeline;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class UnpackedBakedQuad extends legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad {
    public UnpackedBakedQuad(int[] d, int tint, legacybridge.v1122.net.minecraft.util.EnumFacing face, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, boolean diffuse, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format) { super(d, tint, face, sprite, diffuse, format); }
    protected UnpackedBakedQuad() {}

    /** Collects the four vertices a producer puts (BakedQuad.pipe) and packs them in the format's layout (position, colour as bytes ABGR, uv, normal bytes). */
    public static class Builder implements legacybridge.v1122.net.minecraftforge.client.model.pipeline.IVertexConsumer {
        private final legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat format;
        private final int[] data;
        private int vertex, tint = -1;
        private boolean diffuse = true;
        private legacybridge.v1122.net.minecraft.util.EnumFacing face;
        private legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite sprite;
        public Builder(legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat p0) { format = p0; data = new int[4 * p0.func_181719_f()]; }
        @Override public legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat getVertexFormat() { return format; }
        @Override public void setQuadTint(int p0) { tint = p0; }
        @Override public void setQuadOrientation(legacybridge.v1122.net.minecraft.util.EnumFacing p0) { face = p0; }
        @Override public void setApplyDiffuseLighting(boolean p0) { diffuse = p0; }
        @Override public void setTexture(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite p0) { sprite = p0; }
        @Override public void put(int element, float[] f) {
            int at = vertex * format.func_181719_f() + format.func_181720_d(element) / 4;
            switch (format.func_177348_c(element).func_177375_c()) {
                case POSITION, UV -> { for (int i = 0; i < f.length && i < format.func_177348_c(element).func_177368_f() / 4 && format.func_177348_c(element).func_177368_f() >= 4 * f.length; i++) data[at + i] = Float.floatToRawIntBits(f[i]); }
                case COLOR -> data[at] = b(f[0]) | b(f[1]) << 8 | b(f[2]) << 16 | b(f[3]) << 24;
                case NORMAL -> data[at] = (int) (f[0] * 127) & 0xFF | ((int) (f[1] * 127) & 0xFF) << 8 | ((int) (f[2] * 127) & 0xFF) << 16; // signed bytes: x * 127
                default -> { }
            }
            if (element == format.func_177345_h() - 1) vertex++;
        }
        private static int b(float v) { return Math.max(0, Math.min(255, Math.round(v * 255F))); }
        public legacybridge.v1122.net.minecraftforge.client.model.pipeline.UnpackedBakedQuad build() { return new UnpackedBakedQuad(data, tint, face, sprite, diffuse, format); }
        protected Builder() { format = null; data = null; }
    }
}
