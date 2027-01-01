package legacybridge.v1122.net.minecraft.client.renderer;

import legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelManager;
import legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelResourceLocation;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraftforge.client.model.ModelLoader;

public class ItemModelMesher {
    /** getModelManager */
    public ModelManager func_178083_a() { return ModelManager.LEGACY_BRIDGE; }
    public static final ItemModelMesher LEGACY_BRIDGE = new ItemModelMesher();
    protected ItemModelMesher() {}
    /** getItemModel: the location its mod named for the stack (mesh definition, else by metadata), then the model its mod baked (missing model otherwise) */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel func_178089_a(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        var item = p0.func_77973_b();
        var mesh = ModelLoader.legacyBridgeMeshes().get(item);
        ModelResourceLocation mrl = mesh != null ? mesh.func_178113_a(p0) : null;
        var byMeta = ModelLoader.legacyBridgeItemModels().get(item);
        if (mrl == null && byMeta != null) mrl = byMeta.get(p0.func_77960_j());
        if (mrl == null && item.getRegistryName() != null) mrl = new ModelResourceLocation(item.getRegistryName(), "inventory");
        return ModelManager.LEGACY_BRIDGE.func_174953_a(mrl);
    }
    public void func_178080_a(Item p0, ItemMeshDefinition p1) { ModelLoader.setCustomMeshDefinition(p0, p1); }
    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite func_178087_a(Item p0, int p1) {
        String name = legacybridge.facade.backend.Backend.Holder.get().itemSprite(new legacybridge.v1122.net.minecraft.item.ItemStack(p0, 1, p1)); // getParticleIcon
        var atlas = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_147117_R();
        return name == null ? atlas.func_174944_f() : atlas.func_110572_b(name);
    }
    /** register, by metadata or by a mesh definition */
    public void func_178086_a(Item p0, int p1, ModelResourceLocation p2) { ModelLoader.setCustomModelResourceLocation(p0, p1, p2); }
}
