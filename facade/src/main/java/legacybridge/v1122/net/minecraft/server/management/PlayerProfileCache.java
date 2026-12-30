package legacybridge.v1122.net.minecraft.server.management;

import com.mojang.authlib.GameProfile;
import legacybridge.facade.backend.Backend;

/** 1.12.2's remembered player names and ids (CodeChickenLib asks whether an absent player is an operator), answered by today's cache. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PlayerProfileCache {
    public static final PlayerProfileCache LEGACY_BRIDGE = new PlayerProfileCache();
    /** usernameToProfileEntryMap: lower-case name to entry, only names already known. shortcut: lookups only, going through it finds nothing */
    public java.util.Map field_152661_c = new java.util.HashMap<Object, Object>() {
        @Override public Object get(Object name) {
            GameProfile p = Backend.Holder.get().profile((String) name, false);
            return p == null ? null : new ProfileEntry(p);
        }
        @Override public boolean containsKey(Object name) { return get(name) != null; }
    };
    public PlayerProfileCache(com.mojang.authlib.GameProfileRepository p0, java.io.File p1) {}
    protected PlayerProfileCache() {}
    /** getGameProfileForUsername: asks Mojang for a name not seen before, as 1.12.2 did */
    public GameProfile func_152655_a(String name) { return Backend.Holder.get().profile(name, true); }
    /** getProfileByUUID: known players only */
    public GameProfile func_152652_a(java.util.UUID id) { return Backend.Holder.get().profile(id); }

    public static class ProfileEntry {
        private final GameProfile profile;
        ProfileEntry(GameProfile profile) { this.profile = profile; }
        protected ProfileEntry() { this(null); }
        public GameProfile func_152668_a() { return profile; }
    }
}
