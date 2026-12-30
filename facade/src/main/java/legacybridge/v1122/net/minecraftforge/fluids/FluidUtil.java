// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fluids;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FluidUtil {
    /**
     * interactWithFluidHandler: the held container fills from the handler, or empties into it (one item of the stack;
     * the result goes back into the hand, or the inventory when the stack had more).
     */
    public static boolean interactWithFluidHandler(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler handler) {
        var held = player.func_184586_b(hand);
        if (held == null || held.func_190926_b() || handler == null) return false;
        var one = held.func_77946_l();
        one.func_190920_e(1);
        var item = getFluidHandler(one);
        if (item == null) return false;
        var moved = tryFluidTransfer(item, handler, Integer.MAX_VALUE, true);
        if (moved == null) moved = tryFluidTransfer(handler, item, Integer.MAX_VALUE, true);
        if (moved == null) return false;
        if (player.field_71075_bZ != null && player.field_71075_bZ.field_75098_d) return true; // creative: the hand keeps its item
        var result = item.getContainer();
        if (held.func_190916_E() == 1) player.func_184611_a(hand, result);
        else {
            held.func_190918_g(1);
            if (!player.field_71071_by.func_70441_a(result)) player.func_71019_a(result, false);
        }
        return true;
    }
    /** tryFluidTransfer: move up to max from source to destination; what moved (null if nothing) */
    public static legacybridge.v1122.net.minecraftforge.fluids.FluidStack tryFluidTransfer(legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler dest, legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler source, int max, boolean doTransfer) {
        var drainable = source.drain(max, false);
        if (drainable == null || drainable.amount <= 0) return null;
        int accepted = dest.fill(drainable.copy(), false);
        if (accepted <= 0) return null;
        var drained = source.drain(new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(drainable, accepted), doTransfer);
        if (drained == null || drained.amount <= 0) return null;
        if (doTransfer) dest.fill(drained.copy(), true);
        return drained;
    }
    /** The stack's own fluid handler (not a copy), as Forge 1.12.2. */
    public static legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandlerItem getFluidHandler(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        var cap = legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_ITEM_CAPABILITY;
        return stack.hasCapability(cap, null) ? (legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandlerItem) stack.getCapability(cap, null) : null;
    }
    /** getFluidContained: what a container item holds (null if empty or not a container) */
    public static legacybridge.v1122.net.minecraftforge.fluids.FluidStack getFluidContained(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        if (stack == null || stack.func_190926_b()) return null;
        var one = stack.func_77946_l();
        one.func_190920_e(1);
        var h = getFluidHandler(one);
        return h == null ? null : h.drain(Integer.MAX_VALUE, false);
    }
    /** getFluidHandler at a block: its tile entity's fluid handler for that side, or null */
    public static legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler getFluidHandler(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
        var te = world == null ? null : world.func_175625_s(pos);
        var cap = legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY;
        if (te != null && te.hasCapability(cap, side)) return (legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler) te.getCapability(cap, side);
        // as Forge: a vanilla water/lava block has a handler too (BuildCraft's pump drains through it)
        var block = world == null ? null : world.func_180495_p(pos).func_177230_c();
        return block instanceof legacybridge.v1122.net.minecraft.block.BlockLiquid liquid ? new legacybridge.v1122.net.minecraftforge.fluids.capability.wrappers.BlockLiquidWrapper(liquid, world, pos) : null;
    }
    protected FluidUtil() {}
    // ---- added by tools/stubgen --merge
    /**
     * tryPlaceFluid, as Forge 1.12.2: a bucket's worth of the fluid becomes its source block where the block is air, not solid or replaceable.
     * shortcut: no evaporation in the Nether, no sound or fluid-specific placement hooks; add when a mod's fluid needs them.
     */
    public static boolean tryPlaceFluid(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler source, legacybridge.v1122.net.minecraftforge.fluids.FluidStack resource) {
        if (world == null || resource == null || resource.getFluid() == null || !resource.getFluid().canBePlacedInWorld()) return false;
        var state = world.func_180495_p(pos);
        var material = state.func_185904_a();
        if (material != legacybridge.v1122.net.minecraft.block.material.Material.field_151579_a && material.func_76220_a() && !state.func_177230_c().func_176200_f(world, pos)) return false;
        var bucket = new legacybridge.v1122.net.minecraftforge.fluids.FluidStack(resource, Fluid.BUCKET_VOLUME);
        var simulated = source.drain(bucket, false);
        if (simulated == null || simulated.amount < Fluid.BUCKET_VOLUME) return false;
        if (!world.func_180501_a(pos, resource.getFluid().getBlock().func_176223_P(), 11)) return false;
        var drained = source.drain(bucket, true);
        return drained != null && drained.amount == Fluid.BUCKET_VOLUME;
    }
    /** getFilledBucket, as Forge 1.12.2: the vanilla bucket for water, lava and milk, else the universal bucket of a bucket fluid, else none */
    public static legacybridge.v1122.net.minecraft.item.ItemStack getFilledBucket(FluidStack fluidStack) {
        var empty = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        if (fluidStack == null || fluidStack.getFluid() == null) return empty;
        Fluid fluid = fluidStack.getFluid();
        String vanilla = fluid == FluidRegistry.WATER ? "minecraft:water_bucket" : fluid == FluidRegistry.LAVA ? "minecraft:lava_bucket" : fluid.getName().equals("milk") ? "minecraft:milk_bucket" : null;
        if (vanilla != null) {
            Object item = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation(vanilla));
            return item == null ? empty : new legacybridge.v1122.net.minecraft.item.ItemStack((legacybridge.v1122.net.minecraft.item.Item) item);
        }
        if (UniversalBucket.instance() != null && FluidRegistry.getBucketFluids().contains(fluid)) return UniversalBucket.filled(fluid);
        return empty;
    }
    /** as Forge 1.12.2: the emptied container goes into the inventory (or to the player) when the stack had more; the result is what is left in hand */
    public static legacybridge.v1122.net.minecraftforge.fluids.FluidActionResult tryEmptyContainerAndStow(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler p1, legacybridge.v1122.net.minecraftforge.items.IItemHandler p2, int p3, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p4) {
        if (p0.func_190926_b()) return FluidActionResult.FAILURE;
        if (p4 != null && p4.field_71075_bZ != null && p4.field_71075_bZ.field_75098_d) return tryEmptyContainer(p0, p1, p3, p4, true).isSuccess() ? new FluidActionResult(p0) : FluidActionResult.FAILURE;
        if (p0.func_190916_E() == 1) return tryEmptyContainer(p0, p1, p3, p4, true);
        var tried = tryEmptyContainer(p0, p1, p3, p4, false);
        if (!tried.isSuccess() || p4 == null && !legacybridge.v1122.net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(p2, tried.getResult(), true).func_190926_b()) return FluidActionResult.FAILURE;
        var rest = legacybridge.v1122.net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(p2, tryEmptyContainer(p0, p1, p3, p4, true).getResult(), false);
        if (!rest.func_190926_b() && p4 != null) legacybridge.v1122.net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(p4, rest);
        var left = p0.func_77946_l();
        left.func_190918_g(1);
        return new FluidActionResult(left);
    }
    /** one of the stack empties into the handler; the result is the emptied container (p4 false: only tried) */
    public static legacybridge.v1122.net.minecraftforge.fluids.FluidActionResult tryEmptyContainer(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler p1, int p2, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p3, boolean p4) {
        var one = p0.func_77946_l();
        one.func_190920_e(1);
        var item = getFluidHandler(one);
        var moved = item == null ? null : tryFluidTransfer(p1, item, p2, p4);
        if (moved == null) return FluidActionResult.FAILURE;
        if (!p4) item.drain(moved, true);
        return new FluidActionResult(item.getContainer());
    }
    // ---- added by tools/stubgen --merge
    /** one of the stack is filled from the handler; the result is the filled container (doFill false: only tried) */
    public static legacybridge.v1122.net.minecraftforge.fluids.FluidActionResult tryFillContainer(legacybridge.v1122.net.minecraft.item.ItemStack container, legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler source, int maxAmount, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, boolean doFill) {
        var one = container.func_77946_l();
        one.func_190920_e(1);
        var item = getFluidHandler(one);
        var moved = item == null ? null : tryFluidTransfer(item, source, maxAmount, doFill);
        if (moved == null) return FluidActionResult.FAILURE;
        if (!doFill) item.fill(moved, true);
        return new FluidActionResult(item.getContainer());
    }
    /** as Forge 1.12.2: the filled container goes into the inventory (or to the player) when the stack had more; the result is what is left in hand */
    public static legacybridge.v1122.net.minecraftforge.fluids.FluidActionResult tryFillContainerAndStow(legacybridge.v1122.net.minecraft.item.ItemStack container, legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler source, legacybridge.v1122.net.minecraftforge.items.IItemHandler inventory, int maxAmount, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        if (container.func_190926_b()) return FluidActionResult.FAILURE;
        if (player != null && player.field_71075_bZ != null && player.field_71075_bZ.field_75098_d) return tryFillContainer(container, source, maxAmount, player, true).isSuccess() ? new FluidActionResult(container) : FluidActionResult.FAILURE;
        if (container.func_190916_E() == 1) return tryFillContainer(container, source, maxAmount, player, true);
        var tried = tryFillContainer(container, source, maxAmount, player, false);
        if (!tried.isSuccess() || player == null && !legacybridge.v1122.net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(inventory, tried.getResult(), true).func_190926_b()) return FluidActionResult.FAILURE;
        var rest = legacybridge.v1122.net.minecraftforge.items.ItemHandlerHelper.insertItemStacked(inventory, tryFillContainer(container, source, maxAmount, player, true).getResult(), false);
        if (!rest.func_190926_b() && player != null) legacybridge.v1122.net.minecraftforge.items.ItemHandlerHelper.giveItemToPlayer(player, rest);
        var left = container.func_77946_l();
        left.func_190918_g(1);
        return new FluidActionResult(left);
    }
}
