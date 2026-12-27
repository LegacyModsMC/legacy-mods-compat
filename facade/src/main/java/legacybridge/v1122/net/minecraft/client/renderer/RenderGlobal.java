// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderGlobal implements legacybridge.v1122.net.minecraft.world.IWorldEventListener, legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    public void func_72731_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.util.math.RayTraceResult p1, int p2, float p3) {
        // drawSelectionBox. shortcut: only while the world is drawn (RenderWorldLastEvent), in the game's own outline colour
        if (p2 != 0 || p1 == null || p1.field_72313_a != legacybridge.v1122.net.minecraft.util.math.RayTraceResult.Type.BLOCK) return;
        var at = p1.func_178782_a();
        legacybridge.facade.client.LegacyWorldRender.outline(at.func_177958_n(), at.func_177956_o(), at.func_177952_p());
    }
    public static void func_189697_a(legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB p0, float p1, float p2, float p3, float p4) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_189697_a(Lnet/minecraft/util/math/AxisAlignedBB;FFFF)V");
    }
    protected RenderGlobal() {}
    // ---- added by tools/stubgen --merge
    public static void func_189694_a(double p0, double p1, double p2, double p3, double p4, double p5, float p6, float p7, float p8, float p9) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_189694_a(DDDDDDFFFF)V");
    }
    // ---- added by tools/stubgen --merge
    public void func_72712_a() {
        legacybridge.facade.Stub.hit("RenderGlobal.func_72712_a()V");
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.Minecraft field_72777_q;
    public legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager field_175010_j;
    public legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient field_72769_h;
    public java.util.List field_72755_R;
    public java.util.Set field_181024_n;
    public legacybridge.v1122.net.minecraft.client.renderer.ViewFrustum field_175008_n;
    public int field_72773_u;
    public java.util.Map field_72738_E;
    public legacybridge.v1122.net.minecraft.client.shader.Framebuffer field_175015_z;
    public legacybridge.v1122.net.minecraft.client.shader.ShaderGroup field_174991_A;
    public double field_174997_H;
    public double field_174998_I;
    public double field_174999_J;
    public double field_175000_K;
    public double field_174994_L;
    public legacybridge.v1122.net.minecraft.client.renderer.chunk.ChunkRenderDispatcher field_174995_M;
    public legacybridge.v1122.net.minecraft.client.renderer.ChunkRenderContainer field_174996_N;
    public int field_72739_F;
    public int field_72740_G;
    public int field_72748_H;
    public int field_72749_I;
    public int field_72750_J;
    public boolean field_175005_X;
    public legacybridge.v1122.net.minecraft.client.renderer.chunk.IRenderChunkFactory field_175007_a;
    public boolean field_147595_R;
    public boolean field_184386_ad;
    public RenderGlobal(legacybridge.v1122.net.minecraft.client.Minecraft p0) {
        legacybridge.facade.Stub.hit("RenderGlobal.<init>(Lnet/minecraft/client/Minecraft;)V");
    }
    public void func_174971_n() {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174971_n()V");
    }
    public boolean func_174985_d() {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174985_d()Z");
        return false;
    }
    public void func_174964_o() {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174964_o()V");
    }
    public void func_174980_p() {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174980_p()V");
    }
    public void func_174963_q() {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174963_q()V");
    }
    public void func_72732_a(legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient p0) {
        field_72769_h = p0; // setWorldAndLoadRenderers: only the world is kept, 26.3 renders the chunks
    }
    public void func_174986_e() {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174986_e()V");
    }
    public void func_180446_a(legacybridge.v1122.net.minecraft.entity.Entity p0, legacybridge.v1122.net.minecraft.client.renderer.culling.ICamera p1, float p2) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_180446_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/renderer/culling/ICamera;F)V");
    }
    public boolean func_184383_a(legacybridge.v1122.net.minecraft.entity.Entity p0, legacybridge.v1122.net.minecraft.entity.Entity p1, legacybridge.v1122.net.minecraft.client.renderer.culling.ICamera p2) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_184383_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/entity/Entity;Lnet/minecraft/client/renderer/culling/ICamera;)Z");
        return false;
    }
    public void func_174970_a(legacybridge.v1122.net.minecraft.entity.Entity p0, double p1, legacybridge.v1122.net.minecraft.client.renderer.culling.ICamera p2, int p3, boolean p4) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174970_a(Lnet/minecraft/entity/Entity;DLnet/minecraft/client/renderer/culling/ICamera;IZ)V");
    }
    public int func_174977_a(legacybridge.v1122.net.minecraft.util.BlockRenderLayer p0, double p1, int p2, legacybridge.v1122.net.minecraft.entity.Entity p3) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174977_a(Lnet/minecraft/util/BlockRenderLayer;DILnet/minecraft/entity/Entity;)I");
        return 0;
    }
    public void func_72734_e() {
        legacybridge.facade.Stub.hit("RenderGlobal.func_72734_e()V");
    }
    public void func_174976_a(float p0, int p1) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174976_a(FI)V");
    }
    public void func_180447_b(float p0, int p1, double p2, double p3, double p4) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_180447_b(FIDDD)V");
    }
    public boolean func_72721_a(double p0, double p1, double p2, float p3) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_72721_a(DDDF)Z");
        return false;
    }
    public void func_174967_a(long p0) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174967_a(J)V");
    }
    public void func_180449_a(legacybridge.v1122.net.minecraft.entity.Entity p0, float p1) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_180449_a(Lnet/minecraft/entity/Entity;F)V");
    }
    public void func_180443_s() {
        legacybridge.facade.Stub.hit("RenderGlobal.func_180443_s()V");
    }
    public void func_174969_t() {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174969_t()V");
    }
    public void func_174981_a(legacybridge.v1122.net.minecraft.client.renderer.Tessellator p0, legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder p1, legacybridge.v1122.net.minecraft.entity.Entity p2, float p3) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174981_a(Lnet/minecraft/client/renderer/Tessellator;Lnet/minecraft/client/renderer/BufferBuilder;Lnet/minecraft/entity/Entity;F)V");
    }
    public void func_184385_a(int p0, int p1, int p2, int p3, int p4, int p5, boolean p6) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_184385_a(IIIIIIZ)V");
    }
    public void func_174972_a(legacybridge.v1122.net.minecraft.util.EnumParticleTypes p0, double p1, double p2, double p3, double p4, double p5, double p6, int[] p7) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174972_a(Lnet/minecraft/util/EnumParticleTypes;DDDDDD[I)V");
    }
    public legacybridge.v1122.net.minecraft.client.particle.Particle func_174974_b(int p0, boolean p1, double p2, double p3, double p4, double p5, double p6, double p7, int[] p8) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_174974_b(IZDDDDDD[I)Lnet/minecraft/client/particle/Particle;");
        return null;
    }
    public void func_181023_a(java.util.Collection p0, java.util.Collection p1) {
        legacybridge.facade.Stub.hit("RenderGlobal.func_181023_a(Ljava/util/Collection;Ljava/util/Collection;)V");
    }
    public static class ContainerLocalRenderInformation {
        public legacybridge.v1122.net.minecraft.client.renderer.chunk.RenderChunk field_178036_a;
        protected ContainerLocalRenderInformation() {}
    }
}
