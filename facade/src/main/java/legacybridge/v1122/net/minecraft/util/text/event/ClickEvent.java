package legacybridge.v1122.net.minecraft.util.text.event;

public class ClickEvent {
    public ClickEvent(ClickEvent.Action p0, String p1) {
        legacybridge.facade.Stub.hit("ClickEvent.<init>(Lnet/minecraft/util/text/event/ClickEvent$Action;Ljava/lang/String;)V");
    }
    protected ClickEvent() {}

    public enum Action {
        OPEN_URL, OPEN_FILE, RUN_COMMAND, SUGGEST_COMMAND, CHANGE_PAGE;
    }
}
