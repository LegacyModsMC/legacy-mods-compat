// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.texture;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TextureManager implements legacybridge.v1122.net.minecraft.client.renderer.texture.ITickable, legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    public static final TextureManager LEGACY_BRIDGE = new TextureManager();
    /** bindTexture */
    public void func_110577_a(legacybridge.v1122.net.minecraft.util.ResourceLocation rl) {
        legacybridge.facade.client.LegacyRender.bind(rl);
        if (textures.get(rl) instanceof AbstractTexture t && t.field_110553_a != -1) legacybridge.facade.client.LegacyRender.bindGl(t.field_110553_a); // one whose pixels a mod uploaded
    }
    protected TextureManager() {}
    // ---- added by tools/stubgen --merge
    private final java.util.Map<legacybridge.v1122.net.minecraft.util.ResourceLocation, legacybridge.v1122.net.minecraft.client.renderer.texture.ITextureObject> textures = new java.util.concurrent.ConcurrentHashMap<>();
    /** loadTexture: kept by name (shortcut: nothing is loaded here, a resource texture draws from the modern game by name) */
    public boolean func_110579_a(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, legacybridge.v1122.net.minecraft.client.renderer.texture.ITextureObject p1) {
        textures.put(p0, p1);
        return true;
    }
    public legacybridge.v1122.net.minecraft.client.renderer.texture.ITextureObject func_110581_b(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        var t = textures.get(p0); // the block atlas is always loaded (mods set its filtering through here)
        return t == null && p0.func_110623_a().equals("textures/atlas/blocks.png") ? legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R() : t;
    }
    // ---- added by tools/stubgen --merge
    /** getDynamicTextureLocation: the texture under a name of its own */
    public legacybridge.v1122.net.minecraft.util.ResourceLocation func_110578_a(java.lang.String p0, legacybridge.v1122.net.minecraft.client.renderer.texture.DynamicTexture p1) {
        var name = new legacybridge.v1122.net.minecraft.util.ResourceLocation("dynamic/" + p0 + "_" + ++dynamic);
        func_110579_a(name, p1);
        return name;
    }
    private int dynamic;
}
