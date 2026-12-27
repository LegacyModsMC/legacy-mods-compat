// Hand-written to 1.12.2.
package legacybridge.v1122.net.minecraft.client.renderer.entity.layers;

import legacybridge.v1122.net.minecraft.client.model.ModelBase;
import legacybridge.v1122.net.minecraft.client.model.ModelBiped;
import legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLivingBase;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot;
import legacybridge.v1122.net.minecraft.item.ItemStack;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LayerBipedArmor extends LayerArmorBase {
    public LayerBipedArmor(RenderLivingBase renderer) { super(renderer); }
    protected LayerBipedArmor() {}

    @Override protected void func_177177_a() {
        field_177189_c = new ModelBiped(0.5F);
        field_177186_d = new ModelBiped(1.0F);
    }
    @Override protected void func_188359_a(ModelBase model, EntityEquipmentSlot slot) { func_188359_a((ModelBiped) model, slot); }
    /** setModelSlotVisible */
    protected void func_188359_a(ModelBiped model, EntityEquipmentSlot slot) { legacyBridgeShow(model, slot); }
    public static void legacyBridgeShow(ModelBiped model, EntityEquipmentSlot slot) {
        model.func_178719_a(false);
        switch (slot) {
            case HEAD -> model.field_78116_c.field_78806_j = model.field_178720_f.field_78806_j = true;
            case CHEST -> model.field_78115_e.field_78806_j = model.field_178723_h.field_78806_j = model.field_178724_i.field_78806_j = true;
            case LEGS -> model.field_78115_e.field_78806_j = model.field_178721_j.field_78806_j = model.field_178722_k.field_78806_j = true;
            case FEET -> model.field_178721_j.field_78806_j = model.field_178722_k.field_78806_j = true;
            default -> {}
        }
    }
    @Override protected ModelBase getArmorModelHook(EntityLivingBase e, ItemStack stack, EntityEquipmentSlot slot, ModelBase model) { return getArmorModelHook(e, stack, slot, (ModelBiped) model); }
    protected ModelBiped getArmorModelHook(EntityLivingBase e, ItemStack stack, EntityEquipmentSlot slot, ModelBiped model) {
        return legacybridge.v1122.net.minecraftforge.client.ForgeHooksClient.getArmorModel(e, stack, slot, model);
    }
}
