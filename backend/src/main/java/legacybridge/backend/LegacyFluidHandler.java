package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.List;

/**
 * A 1.12.2 tile entity's fluid handler (Forge's IFluidHandler capability) as the modern fluid capability (D20 fluid
 * bridge), so modern pipes, tanks and mods reach IC2's tanks. Legacy handlers act at once (fill/drain with doFill), the
 * modern ones in transactions: inside a transaction the legacy handler is only asked (simulated, counting what's already
 * pending), and the real fills and drains happen when the outermost transaction commits.
 * shortcut: the whole handler is one slot for inserting and extracting (index 0); legacy handlers choose their own tank.
 */
final class LegacyFluidHandler extends SnapshotJournal<Integer> implements ResourceHandler<FluidResource> {
    private final IFluidHandler legacy;
    private record Op(boolean fill, FluidResource resource, int amount) {}
    private final List<Op> pending = new ArrayList<>();

    LegacyFluidHandler(IFluidHandler legacy) { this.legacy = legacy; }

    static void register(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.Fluid.BLOCK, LegacyBridgeBlockEntity.TYPE, (be, side) -> {
            if (!(be.legacy() instanceof legacybridge.v1122.net.minecraft.tileentity.TileEntity te)) return null;
            var face = side == null ? null : legacybridge.v1122.net.minecraft.util.EnumFacing.values()[side.ordinal()];
            try {
                if (!te.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, face)) return null;
                Object h = te.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, face);
                return h instanceof IFluidHandler f ? new LegacyFluidHandler(f) : null;
            } catch (RuntimeException | LinkageError ex) {
                return null;
            }
        });
    }

    private legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties[] tanks() {
        var t = legacy.getTankProperties();
        return t == null ? new legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties[0] : t;
    }

    @Override public int size() { return Math.max(1, tanks().length); }

    @Override public FluidResource getResource(int index) {
        var t = tanks();
        return index < t.length ? LegacyFluids.resource(t[index].getContents()) : FluidResource.EMPTY;
    }

    @Override public long getAmountAsLong(int index) {
        var t = tanks();
        var c = index < t.length ? t[index].getContents() : null;
        return c == null || LegacyFluids.resource(c).isEmpty() ? 0 : c.amount;
    }

    @Override public long getCapacityAsLong(int index, FluidResource resource) {
        var t = tanks();
        return index < t.length ? t[index].getCapacity() : 0;
    }

    @Override public boolean isValid(int index, FluidResource resource) { return LegacyFluids.legacyStack(resource, 1) != null; }

    private int pending(boolean fill, FluidResource r) {
        int n = 0;
        for (Op o : pending) if (o.fill == fill && o.resource.equals(r)) n += o.amount;
        return n;
    }

    @Override public int insert(int index, FluidResource resource, int amount, TransactionContext tx) {
        if (index != 0 || amount <= 0) return 0;
        int already = pending(true, resource);
        var stack = LegacyFluids.legacyStack(resource, already + amount);
        if (stack == null) return 0;
        int accepted = Math.max(0, Math.min(amount, legacy.fill(stack, false) - already));
        if (accepted > 0) { updateSnapshots(tx); pending.add(new Op(true, resource, accepted)); }
        return accepted;
    }

    @Override public int extract(int index, FluidResource resource, int amount, TransactionContext tx) {
        if (index != 0 || amount <= 0) return 0;
        int already = pending(false, resource);
        var stack = LegacyFluids.legacyStack(resource, already + amount);
        if (stack == null) return 0;
        var drained = legacy.drain(stack, false);
        int got = Math.max(0, Math.min(amount, (drained == null ? 0 : drained.amount) - already));
        if (got > 0) { updateSnapshots(tx); pending.add(new Op(false, resource, got)); }
        return got;
    }

    @Override protected Integer createSnapshot() { return pending.size(); }
    @Override protected void revertToSnapshot(Integer size) { while (pending.size() > size) pending.removeLast(); }

    /** The outermost transaction committed: now really fill and drain. */
    @Override protected void onRootCommit(Integer originalState) {
        var ops = List.copyOf(pending);
        pending.clear();
        for (Op o : ops) {
            var stack = LegacyFluids.legacyStack(o.resource, o.amount);
            if (stack == null) continue;
            if (o.fill) legacy.fill(stack, true); else legacy.drain(stack, true);
        }
    }
}
