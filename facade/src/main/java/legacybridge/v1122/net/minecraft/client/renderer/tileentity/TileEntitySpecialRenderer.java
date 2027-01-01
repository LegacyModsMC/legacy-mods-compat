package legacybridge.v1122.net.minecraft.client.renderer.tileentity;

import legacybridge.v1122.net.minecraft.tileentity.TileEntity;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

public abstract class TileEntitySpecialRenderer<T> {
    protected TileEntityRendererDispatcher field_147501_a; // rendererDispatcher
    public TileEntitySpecialRenderer() {}
    /** render: nothing by default */
    public void func_192841_a(TileEntity te, double x, double y, double z, float partialTicks, int destroyStage, float alpha) {}
    /** bindTexture */
    protected void func_147499_a(ResourceLocation texture) { legacybridge.facade.client.LegacyRender.bind(texture); }
    /** setRendererDispatcher */
    public void func_147497_a(TileEntityRendererDispatcher d) { field_147501_a = d; }
    /** isGlobalRenderer: drawn even when its block is out of view (big models) */
    public boolean func_188185_a(TileEntity te) { return false; }
    /** getWorld */
    protected legacybridge.v1122.net.minecraft.world.World func_178459_a() { return field_147501_a == null ? null : field_147501_a.field_147550_f; }
    /** getFontRenderer */
    public legacybridge.v1122.net.minecraft.client.gui.FontRenderer func_147498_b() { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71466_p; }
    public static ResourceLocation[] field_178460_a = java.util.stream.IntStream.range(0, 10).mapToObj(i -> new ResourceLocation("textures/blocks/destroy_stage_" + i + ".png")).toArray(ResourceLocation[]::new); // DESTROY_STAGES
    /** Forge: a renderer writing into the one buffer all of its kind share. shortcut: never called (Forge Multipart's moving parts) */
    public void renderTileEntityFast(TileEntity te, double x, double y, double z, float partialTicks, int destroyStage, float partial, legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder buffer) {}
}
