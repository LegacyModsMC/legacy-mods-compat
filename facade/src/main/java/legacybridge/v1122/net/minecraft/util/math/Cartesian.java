package legacybridge.v1122.net.minecraft.util.math;

import java.util.List;

/** 1.12.2 Cartesian.cartesianProduct (func_179321_a): every combination, one element from each input, as lists. */
public class Cartesian {
    public static Iterable func_179321_a(Iterable p0) {
        List<List<Object>> in = new java.util.ArrayList<>();
        for (Object o : p0) { List<Object> l = new java.util.ArrayList<>(); for (Object x : (Iterable) o) l.add(x); in.add(l); }
        return com.google.common.collect.Lists.cartesianProduct(in);
    }
    protected Cartesian() {}
}
