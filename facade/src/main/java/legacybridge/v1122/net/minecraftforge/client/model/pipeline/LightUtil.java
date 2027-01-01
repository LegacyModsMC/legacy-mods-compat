package legacybridge.v1122.net.minecraftforge.client.model.pipeline;

public class LightUtil {
    protected LightUtil() {}

    public static class ItemConsumer extends VertexTransformer {
        public ItemConsumer(IVertexConsumer p0) {
            legacybridge.facade.Stub.hit("LightUtil$ItemConsumer.<init>(Lnet/minecraftforge/client/model/pipeline/IVertexConsumer;)V");
        }
        protected ItemConsumer() {}
    }
    public static void unpack(int[] p0, float[] p1, legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat p2, int p3, int p4) {
        // (from, to, format, vertex, element): the element's components as floats, the integer types scaled to -1..1 or 0..1
        var e = p2.func_177348_c(p4);
        int at = p3 * p2.func_177338_f() + p2.func_181720_d(p4), size = e.func_177367_b().func_177395_a();
        for (int i = 0; i < p1.length; i++) {
            if (i >= e.func_177370_d()) { p1[i] = 0; continue; }
            int b = at + i * size, bits = p0[b / 4] >>> (b % 4 * 8);
            p1[i] = switch (e.func_177367_b()) {
                case FLOAT -> Float.intBitsToFloat(bits);
                case UBYTE -> (bits & 255) / 255F;
                case BYTE -> (byte) bits / 127F;
                case USHORT -> (bits & 0xFFFF) / 65535F;
                case SHORT -> (short) bits / 32767F;
                case UINT -> (bits & 0xFFFFFFFFL) / 4294967295F;
                case INT -> bits / 2147483647F;
            };
        }
    }
    /** the quad's corners into the buffer, its own colours times this one (ARGB) */
    public static void renderQuadColor(legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder p0, legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad p1, int p2) { p0.legacyBridgeQuad(p1, 0, 0, 0, p2, -1); }
}
