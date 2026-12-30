// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.init;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class MobEffects {
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76424_c;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76421_d;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76422_e;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76419_f;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76420_g;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76433_i;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76431_k;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76428_l;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76429_m;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76426_n;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76441_p;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76440_q;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76439_r;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76438_s;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76437_t;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76436_u;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_82731_v;
    protected MobEffects() {}

    // 1.12.2's effects by name (effects-1.12.2.tsv, from the 1.12.2 client jar); harmful ones as 1.12.2 flagged them
    static {
        java.util.Set<String> bad = java.util.Set.of("slowness", "mining_fatigue", "instant_damage", "nausea", "blindness", "hunger", "weakness", "poison", "wither", "unluck", "levitation");
        java.util.Map<String, String> ids = new java.util.HashMap<>();
        try (var in = new java.io.BufferedReader(new java.io.InputStreamReader(MobEffects.class.getResourceAsStream("/legacybridge/effects-1.12.2.tsv"), java.nio.charset.StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null; ) { String[] c = line.split("\t"); if (c.length == 2 && !line.startsWith("#")) ids.put(c[0], c[1]); }
        } catch (java.io.IOException | RuntimeException e) {
            org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("can't read the 1.12.2 effect table", e);
        }
        for (var f : MobEffects.class.getDeclaredFields()) {
            String id = ids.get(f.getName());
            if (id == null || f.getType() != legacybridge.v1122.net.minecraft.potion.Potion.class) continue;
            try { f.set(null, legacybridge.v1122.net.minecraft.potion.Potion.legacyBridgeVanilla(id, bad.contains(id), 0)); }
            catch (ReflectiveOperationException | RuntimeException e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("1.12.2 effect constant {} not set", f.getName(), e); }
        }
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76430_j;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_180152_w;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_188424_y;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_188425_z;
    public static legacybridge.v1122.net.minecraft.potion.Potion field_189112_A;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76444_x;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.potion.Potion field_188423_x;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76427_o;
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.potion.Potion field_76443_y;
}
