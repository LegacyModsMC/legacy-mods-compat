package legacybridge.backend;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/**
 * A modern crafting recipe standing for one legacy (1.12.2) IRecipe, by its registry name (D19). The
 * legacy recipe decides: whether the grid matches (ore dictionary, NBT, mirroring, IC2's special
 * recipes), what it makes, and what stays in the grid (tools such as IC2's forge hammer take damage).
 * Not shown in the recipe book.
 */
final class LegacyCraftingRecipe extends CustomRecipe {
    static final MapCodec<LegacyCraftingRecipe> CODEC = Codec.STRING.fieldOf("legacy").xmap(LegacyCraftingRecipe::new, r -> r.legacyId);
    static final StreamCodec<RegistryFriendlyByteBuf, LegacyCraftingRecipe> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(LegacyCraftingRecipe::new, (LegacyCraftingRecipe r) -> r.legacyId).cast();
    static final RecipeSerializer<LegacyCraftingRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    final String legacyId;
    private legacybridge.v1122.net.minecraft.item.crafting.IRecipe legacy;

    LegacyCraftingRecipe(String legacyId) { this.legacyId = legacyId; }

    private legacybridge.v1122.net.minecraft.item.crafting.IRecipe legacy() {
        if (legacy == null) legacy = (legacybridge.v1122.net.minecraft.item.crafting.IRecipe) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation(legacyId));
        return legacy;
    }

    /** The grid as a legacy InventoryCrafting, or null if something in it has no 1.12.2 form. Kept for the last grid seen (every recipe is asked about it). */
    private static final ThreadLocal<Object[]> LAST = new ThreadLocal<>();

    static legacybridge.v1122.net.minecraft.inventory.InventoryCrafting grid(CraftingInput input) {
        Object[] last = LAST.get();
        if (last != null && last[0] == input) return (legacybridge.v1122.net.minecraft.inventory.InventoryCrafting) last[1];
        // a 3x3 grid as 1.12.2's crafting table had (the modern input is trimmed to what's filled: IC2's recipes don't match a 1x3 one)
        int w = Math.max(3, input.width()), h = Math.max(3, input.height());
        var inv = new legacybridge.v1122.net.minecraft.inventory.InventoryCrafting(null, w, h);
        boolean ok = true;
        for (int y = 0; y < input.height() && ok; y++) for (int x = 0; x < input.width() && ok; x++) {
            var m = input.getItem(x, y);
            var l = m.isEmpty() ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : LegacyStacks.toLegacy(m);
            if (l == null) ok = false; else inv.func_70299_a(y * w + x, l);
        }
        LAST.set(new Object[]{input, ok ? inv : null});
        return ok ? inv : null;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        var r = legacy();
        var inv = r == null ? null : grid(input);
        if (inv == null) return false;
        try {
            return r.func_77569_a(inv, level instanceof ServerLevel sl ? LegacyWorlds.get(sl) : null);
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.debug("legacy recipe {} failed to match", legacyId, e);
            return false;
        }
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        var inv = grid(input);
        return inv == null ? ItemStack.EMPTY : LegacyStacks.toModern(legacy().func_77572_b(inv));
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        NonNullList<ItemStack> out = NonNullList.withSize(input.size(), ItemStack.EMPTY);
        var inv = grid(input);
        if (inv == null) return out;
        var left = legacy().func_179532_b(inv);
        int w = inv.func_174922_i(); // the legacy grid is 3 wide; the modern input only as wide as what's filled
        for (int y = 0; y < input.height(); y++) for (int x = 0; x < input.width(); x++)
            if (y * w + x < left.size()) out.set(y * input.width() + x, LegacyStacks.toModern((legacybridge.v1122.net.minecraft.item.ItemStack) left.get(y * w + x)));
        return out;
    }

    @Override
    public RecipeSerializer<LegacyCraftingRecipe> getSerializer() { return SERIALIZER; }
}
