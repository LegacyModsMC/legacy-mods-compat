package legacybridge.v1122.net.minecraftforge.event.terraingen;

public class WorldTypeEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected WorldTypeEvent() {}

    public static class InitBiomeGens extends WorldTypeEvent {
        protected InitBiomeGens() {}
    }
}
