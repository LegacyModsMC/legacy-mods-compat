package legacybridge.v1122.net.minecraft.world.gen.structure;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class StructureBoundingBox {
    public int field_78897_a, field_78895_b, field_78896_c, field_78893_d, field_78894_e, field_78892_f; // min x,y,z, max x,y,z
    public StructureBoundingBox(int[] a) { this(a[0], a[1], a[2], a[3], a[4], a[5]); }
    public StructureBoundingBox(int x1, int y1, int z1, int x2, int y2, int z2) {
        field_78897_a = x1; field_78895_b = y1; field_78896_c = z1; field_78893_d = x2; field_78894_e = y2; field_78892_f = z2;
    }
    /** isVecInside */
    public boolean func_175898_b(legacybridge.v1122.net.minecraft.util.math.Vec3i v) {
        return v.func_177958_n() >= field_78897_a && v.func_177958_n() <= field_78893_d && v.func_177952_p() >= field_78896_c && v.func_177952_p() <= field_78892_f
            && v.func_177956_o() >= field_78895_b && v.func_177956_o() <= field_78894_e;
    }
    /** intersectsWith(box) */
    public boolean func_78884_a(StructureBoundingBox b) {
        return field_78893_d >= b.field_78897_a && field_78897_a <= b.field_78893_d && field_78892_f >= b.field_78896_c && field_78896_c <= b.field_78892_f
            && field_78894_e >= b.field_78895_b && field_78895_b <= b.field_78894_e;
    }
    /** intersectsWith(minX, minZ, maxX, maxZ) */
    public boolean func_78885_a(int x1, int z1, int x2, int z2) { return field_78893_d >= x1 && field_78897_a <= x2 && field_78892_f >= z1 && field_78896_c <= z2; }
    /** offset */
    public void func_78886_a(int dx, int dy, int dz) {
        field_78897_a += dx; field_78893_d += dx; field_78895_b += dy; field_78894_e += dy; field_78896_c += dz; field_78892_f += dz;
    }
    /** expandTo: grow to also contain b */
    public void func_78888_b(StructureBoundingBox b) {
        field_78897_a = Math.min(field_78897_a, b.field_78897_a); field_78895_b = Math.min(field_78895_b, b.field_78895_b); field_78896_c = Math.min(field_78896_c, b.field_78896_c);
        field_78893_d = Math.max(field_78893_d, b.field_78893_d); field_78894_e = Math.max(field_78894_e, b.field_78894_e); field_78892_f = Math.max(field_78892_f, b.field_78892_f);
    }
    /** toNBTTagIntArray */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagIntArray func_151535_h() {
        return new legacybridge.v1122.net.minecraft.nbt.NBTTagIntArray(new int[] {field_78897_a, field_78895_b, field_78896_c, field_78893_d, field_78894_e, field_78892_f});
    }
    public StructureBoundingBox() {}
    /** createProper: corners in any order */
    public static StructureBoundingBox func_175899_a(int x1, int y1, int z1, int x2, int y2, int z2) {
        return new StructureBoundingBox(Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2), Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2));
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox func_175897_a(int p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8, legacybridge.v1122.net.minecraft.util.EnumFacing p9) {
        legacybridge.facade.Stub.hit("StructureBoundingBox.func_175897_a(IIIIIIIIILnet/minecraft/util/EnumFacing;)Lnet/minecraft/world/gen/structure/StructureBoundingBox;");
        return null;
    }
}
