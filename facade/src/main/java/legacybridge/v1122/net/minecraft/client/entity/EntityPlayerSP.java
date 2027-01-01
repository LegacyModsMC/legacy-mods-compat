package legacybridge.v1122.net.minecraft.client.entity;

import legacybridge.facade.backend.Backend;

public class EntityPlayerSP extends AbstractClientPlayer {
    public legacybridge.v1122.net.minecraft.client.network.NetHandlerPlayClient field_71174_a;
    protected EntityPlayerSP() {}
    /** closeScreen: the client's window closes (ProjectE's transmutation tablet closes itself on Esc this way) */
    @Override public void func_71053_j() { Backend.Holder.get().closeClientScreen(); }
    /** getGameProfile, getName: the signed-in user's */
    @Override public com.mojang.authlib.GameProfile func_146103_bH() { return legacybridge.v1122.net.minecraft.util.Session.INSTANCE.func_148256_e(); }
    @Override public String func_70005_c_() { return func_146103_bH().name(); }
    /** isUser: this client's own player (it steers what it rides) */
    @Override public boolean func_175144_cb() { return true; }
    /** The client player legacy windows see (D17). shortcut: an empty inventory of its own, like BridgedPlayer's; the modern screen shows the real items. */
    public static EntityPlayerSP legacyBridgeCreate() {
        EntityPlayerSP p = new EntityPlayerSP();
        legacyBridgeInit(p);
        return p;
    }
    public legacybridge.v1122.net.minecraft.util.MovementInput field_71158_b;
    public int func_184840_I() {
        return Backend.Holder.get().clientPermissionLevel();
    }
    public float field_71154_f;
    public float field_71155_g;
    public float field_71163_h;
    public float field_71164_i;
    /** sendChatMessage: said in chat, or run as a command when it starts with a slash */
    public void func_71165_d(String text) { Backend.Holder.get().sendChat(text); }
}
