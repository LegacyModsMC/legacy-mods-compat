package legacybridge.facade.lifecycle;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraftforge.common.MinecraftForge;
import legacybridge.v1122.net.minecraftforge.fml.common.FMLCommonHandler;
import legacybridge.v1122.net.minecraftforge.fml.common.Loader;
import legacybridge.v1122.net.minecraftforge.fml.common.LoaderState;
import legacybridge.v1122.net.minecraftforge.fml.common.Mod;
import legacybridge.v1122.net.minecraftforge.fml.common.SidedProxy;
import legacybridge.v1122.net.minecraftforge.fml.common.event.*;
import legacybridge.v1122.net.minecraftforge.fml.relauncher.Side;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

/**
 * Entry points the loader (FML plug-in, different class loader) and the backend call to drive the
 * 1.12.2 lifecycle. Loader-facing methods take plain types only (String) so reflection stays simple.
 *
 * <p>Order, as in 1.12.2: construct (then @Mod.Instance, @SidedProxy, @EventBusSubscriber), preInit,
 * init, postInit, loadComplete; serverStarting/serverStarted/serverStopping/serverStopped per server. Each phase runs for every
 * legacy mod in dependency order, one mod at a time, with that mod as the "active" mod.
 */
public final class LegacyLifecycle {
    private LegacyLifecycle() {}

    /** A phase: its report name, the LoaderState it enters, and how to build each mod's event. */
    public enum Phase {
        PREINIT("preInit", LoaderState.PREINITIALIZATION,
                c -> new FMLPreInitializationEvent(c, Backend.Holder.get().configDir().toFile())),
        /** RegistryEvent.Register per registry, straight after preInit as in 1.12.2 (not a per-mod handler call). */
        REGISTRIES("registries", LoaderState.PREINITIALIZATION, null),
        INIT("init", LoaderState.INITIALIZATION, c -> new FMLInitializationEvent()),
        POSTINIT("postInit", LoaderState.POSTINITIALIZATION, c -> new FMLPostInitializationEvent()),
        LOAD_COMPLETE("loadComplete", LoaderState.AVAILABLE, c -> new FMLLoadCompleteEvent()),
        SERVER_ABOUT_TO_START("serverAboutToStart", LoaderState.SERVER_ABOUT_TO_START, c -> new legacybridge.v1122.net.minecraftforge.fml.common.event.FMLServerAboutToStartEvent()),
        SERVER_STARTING("serverStarting", LoaderState.SERVER_STARTING, c -> new FMLServerStartingEvent()),
        SERVER_STARTED("serverStarted", LoaderState.SERVER_STARTED, c -> new FMLServerStartedEvent()), // ProjectE refuses knowledge lookups before this state
        SERVER_STOPPING("serverStopping", LoaderState.SERVER_STOPPING, c -> new FMLServerStoppingEvent()),
        SERVER_STOPPED("serverStopped", LoaderState.SERVER_STOPPED, c -> new FMLServerStoppedEvent());

        public final String step;
        final LoaderState state;
        final Function<LegacyModContainer, FMLEvent> event;

        Phase(String step, LoaderState state, Function<LegacyModContainer, FMLEvent> event) {
            this.step = step; this.state = state; this.event = event;
        }
    }

    // ---- registration (loader, before any legacy code runs)

    public static void register(String modId, String name, String version, String sourcePath) {
        Loader.instance().registerLegacyMod(new LegacyModContainer(modId, name, version, new java.io.File(sourcePath)));
    }

    /** "after"/"before" ids from the 1.12.2 dependency string, comma separated (may be empty). */
    public static void setOrdering(String modId, String afterCsv, String beforeCsv) {
        LegacyModContainer c = Loader.instance().legacyContainer(modId);
        c.after.addAll(csv(afterCsv));
        c.before.addAll(csv(beforeCsv));
    }

    public static void addProxy(String modId, String ownerClass, String field, String clientSide, String serverSide) {
        Loader.instance().legacyContainer(modId).proxies.add(new LegacyModContainer.Proxy(
                ownerClass.replace('/', '.'), field, clientSide, serverSide));
    }

