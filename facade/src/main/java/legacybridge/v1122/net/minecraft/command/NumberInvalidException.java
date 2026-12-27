// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.command;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class NumberInvalidException extends legacybridge.v1122.net.minecraft.command.CommandException {
    /** As 1.12.2: command errors carry no stack trace. */
    public synchronized java.lang.Throwable fillInStackTrace() { return this; }
    public NumberInvalidException() { this("commands.generic.num.invalid", new Object[0]); }
    public NumberInvalidException(java.lang.String message, java.lang.Object... args) { super(message, args); }
}
