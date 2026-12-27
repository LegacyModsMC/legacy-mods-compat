// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public enum BlockRenderLayer {
    SOLID, CUTOUT_MIPPED, CUTOUT, TRANSLUCENT;
    // ---- added by tools/stubgen --merge
    public java.lang.String toString() { return switch (this) { case SOLID -> "Solid"; case CUTOUT_MIPPED -> "Mipped Cutoff"; case CUTOUT -> "Cutout"; case TRANSLUCENT -> "Translucent"; }; } // vanilla layerName
}
