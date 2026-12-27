// Hand-written to 1.12.2: a crumb of an item (slime, a broken tool).
package legacybridge.v1122.net.minecraft.client.particle;

import legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.world.World;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ParticleBreaking extends Particle {
    protected ParticleBreaking() {}
    protected ParticleBreaking(World world, double x, double y, double z, double dx, double dy, double dz, Item item, int meta) {
        this(world, x, y, z, item, meta);
        field_187129_i = field_187129_i * 0.1 + dx;
        field_187130_j = field_187130_j * 0.1 + dy;
        field_187131_k = field_187131_k * 0.1 + dz;
    }
    protected ParticleBreaking(World world, double x, double y, double z, Item item) { this(world, x, y, z, item, 0); }
    protected ParticleBreaking(World world, double x, double y, double z, Item item, int meta) {
        super(world, x, y, z, 0, 0, 0);
        func_187117_a(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_175599_af().func_175037_a().func_178087_a(item, meta));
        field_70545_g = 1.0F; // a snow block's
        field_70544_f /= 2.0F;
    }
    /** getFXLayer: the block and item textures */
    @Override public int func_70537_b() { return 1; }
    /** renderParticle */
    @Override public void func_180434_a(BufferBuilder b, legacybridge.v1122.net.minecraft.entity.Entity e, float partial, float rx, float rxz, float rz, float ryz, float rxy) { crumb(this, b, partial, rx, rxz, rz, ryz, rxy); }

    /** A quarter of the particle's texture, by its jitter. */
    static void crumb(Particle p, BufferBuilder b, float partial, float rx, float rxz, float rz, float ryz, float rxy) {
        var s = p.field_187119_C;
        if (s == null) return;
        p.legacyBridgeQuad(b, partial, rx, rxz, rz, ryz, rxy, s.func_94214_a(p.field_70548_b * 4F), s.func_94214_a((p.field_70548_b + 1F) * 4F), s.func_94207_b(p.field_70549_c * 4F), s.func_94207_b((p.field_70549_c + 1F) * 4F));
    }
}
