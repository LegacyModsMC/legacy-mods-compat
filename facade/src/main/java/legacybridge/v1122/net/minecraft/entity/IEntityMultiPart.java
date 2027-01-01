package legacybridge.v1122.net.minecraft.entity;

public interface IEntityMultiPart {
    default legacybridge.v1122.net.minecraft.world.World func_82194_d() {
        legacybridge.facade.Stub.hit("IEntityMultiPart.func_82194_d()Lnet/minecraft/world/World;");
        return null;
    }
    default boolean func_70965_a(MultiPartEntityPart p0, legacybridge.v1122.net.minecraft.util.DamageSource p1, float p2) {
        legacybridge.facade.Stub.hit("IEntityMultiPart.func_70965_a(Lnet/minecraft/entity/MultiPartEntityPart;Lnet/minecraft/util/DamageSource;F)Z");
        return false;
    }
}
