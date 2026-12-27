package legacybridge.v1122.net.minecraft.client.particle;

/** 1.12.2's portal particle: drifts out and back to where it began, rising. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ParticlePortal extends legacybridge.v1122.net.minecraft.client.particle.Particle {
    private double originX, originY, originZ;
    protected ParticlePortal(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z, double dx, double dy, double dz) {
        super(world, x, y, z, dx, dy, dz);
        field_187129_i = dx;
        field_187130_j = dy;
        field_187131_k = dz;
        originX = x;
        originY = y;
        originZ = z;
        float f = field_187136_p.nextFloat() * 0.6F + 0.4F;
        field_70544_f = field_187136_p.nextFloat() * 0.2F + 0.5F;
        field_70552_h = f * 0.9F;
        field_70553_i = f * 0.3F;
        field_70551_j = f;
        field_70547_e = (int) (Math.random() * 10) + 40;
        func_70536_a((int) (Math.random() * 8));
    }
    protected ParticlePortal() {}
    @Override public void func_189213_a() {
        field_187123_c = field_187126_f;
        field_187124_d = field_187127_g;
        field_187125_e = field_187128_h;
        float age = (float) field_70546_d / field_70547_e, out = 1F - (-age + age * age * 2F);
        field_187126_f = originX + field_187129_i * out;
        field_187127_g = originY + field_187130_j * out + (1F - age);
        field_187128_h = originZ + field_187131_k * out;
        if (field_70546_d++ >= field_70547_e) func_187112_i();
    }
}
