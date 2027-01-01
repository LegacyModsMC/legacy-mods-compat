package legacybridge.v1122.net.minecraftforge.client.model;

import legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormat;

public class Attributes {
    public static VertexFormat DEFAULT_BAKED_FORMAT = legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176599_b;
    public static boolean moreSpecific(VertexFormat p0, VertexFormat p1) {
        // true when a vertex of p0 can be read as one of p1: the same size, and at every place p1 looks at, p0 has the same kind of value
        if (p0.func_177338_f() != p1.func_177338_f()) return false;
        var PADDING = legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexFormatElement.EnumUsage.PADDING;
        for (int j = 0; j < p1.func_177345_h(); j++) {
            var want = p1.func_177348_c(j);
            if (want.func_177375_c() == PADDING) continue;
            boolean found = false;
            for (int i = 0; i < p0.func_177345_h(); i++) {
                var has = p0.func_177348_c(i);
                found |= p0.func_181720_d(i) == p1.func_181720_d(j) && has.func_177375_c() == want.func_177375_c() && has.func_177367_b() == want.func_177367_b() && has.func_177369_e() == want.func_177369_e() && has.func_177370_d() >= want.func_177370_d();
            }
            if (!found) return false;
        }
        return true;
    }
    protected Attributes() {}
}
