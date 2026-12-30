// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class MinecraftForgeClient {
    /** Set while a machine's renderer draws. shortcut: 0 anywhere else, 1.12.2 said -1 outside the world. */
    public static int legacyBridgePass;
    /** 0 for the solid pass, 1 for the see-through one */
    public static int getRenderPass() { return legacyBridgePass; }
    /** The pass being drawn (ForgeHooksClient.setRenderLayer); null outside one, as 1.12.2 */
    public static legacybridge.v1122.net.minecraft.util.BlockRenderLayer getRenderLayer() { return legacybridge.v1122.net.minecraftforge.client.ForgeHooksClient.legacyBridgeRenderLayer(); }
    protected MinecraftForgeClient() {}
    // ---- added by tools/stubgen --merge
    public static void onRebuildChunk(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.world.ChunkCache p2) {
        legacybridge.facade.Stub.hit("MinecraftForgeClient.onRebuildChunk(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/ChunkCache;)V");
    }
    // ---- added by tools/stubgen --merge
    /** -1: none to give, as Forge on a card without them (OpenBlocks' sky block then stays plain) */
    public static int reserveStencilBit() { return -1; }
    public static void releaseStencilBit(int p0) {}
    /** the blocks around, for a renderer to read */
    public static legacybridge.v1122.net.minecraft.world.ChunkCache getRegionRenderCache(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) { return new legacybridge.v1122.net.minecraft.world.ChunkCache(p0, p1, p1, 1); }
    public static void registerImageLayerSupplier(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, java.util.function.Supplier p1) {
        legacybridge.facade.Stub.hit("MinecraftForgeClient.registerImageLayerSupplier(Lnet/minecraft/util/ResourceLocation;Ljava/util/function/Supplier;)V");
    }
}
