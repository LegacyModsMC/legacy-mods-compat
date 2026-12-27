package legacybridge.backend;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/** What the smoke sections share: a mod's methods and fields by name (its classes are relocated, so only names are known here). */
final class LegacySmokeTools {
    private LegacySmokeTools() {}

    /** Calls the method of that name whose parameters take these arguments (on a Class: a static one). Throws what the method threw, or NoSuchMethodException. */
    static Object call(Object target, String name, Object... args) throws ReflectiveOperationException {
        Class<?> c = target instanceof Class<?> k ? k : target.getClass();
        for (Class<?> k = c; k != null; k = k.getSuperclass())
            for (Method m : k.getDeclaredMethods()) if (m.getName().equals(name) && fits(m, args)) return invoke(m, target, args);
        for (Class<?> k = c; k != null; k = k.getSuperclass()) // interface default methods (ProjectE's proxy)
            for (Class<?> i : k.getInterfaces())
                for (Method m : i.getMethods()) if (m.getName().equals(name) && fits(m, args)) return invoke(m, target, args);
        throw new NoSuchMethodException(name + " on " + c);
    }

    private static Object invoke(Method m, Object target, Object[] args) throws ReflectiveOperationException {
        m.setAccessible(true);
        try { return m.invoke(target instanceof Class<?> ? null : target, args); }
        catch (InvocationTargetException e) { throw e.getCause() instanceof RuntimeException re ? re : new RuntimeException(e.getCause()); }
    }

    private static boolean fits(Method m, Object[] args) {
        Class<?>[] p = m.getParameterTypes();
        if (p.length != args.length) return false;
        for (int i = 0; i < p.length; i++)
            if (args[i] == null ? p[i].isPrimitive() : !java.lang.invoke.MethodType.methodType(p[i]).wrap().returnType().isInstance(args[i])) return false;
        return true;
    }

    /** That field's value, private or inherited (on a Class: a static one). Throws NoSuchFieldException. */
    static Object field(Object target, String name) throws ReflectiveOperationException {
        for (Class<?> k = target instanceof Class<?> c ? c : target.getClass(); k != null; k = k.getSuperclass())
            try { var f = k.getDeclaredField(name); f.setAccessible(true); return f.get(target instanceof Class<?> ? null : target); } catch (NoSuchFieldException e) { /* next superclass */ }
        throw new NoSuchFieldException(name + " on " + target);
    }

    /** The EU an IC2-style item holds; 0 when it has none. */
    static double charge(net.minecraft.world.item.ItemStack stack) {
        var l = stack.isEmpty() ? null : LegacyStacks.toLegacy(stack);
        var tag = l == null ? null : l.func_77978_p();
        return tag == null ? 0 : tag.func_74769_h("charge");
    }
}
