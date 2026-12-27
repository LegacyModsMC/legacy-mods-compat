package legacybridge.v1122.net.minecraft.world;

/** 1.12.2's own provider of dimension 1; mods compare the class (a spawner keeps settings per provider class). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldProviderEnd extends legacybridge.v1122.net.minecraft.world.WorldProvider {
    public WorldProviderEnd() {}
    /** canRespawnHere: beds explode here */
    @Override public boolean func_76567_e() { return false; }
    /** isSurfaceWorld */
    @Override public boolean func_76569_d() { return false; }
    /** hasSkyLight */
    @Override public boolean func_191066_m() { return false; }
}
