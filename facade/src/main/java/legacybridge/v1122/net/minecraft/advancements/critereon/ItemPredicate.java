// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.advancements.critereon;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemPredicate {
    private String item;
    private int data = -1;
    /** test. shortcut: item and data only (no count, durability, enchantments or NBT) */
    public boolean func_192493_a(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        if (item == null) return true;
        return !p0.func_190926_b() && item.equals(String.valueOf(p0.func_77973_b().getRegistryName())) && (data < 0 || data == p0.func_77960_j());
    }
    /** deserialize */
    public static legacybridge.v1122.net.minecraft.advancements.critereon.ItemPredicate func_192492_a(com.google.gson.JsonElement p0) {
        var out = new ItemPredicate();
        if (p0 != null && p0.isJsonObject()) {
            var o = p0.getAsJsonObject();
            if (o.has("item")) out.item = o.get("item").getAsString();
            if (o.has("data")) out.data = o.get("data").getAsInt();
        }
        return out;
    }
    protected ItemPredicate() {}
}
