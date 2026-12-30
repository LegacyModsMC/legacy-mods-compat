// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.command;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ICommandSender {
    /** getName */ default java.lang.String func_70005_c_() { return "@"; }
    /** sendMessage */ default void func_145747_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent text) {}
    /** canUseCommand: by permission level (players: operators; others: yes) */
    default boolean func_70003_b(int level, java.lang.String command) { return true; }
    /** getCommandSenderEntity */ default legacybridge.v1122.net.minecraft.entity.Entity func_174793_f() { return null; }
    /** getEntityWorld */ default legacybridge.v1122.net.minecraft.world.World func_130014_f_() { return null; }
    /** getServer */ default legacybridge.v1122.net.minecraft.server.MinecraftServer func_184102_h() { return legacybridge.facade.world.BridgedWorld.server(); }
    /** getPosition */ default legacybridge.v1122.net.minecraft.util.math.BlockPos func_180425_c() { return new legacybridge.v1122.net.minecraft.util.math.BlockPos(0, 0, 0); }
    /** getDisplayName */ default legacybridge.v1122.net.minecraft.util.text.ITextComponent func_145748_c_() { return new legacybridge.v1122.net.minecraft.util.text.TextComponentString(func_70005_c_()); }
}
