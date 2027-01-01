package legacybridge.v1122.net.minecraft.client.renderer;

public class RenderGlobal implements legacybridge.v1122.net.minecraft.world.IWorldEventListener, legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    public void func_72731_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.util.math.RayTraceResult p1, int p2, float p3) {
        // drawSelectionBox. shortcut: only while the world is drawn (RenderWorldLastEvent), in the game's own outline colour
        if (p2 != 0 || p1 == null || p1.field_72313_a != legacybridge.v1122.net.minecraft.util.math.RayTraceResult.Type.BLOCK) return;
        var at = p1.func_178782_a();
        legacybridge.facade.client.LegacyWorldRender.outline(at.func_177958_n(), at.func_177956_o(), at.func_177952_p());
    }
    protected RenderGlobal() {}
    public legacybridge.v1122.net.minecraft.client.Minecraft field_72777_q;
    public legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager field_175010_j;
    public legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient field_72769_h;
    public java.util.List field_72755_R;
    public java.util.Set field_181024_n;
    public ViewFrustum field_175008_n;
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
    public ChunkRenderContainer field_174996_N;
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
    public void func_72732_a(legacybridge.v1122.net.minecraft.client.multiplayer.WorldClient p0) {
        field_72769_h = p0; // setWorldAndLoadRenderers: only the world is kept, 26.3 renders the chunks
    }
    public static class ContainerLocalRenderInformation {
        public legacybridge.v1122.net.minecraft.client.renderer.chunk.RenderChunk field_178036_a;
        protected ContainerLocalRenderInformation() {}
    }
}
