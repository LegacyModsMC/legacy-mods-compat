// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockRendererDispatcher implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    public legacybridge.v1122.net.minecraft.client.renderer.BlockModelShapes func_175023_a() { return BlockModelShapes.LEGACY_BRIDGE; }
    public void func_175020_a(legacybridge.v1122.net.minecraft.block.state.IBlockState p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite p2, legacybridge.v1122.net.minecraft.world.IBlockAccess p3) {
        // renderBlockDamage. shortcut: the game's own crack at its own mining stage, the given sprite is ignored
        legacybridge.facade.client.LegacyWorldRender.crack(p1.func_177958_n(), p1.func_177956_o(), p1.func_177952_p());
    }
    public legacybridge.v1122.net.minecraft.client.renderer.BlockModelRenderer func_175019_b() {
        return BlockModelRenderer.LEGACY_BRIDGE;
    }
    public static final BlockRendererDispatcher LEGACY_BRIDGE = new BlockRendererDispatcher();
    private final java.util.Map<String, legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel> models = new java.util.concurrent.ConcurrentHashMap<>();
    /**
     * getModelForState (D20): one model per look ("model|x|y") the state draws with, so mods can tell two states' models apart
     * (IC2's ModelComparator: does a machine look different when running?).
     * shortcut: its quads are one placeholder per side that only identifies the look, not real geometry; give it the modern
     * model's quads when legacy code draws them (D20 drawing: sprite UVs).
     */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel func_184389_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        String look = legacybridge.facade.backend.Backend.Holder.get().blockLook(state);
        return models.computeIfAbsent(look == null ? "" : look, LookModel::new);
    }
    private record LookModel(String look) implements legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel {
        @Override public java.util.List func_188616_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.util.EnumFacing side, long rand) {
            if (side == null) return java.util.List.of();
            return java.util.List.of(new legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad(new int[] {look.hashCode(), side.ordinal()}, -1, side, null, true, null));
        }
    }
    /** renderBlockBrightness: the backend draws the block's modern model where the matrix puts the unit cube. 1.12.2's cube spans z -1..0 (callers translate by +1 in z to centre it). */
    public void func_175016_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, float brightness) {
        legacybridge.facade.client.LegacyWorldRender.block(state, brightness);
    }
    protected BlockRendererDispatcher() {}
    // ---- added by tools/stubgen --merge
    public boolean func_175018_a(legacybridge.v1122.net.minecraft.block.state.IBlockState p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.world.IBlockAccess p2, legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder p3) {
        legacybridge.facade.Stub.hit("BlockRendererDispatcher.func_175018_a(Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/client/renderer/BufferBuilder;)Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    public BlockRendererDispatcher(legacybridge.v1122.net.minecraft.client.renderer.BlockModelShapes p0, legacybridge.v1122.net.minecraft.client.renderer.color.BlockColors p1) {
        legacybridge.facade.Stub.hit("BlockRendererDispatcher.<init>(Lnet/minecraft/client/renderer/BlockModelShapes;Lnet/minecraft/client/renderer/color/BlockColors;)V");
    }
}
