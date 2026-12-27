package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.items.CapabilityItemHandler;
import legacybridge.v1122.net.minecraftforge.items.IItemHandler;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.List;

/**
 * A 1.12.2 tile entity's item handler (Forge's IItemHandler capability, IC2 hands out an InvWrapper) as the modern item
 * capability, so vanilla hoppers and modern pipes put items into legacy machines and take them out. As in
 * LegacyFluidHandler, inside a transaction the legacy handler is only asked (simulated, counting what's already pending
 * for that slot) and the real inserts and extracts happen when the outermost transaction commits.
 * A tile without the capability but with a 1.12.2 inventory gets Forge's wrapper around it.
 */
final class LegacyItemHandler extends SnapshotJournal<Integer> implements ResourceHandler<ItemResource> {
    private final IItemHandler legacy;
    private record Op(boolean insert, int slot, ItemResource resource, int amount) {}
    private final List<Op> pending = new ArrayList<>();

    LegacyItemHandler(IItemHandler legacy) { this.legacy = legacy; }

    static void register(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.Item.BLOCK, LegacyBridgeBlockEntity.TYPE, (be, side) -> {
            if (!(be.legacy() instanceof legacybridge.v1122.net.minecraft.tileentity.TileEntity te)) return null;
            var face = side == null ? null : legacybridge.v1122.net.minecraft.util.EnumFacing.values()[side.ordinal()];
            try {
                // a bare inventory without the capability: 1.12.2's hoppers reached it through ISidedInventory/IInventory (the Aether's altar)
                if (!te.hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, face))
                    return face != null && te instanceof legacybridge.v1122.net.minecraft.inventory.ISidedInventory s ? new LegacyItemHandler(new legacybridge.v1122.net.minecraftforge.items.wrapper.SidedInvWrapper(s, face))
                            : te instanceof legacybridge.v1122.net.minecraft.inventory.IInventory inv ? new LegacyItemHandler(new legacybridge.v1122.net.minecraftforge.items.wrapper.InvWrapper(inv)) : null;
                Object h = te.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, face);
                return h instanceof IItemHandler i ? new LegacyItemHandler(i) : null;
            } catch (RuntimeException | LinkageError ex) {
                return null;
            }
        });
    }

    private legacybridge.v1122.net.minecraft.item.ItemStack stack(int slot) {
        var s = slot >= 0 && slot < legacy.getSlots() ? legacy.getStackInSlot(slot) : null;
        return s == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : s;
    }

    @Override public int size() { return legacy.getSlots(); }

    @Override public ItemResource getResource(int slot) {
        var s = stack(slot);
        return s.func_190926_b() ? ItemResource.EMPTY : ItemResource.of(LegacyStacks.toModern(s));
    }

    @Override public long getAmountAsLong(int slot) { var s = stack(slot); return s.func_190926_b() ? 0 : s.func_190916_E(); }

    @Override public long getCapacityAsLong(int slot, ItemResource resource) { return slot >= 0 && slot < legacy.getSlots() ? legacy.getSlotLimit(slot) : 0; }

    @Override public boolean isValid(int slot, ItemResource resource) {
        var l = legacyStack(resource, 1);
        return l != null && slot >= 0 && slot < legacy.getSlots() && legacy.insertItem(slot, l, true).func_190916_E() < 1;
    }

    private static legacybridge.v1122.net.minecraft.item.ItemStack legacyStack(ItemResource r, int count) {
        if (r.isEmpty() || count <= 0) return null;
        var l = LegacyStacks.toLegacy(r.toStack(count));
        return l == null || l.func_190926_b() ? null : l;
    }

    private int pending(boolean insert, int slot) {
        int n = 0;
        for (Op o : pending) if (o.insert == insert && o.slot == slot) n += o.amount;
        return n;
    }

    @Override public int insert(int slot, ItemResource resource, int amount, TransactionContext tx) {
        if (amount <= 0 || slot < 0 || slot >= legacy.getSlots()) return 0;
        int already = pending(true, slot);
        var l = legacyStack(resource, already + amount);
        if (l == null) return 0;
        int left = legacy.insertItem(slot, l, true).func_190916_E();
        int accepted = Math.max(0, Math.min(amount, already + amount - left - already));
        if (accepted > 0) { updateSnapshots(tx); pending.add(new Op(true, slot, resource, accepted)); }
        return accepted;
    }

    @Override public int extract(int slot, ItemResource resource, int amount, TransactionContext tx) {
        if (amount <= 0 || slot < 0 || slot >= legacy.getSlots() || !resource.equals(getResource(slot))) return 0;
        int already = pending(false, slot);
        var got = legacy.extractItem(slot, already + amount, true);
        int n = Math.max(0, Math.min(amount, (got == null ? 0 : got.func_190916_E()) - already));
        if (n > 0) { updateSnapshots(tx); pending.add(new Op(false, slot, resource, n)); }
        return n;
    }

    @Override protected Integer createSnapshot() { return pending.size(); }
    @Override protected void revertToSnapshot(Integer size) { while (pending.size() > size) pending.removeLast(); }

    /** The outermost transaction committed: now really insert and extract. */
    @Override protected void onRootCommit(Integer originalState) {
        var ops = List.copyOf(pending);
        pending.clear();
        for (Op o : ops) {
            if (o.insert) { var l = legacyStack(o.resource, o.amount); if (l != null) legacy.insertItem(o.slot, l, false); }
            else legacy.extractItem(o.slot, o.amount, false);
        }
    }
}
