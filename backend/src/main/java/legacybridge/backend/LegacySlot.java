package legacybridge.backend;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * A modern menu slot over one legacy (1.12.2) slot, server side (D17). Modern menu code changes the
 * stack getItem() returns in place and then calls setChanged(), so the converted stack is kept and
 * written back; it's converted again whenever the legacy side changed it (a machine using its input).
 */
final class LegacySlot extends Slot {
    private final legacybridge.v1122.net.minecraft.inventory.Slot legacy;
    private ItemStack modern = ItemStack.EMPTY;
    private legacybridge.v1122.net.minecraft.item.ItemStack seen;   // the legacy stack 'modern' was made from
    private int seenCount, seenMeta;
    private legacybridge.v1122.net.minecraft.nbt.NBTTagCompound seenTag; // a copy: a charging tool's NBT changes in place
    private ItemStack seenModern = ItemStack.EMPTY; // copy of 'modern' as made, to tell if modern code changed it

    LegacySlot(legacybridge.v1122.net.minecraft.inventory.Slot legacy) {
        super(new SimpleContainer(0), 0, legacy.field_75223_e, legacy.field_75221_f);
        this.legacy = legacy;
    }

    private boolean legacyChanged(legacybridge.v1122.net.minecraft.item.ItemStack now) {
        return now != seen || now.func_190916_E() != seenCount || meta(now) != seenMeta || !java.util.Objects.equals(now.func_77978_p(), seenTag);
    }

    private static int meta(legacybridge.v1122.net.minecraft.item.ItemStack s) {
        return s.func_190926_b() ? 0 : s.func_77960_j();
    }

    @Override public ItemStack getItem() {
        legacybridge.v1122.net.minecraft.item.ItemStack now = legacy.func_75211_c();
        if (legacyChanged(now)) {
            modern = LegacyStacks.toModern(now);
            seen = now; seenCount = now.func_190916_E(); seenMeta = meta(now);
            seenTag = now.func_77978_p() == null ? null : (legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) now.func_77978_p().func_74737_b();
            seenModern = modern.copy();
        }
        return modern;
    }

    @Override public boolean hasItem() { return !getItem().isEmpty(); }

    @Override public void set(ItemStack stack) {
        var l = LegacyStacks.toLegacy(stack);
        if (l == null) return; // mayPlace refused it already; nothing else puts it here
        legacy.func_75215_d(l);
        seen = null;
    }

    @Override public void setChanged() {
        // modern code grew or shrank the stack in place: write it back (unless the legacy side moved on meanwhile)
        if (!legacyChanged(legacy.func_75211_c()) && !ItemStack.matches(modern, seenModern)) set(modern);
        else legacy.func_75218_e();
    }

    /** Taken by a player (picked up or shift-clicked): the legacy onTake, where a crafting result uses up its grid. */
    @Override public void onTake(Player player, ItemStack stack) {
        var l = LegacyStacks.toLegacy(stack);
        if (l == null) l = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        var before = l.func_77946_l();
        legacy.func_190901_a(LegacyMenus.player(player), l);
        seen = null;
        // 1.12.2 handed onTake the taken stack itself, and a builder writes its result there (a book gets its pages): that goes back
        if (legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(l, before)) return;
        ItemStack now = LegacyStacks.toModern(l);
        if (now.isEmpty()) { stack.setCount(0); return; }
        stack.applyComponents(now.getComponents());
        if (!now.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA)) stack.remove(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
        stack.setCount(now.getCount());
    }

    @Override public ItemStack remove(int amount) {
        ItemStack out = LegacyStacks.toModern(legacy.func_75209_a(amount));
        legacy.func_75218_e();
        seen = null;
        return out;
    }

    @Override public boolean mayPlace(ItemStack stack) {
        var l = LegacyStacks.toLegacy(stack);
        return l != null && legacy.func_75214_a(l);
    }

    @Override public int getMaxStackSize() { return legacy.func_75219_a(); }

    @Override public int getMaxStackSize(ItemStack stack) {
        var l = LegacyStacks.toLegacy(stack);
        return Math.min(stack.getMaxStackSize(), l == null ? legacy.func_75219_a() : legacy.func_178170_b(l));
    }

    @Override public boolean mayPickup(Player player) { return legacy.func_82869_a(LegacyMenus.player(player)); }
}
