package legacybridge.v1122.net.minecraft.network.play.server;

import legacybridge.v1122.net.minecraft.util.text.ITextComponent;

/** 1.12.2's goodbye from the server; mods hand it to the client's own network handler to leave with a reason. */
public class SPacketDisconnect implements legacybridge.v1122.net.minecraft.network.Packet {
    private ITextComponent reason;
    public SPacketDisconnect() {}
    public SPacketDisconnect(ITextComponent reason) { this.reason = reason; }
    /** getReason */
    public ITextComponent func_149165_c() { return reason; }
}
