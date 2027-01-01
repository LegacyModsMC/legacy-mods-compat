package legacybridge.v1122.net.minecraftforge.fml.relauncher;

import java.lang.reflect.Field;
import java.util.Arrays;

public class ReflectionHelper {
    /** getPrivateValue by field index (declaration order). shortcut: plain Java reflection on the facade's own fields; MCP/SRG name mapping is not done. */
    public static Object getPrivateValue(Class p0, Object p1, int p2) {
        try {
            Field f = p0.getDeclaredFields()[p2];
            f.setAccessible(true);
            return f.get(p1);
        } catch (ReflectiveOperationException | RuntimeException e) { throw new RuntimeException("getPrivateValue(" + p0.getName() + ", " + p2 + ")", e); }
    }
    /** getPrivateValue by the first field name that exists. */
    public static Object getPrivateValue(Class p0, Object p1, String[] p2) {
        for (String n : p2) {
            try { Field f = legacybridge.facade.Compat.getDeclaredField(p0, n); f.setAccessible(true); return f.get(p1); } catch (ReflectiveOperationException e) { /* try the next name */ }
        }
        throw new RuntimeException("getPrivateValue: no field " + Arrays.toString(p2) + " in " + p0.getName());
    }
    public static Object getPrivateValue(Class p0, Object p1, String p2, String p3) {
        return getPrivateValue(p0, p1, new String[] {p3, p2}); // facade fields carry the SRG name, so try it first
    }
    public static void setPrivateValue(Class p0, Object p1, Object p2, String[] p3) {
        try { findField(p0, p3).set(p1, p2); } catch (IllegalAccessException e) { throw new RuntimeException(e); }
    }
    public static void setPrivateValue(Class p0, Object p1, Object p2, String p3, String p4) {
        setPrivateValue(p0, p1, p2, new String[] {p4, p3});
    }
    /** findMethod(class, name, srgName, params): the SRG name first (facade methods carry it), then the plain name. */
    public static java.lang.reflect.Method findMethod(Class p0, String p1, String p2, Class[] p3) {
        for (String n : new String[] {p2, p1}) {
            if (n == null) continue;
            try { java.lang.reflect.Method m = p0.getDeclaredMethod(n, p3); m.setAccessible(true); return m; } catch (NoSuchMethodException e) { /* try the next name */ }
        }
        throw new UnableToFindMethodException(new Exception("no method " + p1 + "/" + p2 + " in " + p0.getName()));
    }
    protected ReflectionHelper() {}
    public static Field findField(Class p0, String[] p1) {
        for (String n : p1) {
            try { Field f = legacybridge.facade.Compat.getDeclaredField(p0, n); f.setAccessible(true); return f; } catch (NoSuchFieldException e) { /* try the next name */ }
        }
        throw new UnableToFindFieldException(p1, new Exception("no field in " + p0.getName()));
    }
    public static class UnableToAccessFieldException extends RuntimeException {
        public UnableToAccessFieldException(String[] p0, Exception p1) { super(Arrays.toString(p0), p1); }
        protected UnableToAccessFieldException() {}
    }
    public static class UnableToFindMethodException extends RuntimeException {
        public UnableToFindMethodException(Exception e) { super(e); }
    }
    public static class UnableToFindFieldException extends RuntimeException {
        public UnableToFindFieldException(String[] names, Exception e) { super(Arrays.toString(names), e); }
    }
}
