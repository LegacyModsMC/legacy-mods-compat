package legacybridge.v1122.net.minecraft.block;

public class BlockRedstoneComparator extends BlockRedstoneDiode implements ITileEntityProvider {
    protected BlockRedstoneComparator() {}

    public enum Mode implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        COMPARE, SUBTRACT;
    }
}
