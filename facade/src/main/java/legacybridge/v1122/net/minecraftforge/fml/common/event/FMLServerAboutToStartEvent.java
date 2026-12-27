package legacybridge.v1122.net.minecraftforge.fml.common.event;

/** Before the server's worlds load. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLServerAboutToStartEvent extends legacybridge.v1122.net.minecraftforge.fml.common.event.FMLStateEvent {
    public FMLServerAboutToStartEvent() {}
    public legacybridge.v1122.net.minecraft.server.MinecraftServer getServer() { return legacybridge.v1122.net.minecraftforge.fml.common.FMLCommonHandler.instance().getMinecraftServerInstance(); }
}
