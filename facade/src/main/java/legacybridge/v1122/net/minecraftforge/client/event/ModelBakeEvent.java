// Started as a GENERATED STUB (tools/stubgen); Forge 1.12.2's ModelBakeEvent: mods put their baked models in the registry (D20).
package legacybridge.v1122.net.minecraftforge.client.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelBakeEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final legacybridge.v1122.net.minecraft.util.registry.IRegistry registry;
    public ModelBakeEvent(legacybridge.v1122.net.minecraft.util.registry.IRegistry registry) { this.registry = registry; }
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager getModelManager() { return legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager.LEGACY_BRIDGE; }
    public legacybridge.v1122.net.minecraft.util.registry.IRegistry getModelRegistry() { return registry; }
    protected ModelBakeEvent() { registry = null; }
}
