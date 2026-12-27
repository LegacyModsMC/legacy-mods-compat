// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.oredict;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DyeUtils {
    /** in the ore dictionary under a dye name */
    public static boolean isDye(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return colorFromStack(p0).isPresent(); }
    /** the dye's colour, by its ore dictionary name ("dyeLightGray"), empty if it isn't one */
    public static java.util.Optional colorFromStack(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        if (!p0.func_190926_b()) for (int id : OreDictionary.getOreIDs(p0)) {
            int i = java.util.Arrays.asList(DYES).indexOf(OreDictionary.getOreName(id));
            if (i >= 0) return java.util.Optional.of(legacybridge.v1122.net.minecraft.item.EnumDyeColor.values()[i]);
        }
        return java.util.Optional.empty();
    }
    protected DyeUtils() {}
    private static final String[] DYES = {"dyeWhite", "dyeOrange", "dyeMagenta", "dyeLightBlue", "dyeYellow", "dyeLime", "dyePink", "dyeGray",
            "dyeLightGray", "dyeCyan", "dyePurple", "dyeBlue", "dyeBrown", "dyeGreen", "dyeRed", "dyeBlack"};
}
