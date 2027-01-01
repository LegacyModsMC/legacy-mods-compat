package legacybridge.v1122.net.minecraft.client.particle;

import java.util.ArrayDeque;

public class ParticleManager {
    public void func_78873_a(Particle p0) {
        if (p0 != null) legacybridge.facade.backend.Backend.Holder.get().legacyParticle(p0);
    }
    protected ParticleManager() {}
    public static legacybridge.v1122.net.minecraft.util.ResourceLocation field_110737_b = new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/particle/particles.png");
    // shortcut: always empty (legacy particles are not drawn through here), so no particle passes through a Portal Gun portal; fill it when addEffect is bridged
    public ArrayDeque[][] field_78876_b = {{new ArrayDeque(), new ArrayDeque()}, {new ArrayDeque(), new ArrayDeque()}, {new ArrayDeque(), new ArrayDeque()}, {new ArrayDeque(), new ArrayDeque()}};
    public Particle func_178927_a(int p0, double p1, double p2, double p3, double p4, double p5, double p6, int[] p7) {
        // spawnEffectParticle: a block's crumb, which the mod then changes (Logistics Pipes)
        var type = legacybridge.v1122.net.minecraft.util.EnumParticleTypes.values()[p0];
        if (type == legacybridge.v1122.net.minecraft.util.EnumParticleTypes.BLOCK_CRACK && p7.length > 0) {
            var crumb = new ParticleDigging(legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71441_e, p1, p2, p3, p4, p5, p6, legacybridge.v1122.net.minecraft.block.Block.func_176220_d(p7[0])).func_174845_l();
            func_78873_a(crumb);
            return crumb;
        }
        legacybridge.facade.Stub.hit("ParticleManager.func_178927_a(IDDDDDD[I)Lnet/minecraft/client/particle/Particle;");
        return null;
    }
}
