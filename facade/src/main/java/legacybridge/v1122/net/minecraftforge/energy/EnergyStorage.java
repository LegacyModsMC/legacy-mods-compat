package legacybridge.v1122.net.minecraftforge.energy;

/** Forge's plain energy buffer: a capacity and a limit per receive and per extract. */
public class EnergyStorage implements IEnergyStorage {
    protected int energy, capacity, maxReceive, maxExtract;
    public EnergyStorage(int capacity) { this(capacity, capacity, capacity, 0); }
    public EnergyStorage(int capacity, int maxTransfer) { this(capacity, maxTransfer, maxTransfer, 0); }
    public EnergyStorage(int capacity, int maxReceive, int maxExtract) { this(capacity, maxReceive, maxExtract, 0); }
    public EnergyStorage(int capacity, int maxReceive, int maxExtract, int energy) {
        this.capacity = capacity; this.maxReceive = maxReceive; this.maxExtract = maxExtract;
        this.energy = Math.max(0, Math.min(capacity, energy));
    }
    @Override public int receiveEnergy(int max, boolean simulate) {
        if (!canReceive()) return 0;
        int n = Math.min(capacity - energy, Math.min(maxReceive, max));
        if (!simulate) energy += n;
        return n;
    }
    @Override public int extractEnergy(int max, boolean simulate) {
        if (!canExtract()) return 0;
        int n = Math.min(energy, Math.min(maxExtract, max));
        if (!simulate) energy -= n;
        return n;
    }
    @Override public int getEnergyStored() { return energy; }
    @Override public int getMaxEnergyStored() { return capacity; }
    @Override public boolean canExtract() { return maxExtract > 0; }
    @Override public boolean canReceive() { return maxReceive > 0; }
}
