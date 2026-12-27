// Started as a GENERATED STUB (tools/stubgen); hand-implemented: a mod's own registry (The Aether's accessories, moa types...).
package legacybridge.v1122.net.minecraftforge.registries;

import legacybridge.facade.registry.LegacyRegistry;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RegistryBuilder<T> {
    private legacybridge.v1122.net.minecraft.util.ResourceLocation name;
    private Class type;

    public RegistryBuilder() {}
    public RegistryBuilder setName(legacybridge.v1122.net.minecraft.util.ResourceLocation name) { this.name = name; return this; }
    public RegistryBuilder setType(java.lang.Class type) { this.type = type; return this; }
    /** shortcut: ids are not capped or synced; mod registries here are data only (no ids in saves or packets). */
    public RegistryBuilder setIDRange(int min, int max) { return this; }
    public IForgeRegistry create() {
        if (name == null || type == null) throw new IllegalStateException("RegistryBuilder needs a name and a type");
        var reg = new LegacyRegistry<>(name.toString(), type);
        ForgeRegistries.MOD_REGISTRIES.add(reg);
        return reg;
    }
}
