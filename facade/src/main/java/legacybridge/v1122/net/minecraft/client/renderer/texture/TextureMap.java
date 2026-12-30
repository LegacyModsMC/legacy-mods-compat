package legacybridge.v1122.net.minecraft.client.renderer.texture;

/**
 * 1.12.2's block texture atlas, as mods see it (D20): sprites registered by name (TextureStitchEvent.Pre)
 * and looked up by name, a missing sprite for anything unknown. Pixels and UVs come with drawing (step 2).
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TextureMap extends legacybridge.v1122.net.minecraft.client.renderer.texture.AbstractTexture implements legacybridge.v1122.net.minecraft.client.renderer.texture.ITickableTextureObject {
    public static legacybridge.v1122.net.minecraft.util.ResourceLocation field_110575_b = new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/atlas/blocks.png"); // LOCATION_BLOCKS_TEXTURE
    /** Binding the atlas by its GL id draws with the block atlas. */
    @Override public int func_110552_b() {
        if (field_110553_a == -1) field_110553_a = legacybridge.facade.client.LegacyRender.idFor(field_110575_b);
        return field_110553_a;
    }
    private final java.util.Map<String, TextureAtlasSprite> field_110574_e = new java.util.concurrent.ConcurrentHashMap<>(); // mapRegisteredSprites (concurrent: chunk threads walk it)
    private final TextureAtlasSprite field_94249_f = new TextureAtlasSprite("missingno"); // missingImage
    private final String field_94254_c; // basePath

    public TextureMap(String basePath) { field_94254_c = basePath; }
    protected TextureMap() { this("textures"); }

    /** getAtlasSprite */
    // any name: 1.12.2 stitched every model texture, registered by a mod or not; one the modern atlas lacks has its missing sprite's place
    public TextureAtlasSprite func_110572_b(String name) { return field_110574_e.computeIfAbsent(name, TextureAtlasSprite::new); }
    /** getMissingSprite */
    public TextureAtlasSprite func_174944_f() { return field_94249_f; }
    /** registerSprite */
    public TextureAtlasSprite func_174942_a(legacybridge.v1122.net.minecraft.util.ResourceLocation rl) {
        return field_110574_e.computeIfAbsent(rl.toString(), TextureAtlasSprite::new);
    }
    public int legacyBridgeSpriteCount() { return field_110574_e.size(); }
    public java.util.Collection<TextureAtlasSprite> legacyBridgeSprites() { return new java.util.ArrayList<>(field_110574_e.values()); }
    /** 1.12.2 started each stitch from an empty sprite map; a repeated stitch (restitch) takes the old ones away so mods' setTextureEntry succeeds again, and puts back what they didn't register again. */
    public java.util.Map<String, TextureAtlasSprite> legacyBridgeTakeSprites() { var old = new java.util.HashMap<>(field_110574_e); field_110574_e.clear(); return old; }
    public void legacyBridgeRestoreSprites(java.util.Map<String, TextureAtlasSprite> old) { old.forEach(field_110574_e::putIfAbsent); }
    public TextureAtlasSprite getTextureExtry(String name) { return field_110574_e.get(name); }
    public boolean setTextureEntry(TextureAtlasSprite sprite) { return field_110574_e.putIfAbsent(sprite.func_94215_i(), sprite) == null; }

    // ---- added by tools/stubgen --merge
    // ---- added by tools/stubgen --merge
    public static final legacybridge.v1122.net.minecraft.util.ResourceLocation field_174945_f = new legacybridge.v1122.net.minecraft.util.ResourceLocation("missingno"); // LOCATION_MISSING_TEXTURE, vanilla 1.12.2
    // ---- added by tools/stubgen --merge
    public java.util.Map field_94252_e = field_110574_e; // mapUploadedSprites: CodeChickenLib finds a quad's sprite by its UVs
    public java.lang.String getBasePath() { return field_94254_c; }
    /** setBlurMipmap / restoreLastBlurMipmap. shortcut: ignored, as GL11.glTexParameteri */
    @Override public void func_174936_b(boolean blur, boolean mipmap) {}
    @Override public void func_174935_a() {}
    /** 1.12.2's default setting; the modern atlas keeps its own number */
    public int getMipmapLevels() { return 4; }
}
