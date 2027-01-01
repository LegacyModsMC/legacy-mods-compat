package legacybridge.v1122.net.minecraftforge.fml.common.event;

public class FMLServerStartingEvent extends FMLStateEvent {
    /** registerServerCommand: a command players and the console can run (D20 commands) */
    public void registerServerCommand(legacybridge.v1122.net.minecraft.command.ICommand c) { legacybridge.facade.backend.Backend.Holder.get().registerCommand(c); }
    public FMLServerStartingEvent() {}
    public legacybridge.v1122.net.minecraft.server.MinecraftServer getServer() { return legacybridge.facade.world.BridgedWorld.server(); }
}
