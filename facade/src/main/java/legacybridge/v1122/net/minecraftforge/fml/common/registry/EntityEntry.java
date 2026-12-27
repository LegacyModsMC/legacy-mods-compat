// Hand-written to Forge 1.12.2: the entities registry's entry type. Mods mostly name it in
// RegistryEvent.Register<EntityEntry> and register through EntityRegistry.registerModEntity.
package legacybridge.v1122.net.minecraftforge.fml.common.registry;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityEntry extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl {
    private final Class cls;
    private final String name;

    public EntityEntry(Class cls, String name) {
        this.cls = cls;
        this.name = name;
    }

    public Class getEntityClass() { return cls; }
    public String getName() { return name; }
    private legacybridge.v1122.net.minecraft.entity.EntityList.EntityEggInfo egg;
    public legacybridge.v1122.net.minecraft.entity.EntityList.EntityEggInfo getEgg() {
        return egg;
    }
    public void setEgg(legacybridge.v1122.net.minecraft.entity.EntityList.EntityEggInfo p0) {
        egg = p0;
    }
}
