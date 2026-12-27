package legacybridge.v1122.net.minecraftforge.server.command;

import legacybridge.v1122.net.minecraft.command.CommandException;
import legacybridge.v1122.net.minecraft.command.ICommand;
import legacybridge.v1122.net.minecraft.command.ICommandSender;
import legacybridge.v1122.net.minecraft.server.MinecraftServer;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

/** Forge 1.12.2's command with subcommands: the first argument picks the subcommand (by name or alias), which gets the rest. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class CommandTreeBase extends legacybridge.v1122.net.minecraft.command.CommandBase {
    private final java.util.Map<String, ICommand> commandMap = new java.util.HashMap<>();
    private final java.util.Map<String, ICommand> commandAliasMap = new java.util.HashMap<>();

    public CommandTreeBase() {}

    public void addSubcommand(ICommand command) {
        commandMap.put(command.func_71517_b(), command);
        if (command.func_71514_a() != null) for (Object alias : command.func_71514_a()) commandAliasMap.put((String) alias, command);
    }
    public java.util.Collection getSubCommands() { return commandMap.values(); }
    public ICommand getSubCommand(String name) { ICommand c = commandMap.get(name); return c != null ? c : commandAliasMap.get(name); }
    public java.util.Map getCommandMap() { return java.util.Collections.unmodifiableMap(commandMap); }
    public java.util.List getSortedCommandList() { var l = new java.util.ArrayList<ICommand>(commandMap.values()); java.util.Collections.sort(l); return l; }

    /** getTabCompletions: subcommand names, then the subcommand's own */
    @Override public java.util.List func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) {
            var names = new java.util.ArrayList<String>();
            for (ICommand c : commandMap.values()) if (c.func_184882_a(server, sender)) names.add(c.func_71517_b());
            return func_175762_a(args, names);
        }
        ICommand c = args.length > 1 ? getSubCommand(args[0]) : null;
        return c == null ? java.util.List.of() : c.func_184883_a(server, sender, shiftArgs(args), pos);
    }
    public java.util.List a(MinecraftServer server, ICommandSender sender, String[] args, BlockPos pos) { return func_184883_a(server, sender, args, pos); }

    /** isUsernameIndex: the subcommand's, one argument on */
    public boolean func_82358_a(String[] args, int index) {
        ICommand c = index > 0 && args.length > 1 ? getSubCommand(args[0]) : null;
        return c != null && c.func_82358_a(shiftArgs(args), index - 1);
    }
    public boolean b(String[] args, int index) { return func_82358_a(args, index); }

    /** execute */
    @Override public void func_184881_a(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length < 1) throw new legacybridge.v1122.net.minecraft.command.WrongUsageException(func_71518_a(sender), new Object[0]);
        ICommand c = getSubCommand(args[0]);
        if (c == null) throw new CommandException("commands.tree_base.invalid_cmd", new Object[] {args[0]});
        if (!c.func_184882_a(server, sender)) throw new CommandException("commands.generic.permission", new Object[0]);
        c.func_184881_a(server, sender, shiftArgs(args));
    }
    public void a(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException { func_184881_a(server, sender, args); }

    public String getAvailableSubCommandsString(MinecraftServer server, ICommandSender sender) {
        var names = new java.util.ArrayList<String>();
        for (ICommand c : (java.util.List<ICommand>) getSortedCommandList()) if (c.func_184882_a(server, sender)) names.add(c.func_71517_b());
        return String.join("|", names);
    }

    private static String[] shiftArgs(String[] s) { return s == null || s.length == 0 ? new String[0] : java.util.Arrays.copyOfRange(s, 1, s.length); }
}
