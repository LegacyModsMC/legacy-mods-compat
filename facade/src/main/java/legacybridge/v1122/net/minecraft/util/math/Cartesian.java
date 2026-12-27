package legacybridge.v1122.net.minecraft.util.math;

/** 1.12.2 Cartesian.cartesianProduct (func_179321_a): every combination, one element from each input, as lists. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Cartesian {
    public static java.lang.Iterable func_179321_a(java.lang.Iterable p0) {
        java.util.List<java.util.List<Object>> in = new java.util.ArrayList<>();
        for (Object o : p0) { java.util.List<Object> l = new java.util.ArrayList<>(); for (Object x : (Iterable) o) l.add(x); in.add(l); }
        return com.google.common.collect.Lists.cartesianProduct(in);
    }
    protected Cartesian() {}
}
