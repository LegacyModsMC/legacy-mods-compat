package legacybridge.v1122.net.minecraft.client.renderer;

import java.util.List;
import legacybridge.facade.backend.Backend;
import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.IBlockAccess;

public class BlockRendererDispatcher implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener {
    public BlockModelShapes func_175023_a() { return BlockModelShapes.LEGACY_BRIDGE; }
    public void func_175020_a(IBlockState p0, BlockPos p1, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite p2, IBlockAccess p3) {
        // renderBlockDamage. shortcut: the game's own crack at its own mining stage, the given sprite is ignored
        LegacyWorldRender.crack(p1.func_177958_n(), p1.func_177956_o(), p1.func_177952_p());
    }
    public BlockModelRenderer func_175019_b() {
        return BlockModelRenderer.LEGACY_BRIDGE;
    }
    /**
     * A block of today's game that its own renderer draws (a chest), in a window's 3D view: its box in its particle texture,
     * so it can be seen and its sides told apart. shortcut: not the real model; hand it to the game's block entity renderer when that matters.
     */
    private static void standIn(IBlockState state, BlockPos pos,
            IBlockAccess world, BufferBuilder buffer) {
        var box = state.func_185900_c(world, pos);
        var sprite = BlockModelShapes.LEGACY_BRIDGE.func_178122_a(state);
        double[] x = {box.field_72340_a, box.field_72336_d}, y = {box.field_72338_b, box.field_72337_e}, z = {box.field_72339_c, box.field_72334_f};
        float[] u = {sprite.func_94209_e(), sprite.func_94212_f()}, v = {sprite.func_94206_g(), sprite.func_94210_h()};
        String[] faces = {"000 100 101 001", "010 011 111 110", "100 000 010 110", "001 101 111 011", "000 001 011 010", "101 100 110 111"}; // down up north south west east
        int[] shade = {128, 255, 204, 204, 153, 153};
        String[] corners;
        for (int f = 0; f < 6; f++) {
            corners = faces[f].split(" ");
            for (int k = 0; k < 4; k++) {
                String c = corners[k];
                buffer.func_181662_b(pos.func_177958_n() + x[c.charAt(0) - '0'], pos.func_177956_o() + y[c.charAt(1) - '0'], pos.func_177952_p() + z[c.charAt(2) - '0'])
                        .func_181669_b(shade[f], shade[f], shade[f], 255).func_187315_a(u[k == 1 || k == 2 ? 1 : 0], v[k < 2 ? 1 : 0]).func_181675_d();
            }
        }
    }
    public static final BlockRendererDispatcher LEGACY_BRIDGE = new BlockRendererDispatcher();
    private final java.util.Map<String, IBakedModel> models = new java.util.concurrent.ConcurrentHashMap<>();
    /** getModelForState (D20): one model per look ("model|x|y") the state draws with, so mods can tell two states' models apart (IC2's ModelComparator: does a machine look different when running?); its quads are today's model's. */
    public IBakedModel func_184389_a(IBlockState state) {
        String look = Backend.Holder.get().blockLook(state);
        var own = look == null ? null : Backend.Holder.get().customBlockModel(look); // the mod's own, built in code: it takes the extended state
        if (own != null) return (IBakedModel) own;
        return models.computeIfAbsent(look == null ? String.valueOf(state) : look, k -> new LookModel(k, state));
    }
    private record LookModel(String look, IBlockState state) implements IBakedModel {
        @Override public List func_188616_a(IBlockState asked, legacybridge.v1122.net.minecraft.util.EnumFacing side, long rand) {
            var quads = Backend.Holder.get().blockQuads(state, side);
            if (quads != null) return quads;
            // only code draws it: one stand-in per side that identifies the look
            if (side == null) return List.of();
            int[] data = new int[28]; // a full quad without a size: mods read all four corners (BuildCraft's facades)
            data[3] = look.hashCode(); data[4] = side.ordinal();
            return List.of(new legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad(data, -1, side, func_177554_e(), true, null));
        }
        @Override public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_177554_e() { return BlockModelShapes.LEGACY_BRIDGE.func_178122_a(state); }
        @Override public boolean func_177555_b() { return true; }
        @Override public boolean func_177556_c() { return true; }
        @Override public boolean func_188618_c() { return false; }
    }
    /** renderBlockBrightness: the backend draws the block's modern model where the matrix puts the unit cube. 1.12.2's cube spans z -1..0 (callers translate by +1 in z to centre it). */
    public void func_175016_a(IBlockState state, float brightness) {
        LegacyWorldRender.block(state, brightness);
    }
    protected BlockRendererDispatcher() {}
    /** renderBlock: a block drawn as its model (liquids and tile entity renderers draw nothing here) */
    public boolean func_175018_a(IBlockState p0, BlockPos p1, IBlockAccess p2, BufferBuilder p3) {
        if (p0.func_185901_i() != legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.MODEL) {
            if (p0.func_185901_i() == legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.INVISIBLE && LegacyWorldRender.inView() && !p0.func_177230_c().isAir(p0, p2, p1)) standIn(p0, p1, p2, p3);
            return false;
        }
        var state = p0.func_185899_b(p2, p1);
        return func_175019_b().func_178267_a(p2, func_175023_a().func_178125_b(state), state.func_177230_c().getExtendedState(state, p2, p1), p1, p3, true);
    }
    public BlockRendererDispatcher(BlockModelShapes p0, legacybridge.v1122.net.minecraft.client.renderer.color.BlockColors p1) {
        legacybridge.facade.Stub.hit("BlockRendererDispatcher.<init>(Lnet/minecraft/client/renderer/BlockModelShapes;Lnet/minecraft/client/renderer/color/BlockColors;)V");
    }
}
