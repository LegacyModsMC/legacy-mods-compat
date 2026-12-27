// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.init;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PotionTypes {
    public static legacybridge.v1122.net.minecraft.potion.PotionType field_185229_a = legacybridge.v1122.net.minecraft.potion.PotionType.legacyBridge("empty");
    public static legacybridge.v1122.net.minecraft.potion.PotionType field_185230_b = legacybridge.v1122.net.minecraft.potion.PotionType.legacyBridge("water");
    public static legacybridge.v1122.net.minecraft.potion.PotionType field_185231_c = legacybridge.v1122.net.minecraft.potion.PotionType.legacyBridge("mundane");
    public static legacybridge.v1122.net.minecraft.potion.PotionType field_185232_d = legacybridge.v1122.net.minecraft.potion.PotionType.legacyBridge("thick");
    public static legacybridge.v1122.net.minecraft.potion.PotionType field_185233_e = legacybridge.v1122.net.minecraft.potion.PotionType.legacyBridge("awkward");
    protected PotionTypes() {}
    /** The type of that name ("minecraft:water"); the empty one when it isn't one of these five */
    public static legacybridge.v1122.net.minecraft.potion.PotionType legacyBridgeByName(String name) {
        for (var t : new legacybridge.v1122.net.minecraft.potion.PotionType[] {field_185230_b, field_185231_c, field_185232_d, field_185233_e})
            if (t.getRegistryName().equals(new legacybridge.v1122.net.minecraft.util.ResourceLocation(name))) return t;
        return field_185229_a;
    }
}
