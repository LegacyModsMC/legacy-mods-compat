package legacybridge.v1122.net.minecraft.server.management;

import legacybridge.v1122.net.minecraft.world.GameType;

public class PlayerInteractionManager {
    /** Set by Tier 3 from the modern player's game mode. */
    public GameType legacyBridgeGameType = GameType.SURVIVAL;
    /** getGameType */
    public GameType func_73081_b() { return legacyBridgeGameType; }
    public double getBlockReachDistance() { return legacyBridgeGameType == GameType.CREATIVE ? 5.0D : 4.5D; }
    public PlayerInteractionManager() {}
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP field_73090_b;
    /** processRightClickBlock: the click a real player makes with that hand */
    public legacybridge.v1122.net.minecraft.util.EnumActionResult func_187251_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.item.ItemStack p2, legacybridge.v1122.net.minecraft.util.EnumHand p3, legacybridge.v1122.net.minecraft.util.math.BlockPos p4, legacybridge.v1122.net.minecraft.util.EnumFacing p5, float p6, float p7, float p8) { return legacybridge.facade.backend.Backend.Holder.get().useItemOn(p0, p3, p4, p5, p6, p7, p8); }
}
