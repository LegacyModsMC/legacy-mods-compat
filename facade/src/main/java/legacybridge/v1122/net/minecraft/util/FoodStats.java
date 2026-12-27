// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FoodStats {
    /** A player's hunger, as 1.12.2 mods see it: the modern player's food data (a legacy player with none: always full). */
    private final java.util.UUID player;
    public FoodStats(java.util.UUID player) { this.player = player; }
    protected FoodStats() { this(null); }
    private legacybridge.facade.backend.Backend b() { return legacybridge.facade.backend.Backend.Holder.get(); }
    /** addStats: eat that much food with that saturation */
    public void func_75122_a(int food, float saturation) { if (player != null) b().feed(player, food, saturation); }
    /** getFoodLevel */
    public int func_75116_a() { return player == null ? 20 : b().foodLevel(player); }
    /** needFood */
    public boolean func_75121_c() { return func_75116_a() < 20; }
    /** addStats(food, stack) */
    public void func_151686_a(legacybridge.v1122.net.minecraft.item.ItemFood p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) { func_75122_a(p0.func_150905_g(p1), p0.func_150906_h(p1)); }
    /** getSaturationLevel */
    public float func_75115_e() { return player == null ? 5F : b().saturation(player); }
    /** setFoodLevel */
    public void func_75114_a(int p0) { if (player != null) b().setFoodLevel(player, p0); }
}
