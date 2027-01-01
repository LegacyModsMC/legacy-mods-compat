package legacybridge.v1122.net.minecraft.command;

public class CommandException extends Exception {
    private final Object[] errorObjects;
    public CommandException(String key, Object[] args) { super(key); errorObjects = args == null ? new Object[0] : args; }
    protected CommandException() { this("commands.generic.exception", null); }
    public Object[] func_74844_a() { return errorObjects; }
    /** As 1.12.2: no stack trace (it's a message to the player) */
    @Override public Throwable fillInStackTrace() { return this; }
}
