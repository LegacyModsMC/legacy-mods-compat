// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.particle;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ParticleManager {
    public void func_78873_a(legacybridge.v1122.net.minecraft.client.particle.Particle p0) {
        if (p0 != null) legacybridge.facade.backend.Backend.Holder.get().legacyParticle(p0);
    }
    protected ParticleManager() {}
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.ResourceLocation field_110737_b = new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/particle/particles.png");
    // ---- added by tools/stubgen --merge
    // shortcut: always empty (legacy particles are not drawn through here), so no particle passes through a Portal Gun portal; fill it when addEffect is bridged
    public java.util.ArrayDeque[][] field_78876_b = {{new java.util.ArrayDeque(), new java.util.ArrayDeque()}, {new java.util.ArrayDeque(), new java.util.ArrayDeque()}, {new java.util.ArrayDeque(), new java.util.ArrayDeque()}, {new java.util.ArrayDeque(), new java.util.ArrayDeque()}};
    public void func_180533_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0, legacybridge.v1122.net.minecraft.block.state.IBlockState p1) {
        legacybridge.facade.Stub.hit("ParticleManager.func_180533_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)V");
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.particle.Particle func_178927_a(int p0, double p1, double p2, double p3, double p4, double p5, double p6, int[] p7) {
        legacybridge.facade.Stub.hit("ParticleManager.func_178927_a(IDDDDDD[I)Lnet/minecraft/client/particle/Particle;");
        return null;
    }
}
