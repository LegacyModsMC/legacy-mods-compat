package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandlerItem;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidTankProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

/**
 * The fluid inside a legacy item (Forge's initCapabilities: OpenBlocks' tank item and XP bucket, the universal bucket) as modern
 * pipes and machines see it. Each change is made on a copy of the item, and the changed item takes its place in the same transaction.
 * shortcut: one item of a stack at a time, as 1.12.2's handlers did
 */
final class LegacyItemFluids implements ResourceHandler<FluidResource> {
    private final ItemAccess access;

    private LegacyItemFluids(ItemAccess access) { this.access = access; }

    static void register(RegisterCapabilitiesEvent e) {
        for (var b : LegacyRegistration.bridgedItems()) {
            var legacy = b.modern() instanceof LegacyBridgeItem i ? i.legacy() : b.modern() instanceof LegacyBridgeBlockItem bi ? bi.legacy() : null;
            if (legacy != null && LegacyItemHooks.overrides(legacy, "initCapabilities"))
                e.registerItem(Capabilities.Fluid.ITEM, (stack, access) -> handler(stack) == null ? null : new LegacyItemFluids(access), (net.minecraft.world.item.Item) b.modern());
        }
    }

    private static IFluidHandlerItem handler(net.minecraft.world.item.ItemStack stack) {
        try {
            var l = LegacyStacks.toLegacy(stack);
            if (l == null) return null;
            l.func_190920_e(1);
            return l.getCapability(CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY, null) instanceof IFluidHandlerItem h ? h : null;
        } catch (RuntimeException | LinkageError ex) {
            LegacyBridgeMod.LOG.debug("legacy fluid handler of {} failed", stack, ex);
            return null;
        }
    }

    private IFluidTankProperties tank(int index) {
        var h = access.getAmount() > 0 ? handler(access.getResource().toStack(1)) : null;
        var t = h == null ? null : h.getTankProperties();
        return t != null && index < t.length ? t[index] : null;
    }

    @Override public int size() { return 1; }
    @Override public FluidResource getResource(int index) { var t = tank(index); return t == null ? FluidResource.EMPTY : LegacyFluids.resource(t.getContents()); }
    @Override public long getAmountAsLong(int index) { var t = tank(index); var c = t == null ? null : t.getContents(); return c == null || LegacyFluids.resource(c).isEmpty() ? 0 : c.amount; }
    @Override public long getCapacityAsLong(int index, FluidResource resource) { var t = tank(index); return t == null ? 0 : t.getCapacity(); }
    @Override public boolean isValid(int index, FluidResource resource) { return LegacyFluids.legacyStack(resource, 1) != null; }

    @Override public int insert(int index, FluidResource resource, int amount, TransactionContext tx) { return change(true, resource, amount, tx); }
    @Override public int extract(int index, FluidResource resource, int amount, TransactionContext tx) { return change(false, resource, amount, tx); }

    private int change(boolean fill, FluidResource resource, int amount, TransactionContext tx) {
        var stack = amount <= 0 || access.getAmount() <= 0 ? null : LegacyFluids.legacyStack(resource, amount);
        var h = stack == null ? null : handler(access.getResource().toStack(1));
        if (h == null) return 0;
        try {
            int moved;
            if (fill) moved = h.fill(stack, true);
            else {
                var drained = h.drain(stack, true);
                moved = drained == null ? 0 : drained.amount;
            }
            if (moved <= 0) return 0;
            var after = LegacyStacks.toModern(h.getContainer());
            return !after.isEmpty() && access.exchange(ItemResource.of(after), 1, tx) == 1 ? moved : 0;
            // shortcut: a container that is used up entirely (nothing left of it) gives nothing
        } catch (RuntimeException | LinkageError ex) {
            LegacyBridgeMod.LOG.debug("legacy fluid {} of {} failed", fill ? "fill" : "drain", access.getResource(), ex);
            return 0;
        }
    }
}
