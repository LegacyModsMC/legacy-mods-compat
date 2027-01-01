package legacybridge.v1122.net.minecraftforge.fml.relauncher;

public class FMLLaunchHandler {
    public static Side side() {
        return legacybridge.v1122.net.minecraftforge.fml.common.FMLCommonHandler.instance().getSide();
    }
    protected FMLLaunchHandler() {}
}
