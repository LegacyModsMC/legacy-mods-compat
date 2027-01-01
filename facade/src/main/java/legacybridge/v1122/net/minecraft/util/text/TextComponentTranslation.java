package legacybridge.v1122.net.minecraft.util.text;

public class TextComponentTranslation extends TextComponentBase {
    final String key;
    final Object[] args;
    public TextComponentTranslation(String key, Object[] args) { this.key = key; this.args = args == null ? new Object[0] : args; }
    protected TextComponentTranslation() { this("", null); }
    /** The translated text, with other text components among the arguments as their text. */
    @Override public String func_150260_c() {
        Object[] shown = java.util.Arrays.copyOf(args, args.length, Object[].class); // args may be an ITextComponent[]: strings must fit
        for (int i = 0; i < shown.length; i++) if (shown[i] instanceof ITextComponent c) shown[i] = c.func_150260_c();
        return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74837_a(key, shown);
    }
    /** getUnformattedComponentText */
    public String func_150261_e() { return func_150260_c(); }
}
