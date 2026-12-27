package legacybridge.v1122.net.minecraft.util;

/** 1.12.2's Tuple: a pair (getFirst = func_76341_a, getSecond = func_76340_b). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Tuple<A, B> {
    private final A a;
    private final B b;
    protected Tuple() { this(null, null); }
    public Tuple(A a, B b) { this.a = a; this.b = b; }
    public A func_76341_a() { return a; }
    public B func_76340_b() { return b; }
}
