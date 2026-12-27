package legacybridge.v1122.net.minecraft.util;

/** 1.12.2 MapPopulator.createMap (func_179400_b): keys and values paired in order. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class MapPopulator {
    public static java.util.Map func_179400_b(java.lang.Iterable p0, java.lang.Iterable p1) {
        java.util.Map m = new java.util.LinkedHashMap();
        java.util.Iterator k = p0.iterator(), v = p1.iterator();
        while (k.hasNext()) {
            if (!v.hasNext()) throw new java.util.NoSuchElementException("MapPopulator: more keys than values");
            m.put(k.next(), v.next());
        }
        if (v.hasNext()) throw new java.util.NoSuchElementException("MapPopulator: more values than keys");
        return m;
    }
    protected MapPopulator() {}
}
