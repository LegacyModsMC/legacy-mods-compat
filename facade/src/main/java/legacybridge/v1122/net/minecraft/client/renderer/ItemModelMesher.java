// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemModelMesher {
    /** getModelManager */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager func_178083_a() { return legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager.LEGACY_BRIDGE; }
    public static final ItemModelMesher LEGACY_BRIDGE = new ItemModelMesher();
    protected ItemModelMesher() {}
    // ---- added by tools/stubgen --merge
    /** getItemModel: the location its mod named for the stack (mesh definition, else by metadata), then the model its mod baked (missing model otherwise) */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel func_178089_a(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        var item = p0.func_77973_b();
        var mesh = legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeMeshes().get(item);
        legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation mrl = mesh != null ? mesh.func_178113_a(p0) : null;
        var byMeta = legacybridge.v1122.net.minecraftforge.client.model.ModelLoader.legacyBridgeItemModels().get(item);
        if (mrl == null && byMeta != null) mrl = byMeta.get(p0.func_77960_j());
        if (mrl == null && item.getRegistryName() != null) mrl = new legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation(item.getRegistryName(), "inventory");
        return legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager.LEGACY_BRIDGE.func_174953_a(mrl);
    }
    public void func_178080_a(legacybridge.v1122.net.minecraft.item.Item p0, legacybridge.v1122.net.minecraft.client.renderer.ItemMeshDefinition p1) {
        legacybridge.facade.Stub.hit("ItemModelMesher.func_178080_a(Lnet/minecraft/item/Item;Lnet/minecraft/client/renderer/ItemMeshDefinition;)V");
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_178087_a(legacybridge.v1122.net.minecraft.item.Item p0, int p1) {
        String name = legacybridge.facade.backend.Backend.Holder.get().itemSprite(new legacybridge.v1122.net.minecraft.item.ItemStack(p0, 1, p1)); // getParticleIcon
        var atlas = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R();
        return name == null ? atlas.func_174944_f() : atlas.func_110572_b(name);
    }
    // ---- added by tools/stubgen --merge
    public void func_178086_a(legacybridge.v1122.net.minecraft.item.Item p0, int p1, legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation p2) {
        legacybridge.facade.Stub.hit("ItemModelMesher.func_178086_a(Lnet/minecraft/item/Item;ILnet/minecraft/client/renderer/block/model/ModelResourceLocation;)V");
    }
}
