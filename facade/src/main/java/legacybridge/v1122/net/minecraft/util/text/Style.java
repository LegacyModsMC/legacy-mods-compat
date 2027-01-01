package legacybridge.v1122.net.minecraft.util.text;

public class Style {
    TextFormatting color;
    public Style() {}
    /** setColor */
    public Style func_150238_a(TextFormatting color) { this.color = color; return this; }
    /** The formatting code in front of a text of this style ("" for none). */
    public String legacyBridgeCode() { return (color == null ? "" : color.toString()) + (Boolean.TRUE.equals(bold) ? "\u00a7l" : ""); }
    /** setClickEvent. shortcut: the text shows but isn't clickable */
    public Style func_150241_a(legacybridge.v1122.net.minecraft.util.text.event.ClickEvent p0) { return this; }
    /** setBold */
    public Style func_150227_a(Boolean p0) {
        this.bold = p0;
        return this;
    }
    Boolean bold;
}
