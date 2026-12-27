// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util.text;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Style {
    private legacybridge.v1122.net.minecraft.util.text.TextFormatting color;
    public Style() {}
    /** setColor */
    public legacybridge.v1122.net.minecraft.util.text.Style func_150238_a(legacybridge.v1122.net.minecraft.util.text.TextFormatting color) { this.color = color; return this; }
    /** The formatting code in front of a text of this style ("" for none). */
    public String legacyBridgeCode() { return (color == null ? "" : color.toString()) + (Boolean.TRUE.equals(bold) ? "\u00a7l" : ""); }
    /** setClickEvent. shortcut: the text shows but isn't clickable */
    public legacybridge.v1122.net.minecraft.util.text.Style func_150241_a(legacybridge.v1122.net.minecraft.util.text.event.ClickEvent p0) { return this; }
    /** setBold */
    public legacybridge.v1122.net.minecraft.util.text.Style func_150227_a(java.lang.Boolean p0) {
        this.bold = p0;
        return this;
    }
    private Boolean bold;
}
