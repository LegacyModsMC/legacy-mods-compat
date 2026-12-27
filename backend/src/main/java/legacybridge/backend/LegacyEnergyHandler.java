package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.energy.CapabilityEnergy;
import legacybridge.v1122.net.minecraftforge.energy.IEnergyStorage;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * A 1.12.2 tile entity's Forge Energy (Forge's IEnergyStorage capability: Energy Converters' FE blocks, any RF/FE mod)
 * as the modern energy capability, so modern cables and machines connect to legacy FE blocks. As in LegacyItemHandler,
 * inside a transaction the legacy storage is only asked (simulated, counting what's already pending) and the real
 * receive/extract happens when the outermost transaction commits.
 */
final class LegacyEnergyHandler extends SnapshotJournal<long[]> implements EnergyHandler {
    private final IEnergyStorage legacy;
    private long inserted, extracted; // pending in the open transactions

    LegacyEnergyHandler(IEnergyStorage legacy) { this.legacy = legacy; }

    static void register(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.Energy.BLOCK, LegacyBridgeBlockEntity.TYPE, (be, side) -> {
            if (!(be.legacy() instanceof legacybridge.v1122.net.minecraft.tileentity.TileEntity te)) return null;
            var face = side == null ? null : legacybridge.v1122.net.minecraft.util.EnumFacing.values()[side.ordinal()];
            try {
                if (!te.hasCapability(CapabilityEnergy.ENERGY, face)) return null;
                return te.getCapability(CapabilityEnergy.ENERGY, face) instanceof IEnergyStorage s ? new LegacyEnergyHandler(s) : null;
            } catch (RuntimeException | LinkageError ex) {
                return null;
            }
        });
    }

    @Override public long getAmountAsLong() { return Math.max(0, legacy.getEnergyStored() + inserted - extracted); }
    @Override public long getCapacityAsLong() { return Math.max(0, legacy.getMaxEnergyStored()); }

    @Override public int insert(int amount, TransactionContext tx) {
        if (amount <= 0 || !legacy.canReceive()) return 0;
        int already = (int) Math.min(Integer.MAX_VALUE - (long) amount, inserted);
        int n = Math.max(0, Math.min(amount, legacy.receiveEnergy(already + amount, true) - already));
        if (n > 0) { updateSnapshots(tx); inserted += n; }
        return n;
    }

    @Override public int extract(int amount, TransactionContext tx) {
        if (amount <= 0 || !legacy.canExtract()) return 0;
        int already = (int) Math.min(Integer.MAX_VALUE - (long) amount, extracted);
        int n = Math.max(0, Math.min(amount, legacy.extractEnergy(already + amount, true) - already));
        if (n > 0) { updateSnapshots(tx); extracted += n; }
        return n;
    }

    @Override protected long[] createSnapshot() { return new long[] {inserted, extracted}; }
    @Override protected void revertToSnapshot(long[] s) { inserted = s[0]; extracted = s[1]; }

    /** The outermost transaction committed: now really receive and extract. */
    @Override protected void onRootCommit(long[] originalState) {
        long in = inserted, out = extracted;
        inserted = extracted = 0;
        if (in > 0) legacy.receiveEnergy((int) in, false);
        if (out > 0) legacy.extractEnergy((int) out, false);
    }
}
