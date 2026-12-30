package legacybridge.loader;

import legacybridge.core.scan.LegacyModScanner.ModDeclaration;
import legacybridge.core.scan.LegacyModScanner.ScanResult;
import net.neoforged.bus.api.BusBuilder;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforgespi.language.IModInfo;

/**
 * Container for one legacy mod. Spike stage: construct the legacy @Mod class (which forces the JVM
 * to load, relocate and link it against the facade), let the facade do 1.12.2's post-construction
 * injection, and record the outcome. Later phases (preInit...) are driven by the backend mod.
 */
public final class LegacyModContainer extends ModContainer {
    /** NeoForge ids can't contain "-" (IC2 Classic's ic2-classic-spmod): the file reader swaps it for "_", the legacy mod keeps its own id. */
    private String legacyId() { String id = getModId(); return LegacyJars.BY_MOD_ID.containsKey(id) ? id : id.replace('_', '-'); }

    /** One legacy mod constructs at a time, as in 1.12.2. */
    private static final Object CONSTRUCT_LOCK = new Object();

    // Same settings as FML's own FMLModContainer (mod-bus events are posted per phase).
    private final IEventBus bus = BusBuilder.builder()
            .markerType(net.neoforged.fml.event.IModBusEvent.class)
            .allowPerPhasePost()
            .build();
    private final ModuleLayer layer;
    private Object modInstance;

    LegacyModContainer(IModInfo info, ModuleLayer layer) {
        super(info);
        this.layer = layer;
    }

    @Override public IEventBus getEventBus() { return bus; }

    /** Hand a step outcome to the game-layer evidence trail (legacybridge.backend.LegacyStatus). */
    private void report(ClassLoader gameLoader, String step, String error) {
        try {
            Class.forName("legacybridge.backend.LegacyStatus", true, gameLoader)
                    .getMethod("report", String.class, String.class, String.class).invoke(null, legacyId(), step, error);
        } catch (ReflectiveOperationException e) {
            LegacyModFileReader.LOG.warn("could not record status for {}", legacyId(), e);
        }
    }

    static String rootCause(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null && c.getCause() != c) c = c.getCause();
        String where = c.getStackTrace().length > 0 ? " @ " + c.getStackTrace()[0] : "";
        return c.getClass().getSimpleName() + ": " + c.getMessage() + where;
    }

    public Object modInstance() { return modInstance; }

    @Override
    protected void constructMod() {
        ScanResult scan = LegacyJars.BY_MOD_ID.get(legacyId());
        ModDeclaration decl = scan.mods().stream().filter(m -> m.modId().equals(legacyId())).findFirst().orElseThrow();
        String className = decl.className().replace('/', '.');
        String pkg = className.substring(0, className.lastIndexOf('.'));
        Module module = layer.modules().stream().filter(m -> m.getPackages().contains(pkg)).findFirst()
                .orElseThrow(() -> new IllegalStateException("no game-layer module contains package " + pkg));
        ClassLoader loader = module.getClassLoader();
        try {
            // Backend installed and ALL legacy mods registered before any legacy code runs.
            GameLayer.ensureInitialized(loader);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Legacy Mods Compat game-layer bootstrap failed", e);
        }
        // 1.12.2 constructed mods one at a time; NeoForge's workers run in parallel, and mods that share static state
        // across their modules (BuildCraft's tag manager) then name one module's blocks with another's prefix.
        synchronized (CONSTRUCT_LOCK) {
        try {
            GameLayer.setActive(loader, legacyId());
            Class<?> cls = Class.forName(className, true, loader);
            // a Scala object (class X$) already has its only instance
            modInstance = className.endsWith("$") ? cls.getField("MODULE$").get(null) : cls.getDeclaredConstructor().newInstance();
            GameLayer.setMod(loader, legacyId(), modInstance);
            LegacyModFileReader.LOG.info("constructed legacy mod {} -> {} (classes relocated so far: {})",
                    legacyId(), modInstance.getClass().getName(), LegacyClassProcessor.COUNT.get());
            report(loader, "construct", null);
        } catch (Throwable t) {
            // Spike (KNOWN_ISSUES K11): report rather than crash the game, so all mods get a result in one run.
            LegacyModFileReader.LOG.error("failed to construct legacy mod {} ({})", legacyId(), className, t);
            report(loader, "construct", rootCause(t));
            try { GameLayer.markFailed(loader, legacyId(), "construct"); } catch (ReflectiveOperationException ignored) {}
        } finally {
            try { GameLayer.setActive(loader, null); } catch (ReflectiveOperationException ignored) {}
        }
        }
    }
}
