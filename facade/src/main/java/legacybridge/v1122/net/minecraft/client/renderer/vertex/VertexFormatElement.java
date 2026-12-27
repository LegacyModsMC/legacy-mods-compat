package legacybridge.v1122.net.minecraft.client.renderer.vertex;

/** 1.12.2's VertexFormatElement: one attribute of a vertex format (position, colour, uv, normal, padding). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class VertexFormatElement {
    private final EnumType type;
    private final EnumUsage usage;
    private final int index;
    private final int elementCount;

    public VertexFormatElement(int index, EnumType type, EnumUsage usage, int count) {
        // as 1.12.2: only UV and GENERIC may repeat; anything else is index 0
        this.index = (usage != EnumUsage.UV && usage != EnumUsage.GENERIC) ? 0 : index;
        this.type = type;
        this.usage = usage;
        this.elementCount = count;
    }
    public final EnumType func_177367_b() { return type; }
    public final EnumUsage func_177375_c() { return usage; }
    public final int func_177370_d() { return elementCount; }
    public final int func_177369_e() { return index; }
    public final int func_177368_f() { return type.size * elementCount; }
    public final boolean func_177374_g() { return usage == EnumUsage.POSITION; }
    public boolean equals(Object o) {
        return o == this || o instanceof VertexFormatElement e && e.elementCount == elementCount && e.index == index && e.type == type && e.usage == usage;
    }
    public int hashCode() { return 31 * (31 * (31 * type.hashCode() + usage.hashCode()) + index) + elementCount; }
    public String toString() { return elementCount + "," + usage.name + "," + type.name; }

    public enum EnumUsage {
        POSITION("Position"), NORMAL("Normal"), COLOR("Vertex Color"), UV("UV"), MATRIX("Bone Matrix"), BLEND_WEIGHT("Blend Weight"), PADDING("Padding"), GENERIC("Generic");
        final String name;
        EnumUsage(String name) { this.name = name; }
        public String func_177384_a() { return name; }
    }

    public enum EnumType {
        FLOAT(4, "Float", 5126), UBYTE(1, "Unsigned Byte", 5121), BYTE(1, "Byte", 5120), USHORT(2, "Unsigned Short", 5123), SHORT(2, "Short", 5122), UINT(4, "Unsigned Int", 5125), INT(4, "Int", 5124);
        final int size; final String name; final int glConstant;
        EnumType(int size, String name, int glConstant) { this.size = size; this.name = name; this.glConstant = glConstant; }
        public int func_177395_a() { return size; }
        public String func_177396_b() { return name; }
        public int func_177397_c() { return glConstant; }
    }
}
