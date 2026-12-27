// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common.capabilities;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ICapabilityProvider {
    /** not in Forge (abstract there); a provider that only answers getCapability has it when that is non-null */
    default boolean hasCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1) { return getCapability(p0, p1) != null; }
    default java.lang.Object getCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability p0, legacybridge.v1122.net.minecraft.util.EnumFacing p1) {
        legacybridge.facade.Stub.hit("ICapabilityProvider.getCapability(Lnet/minecraftforge/common/capabilities/Capability;Lnet/minecraft/util/EnumFacing;)Ljava/lang/Object;");
        return null;
    }
}
