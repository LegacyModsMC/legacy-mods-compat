package legacybridge.v1122.net.minecraftforge.common.util;

public class FakePlayerFactory {
    private static final java.util.Map<String, FakePlayer> PLAYERS = new java.util.concurrent.ConcurrentHashMap<>();
    /** get: one fake player per profile, moved to the asking world */
    public static FakePlayer get(legacybridge.v1122.net.minecraft.world.WorldServer world, com.mojang.authlib.GameProfile profile) {
        var p = PLAYERS.computeIfAbsent(profile.id() + "/" + profile.name(), k -> new FakePlayer(world, profile));
        p.field_70170_p = world;
        return p;
    }
    /** getMinecraft: the shared "[Minecraft]" one */
    public static FakePlayer getMinecraft(legacybridge.v1122.net.minecraft.world.WorldServer world) {
        return get(world, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("41C82C87-7AfB-4024-BA57-13D2C99CAE77"), "[Minecraft]"));
    }
    protected FakePlayerFactory() {}
}
