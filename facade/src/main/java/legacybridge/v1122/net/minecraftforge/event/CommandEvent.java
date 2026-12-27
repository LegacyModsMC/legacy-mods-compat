// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.event;

import legacybridge.v1122.net.minecraft.command.ICommand;
import legacybridge.v1122.net.minecraft.command.ICommandSender;

/** Before a command runs; cancelled: it doesn't. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class CommandEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private ICommand command;
    private ICommandSender sender;
    private String[] parameters;
    public CommandEvent(ICommand command, ICommandSender sender, String[] parameters) { this.command = command; this.sender = sender; this.parameters = parameters; }
    protected CommandEvent() {}
    public ICommand getCommand() { return command; }
    public ICommandSender getSender() { return sender; }
    public String[] getParameters() { return parameters; }
}
