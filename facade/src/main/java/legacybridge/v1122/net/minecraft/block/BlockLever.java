package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.util.EnumFacing;

/** 1.12.2's lever: its orientation enum and FACING property, which mods' rotation code uses. shortcut: the lever block itself is today's. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockLever extends legacybridge.v1122.net.minecraft.block.Block {
    /** FACING */
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176360_a = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("facing", EnumOrientation.class);
    /** POWERED */
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyBool field_176359_b = legacybridge.v1122.net.minecraft.block.properties.PropertyBool.func_177716_a("powered");
    protected BlockLever() {}

    public enum EnumOrientation implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        DOWN_X(0, "down_x", EnumFacing.DOWN), EAST(1, "east", EnumFacing.EAST), WEST(2, "west", EnumFacing.WEST), SOUTH(3, "south", EnumFacing.SOUTH),
        NORTH(4, "north", EnumFacing.NORTH), UP_Z(5, "up_z", EnumFacing.UP), UP_X(6, "up_x", EnumFacing.UP), DOWN_Z(7, "down_z", EnumFacing.DOWN);

        private final int meta;
        private final String name;
        private final EnumFacing facing;
        EnumOrientation(int meta, String name, EnumFacing facing) { this.meta = meta; this.name = name; this.facing = facing; }

        /** getMetadata */
        public int func_176855_a() { return meta; }
        /** getFacing */
        public EnumFacing func_176852_c() { return facing; }
        /** getName */
        public String func_176610_l() { return name; }
        @Override public String toString() { return name; }
        /** byMetadata */
        public static EnumOrientation func_176853_a(int meta) { return values()[meta < 0 || meta >= 8 ? 0 : meta]; }

        /** forFacings: the side clicked and, on a floor or ceiling, the placer's facing axis */
        public static EnumOrientation func_176856_a(EnumFacing clickedSide, EnumFacing entityFacing) {
            switch (clickedSide) {
                case DOWN: return axis(entityFacing, DOWN_X, DOWN_Z);
                case UP: return axis(entityFacing, UP_X, UP_Z);
                case NORTH: return NORTH;
                case SOUTH: return SOUTH;
                case WEST: return WEST;
                case EAST: return EAST;
                default: throw new IllegalArgumentException("Invalid facing: " + clickedSide);
            }
        }
        private static EnumOrientation axis(EnumFacing f, EnumOrientation x, EnumOrientation z) {
            if (f == EnumFacing.EAST || f == EnumFacing.WEST) return x;
            if (f == EnumFacing.NORTH || f == EnumFacing.SOUTH) return z;
            throw new IllegalArgumentException("Invalid entityFacing " + f + " for facing " + x.facing);
        }
    }
    /** isFullCube */
    public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
}
