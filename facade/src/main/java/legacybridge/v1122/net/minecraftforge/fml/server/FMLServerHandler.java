// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.server;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLServerHandler implements legacybridge.v1122.net.minecraftforge.fml.common.IFMLSidedHandler {
    private static final FMLServerHandler INSTANCE = new FMLServerHandler();
    /** getServer: the bridge's one server, as FMLCommonHandler.getMinecraftServerInstance */
    public legacybridge.v1122.net.minecraft.server.MinecraftServer getServer() { return legacybridge.facade.world.BridgedWorld.server(); }
    /** instance: BuildCraft asks it for the game folder in postInit on a dedicated server */
    public static legacybridge.v1122.net.minecraftforge.fml.server.FMLServerHandler instance() { return INSTANCE; }
    protected FMLServerHandler() {}
}
