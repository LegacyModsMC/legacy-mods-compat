// Started as a GENERATED STUB (tools/stubgen); Impl hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.registries;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IForgeRegistryEntry<T> {
    default java.lang.Object setRegistryName(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        legacybridge.facade.Stub.hit("IForgeRegistryEntry.setRegistryName(Lnet/minecraft/util/ResourceLocation;)Ljava/lang/Object;");
        return null;
    }
    default legacybridge.v1122.net.minecraft.util.ResourceLocation getRegistryName() {
        legacybridge.facade.Stub.hit("IForgeRegistryEntry.getRegistryName()Lnet/minecraft/util/ResourceLocation;");
        return null;
    }
    default java.lang.Class getRegistryType() {
        legacybridge.facade.Stub.hit("IForgeRegistryEntry.getRegistryType()Ljava/lang/Class;");
        return null;
    }

    /** Base of Block, Item, Potion...: holds the registry name, set once, prefixed like 1.12.2. */
    public static class Impl<T> implements legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry {
        /** The registry's base class: the one that extends Impl itself (Block, Item, a mod's own). */
        @Override public java.lang.Class getRegistryType() {
            Class<?> c = getClass();
            while (c.getSuperclass() != Impl.class) c = c.getSuperclass();
            return c;
        }
        private legacybridge.v1122.net.minecraft.util.ResourceLocation registryName;

        public legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry setRegistryName(java.lang.String p0) {
            if (getRegistryName() != null)
                throw new IllegalStateException("Attempted to set registry name with existing registry name! New: " + p0 + " Old: " + getRegistryName());
            this.registryName = legacybridge.facade.registry.LegacyRegistry.checkPrefix(p0);
            return this;
        }
        public legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry setRegistryName(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
            return setRegistryName(p0.toString());
        }
        public legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry setRegistryName(java.lang.String modId, java.lang.String name) {
            return setRegistryName(modId + ":" + name);
        }
        public legacybridge.v1122.net.minecraft.util.ResourceLocation getRegistryName() { return registryName; }
        /** Forge's handle on the entry (a block or item): `get()` is the entry itself */
        public final legacybridge.v1122.net.minecraftforge.registries.IRegistryDelegate delegate = new legacybridge.v1122.net.minecraftforge.registries.IRegistryDelegate() {
            public Object get() { return Impl.this; }
            public legacybridge.v1122.net.minecraft.util.ResourceLocation name() { return getRegistryName(); }
        };
        protected Impl() {}
    }
}
