package legacybridge.v1122.mezz.jei.network.packets;

import legacybridge.v1122.net.minecraft.inventory.Container;
import legacybridge.v1122.net.minecraft.inventory.Slot;
import legacybridge.v1122.net.minecraft.item.ItemStack;

import java.util.*;

/**
 * JEI 4.x's recipe transfer: which inventory slot fills which crafting slot. The bridge sends it to the server, where
 * {@link #apply} moves the items in the player's open legacy container as JEI 4's server side did.
 * shortcut: with maxTransfer, as many full sets as the inventory has, up to the smallest stack limit; JEI 4 matched the same.
 */
public class PacketRecipeTransfer extends PacketJei {
    public final Map<Integer, Integer> recipeMap;
    public final List<Integer> craftingSlots, inventorySlots;
    public final boolean maxTransfer, requireCompleteSets;

    public PacketRecipeTransfer(Map<Integer, Integer> recipeMap, List<Integer> craftingSlots, List<Integer> inventorySlots, boolean maxTransfer, boolean requireCompleteSets) {
        this.recipeMap = recipeMap; this.craftingSlots = craftingSlots; this.inventorySlots = inventorySlots;
        this.maxTransfer = maxTransfer; this.requireCompleteSets = requireCompleteSets;
    }

    /** Server: the transfer in the player's open container. */
    public void apply(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        Container c = player.field_71070_bA;
        if (c == null) return;
        int n = c.field_75151_b.size();
        for (int s : craftingSlots) if (s < 0 || s >= n) return;
        for (int s : inventorySlots) if (s < 0 || s >= n) return;
        // the stack each crafting slot needs (one), from the inventory slot JEI matched
        Map<Integer, ItemStack> needed = new TreeMap<>();
        for (var e : recipeMap.entrySet()) {
            if (e.getKey() >= craftingSlots.size() || e.getValue() < 0 || e.getValue() >= n) return;
            ItemStack s = c.func_75139_a(e.getValue()).func_75211_c();
            if (s.func_190926_b()) return;
            ItemStack one = s.func_77946_l();
            one.func_190920_e(1);
            needed.put(e.getKey(), one);
        }
        // clear the crafting grid into the inventory
        List<ItemStack> cleared = new ArrayList<>();
        for (int s : craftingSlots) {
            Slot slot = c.func_75139_a(s);
            if (!slot.func_75211_c().func_190926_b()) { cleared.add(slot.func_75211_c()); slot.func_75215_d(ItemStack.field_190927_a); }
        }
        for (ItemStack s : cleared) addToInventory(c, s);
        // how many sets: one, or as many as the inventory holds
        int sets = 1;
        if (maxTransfer) {
            sets = 64;
            Map<ItemStack, Integer> perKind = new LinkedHashMap<>();
            for (ItemStack s : needed.values()) {
                ItemStack key = perKind.keySet().stream().filter(k -> legacybridge.v1122.mezz.jei.startup.StackHelper.matches(k, s)).findFirst().orElse(s);
                perKind.merge(key, 1, Integer::sum);
            }
            for (var e : perKind.entrySet()) sets = Math.min(sets, Math.min(e.getKey().func_77976_d(), count(c, e.getKey()) / e.getValue()));
            sets = Math.max(sets, 1);
        }
        // take them from the inventory and put them in
        for (var e : needed.entrySet()) {
            int got = take(c, e.getValue(), sets);
            if (got == 0) continue;
            ItemStack put = e.getValue().func_77946_l();
            put.func_190920_e(got);
            c.func_75139_a(craftingSlots.get(e.getKey())).func_75215_d(put);
        }
        c.func_75142_b();
    }

    private int count(Container c, ItemStack kind) {
        int n = 0;
        for (int s : inventorySlots) { ItemStack i = c.func_75139_a(s).func_75211_c(); if (legacybridge.v1122.mezz.jei.startup.StackHelper.matches(kind, i)) n += i.func_190916_E(); }
        return n;
    }

    private int take(Container c, ItemStack kind, int amount) {
        int got = 0;
        for (int s : inventorySlots) {
            if (got >= amount) break;
            Slot slot = c.func_75139_a(s);
            ItemStack i = slot.func_75211_c();
            if (!legacybridge.v1122.mezz.jei.startup.StackHelper.matches(kind, i)) continue;
            int t = Math.min(amount - got, i.func_190916_E());
            i.func_190918_g(t);
            if (i.func_190926_b()) slot.func_75215_d(ItemStack.field_190927_a);
            got += t;
        }
        return got;
    }

    private void addToInventory(Container c, ItemStack stack) {
        for (int s : inventorySlots) { // merge, then empty slots
            Slot slot = c.func_75139_a(s);
            ItemStack i = slot.func_75211_c();
            if (!i.func_190926_b() && i.func_77973_b() == stack.func_77973_b() && i.func_77960_j() == stack.func_77960_j() && ItemStack.func_77970_a(i, stack)) {
                int t = Math.min(stack.func_190916_E(), i.func_77976_d() - i.func_190916_E());
                if (t > 0) { i.func_190917_f(t); stack.func_190918_g(t); }
                if (stack.func_190926_b()) return;
            }
        }
        for (int s : inventorySlots) {
            Slot slot = c.func_75139_a(s);
            if (slot.func_75211_c().func_190926_b()) { slot.func_75215_d(stack); return; }
        }
    }
}
