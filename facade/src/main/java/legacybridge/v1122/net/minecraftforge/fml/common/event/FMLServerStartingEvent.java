// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLServerStartingEvent extends legacybridge.v1122.net.minecraftforge.fml.common.event.FMLStateEvent {
    /** registerServerCommand: a command players and the console can run (D20 commands) */
    public void registerServerCommand(legacybridge.v1122.net.minecraft.command.ICommand c) { legacybridge.facade.backend.Backend.Holder.get().registerCommand(c); }
    public FMLServerStartingEvent() {}
    public legacybridge.v1122.net.minecraft.server.MinecraftServer getServer() { return legacybridge.facade.world.BridgedWorld.server(); }
}
