package legacybridge.v1122.net.minecraftforge.fml.server;

public class FMLServerHandler implements legacybridge.v1122.net.minecraftforge.fml.common.IFMLSidedHandler {
    private static final FMLServerHandler INSTANCE = new FMLServerHandler();
    /** getServer: the bridge's one server, as FMLCommonHandler.getMinecraftServerInstance */
    public legacybridge.v1122.net.minecraft.server.MinecraftServer getServer() { return legacybridge.facade.world.BridgedWorld.server(); }
    /** instance: BuildCraft asks it for the game folder in postInit on a dedicated server */
    public static FMLServerHandler instance() { return INSTANCE; }
    protected FMLServerHandler() {}
}
