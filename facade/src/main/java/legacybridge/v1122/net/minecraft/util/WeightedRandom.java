// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WeightedRandom {
    protected WeightedRandom() {}

    public static class Item {
        public int field_76292_a; // itemWeight
        public Item(int weight) { field_76292_a = weight; }
        protected Item() {}
    }
    /** getRandomItem(random, list): weighted by each item's weight. */
    public static Item func_76271_a(java.util.Random rand, java.util.List list) {
        return func_180166_a(list, rand.nextInt(func_76272_a(list))); // as 1.12.2, an empty or zero-weight list throws
    }
    /** getTotalWeight */
    public static int func_76272_a(java.util.List list) {
        int total = 0;
        for (Object o : list) total += ((Item) o).field_76292_a;
        return total;
    }
    /** getRandomItem(list, weight): the item where that much weight falls. */
    public static Item func_180166_a(java.util.List list, int weight) {
        for (Object o : list) {
            weight -= ((Item) o).field_76292_a;
            if (weight < 0) return (Item) o;
        }
        return null;
    }
}
