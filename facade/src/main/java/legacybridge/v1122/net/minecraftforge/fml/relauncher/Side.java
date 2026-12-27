// Started as a GENERATED STUB (tools/stubgen); now hand-implemented.
package legacybridge.v1122.net.minecraftforge.fml.relauncher;

/** 1.12.2 Side: CLIENT (game window) / SERVER (dedicated or integrated server logic). */
public enum Side {
    CLIENT, SERVER;

    public boolean isServer() { return this == SERVER; }

    public boolean isClient() { return this == CLIENT; }
}
