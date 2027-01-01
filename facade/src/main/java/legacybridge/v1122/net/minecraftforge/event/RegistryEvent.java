// Started as a GENERATED STUB (tools/stubgen); hand-implemented. Type parameters restored by hand
// (handlers declare Register<Block> etc., and reflection rejects type arguments on a non-generic class).
package legacybridge.v1122.net.minecraftforge.event;

import com.google.common.collect.ImmutableList;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry;

public class RegistryEvent<T> extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.GenericEvent<T> implements legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.IContextSetter {
    protected RegistryEvent(Class<T> type) { super(type); }
    protected RegistryEvent() {}

    /** Fired once per registry after preInit; listeners filter on the registry's type (Register&lt;Block&gt;). */
    public static class Register<T> extends RegistryEvent<T> {
        private final ResourceLocation name;
        private final IForgeRegistry registry;

        public Register(ResourceLocation name, IForgeRegistry registry) {
            super(registry.getRegistrySuperType());
            this.name = name;
            this.registry = registry;
        }

        public IForgeRegistry getRegistry() { return registry; }
        public ResourceLocation getName() { return name; }
        protected Register() { name = null; registry = null; }
    }
    /** Forge's missing-ids event (MissingMappings&lt;Item&gt;). shortcut: never fired, today's game handles ids missing from a world; fire it if a mod's remapping matters. */
    public static class MissingMappings<T extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry> extends RegistryEvent<T> {
        public ImmutableList<Mapping<T>> getAllMappings() { return ImmutableList.of(); }
        public ImmutableList<Mapping<T>> getMappings() { return ImmutableList.of(); }
        protected MissingMappings() {}

        public static class Mapping<T extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry> {
            public ResourceLocation key;
            public void remap(T target) {}
            public void ignore() {}
            public void warn() {}
            public void fail() {}
            protected Mapping() {}
        }
    }
    /** Fired once, before the Register events: mods make their own registries here with RegistryBuilder. */
    public static class NewRegistry extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
        public NewRegistry() {}
    }
}
