package legacybridge.v1122.net.minecraftforge.fml.client;

import legacybridge.v1122.net.minecraft.client.Minecraft;
import legacybridge.v1122.net.minecraft.client.gui.GuiScreen;

public class FMLClientHandler implements legacybridge.v1122.net.minecraftforge.fml.common.IFMLSidedHandler {
    private static final FMLClientHandler INSTANCE = new FMLClientHandler();
    private final java.util.List<legacybridge.v1122.net.minecraft.client.resources.IResourcePack> resourcePackList = new java.util.ArrayList<>(); // found by type (IC2)
    public Minecraft getClient() { return Minecraft.func_71410_x(); }
    public static FMLClientHandler instance() { return INSTANCE; }
    protected FMLClientHandler() {}
    public legacybridge.v1122.net.minecraft.client.entity.EntityPlayerSP getClientPlayerEntity() { return Minecraft.func_71410_x().field_71439_g; }
    public void displayGuiScreen(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, GuiScreen p1) {
        Minecraft.func_71410_x().func_147108_a(p1);
    }
    public void showGuiScreen(Object p0) {
        if (p0 == null || p0 instanceof GuiScreen) Minecraft.func_71410_x().func_147108_a((GuiScreen) p0);
    }
}
