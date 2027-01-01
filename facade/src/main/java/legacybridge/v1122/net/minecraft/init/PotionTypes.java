package legacybridge.v1122.net.minecraft.init;

import legacybridge.v1122.net.minecraft.potion.PotionType;

public class PotionTypes {
    public static PotionType field_185229_a = PotionType.legacyBridge("empty");
    public static PotionType field_185230_b = PotionType.legacyBridge("water");
    public static PotionType field_185231_c = PotionType.legacyBridge("mundane");
    public static PotionType field_185232_d = PotionType.legacyBridge("thick");
    public static PotionType field_185233_e = PotionType.legacyBridge("awkward");
    protected PotionTypes() {}
    /** The type of that name ("minecraft:water"); the empty one when it isn't one of these five */
    public static PotionType legacyBridgeByName(String name) {
        for (var t : new PotionType[] {field_185230_b, field_185231_c, field_185232_d, field_185233_e})
            if (t.getRegistryName().equals(new legacybridge.v1122.net.minecraft.util.ResourceLocation(name))) return t;
        return field_185229_a;
    }
}
