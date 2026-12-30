// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util.text;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class TextComponentBase implements legacybridge.v1122.net.minecraft.util.text.ITextComponent {
    // shortcut: siblings are appended to the formatted text with their own colour; click and hover events come when a mod uses them (the generated API has none yet)
    private final java.util.List<legacybridge.v1122.net.minecraft.util.text.ITextComponent> siblings = new java.util.ArrayList<>();
    private legacybridge.v1122.net.minecraft.util.text.Style style;
    public TextComponentBase() {}
    java.util.List<legacybridge.v1122.net.minecraft.util.text.ITextComponent> legacyBridgeSiblings() { return siblings; }
    @Override public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_150255_a(legacybridge.v1122.net.minecraft.util.text.Style style) { this.style = style; return this; }
    /** getStyle: created on first ask, as 1.12.2 did. */
    @Override public legacybridge.v1122.net.minecraft.util.text.Style func_150256_b() { if (style == null) style = new legacybridge.v1122.net.minecraft.util.text.Style(); return style; }
    @Override public java.lang.String func_150254_d() {
        StringBuilder b = new StringBuilder((style == null ? "" : style.legacyBridgeCode()) + func_150260_c());
        for (var sib : siblings) b.append(sib.func_150254_d());
        return b.toString();
    }
    /** appendSibling */
    @Override public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_150257_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent sibling) { siblings.add(sibling); return this; }
    @Override public java.util.Iterator iterator() { return java.util.List.<legacybridge.v1122.net.minecraft.util.text.ITextComponent>of(this).iterator(); }
    @Override public boolean equals(java.lang.Object o) { return o instanceof TextComponentBase b && b.getClass() == getClass() && b.func_150254_d().equals(func_150254_d()); }
    @Override public int hashCode() { return func_150254_d().hashCode(); }
    @Override public java.lang.String toString() { return getClass().getSimpleName() + "{" + func_150254_d() + "}"; }
    /** appendText */
    public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_150258_a(java.lang.String text) { return func_150257_a(new TextComponentString(text)); }
}
