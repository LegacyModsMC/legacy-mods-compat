// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SoundType {
    public static final SoundType field_185848_a = new SoundType(1F, 1F, null, null, null, null, null); // WOOD
    public static final SoundType field_185849_b = new SoundType(1F, 1F, null, null, null, null, null); // GROUND
    public static final SoundType field_185850_c = new SoundType(1F, 1F, null, null, null, null, null); // PLANT
    public static final SoundType field_185851_d = new SoundType(1F, 1F, null, null, null, null, null); // STONE
    public static final SoundType field_185852_e = new SoundType(1F, 1.5F, null, null, null, null, null); // METAL
    public static final SoundType field_185853_f = new SoundType(1F, 1F, null, null, null, null, null); // GLASS
    public static final SoundType field_185854_g = new SoundType(1F, 1F, null, null, null, null, null); // CLOTH
    public static final SoundType field_185855_h = new SoundType(1F, 1F, null, null, null, null, null); // SAND
    public static final SoundType field_185856_i = new SoundType(1F, 1F, null, null, null, null, null); // SNOW
    public static final SoundType field_185857_j = new SoundType(1F, 1F, null, null, null, null, null); // LADDER
    public static final SoundType field_185858_k = new SoundType(0.3F, 1F, null, null, null, null, null); // ANVIL
    public static final SoundType field_185859_l = new SoundType(1F, 1F, null, null, null, null, null); // SLIME

    // shortcut: sound events are null (no vanilla SoundEvent values in the facade yet); add them when a mod plays a block sound.
    public final float field_185860_m; // volume
    public final float field_185861_n; // pitch
    private final legacybridge.v1122.net.minecraft.util.SoundEvent breakSound, stepSound, placeSound, hitSound, fallSound;

    public SoundType(float volume, float pitch, legacybridge.v1122.net.minecraft.util.SoundEvent breakSound, legacybridge.v1122.net.minecraft.util.SoundEvent stepSound,
                     legacybridge.v1122.net.minecraft.util.SoundEvent placeSound, legacybridge.v1122.net.minecraft.util.SoundEvent hitSound, legacybridge.v1122.net.minecraft.util.SoundEvent fallSound) {
        this.field_185860_m = volume; this.field_185861_n = pitch;
        this.breakSound = breakSound; this.stepSound = stepSound; this.placeSound = placeSound; this.hitSound = hitSound; this.fallSound = fallSound;
    }
    public float func_185843_a() { return field_185860_m; }
    public float func_185847_b() { return field_185861_n; }
    public legacybridge.v1122.net.minecraft.util.SoundEvent func_185844_d() { return stepSound; }
    public legacybridge.v1122.net.minecraft.util.SoundEvent func_185841_e() { return placeSound; }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.util.SoundEvent func_185845_c() {
        legacybridge.facade.Stub.hit("SoundType.func_185845_c()Lnet/minecraft/util/SoundEvent;");
        return null;
    }
}
