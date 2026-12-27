package legacybridge.backend;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import legacybridge.v1122.net.minecraft.command.CommandException;
import legacybridge.v1122.net.minecraft.command.ICommand;
import legacybridge.v1122.net.minecraft.command.ICommandSender;
import legacybridge.v1122.net.minecraft.util.text.ITextComponent;
import legacybridge.v1122.net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Legacy server commands (ICommand, D20 commands): each becomes a command of the same name and aliases, taking
 * the rest of the line as the legacy String[] args. Players run them as their BridgedPlayer, the console as a
 * sender that may do anything. Tab completion from the legacy command isn't offered.
 */
final class LegacyCommands {
    private LegacyCommands() {}

    private static final java.util.List<ICommand> COMMANDS = new java.util.concurrent.CopyOnWriteArrayList<>();

    /** Legacy mods register in SERVER_STARTING, after the dispatcher is built: add to it directly and resend the command tree. */
    static void register(ICommand c) {
        COMMANDS.add(c);
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        add(server.getCommands().getDispatcher(), c);
        for (var p : server.getPlayerList().getPlayers()) server.getCommands().sendCommands(p);
    }

    /** The dispatcher is rebuilt on /reload: re-add the commands seen so far. */
    static void onRegisterCommands(RegisterCommandsEvent e) {
        for (var c : COMMANDS) add(e.getDispatcher(), c);
    }

    private static void add(CommandDispatcher<CommandSourceStack> d, ICommand c) {
        var names = new java.util.LinkedHashSet<String>();
        names.add(c.func_71517_b());
        if (c.func_71514_a() != null) names.addAll(c.func_71514_a());
        for (String name : names)
            d.register(Commands.literal(name)
                    .executes(ctx -> run(ctx, c, ""))
                    .then(Commands.argument("args", StringArgumentType.greedyString())
                            .executes(ctx -> run(ctx, c, StringArgumentType.getString(ctx, "args")))));
    }

    static int run(CommandContext<CommandSourceStack> ctx, ICommand c, String line) {
        CommandSourceStack source = ctx.getSource();
        String[] args = line.isBlank() ? new String[0] : line.trim().split(" +");
        ICommandSender sender = sender(source);
        try {
            if (!c.func_184882_a(legacybridge.facade.world.BridgedWorld.server(), sender)) {
                source.sendFailure(Component.translatable("commands.help.failed"));
                return 0;
            }
            c.func_184881_a(legacybridge.facade.world.BridgedWorld.server(), sender, args);
            return 1;
        } catch (CommandException e) {
            source.sendFailure(Component.literal(new TextComponentTranslation(e.getMessage(), e.func_74844_a()).func_150260_c()));
            return 0;
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.warn("Legacy command /{} failed", c.func_71517_b(), e);
            source.sendFailure(Component.literal("Legacy command failed: " + e));
            return 0;
        }
    }

    /** Mods hear of a command about to run and may stop it (the Aether empties its accessories on /clear). */
    static void event(net.neoforged.neoforge.event.CommandEvent e) {
        var parse = e.getParseResults();
        if (parse.getReader().canRead() || parse.getContext().getNodes().isEmpty()) return; // not a command, or not theirs to use
        String[] words = parse.getReader().getString().trim().split(" +");
        String name = words[0].startsWith("/") ? words[0].substring(1) : words[0];
        ICommand command = name.equals("clear") ? new legacybridge.v1122.net.minecraft.command.CommandClearInventory() : new legacybridge.v1122.net.minecraft.command.CommandBase() {
            @Override public String func_71517_b() { return name; }
            @Override public String func_71518_a(ICommandSender sender) { return "/" + name; }
            @Override public void func_184881_a(legacybridge.v1122.net.minecraft.server.MinecraftServer server, ICommandSender sender, String[] args) {}
        };
        if (legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.CommandEvent(command, sender(parse.getContext().getSource()),
                java.util.Arrays.copyOfRange(words, 1, words.length)))) e.setCanceled(true);
    }

    private static ICommandSender sender(CommandSourceStack source) {
        return source.getEntity() instanceof ServerPlayer sp ? LegacyMenus.player(sp) : console(source);
    }

    /** The console, a command block or another non-player source. */
    private static ICommandSender console(CommandSourceStack source) {
        return new ICommandSender() {
            @Override public String func_70005_c_() { return source.getTextName(); }
            @Override public void func_145747_a(ITextComponent text) { source.sendSystemMessage(Component.literal(text.func_150254_d())); }
            @Override public boolean func_70003_b(int level, String command) { return source.permissions().hasPermission(new net.minecraft.server.permissions.Permission.HasCommandLevel(net.minecraft.server.permissions.PermissionLevel.byId(level))); }
        };
    }
}