    public static void addSubscriber(String modId, String className, String sidesCsv) {
        Loader.instance().legacyContainer(modId).subscribers.add(new LegacyModContainer.Subscriber(
                className.replace('/', '.'), new HashSet<>(csv(sidesCsv))));
    }

    /** A class-level annotation in the mod's jar, by legacy descriptor (e.g. {@code Lmezz/jei/api/JEIPlugin;}). */
    public static void addAnnotatedClass(String modId, String annotationDesc, String className) {
        Loader.instance().legacyContainer(modId).annotated.computeIfAbsent(annotationDesc, k -> new CopyOnWriteArrayList<>())
                .add(className.replace('/', '.'));
    }

    /** An annotation in the mod's jar, on a class (member null), field or method. */
    public static void addAnnotation(String modId, String annotationDesc, String className, String member, Map<String, Object> values) {
        LegacyModContainer c = Loader.instance().legacyContainer(modId);
        c.annotationTable.computeIfAbsent(annotationDesc, k -> new ArrayList<>()).add(new AnnotationUse(c, className.replace('/', '.'), member, values));
    }

    /** Where an annotation is used and with what values, known without loading the classes (FML's ASMDataTable). */
    public record AnnotationUse(LegacyModContainer mod, String className, String member, Map<String, Object> values) {}
    public static List<AnnotationUse> annotationUses(String annotationDesc) {
        List<AnnotationUse> out = new ArrayList<>();
        for (LegacyModContainer c : orderedMods()) if (c.failedStep == null) out.addAll(c.annotationTable.getOrDefault(annotationDesc, List.of()));
        return out;
    }

    /** {@code @CapabilityInject} on a static field or method of a class in the mod's jar. */
    public static void addCapabilityInject(String modId, String ownerClass, String member, boolean method) {
        Loader.instance().legacyContainer(modId).capabilityInjects.add(new LegacyModContainer.CapInject(ownerClass.replace('/', '.'), member, method));
    }

