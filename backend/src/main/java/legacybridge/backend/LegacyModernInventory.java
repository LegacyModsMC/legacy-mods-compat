package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.items.CapabilityItemHandler;
import legacybridge.v1122.net.minecraftforge.items.IItemHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * A modern block entity with an item inventory (a vanilla chest, a modern mod's machine) as legacy code sees it: a
 * 1.12.2 tile entity whose Forge item handler capability is the modern one (D20). So BuildCraft's quarry fills a chest
 * beside it and IC2 machines push into one, as in 1.12.2. Each legacy insert or extract is its own transaction.
 * Likewise a modern energy handler (a modern mod's machine or cable) is Forge's IEnergyStorage capability, so legacy FE
 * producers (Energy Converters) push into it.
 * The client has them too, as 1.12.2 had its chests there (a mod's side picker asks the clicked block for its tile entity).
 * shortcut: only the item handler, not IInventory; add when a mod reaches modern inventories through IInventory.
 */
final class LegacyModernInventory extends legacybridge.v1122.net.minecraft.tileentity.TileEntity {
    private static final Map<BlockEntity, LegacyModernInventory> CACHE = new WeakHashMap<>();
    private final Level level;
    private final BlockPos pos;

    private LegacyModernInventory(Level level, BlockPos pos) { this.level = level; this.pos = pos; }

    /** The legacy face of a modern inventory at pos, or null when there is none. */
    static synchronized LegacyModernInventory at(Level level, BlockPos pos) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null || be instanceof LegacyBridgeBlockEntity) return null;
        if (handler(level, pos, null) == null && energy(level, pos, null) == null) {
            boolean any = false;
            for (Direction d : Direction.values()) if (handler(level, pos, d) != null || energy(level, pos, d) != null) { any = true; break; }
            if (!any) return null;
        }
        return CACHE.computeIfAbsent(be, b -> {
            var t = new LegacyModernInventory(level, pos);
            t.func_145834_a(LegacyWorlds.get(level)); // setWorld
            t.func_174878_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ())); // setPos
            return t;
        });
    }

    private static ResourceHandler<ItemResource> handler(Level level, BlockPos pos, Direction side) {
        return level.getCapability(Capabilities.Item.BLOCK, pos, side);
    }

    private static net.neoforged.neoforge.transfer.energy.EnergyHandler energy(Level level, BlockPos pos, Direction side) {
        return level.getCapability(Capabilities.Energy.BLOCK, pos, side);
    }

    private static Direction side(legacybridge.v1122.net.minecraft.util.EnumFacing face) { return face == null ? null : Direction.values()[face.ordinal()]; }

    @Override public boolean hasCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing face) {
        if (cap == legacybridge.v1122.net.minecraftforge.energy.CapabilityEnergy.ENERGY) return energy(level, pos, side(face)) != null;
        return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY && handler(level, pos, side(face)) != null;
    }

    @Override public Object getCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing face) {
        if (cap == legacybridge.v1122.net.minecraftforge.energy.CapabilityEnergy.ENERGY) { var e = energy(level, pos, side(face)); return e == null ? null : new Energy(e); }
        if (cap != CapabilityItemHandler.ITEM_HANDLER_CAPABILITY) return null;
        var h = handler(level, pos, side(face));
        return h == null ? null : new Handler(h);
    }

    /** Forge's IItemHandler over a modern item handler: stacks converted with LegacyStacks. */
    record Handler(ResourceHandler<ItemResource> modern) implements IItemHandler {
        private static final legacybridge.v1122.net.minecraft.item.ItemStack EMPTY = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;

        @Override public int getSlots() { return modern.size(); }

        @Override public legacybridge.v1122.net.minecraft.item.ItemStack getStackInSlot(int slot) {
            if (slot < 0 || slot >= modern.size()) return EMPTY;
            var r = modern.getResource(slot);
            return legacy(r, modern.getAmountAsInt(slot));
        }

        /** Empty for an item 1.12.2 never had (deepslate): legacy code can't carry it, so it must stay where it is. */
        private static legacybridge.v1122.net.minecraft.item.ItemStack legacy(ItemResource r, int count) {
            var l = r.isEmpty() ? null : LegacyStacks.toLegacy(r.toStack(count));
            return l == null ? EMPTY : l;
        }

        @Override public legacybridge.v1122.net.minecraft.item.ItemStack insertItem(int slot, legacybridge.v1122.net.minecraft.item.ItemStack stack, boolean simulate) {
            if (stack == null || stack.func_190926_b() || slot < 0 || slot >= modern.size()) return stack == null ? EMPTY : stack;
            var res = ItemResource.of(LegacyStacks.toModern(stack));
            if (res.isEmpty()) return stack;
            int count = stack.func_190916_E(), moved;
            try (var tx = Transaction.openRoot()) {
                moved = modern.insert(slot, res, count, tx);
                if (!simulate) tx.commit();
            }
            if (moved <= 0) return stack;
            if (moved >= count) return EMPTY;
            var rest = stack.func_77946_l();
            rest.func_190920_e(count - moved);
            return rest;
        }

        @Override public legacybridge.v1122.net.minecraft.item.ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (amount <= 0 || slot < 0 || slot >= modern.size()) return EMPTY;
            var res = modern.getResource(slot);
            if (legacy(res, 1).func_190926_b()) return EMPTY;
            int moved;
            try (var tx = Transaction.openRoot()) {
                moved = modern.extract(slot, res, amount, tx);
                if (!simulate) tx.commit();
            }
            return moved <= 0 ? EMPTY : legacy(res, moved);
        }

        @Override public int getSlotLimit(int slot) {
            return slot < 0 || slot >= modern.size() ? 0 : modern.getCapacityAsInt(slot, modern.getResource(slot));
        }
    }

    /** Forge's IEnergyStorage over a modern energy handler; each legacy receive or extract is its own transaction. */
    record Energy(net.neoforged.neoforge.transfer.energy.EnergyHandler modern) implements legacybridge.v1122.net.minecraftforge.energy.IEnergyStorage {
        @Override public int receiveEnergy(int max, boolean simulate) {
            if (max <= 0) return 0;
            try (var tx = Transaction.openRoot()) { int n = modern.insert(max, tx); if (!simulate) tx.commit(); return n; }
        }
        @Override public int extractEnergy(int max, boolean simulate) {
            if (max <= 0) return 0;
            try (var tx = Transaction.openRoot()) { int n = modern.extract(max, tx); if (!simulate) tx.commit(); return n; }
        }
        @Override public int getEnergyStored() { return modern.getAmountAsInt(); }
        @Override public int getMaxEnergyStored() { return modern.getCapacityAsInt(); }
        @Override public boolean canExtract() { return extractEnergy(1, true) > 0; }
        @Override public boolean canReceive() { return receiveEnergy(1, true) > 0; }
    }
}
