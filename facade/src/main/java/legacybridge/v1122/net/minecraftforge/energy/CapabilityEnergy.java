package legacybridge.v1122.net.minecraftforge.energy;

/** Forge's energy (FE) capability, registered with the capability manager as Forge did. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CapabilityEnergy {
    /** Forge's storage saves the stored energy as an int. shortcut: reading it back and the default instance need Forge's EnergyStorage, not in the facade yet. */
    public static legacybridge.v1122.net.minecraftforge.common.capabilities.Capability ENERGY = legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityManager.INSTANCE.legacyBridgeBuiltIn(IEnergyStorage.class,
            new legacybridge.v1122.net.minecraftforge.common.capabilities.Capability.IStorage<IEnergyStorage>() {
                public legacybridge.v1122.net.minecraft.nbt.NBTBase writeNBT(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability<IEnergyStorage> c, IEnergyStorage e, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return new legacybridge.v1122.net.minecraft.nbt.NBTTagInt(e.getEnergyStored()); }
                public void readNBT(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability<IEnergyStorage> c, IEnergyStorage e, legacybridge.v1122.net.minecraft.util.EnumFacing side, legacybridge.v1122.net.minecraft.nbt.NBTBase nbt) {}
            }, () -> null);
    protected CapabilityEnergy() {}
}
