package legacybridge.v1122.net.minecraft.network.play.server;

/** 1.12.2's goodbye from the server; mods hand it to the client's own network handler to leave with a reason. */
public class SPacketDisconnect implements legacybridge.v1122.net.minecraft.network.Packet {
    private legacybridge.v1122.net.minecraft.util.text.ITextComponent reason;
    public SPacketDisconnect() {}
    public SPacketDisconnect(legacybridge.v1122.net.minecraft.util.text.ITextComponent reason) { this.reason = reason; }
    /** getReason */
    public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_149165_c() { return reason; }
}
