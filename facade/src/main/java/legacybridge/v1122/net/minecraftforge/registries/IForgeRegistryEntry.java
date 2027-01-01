// Started as a GENERATED STUB (tools/stubgen); Impl hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.registries;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

public interface IForgeRegistryEntry<T> {
    default Object setRegistryName(ResourceLocation p0) {
        Stub.hit("IForgeRegistryEntry.setRegistryName(Lnet/minecraft/util/ResourceLocation;)Ljava/lang/Object;");
        return null;
    }
    default ResourceLocation getRegistryName() {
        Stub.hit("IForgeRegistryEntry.getRegistryName()Lnet/minecraft/util/ResourceLocation;");
        return null;
    }
    default Class getRegistryType() {
        Stub.hit("IForgeRegistryEntry.getRegistryType()Ljava/lang/Class;");
        return null;
    }

    /** Base of Block, Item, Potion...: holds the registry name, set once, prefixed like 1.12.2. */
    public static class Impl<T> implements IForgeRegistryEntry {
        /** The registry's base class: the one that extends Impl itself (Block, Item, a mod's own). */
        @Override public Class getRegistryType() {
            Class<?> c = getClass();
            while (c.getSuperclass() != Impl.class) c = c.getSuperclass();
            return c;
        }
        private ResourceLocation registryName;

        public IForgeRegistryEntry setRegistryName(String p0) {
            if (getRegistryName() != null)
                throw new IllegalStateException("Attempted to set registry name with existing registry name! New: " + p0 + " Old: " + getRegistryName());
            this.registryName = legacybridge.facade.registry.LegacyRegistry.checkPrefix(p0);
            return this;
        }
        public IForgeRegistryEntry setRegistryName(ResourceLocation p0) {
            return setRegistryName(p0.toString());
        }
        public IForgeRegistryEntry setRegistryName(String modId, String name) {
            return setRegistryName(modId + ":" + name);
        }
        public ResourceLocation getRegistryName() { return registryName; }
        /** Forge's handle on the entry (a block or item): `get()` is the entry itself */
        public final IRegistryDelegate delegate = new IRegistryDelegate() {
            public Object get() { return Impl.this; }
            public ResourceLocation name() { return getRegistryName(); }
        };
        protected Impl() {}
    }
}
