// Hand-written to 1.12.2: the stars of a critical hit (Tinkers' hearts of damage fly the same way).
package legacybridge.v1122.net.minecraft.client.particle;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ParticleCrit extends Particle {
    float field_174839_a; // oSize
    protected ParticleCrit() {}
    protected ParticleCrit(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z, double dx, double dy, double dz, float scale) {
        super(world, x, y, z, 0, 0, 0);
        field_187129_i = field_187129_i * 0.1 + dx * 0.4;
        field_187130_j = field_187130_j * 0.1 + dy * 0.4;
        field_187131_k = field_187131_k * 0.1 + dz * 0.4;
        field_70552_h = field_70553_i = field_70551_j = (float) (Math.random() * 0.3 + 0.6);
        field_70544_f *= 0.75F * scale;
        field_174839_a = field_70544_f;
        field_70547_e = (int) ((int) (6.0 / (Math.random() * 0.8 + 0.6)) * scale);
        func_70536_a(65);
        func_189213_a();
    }
    /** renderParticle: it grows out of nothing */
    @Override public void func_180434_a(legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder b, legacybridge.v1122.net.minecraft.entity.Entity e, float partial, float rx, float rxz, float rz, float ryz, float rxy) {
        field_70544_f = field_174839_a * Math.clamp((field_70546_d + partial) / field_70547_e * 32F, 0F, 1F);
        super.func_180434_a(b, e, partial, rx, rxz, rz, ryz, rxy);
    }
    /** onUpdate */
    @Override public void func_189213_a() {
        field_187123_c = field_187126_f;
        field_187124_d = field_187127_g;
        field_187125_e = field_187128_h;
        if (field_70546_d++ >= field_70547_e) func_187112_i();
        func_187110_a(field_187129_i, field_187130_j, field_187131_k);
        field_70553_i *= 0.96F;
        field_70551_j *= 0.9F;
        field_187129_i *= 0.7;
        field_187130_j = field_187130_j * 0.7 - 0.02;
        field_187131_k *= 0.7;
    }
}
