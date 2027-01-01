package legacybridge.v1122.net.minecraft.command;

public class WrongUsageException extends SyntaxErrorException {
    public WrongUsageException(String key, Object[] args) { super(key, args); }
    protected WrongUsageException() { this("commands.generic.syntax", null); }
}
