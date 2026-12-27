// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.potion;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PotionType extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl {
    // shortcut: empty; the vanilla potion types are not modelled (Thaumcraft iterates it to assign potion aspects)
    public static legacybridge.v1122.net.minecraft.util.registry.RegistryNamespacedDefaultedByKey field_185176_a = new legacybridge.v1122.net.minecraft.util.registry.RegistryNamespacedDefaultedByKey(new legacybridge.v1122.net.minecraft.util.ResourceLocation("empty"));
    protected PotionType() {}
    /** One of the types without effects (PotionTypes) */
    public static PotionType legacyBridge(String name) { var t = new PotionType(); t.setRegistryName(new legacybridge.v1122.net.minecraft.util.ResourceLocation(name)); return t; }
}
