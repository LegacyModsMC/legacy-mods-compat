// Hand-written to 1.12.2: a crumb of a block.
package legacybridge.v1122.net.minecraft.client.particle;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ParticleDigging extends Particle {
    private IBlockState field_174847_a; // sourceState
    private BlockPos field_181019_az;   // sourcePos
    protected ParticleDigging() {}
    protected ParticleDigging(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z, double dx, double dy, double dz, IBlockState state) {
        super(world, x, y, z, dx, dy, dz);
        field_174847_a = state;
        func_187117_a(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_175602_ab().func_175023_a().func_178122_a(state));
        field_70545_g = state.func_177230_c().field_149763_I;
        field_70552_h = field_70553_i = field_70551_j = 0.6F;
        field_70544_f /= 2.0F;
    }
    public IBlockState legacyBridgeState() { return field_174847_a; }
    public BlockPos legacyBridgePos() { return field_181019_az; }
    /** setBlockPos: grass and leaves take their place's colour (the backend tints it) */
    public ParticleDigging func_174846_a(BlockPos pos) { field_181019_az = pos; return this; }
    /** init */
    public ParticleDigging func_174845_l() { return func_174846_a(new BlockPos(field_187126_f, field_187127_g, field_187128_h)); }
    /** getFXLayer: the block textures */
    @Override public int func_70537_b() { return 1; }
    /** renderParticle: a quarter of the block's texture */
    @Override public void func_180434_a(BufferBuilder b, legacybridge.v1122.net.minecraft.entity.Entity e, float partial, float rx, float rxz, float rz, float ryz, float rxy) { ParticleBreaking.crumb(this, b, partial, rx, rxz, rz, ryz, rxy); }
}
