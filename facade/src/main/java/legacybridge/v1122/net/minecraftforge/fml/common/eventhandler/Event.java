// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.fml.common.eventhandler;

/** 1.12.2 Forge Event: cancellation (only for @Cancelable types) and a tri-state result. */
public class Event {
    private boolean canceled;
    private Result result = Result.DEFAULT;

    public Event() {}

    /** Looked up once per event class: every post of every event asks. */
    private static final ClassValue<Boolean> CANCELABLE = new ClassValue<>() {
        @Override protected Boolean computeValue(Class<?> type) {
            for (Class<?> c = type; c != null; c = c.getSuperclass()) if (c.isAnnotationPresent(Cancelable.class)) return true;
            return false;
        }
    };

    /** In 1.12.2 an ASM transformer made this return true for @Cancelable classes; we check the annotation. */
    public boolean isCancelable() { return CANCELABLE.get(getClass()); }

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
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target({java.lang.annotation.ElementType.TYPE})
    public @interface HasResult {
    }
}
