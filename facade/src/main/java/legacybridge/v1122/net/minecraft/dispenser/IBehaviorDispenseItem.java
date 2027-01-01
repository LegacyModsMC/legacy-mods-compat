package legacybridge.v1122.net.minecraft.dispenser;

public interface IBehaviorDispenseItem {
    /** dispense: what's left of the stack */
    default legacybridge.v1122.net.minecraft.item.ItemStack func_82482_a(IBlockSource source, legacybridge.v1122.net.minecraft.item.ItemStack stack) { return stack; }
}
