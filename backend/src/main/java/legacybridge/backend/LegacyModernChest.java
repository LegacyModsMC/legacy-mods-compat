package legacybridge.backend;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

/**
 * A vanilla chest a mod's world generation has just placed, as the 1.12.2 chest tile entity it expects (it casts to TileEntityChest and
 * sets a loot table: the Aether's dungeons). Only during generation: elsewhere a modern chest stays {@link LegacyModernInventory}.
 * shortcut: a mod's own table is rolled at once (1.12.2: when first opened), and stacks read back are copies.
 */
final class LegacyModernChest extends legacybridge.v1122.net.minecraft.tileentity.TileEntityChest {
    private final ChestBlockEntity chest;

    LegacyModernChest(net.minecraft.server.level.ServerLevel level, ChestBlockEntity chest) {
        this.chest = chest;
        func_145834_a(LegacyWorlds.get(level));
        var p = chest.getBlockPos();
        func_174878_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
    }

    @Override public void func_189404_a(legacybridge.v1122.net.minecraft.util.ResourceLocation table, long seed) {
        if (table != null && table.toString().startsWith("minecraft:chests/")) { // the game's own table, filled by the game when first opened
            chest.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, net.minecraft.resources.Identifier.parse(table.toString())), seed);
            chest.setChanged();
        } else if (table != null) field_145850_b.func_184146_ak().func_186521_a(table).func_186460_a(this, new java.util.Random(seed), null);
    }
    @Override public ItemStack func_70301_a(int i) {
        var s = LegacyStacks.toLegacy(chest.getItem(i).copy());
        return s == null ? ItemStack.field_190927_a : s;
    }
    @Override public void func_70299_a(int i, ItemStack s) { chest.setItem(i, LegacyStacks.toModern(s)); chest.setChanged(); }
    @Override public ItemStack func_70298_a(int i, int n) {
        var s = LegacyStacks.toLegacy(chest.removeItem(i, n));
        return s == null ? ItemStack.field_190927_a : s;
    }
    @Override public ItemStack func_70304_b(int i) { var s = func_70301_a(i); chest.removeItemNoUpdate(i); return s; }
    @Override public boolean func_191420_l() { return chest.isEmpty(); }
    @Override public void func_174888_l() { chest.clearContent(); }
}
