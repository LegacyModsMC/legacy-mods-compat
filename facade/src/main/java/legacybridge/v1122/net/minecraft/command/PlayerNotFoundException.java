package legacybridge.v1122.net.minecraft.command;

public class PlayerNotFoundException extends CommandException {
    protected PlayerNotFoundException() {}
    public PlayerNotFoundException(String message, Object... args) { super(message, args); }
    public PlayerNotFoundException(String p0) {
        legacybridge.facade.Stub.hit("PlayerNotFoundException.<init>(Ljava/lang/String;)V");
    }
}
