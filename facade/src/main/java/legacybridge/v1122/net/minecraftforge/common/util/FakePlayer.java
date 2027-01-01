package legacybridge.v1122.net.minecraftforge.common.util;

import com.mojang.authlib.GameProfile;

public class FakePlayer extends legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP {
    // Forge's fake player: a server-side player for machines that act as one (break, place, use items)
    private final GameProfile legacyBridgeProfile;
    public FakePlayer(legacybridge.v1122.net.minecraft.world.WorldServer world, GameProfile profile) {
        legacyBridgeProfile = profile;
        legacyBridgeUuid = profile.id();
        field_70170_p = world;
        field_71071_by = new legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer(this);
        field_71075_bZ = new legacybridge.v1122.net.minecraft.entity.player.PlayerCapabilities();
        field_71134_c = new legacybridge.v1122.net.minecraft.server.management.PlayerInteractionManager();
        legacyBridgeEyeHeight = 1.62F;
    }
    protected FakePlayer() { this(null, new GameProfile(java.util.UUID.randomUUID(), "[Minecraft]")); }
    @Override public GameProfile func_146103_bH() { return legacyBridgeProfile; }
    /** sendMessage: nobody to read it */
    @Override public void func_145747_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent text) {}
}
