package legacybridge.v1122.net.minecraftforge.common.capabilities;

import legacybridge.v1122.net.minecraft.nbt.NBTBase;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

/** Forge 1.12.2's CapabilityDispatcher: the providers mods attached (AttachCapabilitiesEvent), asked in order; the serializable ones save under their key. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public final class CapabilityDispatcher implements ICapabilityProvider {
    private final java.util.LinkedHashMap<ResourceLocation, ICapabilityProvider> caps;

    public CapabilityDispatcher(java.util.Map<ResourceLocation, ICapabilityProvider> caps) { this.caps = new java.util.LinkedHashMap<>(caps); }

    public boolean isEmpty() { return caps.isEmpty(); }

    @Override public boolean hasCapability(Capability cap, EnumFacing side) { return getCapability(cap, side) != null; }
    @Override public Object getCapability(Capability cap, EnumFacing side) {
        for (ICapabilityProvider p : caps.values()) { Object o = p.getCapability(cap, side); if (o != null) return o; }
        return null;
    }

    /** {key: data} for every provider that is INBTSerializable, as Forge (the Aether's is not an ICapabilitySerializable); empty when there are none. */
    public NBTTagCompound serializeNBT() {
        NBTTagCompound out = new NBTTagCompound();
        caps.forEach((k, p) -> { if (p instanceof legacybridge.v1122.net.minecraftforge.common.util.INBTSerializable s) { NBTBase n = s.serializeNBT(); if (n != null) out.func_74782_a(k.toString(), n); } });
        return out;
    }
    public void deserializeNBT(NBTTagCompound nbt) {
        caps.forEach((k, p) -> { if (p instanceof legacybridge.v1122.net.minecraftforge.common.util.INBTSerializable s && nbt.func_74764_b(k.toString())) s.deserializeNBT(nbt.func_74781_a(k.toString())); });
    }
}
