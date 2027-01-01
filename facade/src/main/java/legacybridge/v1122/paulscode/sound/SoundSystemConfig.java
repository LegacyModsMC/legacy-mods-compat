package legacybridge.v1122.paulscode.sound;

public class SoundSystemConfig {
    public static Object THREAD_SYNC = new Object(); // mods lock on it around several calls
    /** The modern engine manages its own channels. */
    public static void setNumberNormalChannels(int p0) {}
    public static void setNumberStreamingChannels(int p0) {}
    protected SoundSystemConfig() {}
}
