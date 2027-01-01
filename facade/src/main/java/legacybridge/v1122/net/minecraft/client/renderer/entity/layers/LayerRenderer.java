package legacybridge.v1122.net.minecraft.client.renderer.entity.layers;

public interface LayerRenderer<T> {
    default void func_177141_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, float p1, float p2, float p3, float p4, float p5, float p6, float p7) {
        legacybridge.facade.Stub.hit("LayerRenderer.func_177141_a(Lnet/minecraft/entity/EntityLivingBase;FFFFFFF)V");
    }
    default boolean func_177142_b() {
        legacybridge.facade.Stub.hit("LayerRenderer.func_177142_b()Z");
        return false;
    }
}
