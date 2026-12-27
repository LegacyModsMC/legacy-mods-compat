// Started as a GENERATED STUB (tools/stubgen); hand-implemented. Type parameters restored by hand
// (handlers declare Register<Block> etc., and reflection rejects type arguments on a non-generic class).
package legacybridge.v1122.net.minecraftforge.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RegistryEvent<T> extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.GenericEvent<T> implements legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.IContextSetter {
    protected RegistryEvent(java.lang.Class<T> type) { super(type); }
    protected RegistryEvent() {}

    /** Fired once per registry after preInit; listeners filter on the registry's type (Register&lt;Block&gt;). */
    public static class Register<T> extends legacybridge.v1122.net.minecraftforge.event.RegistryEvent<T> {
        private final legacybridge.v1122.net.minecraft.util.ResourceLocation name;
        private final legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry registry;

        public Register(legacybridge.v1122.net.minecraft.util.ResourceLocation name, legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry registry) {
            super(registry.getRegistrySuperType());
            this.name = name;
            this.registry = registry;
        }

        public legacybridge.v1122.net.minecraftforge.registries.IForgeRegistry getRegistry() { return registry; }
        public legacybridge.v1122.net.minecraft.util.ResourceLocation getName() { return name; }
        protected Register() { name = null; registry = null; }
    }
    // ---- added by tools/stubgen --merge
    /** Forge's missing-ids event (MissingMappings&lt;Item&gt;). shortcut: never fired, today's game handles ids missing from a world; fire it if a mod's remapping matters. */
    public static class MissingMappings<T extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry> extends legacybridge.v1122.net.minecraftforge.event.RegistryEvent<T> {
        public com.google.common.collect.ImmutableList<Mapping<T>> getAllMappings() { return com.google.common.collect.ImmutableList.of(); }
        public com.google.common.collect.ImmutableList<Mapping<T>> getMappings() { return com.google.common.collect.ImmutableList.of(); }
        protected MissingMappings() {}

        public static class Mapping<T extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry> {
            public legacybridge.v1122.net.minecraft.util.ResourceLocation key;
            public void remap(T target) {}
            public void ignore() {}
            public void warn() {}
            public void fail() {}
            protected Mapping() {}
        }
    }
    // ---- added by tools/stubgen --merge
    /** Fired once, before the Register events: mods make their own registries here with RegistryBuilder. */
    public static class NewRegistry extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
        public NewRegistry() {}
    }
}
