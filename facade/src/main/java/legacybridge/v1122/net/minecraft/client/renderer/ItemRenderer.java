package legacybridge.v1122.net.minecraft.client.renderer;

import legacybridge.v1122.net.minecraft.item.ItemStack;

public class ItemRenderer {
    protected ItemRenderer() {}
    public void func_178099_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, ItemStack p1, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p2) {
        func_187462_a(p0, p1, p2, false); // renderItem
    }
    public void func_187462_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, ItemStack p1, legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemCameraTransforms.TransformType p2, boolean p3) {
        RenderItem.LEGACY_BRIDGE.func_184392_a(p1, p0, p2, p3); // renderItemSide
    }
    public ItemStack field_187467_d;
    public ItemStack field_187468_e;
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
