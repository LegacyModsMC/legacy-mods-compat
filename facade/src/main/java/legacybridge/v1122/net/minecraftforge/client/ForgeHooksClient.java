package legacybridge.v1122.net.minecraftforge.client;

import legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.util.BlockRenderLayer;

public class ForgeHooksClient {
    private static final ThreadLocal<BlockRenderLayer> LAYER = new ThreadLocal<>();
    /** setRenderLayer: the pass being drawn, which MinecraftForgeClient.getRenderLayer reports */
    public static void setRenderLayer(BlockRenderLayer p0) { LAYER.set(p0); }
    public static BlockRenderLayer legacyBridgeRenderLayer() { return LAYER.get(); }
    protected ForgeHooksClient() {}
    public static legacybridge.v1122.net.minecraft.client.model.ModelBiped getArmorModel(legacybridge.v1122.net.minecraft.entity.EntityLivingBase wearer, legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot, legacybridge.v1122.net.minecraft.client.model.ModelBiped usual) {
        var own = stack.func_77973_b().getArmorModel(wearer, stack, slot, usual);
        return own == null ? usual : own;
    }
    public static String getArmorTexture(legacybridge.v1122.net.minecraft.entity.Entity wearer, legacybridge.v1122.net.minecraft.item.ItemStack stack, String usual, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot, String type) {
        var own = stack.func_77973_b().getArmorTexture(stack, wearer, slot, type);
        return own == null ? usual : own;
    }
    /** The model for that perspective. shortcut: the perspective's transform (a GL matrix in 1.12.2) isn't applied */
    public static IBakedModel handleCameraTransforms(IBakedModel p0, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p1, boolean p2) {
        if (p0 == null) return null; // RenderItem.func_184393_a has no legacy model to give
        var pair = p0.handlePerspective(p1);
        return pair != null && pair.getLeft() instanceof IBakedModel m ? m : p0;
    }
    /** The items drawn by a tile entity renderer ("builtin/entity" models): item -> metadata -> tile entity class. */
    private static final java.util.Map<Item, java.util.Map<Integer, Class<?>>> TESR_ITEMS = new java.util.concurrent.ConcurrentHashMap<>();
    public static void registerTESRItemStack(Item item, int meta, Class tileClass) {
        TESR_ITEMS.computeIfAbsent(item, k -> new java.util.concurrent.ConcurrentHashMap<>()).put(meta, tileClass);
    }
    public static Class<?> legacyBridgeTesrItem(Item item, int meta) {
        var m = TESR_ITEMS.get(item);
        return m == null ? null : m.get(meta);
    }
    /** getDamageModel. shortcut: the block's own look, not the cracks; the modern game draws its own cracks */
    public static IBakedModel getDamageModel(IBakedModel model, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite cracks, legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return model; }
    /** The model and its camera transform for that perspective (null: none) */
    public static org.apache.commons.lang3.tuple.Pair handlePerspective(IBakedModel p0, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p1) {
        var transforms = p0.func_177552_f();
        return legacybridge.v1122.net.minecraftforge.client.model.PerspectiveMapWrapper.handlePerspective(p0, transforms == null ? null : legacybridge.v1122.net.minecraftforge.client.model.PerspectiveMapWrapper.getTransforms(transforms), p1);
    }
}
