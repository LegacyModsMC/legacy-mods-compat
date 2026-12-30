package legacybridge.facade.lifecycle;

import legacybridge.v1122.net.minecraftforge.fml.common.ModContainer;
import legacybridge.v1122.net.minecraftforge.fml.common.ModMetadata;

import java.io.File;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CopyOnWriteArraySet;

/** Facade-side record of one loaded 1.12.2 mod, presented to legacy code as FML's ModContainer. */
// Extends FMLModContainer because some mods cast to it (Mantle's Pulsar: Loader.instance().activeModContainer()).
public final class LegacyModContainer extends legacybridge.v1122.net.minecraftforge.fml.common.FMLModContainer implements ModContainer {
    /** {@code @SidedProxy} field found by the scanner (legacy, un-relocated mod class names). */
    public record Proxy(String ownerClass, String field, String clientSide, String serverSide) {}
    /** {@code @Mod.EventBusSubscriber} class; empty sides = both. */
    public record Subscriber(String className, Set<String> sides) {}

    private final String modId, name, version;
    private final File source;
    private final ModMetadata metadata = new ModMetadata();
    /** Mod ids this mod must run after (from its 1.12.2 dependency string). */
    final Set<String> after = new CopyOnWriteArraySet<>();
    /** Mod ids that must run after this mod ("before:" dependencies). */
    final Set<String> before = new CopyOnWriteArraySet<>();
    final List<Proxy> proxies = new CopyOnWriteArrayList<>();
    final List<Subscriber> subscribers = new CopyOnWriteArrayList<>();
    record CapInject(String ownerClass, String member, boolean method) {}
    final List<CapInject> capabilityInjects = new CopyOnWriteArrayList<>();
    /** Class-level annotation descriptor (legacy name) -> classes in this mod's jar carrying it (FML's ASMDataTable). */
    final java.util.Map<String, List<String>> annotated = new java.util.concurrent.ConcurrentHashMap<>();
    /** Every annotation in the jar by descriptor, with its values. */
    final java.util.Map<String, List<LegacyLifecycle.AnnotationUse>> annotationTable = new java.util.concurrent.ConcurrentHashMap<>();
    private volatile Object mod;
    /** FML's per-mod Guava bus, found by reflection under this name (Pulsar subscribes its lifecycle handlers to it). */
    private final com.google.common.eventbus.EventBus eventBus = new com.google.common.eventbus.EventBus((e, ctx) -> busFailure = e);
    private volatile Throwable busFailure;

    com.google.common.eventbus.EventBus bus() { return eventBus; }

    /** Post a lifecycle event to this mod's bus, after its @Mod.EventHandler methods, as FML did; a subscriber's throw fails the step. */
    public void postToBus(Object event) throws Throwable {
        busFailure = null;
        eventBus.post(event);
        if (busFailure != null) throw busFailure;
    }
    /** First step that failed, or null. Later steps are skipped (1.12.2 stopped the game instead; K11). */
    volatile String failedStep;

    public LegacyModContainer(String modId, String name, String version, File source) {
        this.modId = modId; this.name = name; this.version = version; this.source = source;
        metadata.modId = modId; metadata.name = name; metadata.version = version;
    }

    @Override public String getModId() { return modId; }
    /** The user's ORIGINAL jar (IC2 reads its built-in profiles from it). */
    @Override public File getSource() { return source; }
    public ModMetadata getMetadata() { return metadata; }
    public String name() { return name; }
    @Override public String getName() { return name; }
    public String version() { return version; }
    @Override public String getVersion() { return version; }
    public Object mod() { return mod; }
    @Override public Object getMod() { return mod; }
    /** True once a loading step of this mod has failed (or it was never constructed). */
    public boolean hasFailed() { return failedStep != null; }
    public void setMod(Object mod) { this.mod = mod; }
    @Override public String toString() { return "LegacyModContainer[" + modId + "]"; }
}
