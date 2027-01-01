package legacybridge.v1122.net.minecraft.util;

public enum Rotation {
    NONE, CLOCKWISE_90, CLOCKWISE_180, COUNTERCLOCKWISE_90;
    /** add */
    public Rotation func_185830_a(Rotation p0) { return values()[(ordinal() + p0.ordinal()) % 4]; }
    /** rotate */
    public EnumFacing func_185831_a(EnumFacing p0) {
        if (p0.func_176740_k() == EnumFacing.Axis.Y) return p0;
        return switch (this) { case CLOCKWISE_90 -> p0.func_176746_e(); case CLOCKWISE_180 -> p0.func_176734_d(); case COUNTERCLOCKWISE_90 -> p0.func_176735_f(); default -> p0; };
    }
}
