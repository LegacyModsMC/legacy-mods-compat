package legacybridge.v1122.net.minecraft.command;

public class NumberInvalidException extends CommandException {
    /** As 1.12.2: command errors carry no stack trace. */
    public synchronized Throwable fillInStackTrace() { return this; }
    public NumberInvalidException() { this("commands.generic.num.invalid", new Object[0]); }
    public NumberInvalidException(String message, Object... args) { super(message, args); }
}
