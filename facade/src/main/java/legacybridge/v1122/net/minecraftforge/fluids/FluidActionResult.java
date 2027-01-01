package legacybridge.v1122.net.minecraftforge.fluids;

import legacybridge.v1122.net.minecraft.item.ItemStack;

public class FluidActionResult {
    public boolean isSuccess() { return success; }
    public ItemStack getResult() { return result; }
    protected FluidActionResult() { this.result = ItemStack.field_190927_a; }
    public ItemStack result;
    public static final FluidActionResult FAILURE = new FluidActionResult();
    public boolean success;
    public FluidActionResult(ItemStack result) { this.success = true; this.result = result; }
}
