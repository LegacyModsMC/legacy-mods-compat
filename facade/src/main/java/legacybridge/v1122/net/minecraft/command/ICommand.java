package legacybridge.v1122.net.minecraft.command;

import java.util.List;
import legacybridge.v1122.net.minecraft.server.MinecraftServer;

public interface ICommand extends Comparable<ICommand> {
    /** getName */ String func_71517_b();
    /** getUsage */ String func_71518_a(ICommandSender sender);
    /** getAliases */ default List<String> func_71514_a() { return List.of(); }
    /** execute */ void func_184881_a(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException;
    /** checkPermission */ default boolean func_184882_a(MinecraftServer server, ICommandSender sender) { return sender.func_70003_b(4, func_71517_b()); }
    /** getTabCompletions */ default List<String> func_184883_a(MinecraftServer server, ICommandSender sender, String[] args, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return List.of(); }
    /** isUsernameIndex */ default boolean func_82358_a(String[] args, int index) { return false; }
}
