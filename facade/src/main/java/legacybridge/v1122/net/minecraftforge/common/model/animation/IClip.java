// Forge 1.12.2's animation clip (hand-written): a movement for each joint.
package legacybridge.v1122.net.minecraftforge.common.model.animation;

public interface IClip {
    IJointClip apply(IJoint joint);
    /** the events after the first time and up to the second */
    default Iterable<legacybridge.v1122.net.minecraftforge.common.animation.Event> pastEvents(float lastPollTime, float time) { return java.util.List.of(); }
}
