// Hand-written to 1.12.2: block crumbs that fly just as they are told.
package legacybridge.v1122.net.minecraft.client.particle;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ParticleBlockDust extends ParticleDigging {
    protected ParticleBlockDust() {}
    protected ParticleBlockDust(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z, double dx, double dy, double dz, legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        super(world, x, y, z, dx, dy, dz, state);
        field_187129_i = dx;
        field_187130_j = dy;
        field_187131_k = dz;
    }
}
