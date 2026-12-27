package legacybridge.v1122.net.minecraft.client.model;

import legacybridge.v1122.net.minecraft.entity.Entity;

/** 1.12.2's zombie: the biped with its arms held out. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelZombie extends ModelBiped {
    public ModelZombie() { this(0F, false); }
    /** {@code half}: a 64x32 skin (armour) */
    public ModelZombie(float size, boolean half) { super(size, 0F, 64, half ? 32 : 64); }

    /** setRotationAngles */
    @Override public void func_78087_a(float limbSwing, float limbSwingAmount, float age, float headYaw, float headPitch, float scale, Entity entity) {
        super.func_78087_a(limbSwing, limbSwingAmount, age, headYaw, headPitch, scale, entity);
        boolean raised = entity instanceof legacybridge.v1122.net.minecraft.entity.monster.EntityZombie z && z.func_184734_db();
        float a = (float) Math.sin(field_78095_p * Math.PI), b = (float) Math.sin((1F - (1F - field_78095_p) * (1F - field_78095_p)) * Math.PI);
        float x = -(float) Math.PI / (raised ? 1.5F : 2.25F) + a * 1.2F - b * 0.4F, sway = (float) Math.cos(age * 0.09F) * 0.05F + 0.05F, nod = (float) Math.sin(age * 0.067F) * 0.05F;
        field_178723_h.field_78808_h = sway; field_178724_i.field_78808_h = -sway;
        field_178723_h.field_78796_g = -(0.1F - a * 0.6F); field_178724_i.field_78796_g = 0.1F - a * 0.6F;
        field_178723_h.field_78795_f = x + nod; field_178724_i.field_78795_f = x - nod;
    }
}
