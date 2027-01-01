package legacybridge.v1122.net.minecraftforge.fml.client.event;

public class ConfigChangedEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected ConfigChangedEvent() {}

    public static class OnConfigChangedEvent extends ConfigChangedEvent {
        protected OnConfigChangedEvent() {}
    }
    public static class PostConfigChangedEvent extends ConfigChangedEvent {
        protected PostConfigChangedEvent() {}
    }
}
