package legacybridge.v1122.net.minecraft.command;

public class SyntaxErrorException extends CommandException {
    public SyntaxErrorException(String key, Object[] args) { super(key, args); }
    public SyntaxErrorException() { this("commands.generic.syntax", null); }
}
