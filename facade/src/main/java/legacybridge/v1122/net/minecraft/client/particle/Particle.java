package legacybridge.v1122.net.minecraft.client.particle;

/** 1.12.2's particle: its motion runs here, the game draws it (backend LegacyParticles). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Particle {
    public double field_187123_c;
    public double field_187124_d;
    public double field_187125_e;
    public double field_187126_f;
    public double field_187127_g;
    public double field_187128_h;
    public java.util.Random field_187136_p = new java.util.Random();
    public int field_70546_d;
    public int field_70547_e;
    public float field_70544_f;
    public float field_70545_g;
    public float field_70552_h = 1F;
    public float field_70553_i = 1F;
    public float field_70551_j = 1F;
    public float field_82339_as = 1F;
    public Particle(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z) {
        field_187122_b = world;
        field_70548_b = field_187136_p.nextFloat() * 3F; // which quarter of a block's or item's texture a crumb shows
        field_70549_c = field_187136_p.nextFloat() * 3F;
        field_187126_f = field_187123_c = x;
        field_187127_g = field_187124_d = y;
        field_187128_h = field_187125_e = z;
        field_70544_f = (field_187136_p.nextFloat() * 0.5F + 0.5F) * 2F;
        field_70547_e = (int) (4F / (field_187136_p.nextFloat() * 0.9F + 0.1F));
    }
    public Particle(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z, double dx, double dy, double dz) {
        this(world, x, y, z);
        double mx = dx + (Math.random() * 2 - 1) * 0.4, my = dy + (Math.random() * 2 - 1) * 0.4, mz = dz + (Math.random() * 2 - 1) * 0.4;
        double f = (Math.random() + Math.random() + 1) * 0.15, len = Math.sqrt(mx * mx + my * my + mz * mz);
        field_187129_i = mx / len * f * 0.4;
        field_187130_j = my / len * f * 0.4 + 0.1;
        field_187131_k = mz / len * f * 0.4;
    }
    public legacybridge.v1122.net.minecraft.client.particle.Particle func_70543_e(float by) {
        field_187129_i *= by;
        field_187130_j = (field_187130_j - 0.1) * by + 0.1;
        field_187131_k *= by;
        return this;
    }
    public legacybridge.v1122.net.minecraft.client.particle.Particle func_70541_f(float by) {
        field_70544_f *= by;
        return this;
    }
    public void func_70538_b(float r, float g, float b) { field_70552_h = r; field_70553_i = g; field_70551_j = b; }
    /** onUpdate */
    public void func_189213_a() {
        field_187123_c = field_187126_f;
        field_187124_d = field_187127_g;
        field_187125_e = field_187128_h;
        if (field_70546_d++ >= field_70547_e) func_187112_i();
        field_187130_j -= 0.04 * field_70545_g;
        func_187110_a(field_187129_i, field_187130_j, field_187131_k);
        field_187129_i *= 0.98;
        field_187130_j *= 0.98;
        field_187131_k *= 0.98;
    }
    /** setParticleTexture. shortcut: not drawn (the generic particle sheet is) */
    public void func_187117_a(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite sprite) { field_187119_C = sprite; }
    /** setExpired */
    public void func_187112_i() { field_187133_m = true; }
    protected void func_187115_a(float width, float height) {} // setSize: particles don't collide here
    /** move. shortcut: through blocks */
    public void func_187110_a(double x, double y, double z) { field_187126_f += x; field_187127_g += y; field_187128_h += z; }
    protected Particle() {}
    // ---- added by tools/stubgen --merge
    public double field_187129_i;
    public double field_187130_j;
    public double field_187131_k;
    public int field_94054_b;
    public int field_94055_c;
    public static double field_70556_an;
    public static double field_70554_ao;
    public static double field_70555_ap;
    public void func_180434_a(legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder p0, legacybridge.v1122.net.minecraft.entity.Entity p1, float p2, float p3, float p4, float p5, float p6, float p7) {
        float u0 = field_94054_b / 16F, u1 = u0 + 0.0624375F, v0 = field_94055_c / 16F, v1 = v0 + 0.0624375F;
        if (field_187119_C != null) { u0 = field_187119_C.func_94209_e(); u1 = field_187119_C.func_94212_f(); v0 = field_187119_C.func_94206_g(); v1 = field_187119_C.func_94210_h(); }
        legacyBridgeQuad(p0, p2, p3, p4, p5, p6, p7, u0, u1, v0, v1); // renderParticle
    }
    /** The square facing the viewer. shortcut: never turned about its middle (particleAngle) */
    void legacyBridgeQuad(legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder b, float partial, float rx, float rxz, float rz, float ryz, float rxy, float u0, float u1, float v0, float v1) {
        double s = 0.1F * field_70544_f, x = field_187123_c + (field_187126_f - field_187123_c) * partial - field_70556_an, y = field_187124_d + (field_187127_g - field_187124_d) * partial - field_70554_ao, z = field_187125_e + (field_187128_h - field_187125_e) * partial - field_70555_ap;
        int light = func_189214_a(partial), sky = light >> 16 & 65535, block = light & 65535;
        float[][] c = {{-1, -1, u1, v1}, {-1, 1, u1, v0}, {1, 1, u0, v0}, {1, -1, u0, v1}};
        for (float[] k : c)
            b.func_181662_b(x + (rx * k[0] + ryz * k[1]) * s, y + rxz * k[1] * s, z + (rz * k[0] + rxy * k[1]) * s).func_187315_a(k[2], k[3]).func_181666_a(field_70552_h, field_70553_i, field_70551_j, field_82339_as).func_187314_a(sky, block).func_181675_d();
    }
    public int func_70537_b() { return 0; }
    public void func_70536_a(int index) { field_94054_b = index % 16; field_94055_c = index / 16; }
    public int func_189214_a(float p0) {
        legacybridge.facade.Stub.hit("Particle.func_189214_a(F)I");
        return 0;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.world.World field_187122_b;
    public boolean field_187132_l;
    public boolean field_190017_n;
    public boolean field_187133_m;
    public float field_70548_b;
    public float field_70549_c;
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite field_187119_C;
    public float field_190014_F;
    public float field_190015_G;
    public static legacybridge.v1122.net.minecraft.util.math.Vec3d field_190016_K;
    public void func_82338_g(float alpha) { field_82339_as = alpha; }
    public void func_187114_a(int age) { field_70547_e = age; }
    public void func_187109_b(double p0, double p1, double p2) {
        field_187126_f = p0; field_187127_g = p1; field_187128_h = p2; // setPosition
    }
    public boolean func_187113_k() {
        return !field_187133_m; // isAlive: a mod with its own particle engine (Thaumcraft) drops the dead on every tick
    }
    public legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB func_187116_l() {
        double x = field_187126_f, y = field_187127_g, z = field_187128_h; // getBoundingBox: 1.12.2's 0.2 cube standing on the position
        return new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(x - 0.1, y, z - 0.1, x + 0.1, y + 0.2, z + 0.1);
    }
    // ---- added by tools/stubgen --merge
    // ---- added by tools/stubgen --merge
}
