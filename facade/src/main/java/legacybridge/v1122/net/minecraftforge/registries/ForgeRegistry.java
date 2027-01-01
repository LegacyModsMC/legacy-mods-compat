package legacybridge.v1122.net.minecraftforge.registries;

import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

public class ForgeRegistry implements IForgeRegistryInternal, IForgeRegistryModifiable {
    public void register(IForgeRegistryEntry p0) {
        Stub.hit("ForgeRegistry.register(Lnet/minecraftforge/registries/IForgeRegistryEntry;)V");
    }
    public java.util.Iterator iterator() {
        Stub.hit("ForgeRegistry.iterator()Ljava/util/Iterator;");
        return null;
    }
    public Class getRegistrySuperType() {
        Stub.hit("ForgeRegistry.getRegistrySuperType()Ljava/lang/Class;");
        return null;
    }
    public void registerAll(IForgeRegistryEntry[] p0) {
        Stub.hit("ForgeRegistry.registerAll([Lnet/minecraftforge/registries/IForgeRegistryEntry;)V");
    }
    public boolean containsKey(ResourceLocation p0) {
        Stub.hit("ForgeRegistry.containsKey(Lnet/minecraft/util/ResourceLocation;)Z");
        return false;
    }
    public boolean containsValue(IForgeRegistryEntry p0) {
        Stub.hit("ForgeRegistry.containsValue(Lnet/minecraftforge/registries/IForgeRegistryEntry;)Z");
        return false;
    }
    public IForgeRegistryEntry getValue(ResourceLocation p0) {
        Stub.hit("ForgeRegistry.getValue(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraftforge/registries/IForgeRegistryEntry;");
        return null;
    }
    public ResourceLocation getKey(IForgeRegistryEntry p0) {
        Stub.hit("ForgeRegistry.getKey(Lnet/minecraftforge/registries/IForgeRegistryEntry;)Lnet/minecraft/util/ResourceLocation;");
        return null;
    }
    public java.util.Set getKeys() {
        Stub.hit("ForgeRegistry.getKeys()Ljava/util/Set;");
        return null;
    }
    public java.util.List getValues() {
        Stub.hit("ForgeRegistry.getValues()Ljava/util/List;");
        return null;
    }
    public java.util.Collection getValuesCollection() {
        Stub.hit("ForgeRegistry.getValuesCollection()Ljava/util/Collection;");
        return null;
    }
    public java.util.Set getEntries() {
        Stub.hit("ForgeRegistry.getEntries()Ljava/util/Set;");
        return null;
    }
    public Object getSlaveMap(ResourceLocation p0, Class p1) {
        Stub.hit("ForgeRegistry.getSlaveMap(Lnet/minecraft/util/ResourceLocation;Ljava/lang/Class;)Ljava/lang/Object;");
        return null;
    }
    public void setSlaveMap(ResourceLocation p0, Object p1) {
        Stub.hit("ForgeRegistry.setSlaveMap(Lnet/minecraft/util/ResourceLocation;Ljava/lang/Object;)V");
    }
    public IForgeRegistryEntry getValue(int p0) {
        Stub.hit("ForgeRegistry.getValue(I)Lnet/minecraftforge/registries/IForgeRegistryEntry;");
        return null;
    }
    public ForgeRegistry copy(RegistryManager p0) {
        Stub.hit("ForgeRegistry.copy(Lnet/minecraftforge/registries/RegistryManager;)Lnet/minecraftforge/registries/ForgeRegistry;");
        return this;
    }
    public void clear() {
        Stub.hit("ForgeRegistry.clear()V");
    }
    public IForgeRegistryEntry remove(ResourceLocation p0) {
        Stub.hit("ForgeRegistry.remove(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraftforge/registries/IForgeRegistryEntry;");
        return null;
    }
    public boolean isLocked() {
        Stub.hit("ForgeRegistry.isLocked()Z");
        return false;
    }
    public java.util.Map getOverrideOwners() {
        return java.util.Collections.emptyMap(); // who replaced another's entry: nobody here (a mod asks for the name of an item's mod)
    }
    protected ForgeRegistry() {}

    public static class Snapshot {
        protected Snapshot() {}
    }
}
