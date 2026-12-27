// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util.text.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ClickEvent {
    public ClickEvent(legacybridge.v1122.net.minecraft.util.text.event.ClickEvent.Action p0, java.lang.String p1) {
        legacybridge.facade.Stub.hit("ClickEvent.<init>(Lnet/minecraft/util/text/event/ClickEvent$Action;Ljava/lang/String;)V");
    }
    protected ClickEvent() {}

    public enum Action {
        OPEN_URL, OPEN_FILE, RUN_COMMAND, SUGGEST_COMMAND, CHANGE_PAGE;
    }
}
