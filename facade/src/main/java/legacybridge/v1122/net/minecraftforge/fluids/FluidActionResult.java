// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fluids;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FluidActionResult {
    public boolean isSuccess() { return success; }
    public legacybridge.v1122.net.minecraft.item.ItemStack getResult() { return result; }
    protected FluidActionResult() { this.result = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.item.ItemStack result;
    public static final FluidActionResult FAILURE = new FluidActionResult();
    public boolean success;
    public FluidActionResult(legacybridge.v1122.net.minecraft.item.ItemStack result) { this.success = true; this.result = result; }
}
