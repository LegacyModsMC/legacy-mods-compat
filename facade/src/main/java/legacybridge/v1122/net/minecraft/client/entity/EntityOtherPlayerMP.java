package legacybridge.v1122.net.minecraft.client.entity;

import com.mojang.authlib.GameProfile;

/** Another player, as this client sees them: what mods' packets name by entity id and their player layers draw. */
public class EntityOtherPlayerMP extends AbstractClientPlayer {
    private GameProfile profile;
    protected EntityOtherPlayerMP() {}
    public static EntityOtherPlayerMP legacyBridgeCreate(GameProfile profile, int entityId) {
        EntityOtherPlayerMP p = new EntityOtherPlayerMP();
        p.profile = profile;
        legacyBridgeInit(p);
        p.func_145769_d(entityId);
        return p;
    }
    @Override public GameProfile func_146103_bH() { return profile; }
    @Override public String func_70005_c_() { return profile.name(); }
}
