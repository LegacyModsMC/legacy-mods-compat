// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.client;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLClientHandler implements legacybridge.v1122.net.minecraftforge.fml.common.IFMLSidedHandler {
    private static final FMLClientHandler INSTANCE = new FMLClientHandler();
    private final java.util.List<legacybridge.v1122.net.minecraft.client.resources.IResourcePack> resourcePackList = new java.util.ArrayList<>(); // found by type (IC2)
    public legacybridge.v1122.net.minecraft.client.Minecraft getClient() { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x(); }
    public static legacybridge.v1122.net.minecraftforge.fml.client.FMLClientHandler instance() { return INSTANCE; }
    protected FMLClientHandler() {}
    // ---- added by tools/stubgen --merge
    public void trackMissingTexture(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        legacybridge.facade.Stub.hit("FMLClientHandler.trackMissingTexture(Lnet/minecraft/util/ResourceLocation;)V");
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.entity.EntityPlayerSP getClientPlayerEntity() { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g; }
    // ---- added by tools/stubgen --merge
    public void displayGuiScreen(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.client.gui.GuiScreen p1) {
        legacybridge.facade.Stub.hit("FMLClientHandler.displayGuiScreen(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/client/gui/GuiScreen;)V");
    }
    // ---- added by tools/stubgen --merge
    public boolean hasOptifine() {
        legacybridge.facade.Stub.hit("FMLClientHandler.hasOptifine()Z");
        return false;
    }
    public void showGuiScreen(java.lang.Object p0) {
        if (p0 == null || p0 instanceof legacybridge.v1122.net.minecraft.client.gui.GuiScreen) legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147108_a((legacybridge.v1122.net.minecraft.client.gui.GuiScreen) p0);
    }
    // ---- added by tools/stubgen --merge
    public boolean handleLoadingScreen(legacybridge.v1122.net.minecraft.client.gui.ScaledResolution p0) {
        legacybridge.facade.Stub.hit("FMLClientHandler.handleLoadingScreen(Lnet/minecraft/client/gui/ScaledResolution;)Z");
        return false;
    }
}
