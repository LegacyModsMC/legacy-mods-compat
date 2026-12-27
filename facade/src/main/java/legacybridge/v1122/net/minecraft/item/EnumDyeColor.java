// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public enum EnumDyeColor implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
    // colorValue per dye, from the 1.12.2 jar (tools/vanilladump "dye" rows).
    WHITE(16383998),
    ORANGE(16351261),
    MAGENTA(13061821),
    LIGHT_BLUE(3847130),
    YELLOW(16701501),
    LIME(8439583),
    PINK(15961002),
    GRAY(4673362),
    SILVER(10329495),
    CYAN(1481884),
    PURPLE(8991416),
    BLUE(3949738),
    BROWN(8606770),
    GREEN(6192150),
    RED(11546150),
    BLACK(1908001);

    private final int field_193351_w;        // colorValue
    private final float[] field_193352_x;    // colorComponentValues
    EnumDyeColor(int colorValue) {
        field_193351_w = colorValue;
        field_193352_x = new float[]{(colorValue >> 16 & 255) / 255.0F, (colorValue >> 8 & 255) / 255.0F, (colorValue & 255) / 255.0F};
    }
    /** getMetadata */
    public int func_176765_a() { return ordinal(); }
    /** getColorValue */
    public int func_193350_e() { return field_193351_w; }
    /** getName: the 1.12.2 serialized name (checked against the 1.12.2 reference jar) */
    public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }
    public String toString() { return func_176610_l(); }
    /** getDyeDamage: dye item metadata (black = 0 ... white = 15) */
    public int func_176767_b() { return 15 - ordinal(); }
    /** getColorComponentValues: RGB in 0..1 (the live array, as 1.12.2) */
    public float[] func_193349_f() { return field_193352_x; }
    // ---- added by tools/stubgen --merge
    /** getUnlocalizedName ("dyeName"): light blue is camel case in 1.12.2 */
    public java.lang.String func_176762_d() { return this == LIGHT_BLUE ? "lightBlue" : func_176610_l(); }
    /** byDyeDamage: dye item damage is 15 - metadata (0 is black ink) */
    public static EnumDyeColor func_176766_a(int damage) { return values()[15 - Math.floorMod(damage, 16)]; }
    /** byMetadata (ProjectE's alchemical bag colours) */
    public static EnumDyeColor func_176764_b(int meta) { return values()[Math.floorMod(meta, 16)]; }
}
