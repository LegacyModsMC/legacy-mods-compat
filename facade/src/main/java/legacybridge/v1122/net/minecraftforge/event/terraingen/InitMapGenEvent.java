package legacybridge.v1122.net.minecraftforge.event.terraingen;

public class InitMapGenEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected InitMapGenEvent() {}

    public enum EventType {
        CAVE, MINESHAFT, NETHER_BRIDGE, NETHER_CAVE, RAVINE, SCATTERED_FEATURE, STRONGHOLD, VILLAGE, OCEAN_MONUMENT, WOODLAND_MANSION, END_CITY, CUSTOM;
    }
}
