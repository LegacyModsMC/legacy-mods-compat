package legacybridge.facade;

import legacybridge.v1122.net.minecraft.command.CommandBase;
import legacybridge.v1122.net.minecraft.command.CommandException;
import legacybridge.v1122.net.minecraft.command.ICommandSender;
import legacybridge.v1122.net.minecraft.server.MinecraftServer;
import legacybridge.v1122.net.minecraftforge.server.command.CommandTreeBase;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandTreeBaseTest {
    static final List<String> RAN = new ArrayList<>();

    static class Sub extends CommandBase {
        public String func_71517_b() { return "reload"; }
        public String func_71518_a(ICommandSender s) { return "/bc reload"; }
        @Override public List<String> func_71514_a() { return List.of("r"); }
        public void func_184881_a(MinecraftServer server, ICommandSender s, String[] args) { RAN.add("reload " + String.join(",", args)); }
    }

    static class Tree extends CommandTreeBase {
        Tree() { addSubcommand(new Sub()); }
        public String func_71517_b() { return "bc"; }
        public String func_71518_a(ICommandSender s) { return "/bc <sub>"; }
    }

    @Test
    void dispatchesBySubcommandNameOrAlias() throws CommandException {
        ICommandSender sender = new ICommandSender() {};
        Tree t = new Tree();
        t.func_184881_a(null, sender, new String[] {"reload", "all"});
        t.func_184881_a(null, sender, new String[] {"r"});
        assertEquals(List.of("reload all", "reload "), RAN);
        assertThrows(CommandException.class, () -> t.func_184881_a(null, sender, new String[] {"nope"}));
        assertThrows(CommandException.class, () -> t.func_184881_a(null, sender, new String[0]));
        assertEquals(List.of("reload"), t.func_184883_a(null, sender, new String[] {"re"}, null));
    }
}
