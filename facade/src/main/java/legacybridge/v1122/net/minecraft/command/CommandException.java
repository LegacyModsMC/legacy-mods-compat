// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.command;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CommandException extends java.lang.Exception {
    private final Object[] errorObjects;
    public CommandException(java.lang.String key, java.lang.Object[] args) { super(key); errorObjects = args == null ? new Object[0] : args; }
    protected CommandException() { this("commands.generic.exception", null); }
    public Object[] func_74844_a() { return errorObjects; }
    /** As 1.12.2: no stack trace (it's a message to the player) */
    @Override public java.lang.Throwable fillInStackTrace() { return this; }
}
