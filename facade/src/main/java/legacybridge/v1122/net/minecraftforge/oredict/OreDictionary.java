// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraftforge.oredict;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.NonNullList;

/**
 * Forge's ore dictionary: names ("ingotCopper") to interchangeable stacks. Forge keyed stacks by the
 * item's numeric registry id plus damage+1; legacy items have no numeric ids here, so the key is the
 * item itself plus damage+1 (0 = any damage), which is the same thing.
 */
public class OreDictionary {
    public static final int WILDCARD_VALUE = Short.MAX_VALUE;
    private static final List<String> idToName = new ArrayList<>();
    private static final Map<String, Integer> nameToId = new HashMap<>();
    private static final List<NonNullList<ItemStack>> idToStack = new ArrayList<>();
    /** Forge's read-only views of idToStack, one per id and kept (the same object every time); UniDict reads this field by reflection. */
    private static final List<NonNullList<ItemStack>> idToStackUn = new ArrayList<>();
    /** Forge's own key (item registry id | (damage+1) << 16, the wildcard: id only), kept next to the item-keyed map because UniDict reads this field by reflection. */
    private static final Map<Integer, List<Integer>> stackToId = new HashMap<>();
    private record Key(Item item, int damagePlusOne) {}
    private static final Map<Key, List<Integer>> stackToKey = new HashMap<>();

    public static final NonNullList EMPTY_LIST = new ReadOnly(new ArrayList<>());
    // Forge's vanilla entries (logWood, ingotIron, dyeRed...) come from the vanilla table (VanillaContent, "ore" rows).

    public static synchronized int getOreID(String name) {
        Integer id = nameToId.get(name);
        if (id == null) {
            idToName.add(name);
            id = idToName.size() - 1;
            nameToId.put(name, id);
            NonNullList<ItemStack> back = NonNullList.func_191196_a();
            idToStack.add(back);
            idToStackUn.add(new ReadOnly(back));
        }
        return id;
    }
    public static synchronized String getOreName(int id) { return id >= 0 && id < idToName.size() ? idToName.get(id) : "Unknown"; }

    public static synchronized int[] getOreIDs(ItemStack stack) {
        if (stack == null || stack.func_190926_b()) throw new IllegalArgumentException("Stack can not be invalid!");
        java.util.Set<Integer> set = new java.util.HashSet<>();
        List<Integer> ids = stackToKey.get(new Key(stack.func_77973_b(), 0));
        if (ids != null) set.addAll(ids);
        ids = stackToKey.get(new Key(stack.func_77973_b(), stack.func_77952_i() + 1));
        if (ids != null) set.addAll(ids);
        return set.stream().mapToInt(Integer::intValue).toArray();
    }

    /** The live, unmodifiable list for a name (created empty if unknown, as Forge). */
    public static NonNullList getOres(String name) { return getOres(getOreID(name)); }
    public static NonNullList getOres(String name, boolean alwaysCreateEntry) {
        if (alwaysCreateEntry) return getOres(getOreID(name));
        synchronized (OreDictionary.class) { return nameToId.containsKey(name) ? getOres(getOreID(name)) : EMPTY_LIST; }
    }
    private static synchronized NonNullList getOres(int id) { return idToStackUn.get(id); }
    public static synchronized boolean doesOreNameExist(String name) { return nameToId.containsKey(name); }
    public static synchronized String[] getOreNames() { return idToName.toArray(new String[0]); }

    public static void registerOre(String name, Item ore) { registerOre(name, new ItemStack(ore)); }
    public static void registerOre(String name, legacybridge.v1122.net.minecraft.block.Block ore) { registerOre(name, new ItemStack(ore)); }
    public static void registerOre(String name, ItemStack ore) {
        if ("Unknown".equals(name)) return;
        if (ore.func_190926_b()) {
            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("Invalid registration attempt for an Ore Dictionary item with name {} has occurred. The registration has been denied to prevent crashes. The mod responsible for the registration needs to correct this.", name);
            return;
        }
        ItemStack copy;
        synchronized (OreDictionary.class) {
            int oreID = getOreID(name);
            int damage = ore.func_77952_i();
            Key key = new Key(ore.func_77973_b(), damage == WILDCARD_VALUE ? 0 : damage + 1);
            List<Integer> ids = stackToKey.computeIfAbsent(key, k -> new ArrayList<>());
            if (ids.contains(oreID)) return;
            ids.add(oreID);
            bake(ore.func_77973_b(), damage, oreID);
            copy = ore.func_77946_l();
            idToStack.get(oreID).add(copy);
        }
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new OreRegisterEvent(name, copy));
    }

    private static void bake(Item item, int damage, int oreID) {
        int id = Item.func_150891_b(item);
        if (id <= 0) return; // not registered (yet): rebakeMap() picks it up
        stackToId.computeIfAbsent(damage == WILDCARD_VALUE ? id : id | (damage + 1) << 16, k -> new ArrayList<>()).add(oreID);
    }

    /** As Forge: rebuild the lookups from the lists (UniDict edits the lists directly). */
    public static synchronized void rebakeMap() {
        stackToId.clear();
        stackToKey.clear();
        for (int id = 0; id < idToStack.size(); id++)
            for (ItemStack st : idToStack.get(id)) {
                int damage = st.func_77952_i();
                List<Integer> ids = stackToKey.computeIfAbsent(new Key(st.func_77973_b(), damage == WILDCARD_VALUE ? 0 : damage + 1), k -> new ArrayList<>());
                if (!ids.contains(id)) ids.add(id);
                bake(st.func_77973_b(), damage, id);
            }
    }

    /** A read-only view that still is a NonNullList (the declared return type). */
    private static final class ReadOnly extends NonNullList<ItemStack> {
        ReadOnly(List<ItemStack> back) { super(java.util.Collections.unmodifiableList(back), null); }
    }

    protected OreDictionary() {}

    public static class OreRegisterEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
        private final String Name;
        private final ItemStack Ore;
        public OreRegisterEvent(String name, ItemStack ore) { this.Name = name; this.Ore = ore; }
        public String getName() { return Name; }
        public ItemStack getOre() { return Ore; }
    }
    /** Same item, and same metadata unless the target's is the wildcard (and not strict). */
    public static boolean itemMatches(ItemStack target, ItemStack input, boolean strict) {
        if (input.func_190926_b() != target.func_190926_b()) return false;
        return target.func_77973_b() == input.func_77973_b() && ((target.func_77960_j() == WILDCARD_VALUE && !strict) || target.func_77960_j() == input.func_77960_j());
    }
}
