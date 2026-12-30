// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network.play;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface INetHandlerPlayClient extends legacybridge.v1122.net.minecraft.network.INetHandler {
    /** handleDisconnect. shortcut: the reason is logged and the player stays connected; leave the server when a mod's client really can't go on */
    default void func_147253_a(legacybridge.v1122.net.minecraft.network.play.server.SPacketDisconnect p) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("a mod wants to leave the server: {}", p.func_149165_c() == null ? "" : p.func_149165_c().func_150260_c()); }
}
