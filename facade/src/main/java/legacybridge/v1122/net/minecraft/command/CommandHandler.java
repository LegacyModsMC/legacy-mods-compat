package legacybridge.v1122.net.minecraft.command;

public abstract class CommandHandler implements ICommandManager {
    /** registerCommand: a server command (D20 commands) */
    public ICommand func_71560_a(ICommand c) { legacybridge.facade.backend.Backend.Holder.get().registerCommand(c); return c; }
    public CommandHandler() {}
}
