package legacybridge.v1122.net.minecraft.client.model;

import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.entity.Entity;

/** 1.12.2's double chest model. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelLargeChest extends ModelChest {
    public ModelLargeChest() {
        field_78090_t = 128;
        field_78089_u = 64;
        field_78234_a = new ModelRenderer(this, 0, 0);
        field_78234_a.func_78790_a(0F, -5F, -14F, 30, 5, 14, 0F);
        field_78234_a.func_78793_a(1F, 7F, 15F);
        field_78233_c = new ModelRenderer(this, 0, 0);
        field_78233_c.func_78790_a(-1F, -2F, -15F, 2, 4, 1, 0F);
        field_78233_c.func_78793_a(16F, 7F, 15F);
        field_78232_b = new ModelRenderer(this, 0, 19);
        field_78232_b.func_78790_a(0F, 0F, 0F, 30, 10, 14, 0F);
        field_78232_b.func_78793_a(1F, 6F, 1F);
    }
}
