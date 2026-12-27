package legacybridge.v1122.net.minecraft.client.model;

import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.entity.Entity;

/** 1.12.2's pig: a short quadruped with a snout (the Phyg). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelPig extends ModelQuadruped {
    public ModelPig() { this(0F); }
    public ModelPig(float size) {
        super(6, size);
        field_78150_a.func_78784_a(16, 16);
        field_78150_a.func_78790_a(-2F, 0F, -9F, 4, 3, 1, size);
        field_78145_g = 4F;
    }
}
