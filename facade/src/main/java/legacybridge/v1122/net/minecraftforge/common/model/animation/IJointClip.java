// Forge 1.12.2's movement of one joint over time (hand-written).
package legacybridge.v1122.net.minecraftforge.common.model.animation;

public interface IJointClip {
    legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation apply(float time);
}
