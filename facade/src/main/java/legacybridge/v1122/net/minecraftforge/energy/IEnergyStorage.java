package legacybridge.v1122.net.minecraftforge.energy;

import legacybridge.facade.Stub;

public interface IEnergyStorage {
    default int receiveEnergy(int p0, boolean p1) {
        Stub.hit("IEnergyStorage.receiveEnergy(IZ)I");
        return 0;
    }
    default int extractEnergy(int p0, boolean p1) {
        Stub.hit("IEnergyStorage.extractEnergy(IZ)I");
        return 0;
    }
    default int getEnergyStored() {
        Stub.hit("IEnergyStorage.getEnergyStored()I");
        return 0;
    }
    default int getMaxEnergyStored() {
        Stub.hit("IEnergyStorage.getMaxEnergyStored()I");
        return 0;
    }
    default boolean canExtract() {
        Stub.hit("IEnergyStorage.canExtract()Z");
        return false;
    }
    default boolean canReceive() {
        Stub.hit("IEnergyStorage.canReceive()Z");
        return false;
    }
}
