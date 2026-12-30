// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ForgeHooksClient {
    private static final ThreadLocal<legacybridge.v1122.net.minecraft.util.BlockRenderLayer> LAYER = new ThreadLocal<>();
    /** setRenderLayer: the pass being drawn, which MinecraftForgeClient.getRenderLayer reports */
    public static void setRenderLayer(legacybridge.v1122.net.minecraft.util.BlockRenderLayer p0) { LAYER.set(p0); }
    public static legacybridge.v1122.net.minecraft.util.BlockRenderLayer legacyBridgeRenderLayer() { return LAYER.get(); }
    protected ForgeHooksClient() {}
    public static legacybridge.v1122.net.minecraft.client.model.ModelBiped getArmorModel(legacybridge.v1122.net.minecraft.entity.EntityLivingBase wearer, legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot, legacybridge.v1122.net.minecraft.client.model.ModelBiped usual) {
        var own = stack.func_77973_b().getArmorModel(wearer, stack, slot, usual);
        return own == null ? usual : own;
    }
    public static java.lang.String getArmorTexture(legacybridge.v1122.net.minecraft.entity.Entity wearer, legacybridge.v1122.net.minecraft.item.ItemStack stack, java.lang.String usual, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot, java.lang.String type) {
        var own = stack.func_77973_b().getArmorTexture(stack, wearer, slot, type);
        return own == null ? usual : own;
    }
    // ---- added by tools/stubgen --merge
    /** The model for that perspective. shortcut: the perspective's transform (a GL matrix in 1.12.2) isn't applied */
    public static legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel handleCameraTransforms(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel p0, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p1, boolean p2) {
        if (p0 == null) return null; // RenderItem.func_184393_a has no legacy model to give
        var pair = p0.handlePerspective(p1);
        return pair != null && pair.getLeft() instanceof legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel m ? m : p0;
    }
    // ---- added by tools/stubgen --merge
    /** The items drawn by a tile entity renderer ("builtin/entity" models): item -> metadata -> tile entity class. */
    private static final java.util.Map<legacybridge.v1122.net.minecraft.item.Item, java.util.Map<Integer, Class<?>>> TESR_ITEMS = new java.util.concurrent.ConcurrentHashMap<>();
    public static void registerTESRItemStack(legacybridge.v1122.net.minecraft.item.Item item, int meta, java.lang.Class tileClass) {
        TESR_ITEMS.computeIfAbsent(item, k -> new java.util.concurrent.ConcurrentHashMap<>()).put(meta, tileClass);
    }
    public static Class<?> legacyBridgeTesrItem(legacybridge.v1122.net.minecraft.item.Item item, int meta) {
        var m = TESR_ITEMS.get(item);
        return m == null ? null : m.get(meta);
    }
    // ---- added by tools/stubgen --merge
    public static void orientBedCamera(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, legacybridge.v1122.net.minecraft.entity.Entity p3) {
        legacybridge.facade.Stub.hit("ForgeHooksClient.orientBedCamera(Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/entity/Entity;)V");
    }
    public static void dispatchRenderLast(legacybridge.v1122.net.minecraft.client.renderer.RenderGlobal p0, float p1) {
        legacybridge.facade.Stub.hit("ForgeHooksClient.dispatchRenderLast(Lnet/minecraft/client/renderer/RenderGlobal;F)V");
    }
    public static void setRenderPass(int p0) {
        legacybridge.facade.Stub.hit("ForgeHooksClient.setRenderPass(I)V");
    }
    // ---- added by tools/stubgen --merge
    public static java.lang.String renderMainMenu(legacybridge.v1122.net.minecraft.client.gui.GuiMainMenu p0, legacybridge.v1122.net.minecraft.client.gui.FontRenderer p1, int p2, int p3, java.lang.String p4) {
        legacybridge.facade.Stub.hit("ForgeHooksClient.renderMainMenu(Lnet/minecraft/client/gui/GuiMainMenu;Lnet/minecraft/client/gui/FontRenderer;IILjava/lang/String;)Ljava/lang/String;");
        return null;
    }
    /** getDamageModel. shortcut: the block's own look, not the cracks; the modern game draws its own cracks */
    public static legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel getDamageModel(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel model, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite cracks, legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return model; }
    /** The model and its camera transform for that perspective (null: none) */
    public static org.apache.commons.lang3.tuple.Pair handlePerspective(legacybridge.v1122.net.minecraft.client.renderer.block.model.IBakedModel p0, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p1) {
        var transforms = p0.func_177552_f();
        return legacybridge.v1122.net.minecraftforge.client.model.PerspectiveMapWrapper.handlePerspective(p0, transforms == null ? null : legacybridge.v1122.net.minecraftforge.client.model.PerspectiveMapWrapper.getTransforms(transforms), p1);
    }
}
