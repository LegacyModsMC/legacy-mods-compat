// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.command;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class CommandBase implements legacybridge.v1122.net.minecraft.command.ICommand {
    public CommandBase() {}
    /** getRequiredPermissionLevel: 4 (operators) by default */
    public int func_82362_a() { return 4; }
    @Override public boolean func_184882_a(legacybridge.v1122.net.minecraft.server.MinecraftServer server, legacybridge.v1122.net.minecraft.command.ICommandSender sender) { return sender.func_70003_b(func_82362_a(), func_71517_b()); }
    @Override public java.util.List func_184883_a(legacybridge.v1122.net.minecraft.server.MinecraftServer server, legacybridge.v1122.net.minecraft.command.ICommandSender sender, java.lang.String[] args, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return java.util.List.of(); }
    /** parseBoolean */
    public static boolean func_180527_d(java.lang.String s) throws legacybridge.v1122.net.minecraft.command.CommandException {
        if (s.equals("true") || s.equals("1")) return true;
        if (s.equals("false") || s.equals("0")) return false;
        throw new legacybridge.v1122.net.minecraft.command.CommandException("commands.generic.boolean.invalid", new Object[] {s});
    }
    /** parseInt */
    public static int func_175755_a(java.lang.String s) throws legacybridge.v1122.net.minecraft.command.CommandException {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { throw new legacybridge.v1122.net.minecraft.command.CommandException("commands.generic.num.invalid", new Object[] {s}); }
    }
    /** getListOfStringsMatchingLastWord */
    public static java.util.List func_71530_a(java.lang.String[] args, java.lang.String... options) { return func_175762_a(args, java.util.Arrays.asList(options)); }
    public static java.util.List func_175762_a(java.lang.String[] args, java.util.Collection options) {
        String last = args.length == 0 ? "" : args[args.length - 1].toLowerCase(java.util.Locale.ROOT);
        java.util.List<String> out = new java.util.ArrayList<>();
        for (Object o : options) { String s = String.valueOf(o); if (s.toLowerCase(java.util.Locale.ROOT).startsWith(last)) out.add(s); }
        return out;
    }
    public int compareTo(legacybridge.v1122.net.minecraft.command.ICommand o) { return func_71517_b().compareTo(o.func_71517_b()); }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.item.Item func_147179_f(legacybridge.v1122.net.minecraft.command.ICommandSender p0, java.lang.String p1) throws legacybridge.v1122.net.minecraft.command.NumberInvalidException {
        // getItemByText, as 1.12.2: a registry name or numeric id; unknown ones throw "commands.give.item.notFound"
        legacybridge.v1122.net.minecraft.item.Item item = legacybridge.v1122.net.minecraft.item.Item.func_111206_d(p1);
        if (item == null) throw new legacybridge.v1122.net.minecraft.command.NumberInvalidException("commands.give.item.notFound", new Object[] {p1});
        return item;
    }
    /** getCommandSenderAsPlayer */
    public static legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP func_71521_c(legacybridge.v1122.net.minecraft.command.ICommandSender p0) throws legacybridge.v1122.net.minecraft.command.CommandException {
        if (p0 instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p) return p;
        throw new PlayerNotFoundException("commands.generic.player.unspecified");
    }
    /** getPlayers: one, or every player for @a */
    public static java.util.List func_193513_a(legacybridge.v1122.net.minecraft.server.MinecraftServer p0, legacybridge.v1122.net.minecraft.command.ICommandSender p1, java.lang.String p2) throws legacybridge.v1122.net.minecraft.command.CommandException { return p2.equals("@a") ? p0.func_184103_al().func_181057_v() : java.util.List.of(func_184888_a(p0, p1, p2)); }
    /** getPlayer: by name or UUID, or @p / @s for the sender. shortcut: no other selectors */
    public static legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP func_184888_a(legacybridge.v1122.net.minecraft.server.MinecraftServer p0, legacybridge.v1122.net.minecraft.command.ICommandSender p1, java.lang.String p2) throws legacybridge.v1122.net.minecraft.command.CommandException {
        if ((p2.equals("@p") || p2.equals("@s")) && p1 instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p) return p;
        var found = p0.func_184103_al().func_152612_a(p2);
        if (found == null) try { found = p0.func_184103_al().func_177451_a(java.util.UUID.fromString(p2)); } catch (IllegalArgumentException e) {}
        if (found == null) throw new PlayerNotFoundException("commands.generic.player.notFound", p2);
        return found;
    }
    /** parseInt with a least value */
    public static int func_180528_a(java.lang.String p0, int p1) throws legacybridge.v1122.net.minecraft.command.CommandException { return func_175764_a(p0, p1, Integer.MAX_VALUE); }
    /** parseInt in a range */
    public static int func_175764_a(java.lang.String p0, int p1, int p2) throws legacybridge.v1122.net.minecraft.command.CommandException {
        int i = func_175755_a(p0);
        if (i < p1) throw new NumberInvalidException("commands.generic.num.tooSmall", i, p1);
        if (i > p2) throw new NumberInvalidException("commands.generic.num.tooBig", i, p2);
        return i;
    }
    /** parseBlockPos: three numbers, ~ relative to the sender */
    public static legacybridge.v1122.net.minecraft.util.math.BlockPos func_175757_a(legacybridge.v1122.net.minecraft.command.ICommandSender p0, java.lang.String[] p1, int p2, boolean p3) throws legacybridge.v1122.net.minecraft.command.CommandException {
        var at = p0.func_180425_c();
        int[] from = {at.func_177958_n(), at.func_177956_o(), at.func_177952_p()}, out = new int[3];
        for (int i = 0; i < 3; i++) {
            String s = p1[p2 + i];
            boolean relative = s.startsWith("~");
            try { out[i] = (int) Math.floor((relative ? from[i] : 0) + (relative && s.length() == 1 ? 0 : Double.parseDouble(relative ? s.substring(1) : s))); }
            catch (NumberFormatException e) { throw new NumberInvalidException("commands.generic.num.invalid", s); }
        }
        return new legacybridge.v1122.net.minecraft.util.math.BlockPos(out[0], out[1], out[2]);
    }
    /** notifyCommandListener: the result is told to the sender. shortcut: other operators aren't told */
    public static void func_152373_a(legacybridge.v1122.net.minecraft.command.ICommandSender p0, legacybridge.v1122.net.minecraft.command.ICommand p1, java.lang.String p2, java.lang.Object[] p3) { p0.func_145747_a(new legacybridge.v1122.net.minecraft.util.text.TextComponentTranslation(p2, p3)); }
    // ---- added by tools/stubgen --merge
    /** convertArgToBlockState: "facing=north,half=top", or old metadata */
    public static legacybridge.v1122.net.minecraft.block.state.IBlockState func_190794_a(legacybridge.v1122.net.minecraft.block.Block p0, java.lang.String p1) {
        var s = p0.func_176223_P();
        if (p1.equals("*") || p1.equals("default")) return s;
        if (p1.matches("\\d+")) return p0.func_176203_a(Integer.parseInt(p1));
        for (String part : p1.split(",")) {
            String[] kv = part.split("=", 2);
            var property = kv.length < 2 ? null : p0.func_176194_O().func_185920_a(kv[0]);
            var value = property == null ? null : property.func_185929_b(kv[1]);
            if (value == null || !value.isPresent()) throw new java.lang.IllegalArgumentException("Unknown block state " + p1);
            s = s.func_177226_a(property, (java.lang.Comparable) value.get());
        }
        return s;
    }
    // ---- added by tools/stubgen --merge
    public static double func_175765_c(java.lang.String p0) {
        legacybridge.facade.Stub.hit("CommandBase.func_175765_c(Ljava/lang/String;)D");
        return 0D;
    }
}
