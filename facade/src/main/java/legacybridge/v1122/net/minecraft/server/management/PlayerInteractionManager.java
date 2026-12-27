// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.server.management;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PlayerInteractionManager {
    /** Set by Tier 3 from the modern player's game mode. */
    public legacybridge.v1122.net.minecraft.world.GameType legacyBridgeGameType = legacybridge.v1122.net.minecraft.world.GameType.SURVIVAL;
    /** getGameType */
    public legacybridge.v1122.net.minecraft.world.GameType func_73081_b() { return legacyBridgeGameType; }
    public double getBlockReachDistance() { return legacyBridgeGameType == legacybridge.v1122.net.minecraft.world.GameType.CREATIVE ? 5.0D : 4.5D; }
    public PlayerInteractionManager() {}
    // ---- added by tools/stubgen --merge
    public void func_73080_a(legacybridge.v1122.net.minecraft.world.WorldServer p0) {
        legacybridge.facade.Stub.hit("PlayerInteractionManager.func_73080_a(Lnet/minecraft/world/WorldServer;)V");
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP field_73090_b;
    public boolean func_73083_d() {
        legacybridge.facade.Stub.hit("PlayerInteractionManager.func_73083_d()Z");
        return false;
    }
    public void func_180784_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1) {
        legacybridge.facade.Stub.hit("PlayerInteractionManager.func_180784_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)V");
    }
    public legacybridge.v1122.net.minecraft.util.EnumActionResult func_187251_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.item.ItemStack p2, legacybridge.v1122.net.minecraft.util.EnumHand p3, legacybridge.v1122.net.minecraft.util.math.BlockPos p4, legacybridge.v1122.net.minecraft.util.EnumFacing p5, float p6, float p7, float p8) {
        legacybridge.facade.Stub.hit("PlayerInteractionManager.func_187251_a(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/EnumHand;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;FFF)Lnet/minecraft/util/EnumActionResult;");
        return null;
    }
}
