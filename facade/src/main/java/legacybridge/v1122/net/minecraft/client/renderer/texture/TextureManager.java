package legacybridge.v1122.net.minecraft.client.renderer.texture;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;

public class TextureManager implements ITickable, legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    public static final TextureManager LEGACY_BRIDGE = new TextureManager();
    /** bindTexture */
    public void func_110577_a(ResourceLocation rl) {
        legacybridge.facade.client.LegacyRender.bind(rl);
        if (textures.get(rl) instanceof AbstractTexture t && t.field_110553_a != -1) legacybridge.facade.client.LegacyRender.bindGl(t.field_110553_a); // one whose pixels a mod uploaded
    }
    protected TextureManager() {}
    private final java.util.Map<ResourceLocation, ITextureObject> textures = new java.util.concurrent.ConcurrentHashMap<>();
    /** loadTexture: kept by name (shortcut: nothing is loaded here, a resource texture draws from the modern game by name) */
    public boolean func_110579_a(ResourceLocation p0, ITextureObject p1) {
        textures.put(p0, p1);
        return true;
    }
    public ITextureObject func_110581_b(ResourceLocation p0) {
        var t = textures.get(p0); // the block atlas is always loaded (mods set its filtering through here)
        return t == null && p0.func_110623_a().equals("textures/atlas/blocks.png") ? legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R() : t;
    }
    /** getDynamicTextureLocation: the texture under a name of its own */
    public ResourceLocation func_110578_a(String p0, DynamicTexture p1) {
        var name = new ResourceLocation("dynamic/" + p0 + "_" + ++dynamic);
        func_110579_a(name, p1);
        return name;
    }
    private int dynamic;
}
