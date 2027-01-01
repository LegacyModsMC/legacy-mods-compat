package legacybridge.v1122.net.minecraftforge.fluids;

public class BlockFluidFinite extends BlockFluidBase {
    public BlockFluidFinite(Fluid p0, legacybridge.v1122.net.minecraft.block.material.Material p1) {
        super(p0, p1);
    }
    protected BlockFluidFinite() { super(null, null); }
    @Override public int getMaxRenderHeightMeta() { return 15; }
}
