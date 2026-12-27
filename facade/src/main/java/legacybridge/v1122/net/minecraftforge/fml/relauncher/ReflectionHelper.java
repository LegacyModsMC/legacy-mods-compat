// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.relauncher;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ReflectionHelper {
    /** getPrivateValue by field index (declaration order). shortcut: plain Java reflection on the facade's own fields; MCP/SRG name mapping is not done. */
    public static java.lang.Object getPrivateValue(java.lang.Class p0, java.lang.Object p1, int p2) {
        try {
            java.lang.reflect.Field f = p0.getDeclaredFields()[p2];
            f.setAccessible(true);
            return f.get(p1);
        } catch (ReflectiveOperationException | RuntimeException e) { throw new RuntimeException("getPrivateValue(" + p0.getName() + ", " + p2 + ")", e); }
    }
    /** getPrivateValue by the first field name that exists. */
    public static java.lang.Object getPrivateValue(java.lang.Class p0, java.lang.Object p1, java.lang.String[] p2) {
        for (String n : p2) {
            try { java.lang.reflect.Field f = legacybridge.facade.Compat.getDeclaredField(p0, n); f.setAccessible(true); return f.get(p1); } catch (ReflectiveOperationException e) { /* try the next name */ }
        }
        throw new RuntimeException("getPrivateValue: no field " + java.util.Arrays.toString(p2) + " in " + p0.getName());
    }
    public static java.lang.Object getPrivateValue(java.lang.Class p0, java.lang.Object p1, java.lang.String p2, java.lang.String p3) {
        return getPrivateValue(p0, p1, new String[] {p3, p2}); // facade fields carry the SRG name, so try it first
    }
    public static void setPrivateValue(java.lang.Class p0, java.lang.Object p1, java.lang.Object p2, java.lang.String[] p3) {
        try { findField(p0, p3).set(p1, p2); } catch (IllegalAccessException e) { throw new RuntimeException(e); }
    }
    public static void setPrivateValue(java.lang.Class p0, java.lang.Object p1, java.lang.Object p2, java.lang.String p3, java.lang.String p4) {
        setPrivateValue(p0, p1, p2, new String[] {p4, p3});
    }
    /** findMethod(class, name, srgName, params): the SRG name first (facade methods carry it), then the plain name. */
    public static java.lang.reflect.Method findMethod(java.lang.Class p0, java.lang.String p1, java.lang.String p2, java.lang.Class[] p3) {
        for (String n : new String[] {p2, p1}) {
            if (n == null) continue;
            try { java.lang.reflect.Method m = p0.getDeclaredMethod(n, p3); m.setAccessible(true); return m; } catch (NoSuchMethodException e) { /* try the next name */ }
        }
        throw new UnableToFindMethodException(new Exception("no method " + p1 + "/" + p2 + " in " + p0.getName()));
    }
    protected ReflectionHelper() {}
    // ---- added by tools/stubgen --merge
    public static java.lang.reflect.Field findField(java.lang.Class p0, java.lang.String[] p1) {
        for (String n : p1) {
            try { java.lang.reflect.Field f = legacybridge.facade.Compat.getDeclaredField(p0, n); f.setAccessible(true); return f; } catch (NoSuchFieldException e) { /* try the next name */ }
        }
        throw new UnableToFindFieldException(p1, new Exception("no field in " + p0.getName()));
    }
    // ---- added by tools/stubgen --merge
    public static class UnableToAccessFieldException extends java.lang.RuntimeException {
        public UnableToAccessFieldException(java.lang.String[] p0, java.lang.Exception p1) { super(java.util.Arrays.toString(p0), p1); }
        protected UnableToAccessFieldException() {}
    }
    public static class UnableToFindMethodException extends java.lang.RuntimeException {
        public UnableToFindMethodException(java.lang.Exception e) { super(e); }
    }
    public static class UnableToFindFieldException extends java.lang.RuntimeException {
        public UnableToFindFieldException(java.lang.String[] names, java.lang.Exception e) { super(java.util.Arrays.toString(names), e); }
    }
}
