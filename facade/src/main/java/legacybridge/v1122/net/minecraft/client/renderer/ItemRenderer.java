// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemRenderer {
    public void func_187457_a(legacybridge.v1122.net.minecraft.client.entity.AbstractClientPlayer p0, float p1, float p2, legacybridge.v1122.net.minecraft.util.EnumHand p3, float p4, legacybridge.v1122.net.minecraft.item.ItemStack p5, float p6) {
        legacybridge.facade.Stub.hit("ItemRenderer.func_187457_a(Lnet/minecraft/client/entity/AbstractClientPlayer;FFLnet/minecraft/util/EnumHand;FLnet/minecraft/item/ItemStack;F)V");
    }
    public void func_78441_a() {
        legacybridge.facade.Stub.hit("ItemRenderer.func_78441_a()V");
    }
    public void func_187460_a(legacybridge.v1122.net.minecraft.util.EnumHand p0) {
        legacybridge.facade.Stub.hit("ItemRenderer.func_187460_a(Lnet/minecraft/util/EnumHand;)V");
    }
    protected ItemRenderer() {}
    // ---- added by tools/stubgen --merge
    public void func_178099_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p2) {
        func_187462_a(p0, p1, p2, false); // renderItem
    }
    public void func_187462_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p2, boolean p3) {
        legacybridge.v1122.net.minecraft.client.renderer.RenderItem.LEGACY_BRIDGE.func_184392_a(p1, p0, p2, p3); // renderItemSide
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.item.ItemStack field_187467_d;
    public legacybridge.v1122.net.minecraft.item.ItemStack field_187468_e;
    public float field_187469_f;
    /** getMapAngleFromPitch, as 1.12.2: a held map tips up into view as the player looks down */
    public float func_178100_c(float pitch) {
        float f = Math.max(0F, Math.min(1F, 1F - pitch / 45F + 0.1F));
        return (float) (-Math.cos(f * Math.PI) * 0.5 + 0.5);
    }
    /** renderArms and renderArmFirstPerson. shortcut: the arms holding a mod's own map aren't drawn; draw them when someone misses them */
    public void func_187466_c() {}
    public void func_187456_a(float p0, float p1, legacybridge.v1122.net.minecraft.util.EnumHandSide p2) {}
    public ItemRenderer(legacybridge.v1122.net.minecraft.client.Minecraft p0) {}
}
