// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.command;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ICommand extends java.lang.Comparable<legacybridge.v1122.net.minecraft.command.ICommand> {
    /** getName */ java.lang.String func_71517_b();
    /** getUsage */ java.lang.String func_71518_a(legacybridge.v1122.net.minecraft.command.ICommandSender sender);
    /** getAliases */ default java.util.List<String> func_71514_a() { return java.util.List.of(); }
    /** execute */ void func_184881_a(legacybridge.v1122.net.minecraft.server.MinecraftServer server, legacybridge.v1122.net.minecraft.command.ICommandSender sender, java.lang.String[] args) throws legacybridge.v1122.net.minecraft.command.CommandException;
    /** checkPermission */ default boolean func_184882_a(legacybridge.v1122.net.minecraft.server.MinecraftServer server, legacybridge.v1122.net.minecraft.command.ICommandSender sender) { return sender.func_70003_b(4, func_71517_b()); }
    /** getTabCompletions */ default java.util.List<String> func_184883_a(legacybridge.v1122.net.minecraft.server.MinecraftServer server, legacybridge.v1122.net.minecraft.command.ICommandSender sender, java.lang.String[] args, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return java.util.List.of(); }
    /** isUsernameIndex */ default boolean func_82358_a(java.lang.String[] args, int index) { return false; }
}
