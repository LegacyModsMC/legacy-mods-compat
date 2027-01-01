package legacybridge.v1122.net.minecraftforge.client;

public class MinecraftForgeClient {
    /** Set while a machine's renderer draws. shortcut: 0 anywhere else, 1.12.2 said -1 outside the world. */
    public static int legacyBridgePass;
    /** 0 for the solid pass, 1 for the see-through one */
    public static int getRenderPass() { return legacyBridgePass; }
    /** The pass being drawn (ForgeHooksClient.setRenderLayer); null outside one, as 1.12.2 */
    public static legacybridge.v1122.net.minecraft.util.BlockRenderLayer getRenderLayer() { return ForgeHooksClient.legacyBridgeRenderLayer(); }
    protected MinecraftForgeClient() {}
    /** -1: none to give, as Forge on a card without them (OpenBlocks' sky block then stays plain) */
    public static int reserveStencilBit() { return -1; }
    public static void releaseStencilBit(int p0) {}
    /** the blocks around, for a renderer to read */
    public static legacybridge.v1122.net.minecraft.world.ChunkCache getRegionRenderCache(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) { return new legacybridge.v1122.net.minecraft.world.ChunkCache(p0, p1, p1, 1); }
}
