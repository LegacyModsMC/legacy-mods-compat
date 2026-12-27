// Hand-written to 1.12.2: worn armour, drawn over the wearer's own model.
package legacybridge.v1122.net.minecraft.client.renderer.entity.layers;

import legacybridge.v1122.net.minecraft.client.model.ModelBase;
import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLivingBase;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot;
import legacybridge.v1122.net.minecraft.item.ItemArmor;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class LayerArmorBase implements LayerRenderer {
    public ModelBase field_177189_c; // modelLeggings
    public ModelBase field_177186_d; // modelArmor
    private RenderLivingBase field_177190_a; // renderer

    public LayerArmorBase(RenderLivingBase renderer) { field_177190_a = renderer; func_177177_a(); }
    protected LayerArmorBase() {}

    /** initArmor */
    protected void func_177177_a() {}
    /** setModelSlotVisible */
    protected void func_188359_a(ModelBase model, EntityEquipmentSlot slot) {}
    /** Forge: the item's own model, if it has one */
    protected ModelBase getArmorModelHook(EntityLivingBase e, ItemStack stack, EntityEquipmentSlot slot, ModelBase model) { return model; }

    /** doRenderLayer */
    @Override public void func_177141_a(EntityLivingBase e, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        for (var slot : new EntityEquipmentSlot[] {EntityEquipmentSlot.CHEST, EntityEquipmentSlot.LEGS, EntityEquipmentSlot.FEET, EntityEquipmentSlot.HEAD})
            piece(e, limbSwing, limbSwingAmount, partialTicks, ageInTicks, netHeadYaw, headPitch, scale, slot);
    }

    /** renderArmorLayer. shortcut: enchanted armour doesn't glint on mobs */
    private void piece(EntityLivingBase e, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale, EntityEquipmentSlot slot) {
        ItemStack stack = e.func_184582_a(slot);
        if (!(stack.func_77973_b() instanceof ItemArmor armor) || armor.field_77881_a != slot) return;
        ModelBase model = getArmorModelHook(e, stack, slot, func_188360_a(slot));
        model.func_178686_a(field_177190_a.func_177087_b());
        model.func_78086_a(e, limbSwing, limbSwingAmount, partialTicks);
        func_188359_a(model, slot);
        field_177190_a.func_110776_a(getArmorResource(e, stack, slot, null));
        if (armor.hasOverlay(stack)) { // dyed: the coloured part, then the plain one over it
            int c = armor.func_82814_b(stack);
            GlStateManager.func_179131_c((c >> 16 & 255) / 255.0F, (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F, 1.0F);
            model.func_78088_a(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
            field_177190_a.func_110776_a(getArmorResource(e, stack, slot, "overlay"));
        }
        GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
        model.func_78088_a(e, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
    }

    /** getModelFromSlot */
    public ModelBase func_188360_a(EntityEquipmentSlot slot) { return slot == EntityEquipmentSlot.LEGS ? field_177189_c : field_177186_d; }

    /** Forge */
    public ResourceLocation getArmorResource(Entity entity, ItemStack stack, EntityEquipmentSlot slot, String type) {
        String material = ((ItemArmor) stack.func_77973_b()).func_82812_d().func_179242_c(), domain = "minecraft";
        int colon = material.indexOf(':');
        if (colon != -1) { domain = material.substring(0, colon); material = material.substring(colon + 1); }
        String path = domain + ":textures/models/armor/" + material + "_layer_" + (slot == EntityEquipmentSlot.LEGS ? 2 : 1) + (type == null ? "" : "_" + type) + ".png";
        return new ResourceLocation(legacybridge.v1122.net.minecraftforge.client.ForgeHooksClient.getArmorTexture(entity, stack, path, slot, type));
    }

    /** renderEnchantedGlint. shortcut: not drawn */
    public static void func_188364_a(RenderLivingBase renderer, EntityLivingBase e, ModelBase model, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch, float scale) {}
    /** shouldCombineTextures */
    @Override public boolean func_177142_b() { return false; }
}
