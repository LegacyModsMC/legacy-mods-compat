package legacybridge.v1122.net.minecraft.world.gen.layer;

/** A zoom with ragged edges. shortcut: as GenLayerZoom, not 1.12.2's own picking. */
public class GenLayerFuzzyZoom extends GenLayerZoom {
    public GenLayerFuzzyZoom(long salt, GenLayer parent) { super(salt, parent); }
    protected GenLayerFuzzyZoom() {}
}
