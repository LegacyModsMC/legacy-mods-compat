// Started as a GENERATED STUB by tools/stubgen; createFromResource is real (BuildCraft loads its pipe sprites with it).
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.texture;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PngSizeInfo {
    public int field_188533_a;
    public int field_188534_b;
    /** createFromResource: the png's width and height. */
    public static legacybridge.v1122.net.minecraft.client.renderer.texture.PngSizeInfo func_188532_a(legacybridge.v1122.net.minecraft.client.resources.IResource p0) throws java.io.IOException {
        try (var in = p0.func_110527_b()) {
            var img = javax.imageio.ImageIO.read(in);
            if (img == null) throw new java.io.IOException("not a png: " + p0);
            PngSizeInfo info = new PngSizeInfo();
            info.field_188533_a = img.getWidth();
            info.field_188534_b = img.getHeight();
            return info;
        }
    }
    protected PngSizeInfo() {}
}
