// Started as a GENERATED STUB (tools/stubgen); now records the mods' entity renderers (D20 note "mod entities").
package legacybridge.v1122.net.minecraftforge.fml.client.registry;

/** Forge 1.12.2's entity renderer registry: a factory per entity class, asked once for its Render. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderingRegistry {
    private static final java.util.Map<Class<?>, IRenderFactory> FACTORIES = new java.util.LinkedHashMap<>();
    private static final java.util.Map<Class<?>, Object> RENDERS = new java.util.HashMap<>(); // a Render, or a failure marker

    public static synchronized void registerEntityRenderingHandler(java.lang.Class type, IRenderFactory factory) { FACTORIES.put(type, factory); }
    /** 1.12.2's older form: a ready Render */
    public static void registerEntityRenderingHandler(java.lang.Class type, legacybridge.v1122.net.minecraft.client.renderer.entity.Render render) { registerEntityRenderingHandler(type, m -> render); }

    /** The Render for an entity's class (its own registration, else its nearest superclass's), made on first use as RenderManager did; null if none. */
    public static synchronized legacybridge.v1122.net.minecraft.client.renderer.entity.Render legacyBridgeRender(Class<?> type) {
        for (Class<?> c = type; c != null; c = c.getSuperclass()) {
            IRenderFactory f = FACTORIES.get(c);
            if (f == null) continue;
            Object r = RENDERS.computeIfAbsent(c, k -> {
                try { return f.createRenderFor(legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager.LEGACY_BRIDGE); }
                catch (RuntimeException | LinkageError e) {
                    org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("legacy entity renderer for {} failed to build", k.getName(), e);
                    return Boolean.FALSE;
                }
            });
            return r instanceof legacybridge.v1122.net.minecraft.client.renderer.entity.Render rr ? rr : null;
        }
        return null;
    }
    protected RenderingRegistry() {}
}
