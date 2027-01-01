package legacybridge.v1122.net.minecraft.util;

import com.mojang.authlib.GameProfile;

/** 1.12.2's launcher session: the signed-in user's name and id (the game's own on a client; a fixed offline "Player" when there is none, e.g. a server). */
public class Session {
    private GameProfile profile;
    private synchronized GameProfile profile() {
        if (profile != null) return profile;
        String[] u = legacybridge.facade.backend.Backend.Holder.get().sessionUser();
        if (u != null) return profile = new GameProfile(java.util.UUID.fromString(u[1]), u[0]);
        // not known yet (loading, or a server): the offline "Player", asked again next time
        return new GameProfile(java.util.UUID.nameUUIDFromBytes("OfflinePlayer:Player".getBytes(java.nio.charset.StandardCharsets.UTF_8)), "Player");
    }
    /** getProfile */
    public GameProfile func_148256_e() { return profile(); }
    /** getPlayerID */
    public String func_148255_b() { return profile().id().toString(); }
    /** getUsername */
    public String func_111285_a() { return profile().name(); }
    protected Session() {}
    public static final Session INSTANCE = new Session();
}
