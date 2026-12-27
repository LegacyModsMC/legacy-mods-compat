package legacybridge.v1122.net.minecraft.client.renderer.entity;

import legacybridge.v1122.net.minecraft.client.model.ModelZombie;
import legacybridge.v1122.net.minecraft.entity.monster.EntityZombie;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderZombie extends RenderBiped {
    public RenderZombie(RenderManager manager) {
        super(manager, new ModelZombie(), 0.5F);
        func_177094_a(new legacybridge.v1122.net.minecraft.client.renderer.entity.layers.LayerBipedArmor(this) {
            @Override protected void func_177177_a() { field_177189_c = new ModelZombie(0.5F, true); field_177186_d = new ModelZombie(1.0F, true); }
        });
    }
    protected RenderZombie() {}
    /** getEntityTexture (Thaumcraft's zombies name their own) */
    protected ResourceLocation func_110775_a(EntityZombie zombie) { return new ResourceLocation("textures/entity/zombie/zombie.png"); }
    @Override protected ResourceLocation func_110775_a(legacybridge.v1122.net.minecraft.entity.Entity e) { return func_110775_a((EntityZombie) e); }
}
