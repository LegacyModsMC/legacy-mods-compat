// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class MinecraftForgeClient {
    public static int getRenderPass() {
        legacybridge.facade.Stub.hit("MinecraftForgeClient.getRenderPass()I");
        return 0;
    }
    /** The pass being drawn (ForgeHooksClient.setRenderLayer); null outside one, as 1.12.2 */
    public static legacybridge.v1122.net.minecraft.util.BlockRenderLayer getRenderLayer() { return legacybridge.v1122.net.minecraftforge.client.ForgeHooksClient.legacyBridgeRenderLayer(); }
    protected MinecraftForgeClient() {}
    // ---- added by tools/stubgen --merge
    public static void onRebuildChunk(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.world.ChunkCache p2) {
        legacybridge.facade.Stub.hit("MinecraftForgeClient.onRebuildChunk(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/ChunkCache;)V");
    }
}
