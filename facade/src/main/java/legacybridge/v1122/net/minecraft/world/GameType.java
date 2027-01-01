package legacybridge.v1122.net.minecraft.world;

public enum GameType {
    NOT_SET, SURVIVAL, CREATIVE, ADVENTURE, SPECTATOR;
    /** isCreative */
    public boolean func_77145_d() { return this == CREATIVE; }
}
