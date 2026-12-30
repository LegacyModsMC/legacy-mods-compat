package legacybridge.loader;

import legacybridge.core.scan.LegacyModScanner.ModDeclaration;
import legacybridge.core.scan.LegacyModScanner.ScanResult;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.nio.file.Path;

/**
 * Reflective calls from the loader (FML plug-in layer) into game-layer code (backend/facade),
 * which this class loader cannot link against directly. Kept in one place on purpose.
 */
final class GameLayer {
    private GameLayer() {}
    private static volatile boolean initialized;

    /** Once: install the Tier 3 backend and register EVERY legacy mod, before any is constructed. */
    static synchronized void ensureInitialized(ClassLoader game) throws ReflectiveOperationException {
        if (initialized) return;
        Class.forName("legacybridge.backend.Bootstrap", true, game).getMethod("ensureInitialized").invoke(null);
        Method register = lifecycle(game).getMethod("register", String.class, String.class, String.class, String.class);
        for (var e : LegacyJars.BY_MOD_ID.entrySet()) {
            ScanResult scan = e.getValue();
            ModDeclaration m = scan.mods().stream().filter(d -> d.modId().equals(e.getKey())).findFirst().orElseThrow();
            Path source = scan.jar();
            try { source = source.toRealPath(); } catch (java.io.IOException ignored) { /* keep as given */ }
            register.invoke(null, m.modId(), m.string("name").orElse(m.modId()),
                    m.string("version").orElse("0.0.0"), source.toString());
        }
        // Second pass: ordering and construction-time annotations (all mods are registered now).
        Class<?> lc = lifecycle(game);
        Method ordering = lc.getMethod("setOrdering", String.class, String.class, String.class);
        Method proxy = lc.getMethod("addProxy", String.class, String.class, String.class, String.class, String.class);
        Method subscriber = lc.getMethod("addSubscriber", String.class, String.class, String.class);
        Method annotated = lc.getMethod("addAnnotatedClass", String.class, String.class, String.class);
        Method annotation = lc.getMethod("addAnnotation", String.class, String.class, String.class, String.class, java.util.Map.class);
        java.util.Map<String, String> plugins = new java.util.TreeMap<>();
        Method capInject = lc.getMethod("addCapabilityInject", String.class, String.class, String.class, boolean.class);
        for (var e : LegacyJars.BY_MOD_ID.entrySet()) {
            String modId = e.getKey();
            ScanResult scan = e.getValue();
            ModDeclaration m = scan.mods().stream().filter(d -> d.modId().equals(modId)).findFirst().orElseThrow();
            List<String> after = new ArrayList<>(), before = new ArrayList<>();
            for (var d : m.dependencies()) {
                if (d.ordering().equals("after")) after.add(d.modId());
                else if (d.ordering().equals("before")) before.add(d.modId());
            }
            ordering.invoke(null, modId, String.join(",", after), String.join(",", before));
            // 1.12.2 matched annotations to a mod by modId; an empty modId meant "the mod in this jar".
            boolean primary = scan.mods().get(0).modId().equals(modId);
            for (var p : scan.proxies())
                if (p.modId() == null || p.modId().isEmpty() ? primary : p.modId().equals(modId))
                    proxy.invoke(null, modId, p.ownerClass(), p.fieldName(), p.clientSide(), p.serverSide());
            for (var s : scan.subscribers())
                if (s.modId() == null || s.modId().isEmpty() ? primary : s.modId().equals(modId))
                    subscriber.invoke(null, modId, s.className(), String.join(",", s.sides()));
            if (primary) {
                for (var a : scan.classAnnotations().entrySet())
                    for (String cls : a.getValue()) annotated.invoke(null, modId, a.getKey(), cls);
                for (var a : scan.annotationTable().entrySet())
                    for (var u : a.getValue()) annotation.invoke(null, modId, a.getKey(), u.ownerClass(), u.member(), u.values());
                scan.loadingPlugin().ifPresent(p -> plugins.put(p, scan.jar().toAbsolutePath().toString()));
                for (var ci : scan.capabilityInjects()) capInject.invoke(null, modId, ci.ownerClass(), ci.memberName(), ci.method());
            }
        }
        // Vanilla Blocks and Items fill each other in their static initialisers, and mods are constructed on parallel workers:
        // two mods touching them at once deadlocked (class-init monitors against VanillaContent's lock; seen with Tinkers + BuildCraft).
        // Initialise both here, before any legacy mod code runs, single-threaded and in a fixed order.
        Class.forName("legacybridge.v1122.net.minecraft.init.Blocks", true, game);
        Class.forName("legacybridge.v1122.net.minecraft.init.Items", true, game);
        // class bytes a mod reads get the names the classes load with (Forge Multipart builds new classes from them)
        java.util.function.BiFunction<String, byte[], byte[]> relocator = (name, bytes) -> LegacyJars.isLegacyClass(name) ? legacybridge.core.remap.LegacyRelocator.transform(bytes) : bytes;
        var launch = Class.forName("legacybridge.v1122.net.minecraft.launchwrapper.Launch", true, game).getField("classLoader").get(null);
        launch.getClass().getField("legacyBridgeRelocator").set(launch, relocator);
        java.util.function.BiPredicate<String, byte[]> made = LegacyClassProcessor::make;
        launch.getClass().getField("legacyBridgeMade").set(launch, made);
        if (!plugins.isEmpty()) { // the mods' loading plugins, before the first mod class: their transformers change the others
            Class<?> coremods = Class.forName("legacybridge.facade.lifecycle.LegacyCoremods", true, game);
            @SuppressWarnings("unchecked")
            var patcher = (java.util.function.BiFunction<String, byte[], byte[]>) coremods.getMethod("transformer").invoke(null);
            LegacyClassProcessor.patcher = patcher;
            coremods.getMethod("start", java.util.Map.class).invoke(null, plugins);
        }
        initialized = true;
    }

    static void setActive(ClassLoader game, String modIdOrNull) throws ReflectiveOperationException {
        lifecycle(game).getMethod("setActive", String.class).invoke(null, modIdOrNull);
    }

    static void setMod(ClassLoader game, String modId, Object mod) throws ReflectiveOperationException {
        lifecycle(game).getMethod("setMod", String.class, Object.class).invoke(null, modId, mod);
    }

    static void markFailed(ClassLoader game, String modId, String step) throws ReflectiveOperationException {
        lifecycle(game).getMethod("markFailed", String.class, String.class).invoke(null, modId, step);
    }

    private static Class<?> lifecycle(ClassLoader game) throws ClassNotFoundException {
        return Class.forName("legacybridge.facade.lifecycle.LegacyLifecycle", true, game);
    }
}
