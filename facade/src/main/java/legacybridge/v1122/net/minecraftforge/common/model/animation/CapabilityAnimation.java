// Forge 1.12.2's animation capability (hand-written).
package legacybridge.v1122.net.minecraftforge.common.model.animation;

import legacybridge.v1122.net.minecraftforge.common.capabilities.Capability;

public class CapabilityAnimation {
    public static Capability ANIMATION_CAPABILITY = legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityManager.INSTANCE.legacyBridgeBuiltIn(IAnimationStateMachine.class,
            new Capability.IStorage<IAnimationStateMachine>() { // Forge saved nothing here either
                public legacybridge.v1122.net.minecraft.nbt.NBTBase writeNBT(Capability<IAnimationStateMachine> c, IAnimationStateMachine m, legacybridge.v1122.net.minecraft.util.EnumFacing side) { return null; }
                public void readNBT(Capability<IAnimationStateMachine> c, IAnimationStateMachine m, legacybridge.v1122.net.minecraft.util.EnumFacing side, legacybridge.v1122.net.minecraft.nbt.NBTBase nbt) {}
            }, () -> null);
    protected CapabilityAnimation() {}
}
