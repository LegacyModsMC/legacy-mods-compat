// Hand-written to 1.12.2's CooldownTracker (drafted by the local model, reviewed). shortcut: ticks come from the wall clock, not the server's tick count.
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CooldownTracker {
    private final java.util.Map<legacybridge.v1122.net.minecraft.item.Item, long[]> map =
        new java.util.IdentityHashMap<>();

    private long now() {
        return System.nanoTime() / 50_000_000L;
    }

    public synchronized boolean func_185141_a(legacybridge.v1122.net.minecraft.item.Item item) {
        return func_185143_a(item, 0F) > 0;
    }

    public synchronized float func_185143_a(legacybridge.v1122.net.minecraft.item.Item item, float partialTicks) {
        long[] ticks = map.get(item);
        if (ticks == null) return 0F;
        long start = ticks[0], end = ticks[1];
        if (end <= now()) return 0F;
        float total = end - start;
        if (total <= 0) return 0F;
        float ratio = (end - (now() + partialTicks)) / total;
        return java.lang.Math.max(0F, java.lang.Math.min(1F, ratio));
    }

    public synchronized void func_185144_a() {
        long current = now();
        java.util.Iterator<java.util.Map.Entry<legacybridge.v1122.net.minecraft.item.Item, long[]>> it = map.entrySet().iterator();
        while (it.hasNext()) {
            java.util.Map.Entry<legacybridge.v1122.net.minecraft.item.Item, long[]> e = it.next();
            long end = e.getValue()[1];
            if (end <= current) {
                it.remove();
            }
        }
    }

    public synchronized void func_185145_a(legacybridge.v1122.net.minecraft.item.Item item, int ticks) {
        long start = now();
        long end = start + ticks;
        map.put(item, new long[]{start, end});
    }

    protected synchronized void func_185146_c(legacybridge.v1122.net.minecraft.item.Item item) {
        map.remove(item);
    }

    public CooldownTracker() {}
}
