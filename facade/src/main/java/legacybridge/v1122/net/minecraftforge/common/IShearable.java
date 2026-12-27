// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
/** Forge's shearable blocks and mobs. The defaults serve 1.12.2's vanilla ones (leaves, tall grass, vines, dead bushes; sheep, mooshrooms, snow golems): mods implement both. */
public interface IShearable {
    default boolean isShearable(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.IBlockAccess p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) {
        return !(this instanceof legacybridge.v1122.net.minecraft.entity.Entity e) || legacybridge.facade.backend.Backend.Holder.get().shearable(e, p0);
    }
    /** The block's own item (the modern block's, so leaves keep their wood kind); a vanilla mob is sheared by the game, its drops are the caller's to spawn. */
    default java.util.List onSheared(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.IBlockAccess p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, int p3) {
        if (this instanceof legacybridge.v1122.net.minecraft.entity.Entity e) return legacybridge.facade.backend.Backend.Holder.get().shear(e, p0);
        java.util.List out = new java.util.ArrayList();
        var own = p1 instanceof legacybridge.facade.world.BridgedWorld w ? w.legacyBridgeBlockItem(p2) : null;
        if (own != null && !own.func_190926_b()) out.add(own);
        return out;
    }
}
