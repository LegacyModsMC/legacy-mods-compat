package legacybridge.facade.world;

/** The legacy stand-in of a modern entity (vanilla mob, dropped item) that a 1.12.2 portal can move. */
public interface PortalTraveller {
    /** The portal it came out of: its outward normal and where that face lies along it. Gives the modern entity the legacy position and motion. */
    void legacyBridgeExit(int nx, int ny, int nz, double plane);
}
