package legacybridge.v1122.net.minecraftforge.common.capabilities;

public interface ICapabilityProvider {
    /** not in Forge (abstract there); a provider that only answers getCapability has it when that is non-null */
    default boolean hasCapability(Capability p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1) { return getCapability(p0, p1) != null; }
    default Object getCapability(Capability p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1) {
        legacybridge.facade.Stub.hit("ICapabilityProvider.getCapability(Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/util/EnumFacing;)Ljava/lang/Object;");
        return null;
    }
}
