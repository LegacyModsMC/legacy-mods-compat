// Forge 1.12.2's joint (hand-written): a named part of a model that clips move.
package legacybridge.v1122.net.minecraftforge.common.model.animation;

public interface IJoint extends legacybridge.v1122.net.minecraftforge.common.model.IModelPart {
    default legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation getInvBindPose() { return legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation.identity(); }
    default java.util.Optional<? extends IJoint> getParent() { return java.util.Optional.empty(); }
}
