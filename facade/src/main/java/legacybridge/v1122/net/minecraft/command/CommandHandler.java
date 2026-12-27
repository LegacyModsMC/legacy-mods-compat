// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.command;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class CommandHandler implements legacybridge.v1122.net.minecraft.command.ICommandManager {
    /** registerCommand: a server command (D20 commands) */
    public legacybridge.v1122.net.minecraft.command.ICommand func_71560_a(legacybridge.v1122.net.minecraft.command.ICommand c) { legacybridge.facade.backend.Backend.Holder.get().registerCommand(c); return c; }
    protected CommandHandler() {}
}
