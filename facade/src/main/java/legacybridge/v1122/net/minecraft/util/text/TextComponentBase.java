package legacybridge.v1122.net.minecraft.util.text;

import java.util.List;

public abstract class TextComponentBase implements ITextComponent {
    // shortcut: siblings are appended to the formatted text with their own colour; click and hover events come when a mod uses them (the generated API has none yet)
    private final List<ITextComponent> siblings = new java.util.ArrayList<>();
    private Style style;
    public TextComponentBase() {}
    List<ITextComponent> legacyBridgeSiblings() { return siblings; }
    @Override public ITextComponent func_150255_a(Style style) { this.style = style; return this; }
    /** getStyle: created on first ask, as 1.12.2 did. */
    @Override public Style func_150256_b() { if (style == null) style = new Style(); return style; }
    @Override public String func_150254_d() {
        StringBuilder b = new StringBuilder((style == null ? "" : style.legacyBridgeCode()) + func_150260_c());
        for (var sib : siblings) b.append(sib.func_150254_d());
        return b.toString();
    }
    /** appendSibling */
    @Override public ITextComponent func_150257_a(ITextComponent sibling) { siblings.add(sibling); return this; }
    @Override public java.util.Iterator iterator() { return List.<ITextComponent>of(this).iterator(); }
    @Override public boolean equals(Object o) { return o instanceof TextComponentBase b && b.getClass() == getClass() && b.func_150254_d().equals(func_150254_d()); }
    @Override public int hashCode() { return func_150254_d().hashCode(); }
    @Override public String toString() { return getClass().getSimpleName() + "{" + func_150254_d() + "}"; }
    /** appendText */
    public ITextComponent func_150258_a(String text) { return func_150257_a(new TextComponentString(text)); }
}
