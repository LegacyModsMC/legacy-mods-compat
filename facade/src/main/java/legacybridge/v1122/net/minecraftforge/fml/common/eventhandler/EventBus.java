// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.fml.common.eventhandler;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 1.12.2 Forge EventBus. register(Object) subscribes the object's public instance @SubscribeEvent
 * methods; register(Class) subscribes the class's public static ones. post() delivers in priority
 * order (HIGHEST..LOWEST, then registration order), skips cancelled events unless receiveCanceled,
 * and filters generic events by their type argument.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EventBus implements IEventExceptionHandler {

    /** {@code mod}: the mod active when the listener was registered (1.12.2 tracked this per listener). */
    private record Listener(Object owner, Method method, Object target, Class<?> eventType, Type genericFilter,
                            EventPriority priority, boolean receiveCanceled, long order,
                            legacybridge.v1122.net.minecraftforge.fml.common.ModContainer mod) {}

    /** Mod id owning the listener that last threw on this thread (Legacy Mods Compat internal, for error attribution). */
    private static final ThreadLocal<String> LAST_FAILURE_OWNER = new ThreadLocal<>();

    private volatile List<Listener> listeners = List.of();
    private final Set<Object> owners = ConcurrentHashMap.newKeySet();
    private long counter;

    public EventBus() {}

    public synchronized void register(java.lang.Object p0) {
        if (!owners.add(p0)) return; // 1.12.2 ignored double registration
        boolean statics = p0 instanceof Class;
        Class<?> cls = statics ? (Class<?>) p0 : p0.getClass();
        List<Listener> next = new ArrayList<>(listeners);
        for (Method m : cls.getMethods()) {
            SubscribeEvent ann = findSubscribe(cls, m);
            if (ann == null || Modifier.isStatic(m.getModifiers()) != statics) continue;
            Class<?>[] params = m.getParameterTypes();
            if (params.length != 1 || !Event.class.isAssignableFrom(params[0]))
                throw new IllegalArgumentException("Method " + m + " has @SubscribeEvent annotation but requires " + params.length
                        + " arguments / a non-Event parameter. Event handler methods must take a single Event argument.");
            Type filter = null;
            if (GenericEvent.class.isAssignableFrom(params[0]) && m.getGenericParameterTypes()[0] instanceof ParameterizedType pt) {
                Type arg = pt.getActualTypeArguments()[0];
                filter = arg instanceof ParameterizedType inner ? inner.getRawType() : arg;
            }
            m.setAccessible(true);
            next.add(new Listener(p0, m, statics ? null : p0, params[0], filter, ann.priority(), ann.receiveCanceled(), counter++,
                    legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().activeModContainer()));
        }
        next.sort(Comparator.comparing(Listener::priority).thenComparingLong(Listener::order));
        listeners = List.copyOf(next);
    }

    /** The annotation may sit on an overridden declaration in a supertype, as 1.12.2 allowed. */
    private static SubscribeEvent findSubscribe(Class<?> cls, Method m) {
        SubscribeEvent a = m.getAnnotation(SubscribeEvent.class);
        if (a != null) return a;
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                a = c.getDeclaredMethod(m.getName(), m.getParameterTypes()).getAnnotation(SubscribeEvent.class);
                if (a != null) return a;
            } catch (NoSuchMethodException ignored) {}
        }
        return null;
    }

    public synchronized void unregister(java.lang.Object p0) {
        if (!owners.remove(p0)) return;
        List<Listener> next = new ArrayList<>(listeners);
        next.removeIf(l -> l.owner() == p0);
        listeners = List.copyOf(next);
    }

    /** Legacy Mods Compat internal: mod id of the listener that last threw from post() on this thread, then cleared. */
    public static String takeLastFailureOwner() {
        String s = LAST_FAILURE_OWNER.get();
        LAST_FAILURE_OWNER.remove();
        return s;
    }

    /** @return true if the event was cancelled */
    public boolean post(Event p0) { return post(p0, null); }

    /**
     * Legacy Mods Compat internal: like post, but a listener that throws is reported to {@code onFailure} (mod id or null,
     * cause) and the remaining listeners still run, so one failing mod doesn't cut other mods out of a registry event.
     * The callback should mark that mod failed: its later listeners are then skipped.
     */
    public boolean post(Event p0, java.util.function.BiConsumer<String, Throwable> onFailure) {
        LAST_FAILURE_OWNER.remove();
        for (Listener l : listeners) {
            if (!l.eventType().isInstance(p0)) continue;
            if (l.genericFilter() != null && p0 instanceof GenericEvent ge && ge.getGenericType() != l.genericFilter()) continue;
            if (p0.isCanceled() && !l.receiveCanceled()) continue;
            // A legacy mod whose loading already failed gets no further events (KNOWN_ISSUES K11).
            if (l.mod() instanceof legacybridge.facade.lifecycle.LegacyModContainer c && c.hasFailed()) continue;
            var loader = legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance();
            var previous = loader.activeModContainer();
            boolean context = p0 instanceof IContextSetter && l.mod() != null;
            if (context) loader.setActiveModContainer(l.mod());
            try {
                l.method().invoke(l.target(), p0);
            } catch (InvocationTargetException e) {
                LAST_FAILURE_OWNER.set(l.mod() == null ? null : l.mod().getModId());
                Throwable cause = e.getCause();
                if (onFailure != null) { onFailure.accept(l.mod() == null ? null : l.mod().getModId(), cause); continue; }
                if (cause instanceof RuntimeException re) throw re;
                if (cause instanceof Error err) throw err;
                throw new RuntimeException(cause);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException("cannot invoke event handler " + l.method(), e);
            } finally {
                if (context) loader.setActiveModContainer(previous);
            }
        }
        return p0.isCancelable() && p0.isCanceled();
    }
}
