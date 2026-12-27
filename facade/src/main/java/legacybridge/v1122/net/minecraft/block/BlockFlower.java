// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class BlockFlower extends legacybridge.v1122.net.minecraft.block.BlockBush {
    protected BlockFlower() {}
    // ---- added by tools/stubgen --merge
    public enum EnumFlowerColor {
        YELLOW, RED;
        /** getBlock */
        public legacybridge.v1122.net.minecraft.block.BlockFlower func_180346_a() { return this == YELLOW ? legacybridge.v1122.net.minecraft.init.Blocks.field_150327_N : legacybridge.v1122.net.minecraft.init.Blocks.field_150328_O; }
    }
    public enum EnumFlowerType implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        DANDELION, POPPY, BLUE_ORCHID, ALLIUM, HOUSTONIA, RED_TULIP, ORANGE_TULIP, WHITE_TULIP, PINK_TULIP, OXEYE_DAISY;
        /** getBlockType (colour) */
        public legacybridge.v1122.net.minecraft.block.BlockFlower.EnumFlowerColor func_176964_a() { return this == DANDELION ? EnumFlowerColor.YELLOW : EnumFlowerColor.RED; }
        /** getMeta: 0 for the dandelion and the poppy, then on through the red ones */
        public int func_176968_b() { return Math.max(0, ordinal() - 1); }
        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }
        public String toString() { return func_176610_l(); }
    }
    /** getTypeProperty: the vanilla flower's "type", as VanillaContent built it from the 1.12.2 data */
    public legacybridge.v1122.net.minecraft.block.properties.IProperty func_176494_l() {
        for (Object p : func_176194_O().func_177623_d())
            if (((legacybridge.v1122.net.minecraft.block.properties.IProperty) p).func_177701_a().equals("type")) return (legacybridge.v1122.net.minecraft.block.properties.IProperty) p;
        return null;
    }
}
