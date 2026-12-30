// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.fml.common.eventhandler;

/** 1.12.2 Forge Event: cancellation (only for @Cancelable types) and a tri-state result. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Event {
    private boolean canceled;
    private Result result = Result.DEFAULT;

    public Event() {}

    /** In 1.12.2 an ASM transformer made this return true for @Cancelable classes; we check the annotation. */
    public boolean isCancelable() {
        for (Class<?> c = getClass(); c != null && c != Object.class; c = c.getSuperclass())
            if (c.isAnnotationPresent(Cancelable.class)) return true;
        return false;
    }

    public boolean isCanceled() { return canceled; }

    public void setCanceled(boolean p0) {
        if (!isCancelable())
            throw new UnsupportedOperationException("Attempted to call Event#setCanceled() on a non-cancelable event of type: " + getClass().getName());
        canceled = p0;
    }

    public Result getResult() { return result; }

    public void setResult(Result p0) { result = p0; }

    public enum Result {
        DENY, DEFAULT, ALLOW;
    }
    // ---- added by tools/stubgen --merge
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target({java.lang.annotation.ElementType.TYPE})
    public @interface HasResult {
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.ListenerList getListenerList() {
        legacybridge.facade.Stub.hit("Event.getListenerList()Lnet/minecraftforge/fml/common/eventhandler/ListenerList;");
        return null;
    }
}
