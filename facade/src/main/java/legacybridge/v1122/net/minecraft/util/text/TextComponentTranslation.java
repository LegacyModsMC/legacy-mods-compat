// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util.text;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TextComponentTranslation extends legacybridge.v1122.net.minecraft.util.text.TextComponentBase {
    private final String key;
    private final Object[] args;
    public TextComponentTranslation(java.lang.String key, java.lang.Object[] args) { this.key = key; this.args = args == null ? new Object[0] : args; }
    protected TextComponentTranslation() { this("", null); }
    /** The translated text, with other text components among the arguments as their text. */
    @Override public java.lang.String func_150260_c() {
        Object[] shown = java.util.Arrays.copyOf(args, args.length, Object[].class); // args may be an ITextComponent[]: strings must fit
        for (int i = 0; i < shown.length; i++) if (shown[i] instanceof legacybridge.v1122.net.minecraft.util.text.ITextComponent c) shown[i] = c.func_150260_c();
        return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74837_a(key, shown);
    }
    /** getUnformattedComponentText */
    public java.lang.String func_150261_e() { return func_150260_c(); }
}
