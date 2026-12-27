// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FakePlayerFactory {
    private static final java.util.Map<String, legacybridge.v1122.net.minecraftforge.common.util.FakePlayer> PLAYERS = new java.util.concurrent.ConcurrentHashMap<>();
    /** get: one fake player per profile, moved to the asking world */
    public static legacybridge.v1122.net.minecraftforge.common.util.FakePlayer get(legacybridge.v1122.net.minecraft.world.WorldServer world, com.mojang.authlib.GameProfile profile) {
        var p = PLAYERS.computeIfAbsent(profile.id() + "/" + profile.name(), k -> new legacybridge.v1122.net.minecraftforge.common.util.FakePlayer(world, profile));
        p.field_70170_p = world;
        return p;
    }
    /** getMinecraft: the shared "[Minecraft]" one */
    public static legacybridge.v1122.net.minecraftforge.common.util.FakePlayer getMinecraft(legacybridge.v1122.net.minecraft.world.WorldServer world) {
        return get(world, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("41C82C87-7AfB-4024-BA57-13D2C99CAE77"), "[Minecraft]"));
    }
    protected FakePlayerFactory() {}
}