    /** Before preInit, as Forge: each @CapabilityInject is filled when its capability registers (at once for Forge's own). */
    private static void injectCapabilities() {
        // Forge registered its own capabilities at start-up
        for (Class<?> forge : new Class<?>[] {legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.class,
                legacybridge.v1122.net.minecraftforge.items.CapabilityItemHandler.class, legacybridge.v1122.net.minecraftforge.energy.CapabilityEnergy.class,
                legacybridge.v1122.net.minecraftforge.common.model.animation.CapabilityAnimation.class})
            try { Class.forName(forge.getName(), true, forge.getClassLoader()); } catch (ClassNotFoundException e) { throw new IllegalStateException(e); }
        for (LegacyModContainer c : orderedMods()) {
            if (c.mod() == null || c.failedStep != null) continue;
            ClassLoader cl = c.mod().getClass().getClassLoader();
            for (LegacyModContainer.CapInject ci : c.capabilityInjects) {
                try {
                    Class<?> owner = Class.forName(ci.ownerClass(), false, cl);
                    java.lang.reflect.AccessibleObject member = null;
                    if (ci.method()) { for (Method m : owner.getDeclaredMethods()) if (m.getName().equals(ci.member()) && m.isAnnotationPresent(legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityInject.class)) member = m; }
                    else member = owner.getDeclaredField(ci.member());
                    var ann = member.getAnnotation(legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityInject.class);
                    final var target = member;
                    target.setAccessible(true);
                    legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityManager.INSTANCE.whenRegistered(ann.value(), cap -> {
                        try {
                            if (target instanceof Method m) m.invoke(null, cap); else ((java.lang.reflect.Field) target).set(null, cap);
                        } catch (ReflectiveOperationException | RuntimeException e) {
                            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("legacy mod {}: @CapabilityInject {}.{} failed", c.getModId(), ci.ownerClass(), ci.member(), e);
                        }
                    });
                } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                    org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("legacy mod {}: @CapabilityInject {}.{} not found", c.getModId(), ci.ownerClass(), ci.member(), e);
                }
            }
        }
    }

    /** The classes carrying an annotation, loaded, from every constructed mod that hasn't failed (as 1.12.2's ASMDataTable lookups). */
    public static List<Class<?>> annotatedClasses(String annotationDesc) {
        List<Class<?>> out = new ArrayList<>();
        for (LegacyModContainer c : orderedMods()) {
            if (c.mod() == null || c.failedStep != null) continue;
            for (String name : c.annotated.getOrDefault(annotationDesc, List.of())) {
                try {
                    out.add(Class.forName(name, true, c.mod().getClass().getClassLoader()));
                } catch (ClassNotFoundException | LinkageError e) {
                    org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("legacy mod {}: class {} ({}) not loadable", c.getModId(), name, annotationDesc, e);
                }
            }
        }
        return out;
    }

    public static void setActive(String modIdOrNull) {
        Loader l = Loader.instance();
        l.setActiveModContainer(modIdOrNull == null ? null : l.legacyContainer(modIdOrNull));
    }

    public static void advanceState(String state) {
        Loader.instance().advanceState(LoaderState.valueOf(state));
    }

    // ---- construction (loader, right after the @Mod class is instantiated)

    /**
     * Record the constructed mod and do what 1.12.2's FMLModContainer did straight after
     * construction: inject @SidedProxy fields, register @EventBusSubscriber classes, read @Config settings, inject
     * @Mod.Instance fields. Throws if any of that fails (the loader reports it as a construct failure).
     */
    public static void setMod(String modId, Object mod) throws ReflectiveOperationException {
        LegacyModContainer c = Loader.instance().legacyContainer(modId);
        c.setMod(mod);
        ClassLoader cl = mod.getClass().getClassLoader();
        Side side = FMLCommonHandler.instance().getSide();
        for (LegacyModContainer.Proxy p : c.proxies) injectProxy(p, side, cl);
        for (LegacyModContainer.Subscriber s : c.subscribers)
            if (s.sides().isEmpty() || s.sides().contains(side.name()))
                MinecraftForge.EVENT_BUS.register(Class.forName(s.className(), true, cl));
        legacybridge.v1122.net.minecraftforge.common.config.ConfigManager.sync(modId, legacybridge.v1122.net.minecraftforge.common.config.Config.Type.INSTANCE);
        injectInstances(c);
    }

    /** Construct failed: record it so later phases skip this mod. */
    public static void markFailed(String modId, String step) {
        LegacyModContainer c = Loader.instance().legacyContainer(modId);
        if (c.failedStep == null) c.failedStep = step;
    }

    private static void injectProxy(LegacyModContainer.Proxy p, Side side, ClassLoader cl) throws ReflectiveOperationException {
        String target = side == Side.CLIENT ? p.clientSide() : p.serverSide();
        // 1.12.2 ProxyInjector: an empty name means the owner's nested $ClientProxy / $ServerProxy class.
        if (target == null || target.isEmpty()) target = p.ownerClass() + (side == Side.CLIENT ? "$ClientProxy" : "$ServerProxy");
        Field f = Class.forName(p.ownerClass(), true, cl).getDeclaredField(p.field());
        if (!Modifier.isStatic(f.getModifiers()))
            throw new IllegalStateException("@SidedProxy field " + f + " is not static"); // 1.12.2 rejected these too
        f.setAccessible(true);
        f.set(null, Class.forName(target, true, cl).getDeclaredConstructor().newInstance());
    }

    /** @Mod.Instance("") = own mod; @Mod.Instance("other") = that mod, if loaded and constructed. */
    private static void injectInstances(LegacyModContainer c) throws IllegalAccessException {
        for (Field f : c.mod().getClass().getDeclaredFields()) {
            Mod.Instance ann = f.getAnnotation(Mod.Instance.class);
            if (ann == null || !Modifier.isStatic(f.getModifiers())) continue;
            String id = ann.value().isEmpty() ? c.getModId() : ann.value();
            Object target = Loader.isModLoaded(id) && !id.equals("minecraft") && !id.equals("forge") && !id.equals("FML") && !id.equals("mcp")
                    ? Loader.instance().legacyContainer(id).mod() : null;
            if (target == null) continue;
            f.setAccessible(true);
            if (f.get(null) == null) f.set(null, target);
        }
    }

    // ---- phases (backend, from the modern loading events)

    /**
     * Run one phase for every legacy mod in dependency order. Never throws: returns
     * modId -> null (ok) or an error summary, so one broken mod doesn't hide the others' results.
     */
    public static Map<String, String> runPhase(Phase phase) {
        Loader loader = Loader.instance();
        loader.advanceState(phase.state);
        if (phase == Phase.REGISTRIES) return fireRegistryEvents();
        Map<String, String> results = new LinkedHashMap<>();
        if (phase == Phase.PREINIT) injectCapabilities();
        if (phase == Phase.POSTINIT) deliverImc(results); // FML's IMC step: every mod's messages, before any postInit
        for (LegacyModContainer c : orderedMods()) {
            if (c.mod() == null || c.failedStep != null) {
                results.putIfAbsent(c.getModId(), "skipped: " + (c.failedStep != null ? c.failedStep : "construct") + " failed"); // keeps an IMC failure's message
                continue;
            }
            loader.setActiveModContainer(c);
            try {
                if (phase == Phase.PREINIT) injectInstances(c); // cross-mod @Mod.Instance: every mod exists now
                FMLEvent event = phase.event.apply(c);
                for (Method m : handlers(c.mod().getClass()))
                    if (m.getParameterTypes()[0].isInstance(event)) m.invoke(c.mod(), event);
                c.postToBus(event);
                results.put(c.getModId(), null);
            } catch (Throwable t) {
                Throwable cause = t instanceof InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
                c.failedStep = phase.step;
                results.put(c.getModId(), describe(cause));
                org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("legacy mod {}: {} failed, full trace:", c.getModId(), phase.step, cause);
            } finally {
                loader.setActiveModContainer(null);
            }
        }
        return results;
    }

    /**
     * Forge's @ObjectHolder: after each registry event, static fields of annotated classes (class value = modid prefix, field
     * value or name = path), and annotated fields of any class (value = full name), get what the registries hold under that name
     * (Java25Fixes makes those fields non-final).
     */
    private static void injectObjectHolders() {
        var holder = legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry.ObjectHolder.class;
        String desc = "Lnet/minecraftforge/fml/common/registry/GameRegistry$ObjectHolder;";
        Set<Class<?>> classes = new LinkedHashSet<>(annotatedClasses(desc));
        for (AnnotationUse use : annotationUses(desc)) {
            if (use.member() == null || use.mod().mod() == null) continue;
            try { classes.add(Class.forName(use.className(), true, use.mod().mod().getClass().getClassLoader())); }
            catch (ClassNotFoundException | LinkageError e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("@ObjectHolder class {} not loadable", use.className(), e); }
        }
        for (Class<?> c : classes) {
            var whole = c.getAnnotation(holder);
            String prefix = whole == null ? "minecraft" : whole.value();
            for (Field f : c.getDeclaredFields()) {
                int m = f.getModifiers();
                if (!Modifier.isStatic(m) || Modifier.isFinal(m)) continue;
                var fh = f.getAnnotation(holder);
                if (fh == null && whole == null) continue;
                String name = fh != null ? fh.value() : f.getName();
                var rl = name.contains(":") ? new legacybridge.v1122.net.minecraft.util.ResourceLocation(name)
                        : new legacybridge.v1122.net.minecraft.util.ResourceLocation(prefix, name);
                for (var reg : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.inEventOrder()) {
                    Object v = reg.getValue(rl);
                    if (v == null || !f.getType().isInstance(v)) continue;
                    try { f.setAccessible(true); f.set(null, v); } catch (ReflectiveOperationException e) {
                        org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("@ObjectHolder {}.{} not set", c.getName(), f.getName(), e);
                    }
                    break;
                }
            }
        }
    }

    /** Each loaded mod's IMCEvent with the messages queued for it, to its handlers and its mod bus, with that mod active. */
    private static void deliverImc(Map<String, String> results) {
        Loader loader = Loader.instance();
        for (LegacyModContainer c : orderedMods()) {
            if (c.mod() == null || c.failedStep != null) continue;
            loader.setActiveModContainer(c);
            try {
                FMLEvent event = legacybridge.v1122.net.minecraftforge.fml.common.event.FMLInterModComms.imcEventFor(c.getModId());
                for (Method m : handlers(c.mod().getClass()))
                    if (m.getParameterTypes()[0].isInstance(event)) m.invoke(c.mod(), event);
                c.postToBus(event);
            } catch (Throwable t) {
                Throwable cause = t instanceof InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
                c.failedStep = Phase.POSTINIT.step; // reported under postInit, the step FML's IMC state led into
                results.put(c.getModId(), "IMC: " + describe(cause));
                org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("legacy mod {}: IMC failed, full trace:", c.getModId(), cause);
            } finally {
                loader.setActiveModContainer(null);
            }
        }
    }

    /** Record a registry-event failure against its mod (or every mod still loading if no legacy mod owns it) and mark it failed now. */
    private static void blameRegistryFailure(Map<String, String> failures, Object registry, String owner, Throwable t) {
        String msg = "RegistryEvent.Register(" + registry + "): " + describe(t);
        org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("legacy {} failed, full trace:", msg, t);
        List<LegacyModContainer> blamed = new ArrayList<>();
        if (owner == null || !Loader.isModLoaded(owner)) {
            // Not attributable to a legacy mod: report it against every mod still loading.
            for (LegacyModContainer c : orderedMods()) if (!c.hasFailed()) blamed.add(c);
        } else {
            blamed.add(Loader.instance().legacyContainer(owner));
        }
        // Mark failed NOW, so the failed mod's listeners get none of the later registry events.
        for (LegacyModContainer c : blamed) {
            failures.putIfAbsent(c.getModId(), msg);
            if (c.failedStep == null) c.failedStep = Phase.REGISTRIES.step;
        }
    }

    /**
     * Post RegistryEvent.Register for each registry (blocks, items, then the rest) on the Forge bus.
     * Each listener runs with its own mod active (IContextSetter). A throwing listener fails its mod;
     * the rest of that registry's listeners are skipped, as the whole game would have stopped in 1.12.2.
     */
    private static Map<String, String> fireRegistryEvents() {
        Map<String, String> failures = new HashMap<>();
        try {
            MinecraftForge.EVENT_BUS.post(new legacybridge.v1122.net.minecraftforge.event.RegistryEvent.NewRegistry(),
                    (owner, cause) -> blameRegistryFailure(failures, "NewRegistry", owner, cause));
        } catch (Throwable t) {
            blameRegistryFailure(failures, "NewRegistry", legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.EventBus.takeLastFailureOwner(), t);
        }
        for (var reg : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.inEventOrder()) {
            try {
                // Forge 1.12.2 loaded the mods' recipe JSON files (assets/<modid>/recipes) right before the recipe RegistryEvent
                if (reg == legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES)
                    legacybridge.v1122.net.minecraftforge.common.crafting.CraftingHelper.loadRecipes(false);
                if (reg == legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS)
                    legacybridge.v1122.net.minecraftforge.fluids.UniversalBucket.registerIfEnabled(reg); // Forge's own items came first
                // One mod's failing listener fails that mod only; the other mods' listeners for this registry still run.
                MinecraftForge.EVENT_BUS.post(new legacybridge.v1122.net.minecraftforge.event.RegistryEvent.Register<>(reg.name(), reg),
                        (owner, cause) -> blameRegistryFailure(failures, reg.name(), owner, cause));
                injectObjectHolders();
            } catch (Throwable t) {
                blameRegistryFailure(failures, reg.name(), legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.EventBus.takeLastFailureOwner(), t);
            }
        }
        legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.rebakeMap(); // ores registered before their item had an id (see OreDictionary.bake)
        Map<String, String> results = new LinkedHashMap<>();
        for (LegacyModContainer c : orderedMods()) {
            if (failures.containsKey(c.getModId())) {
                results.put(c.getModId(), failures.get(c.getModId()));
            } else if (c.mod() == null || c.hasFailed()) {
                results.put(c.getModId(), "skipped: " + (c.failedStep != null ? c.failedStep : "construct") + " failed");
            } else {
                results.put(c.getModId(), null);
            }
        }
        return results;
    }

    /** The mod class's @Mod.EventHandler methods (one FMLEvent parameter), as 1.12.2 found them. */
    static List<Method> handlers(Class<?> modClass) {
        List<Method> out = new ArrayList<>();
        for (Method m : modClass.getDeclaredMethods()) {
            if (!m.isAnnotationPresent(Mod.EventHandler.class)) continue;
            if (m.getParameterCount() != 1 || !FMLEvent.class.isAssignableFrom(m.getParameterTypes()[0]))
                throw new IllegalStateException("@Mod.EventHandler " + m + " must take exactly one FML event");
            m.setAccessible(true);
            out.add(m);
        }
        out.sort(Comparator.comparing(Method::getName)); // deterministic; 1.12.2 had one handler per event in practice
        return out;
    }

    /** Registered mods, dependencies first; ties keep registration order. Unknown ids are ignored. */
    public static List<LegacyModContainer> orderedMods() {
        List<LegacyModContainer> all = Loader.instance().getActiveModList();
        Map<String, LegacyModContainer> byId = new LinkedHashMap<>();
        for (LegacyModContainer c : all) byId.put(c.getModId(), c);
        Map<String, Set<String>> deps = new HashMap<>();
        for (LegacyModContainer c : all) {
            Set<String> d = deps.computeIfAbsent(c.getModId(), k -> new HashSet<>());
            d.addAll(c.after);
            // "after:*" means last: after every mod that does not itself say so (two of them keep registration order)
            if (d.remove("*"))
                for (LegacyModContainer o : all) if (o != c && !o.after.contains("*")) d.add(o.getModId());
        }
        for (LegacyModContainer c : all)
            for (String b : c.before) if (byId.containsKey(b)) deps.computeIfAbsent(b, k -> new HashSet<>()).add(c.getModId());
        List<LegacyModContainer> out = new ArrayList<>();
        Set<String> done = new HashSet<>(), visiting = new HashSet<>();
        for (String id : byId.keySet()) visit(id, byId, deps, done, visiting, out);
        return out;
    }

    private static void visit(String id, Map<String, LegacyModContainer> byId, Map<String, Set<String>> deps,
                              Set<String> done, Set<String> visiting, List<LegacyModContainer> out) {
        if (done.contains(id) || !byId.containsKey(id)) return;
        if (!visiting.add(id)) throw new IllegalStateException("legacy mod dependency cycle through " + id);
        for (String d : deps.getOrDefault(id, Set.of())) visit(d, byId, deps, done, visiting, out);
        visiting.remove(id);
        done.add(id);
        out.add(byId.get(id));
    }

    static String describe(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null && c.getCause() != c) c = c.getCause();
        StackTraceElement[] st = c.getStackTrace();
        String where = st.length > 0 ? " @ " + st[0] : "";
        // When the throw site is inside the JDK, also name the first non-JDK frame (the real culprit).
        if (st.length > 0 && isJdk(st[0]))
            for (StackTraceElement e : st) if (!isJdk(e)) { where += " <- " + e; break; }
        return c.getClass().getSimpleName() + ": " + c.getMessage() + where;
    }

    private static boolean isJdk(StackTraceElement e) {
        String c = e.getClassName();
        return c.startsWith("java.") || c.startsWith("jdk.") || c.startsWith("sun.");
    }

    private static List<String> csv(String s) {
        if (s == null || s.isBlank()) return List.of();
        List<String> out = new ArrayList<>();
        for (String p : s.split(",")) if (!p.isBlank()) out.add(p.trim());
        return out;
    }
}
