package legacybridge.v1122.net.minecraft.util;

/** 1.12.2's launcher session: the signed-in user's name and id (the game's own on a client; a fixed offline "Player" when there is none, e.g. a server). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Session {
    private com.mojang.authlib.GameProfile profile;
    private synchronized com.mojang.authlib.GameProfile profile() {
        if (profile != null) return profile;
        String[] u = legacybridge.facade.backend.Backend.Holder.get().sessionUser();
        if (u != null) return profile = new com.mojang.authlib.GameProfile(java.util.UUID.fromString(u[1]), u[0]);
        // not known yet (loading, or a server): the offline "Player", asked again next time
        return new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes("OfflinePlayer:Player".getBytes(java.nio.charset.StandardCharsets.UTF_8)), "Player");
    }
    /** getProfile */
    public com.mojang.authlib.GameProfile func_148256_e() { return profile(); }
    /** getPlayerID */
    public java.lang.String func_148255_b() { return profile().id().toString(); }
    /** getUsername */
    public java.lang.String func_111285_a() { return profile().name(); }
    protected Session() {}
    public static final Session INSTANCE = new Session();
}
