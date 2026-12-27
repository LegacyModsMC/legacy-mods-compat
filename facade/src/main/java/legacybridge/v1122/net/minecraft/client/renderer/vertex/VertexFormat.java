package legacybridge.v1122.net.minecraft.client.renderer.vertex;

/** 1.12.2's VertexFormat: an ordered list of elements with their byte offsets. CodeChickenLib's CCRenderState walks it to decide what to write per vertex. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class VertexFormat {
    private final java.util.List<VertexFormatElement> elements = new java.util.ArrayList<>();
    private final java.util.List<Integer> offsets = new java.util.ArrayList<>();
    private final java.util.List<Integer> uvOffsetsById = new java.util.ArrayList<>();
    private int nextOffset, colorOffset = -1, normalOffset = -1;

    public VertexFormat(VertexFormat other) {
        this();
        for (VertexFormatElement e : other.elements) func_181721_a(e);
    }
    public VertexFormat() {}

    public void func_177339_a() { elements.clear(); offsets.clear(); uvOffsetsById.clear(); nextOffset = 0; colorOffset = normalOffset = -1; }
    public VertexFormat func_181721_a(VertexFormatElement e) {
        if (e.func_177374_g() && elements.stream().anyMatch(VertexFormatElement::func_177374_g)) return this; // a second position is ignored, as 1.12.2
        elements.add(e);
        offsets.add(nextOffset);
        switch (e.func_177375_c()) {
            case NORMAL -> normalOffset = nextOffset;
            case COLOR -> colorOffset = nextOffset;
            case UV -> { while (uvOffsetsById.size() <= e.func_177369_e()) uvOffsetsById.add(0); uvOffsetsById.set(e.func_177369_e(), nextOffset); }
            default -> { }
        }
        nextOffset += e.func_177368_f();
        return this;
    }
    public boolean func_177350_b() { return normalOffset >= 0; }
    public int func_177342_c() { return normalOffset; }
    public boolean func_177346_d() { return colorOffset >= 0; }
    public int func_177340_e() { return colorOffset; }
    public boolean func_177347_a(int uvIndex) { return uvIndex < uvOffsetsById.size(); }
    public int func_177344_b(int uvIndex) { return uvOffsetsById.get(uvIndex); }
    public int func_181719_f() { return nextOffset / 4; }
    public int func_177338_f() { return nextOffset; }
    public java.util.List func_177343_g() { return elements; }
    public int func_177345_h() { return elements.size(); }
    public VertexFormatElement func_177348_c(int i) { return elements.get(i); }
    public int func_181720_d(int i) { return offsets.get(i); }
    public boolean equals(Object o) { return o == this || o instanceof VertexFormat f && elements.equals(f.elements) && offsets.equals(f.offsets); }
    public int hashCode() { return 31 * elements.hashCode() + offsets.hashCode(); }
    public String toString() { return "format: " + elements.size() + " elements: " + elements; }
}
