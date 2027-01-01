package legacybridge.v1122.net.minecraft.util;

public enum BlockRenderLayer {
    SOLID, CUTOUT_MIPPED, CUTOUT, TRANSLUCENT;
    public String toString() { return switch (this) { case SOLID -> "Solid"; case CUTOUT_MIPPED -> "Mipped Cutout"; case CUTOUT -> "Cutout"; case TRANSLUCENT -> "Translucent"; }; } // vanilla layerName
}
