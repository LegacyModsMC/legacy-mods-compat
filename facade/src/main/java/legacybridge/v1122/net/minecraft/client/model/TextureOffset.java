package legacybridge.v1122.net.minecraft.client.model;

/** 1.12.2: where a named model part's texture starts (ModelBase.setTextureOffset("part", u, v)). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TextureOffset {
    public final int field_78783_a; // textureOffsetX
    public final int field_78782_b; // textureOffsetY
    public TextureOffset(int x, int y) { field_78783_a = x; field_78782_b = y; }
    protected TextureOffset() { this(0, 0); }
}
