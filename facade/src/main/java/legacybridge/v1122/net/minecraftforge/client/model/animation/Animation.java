// Forge 1.12.2's animation clock (hand-written): seconds since the world was first asked about, small enough for a float.
package legacybridge.v1122.net.minecraftforge.client.model.animation;

public enum Animation {
    INSTANCE;
    private static java.lang.ref.WeakReference<legacybridge.v1122.net.minecraft.world.World> world;
    private static long epoch;
    private static float partialTick;
    public static float getWorldTime(legacybridge.v1122.net.minecraft.world.World w) { return getWorldTime(w, 0); }
    public static float getWorldTime(legacybridge.v1122.net.minecraft.world.World w, float tickProgress) {
        if (world == null || world.get() != w) {
            epoch = w.func_82737_E();
            world = new java.lang.ref.WeakReference<>(w);
        }
        return (w.func_82737_E() - epoch + tickProgress) / 20;
    }
    public static float getPartialTickTime() { return partialTick; }
    public static void setClientPartialTickTime(float ticks) { partialTick = ticks; }
}
