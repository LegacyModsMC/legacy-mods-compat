package legacybridge.v1122.net.minecraft.util.text;

public class TextComponentString extends TextComponentBase {
    private final String text;
    public TextComponentString(String text) { this.text = text; }
    protected TextComponentString() { this(""); }
    @Override public String func_150260_c() { return text; }
}
