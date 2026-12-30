// Forge 1.12.2's animation state machine (hand-written).
package legacybridge.v1122.net.minecraftforge.common.model.animation;

public interface IAnimationStateMachine {
    /** the model's state at that time (seconds), and the events since the last call */
    org.apache.commons.lang3.tuple.Pair<legacybridge.v1122.net.minecraftforge.common.model.IModelState, Iterable<legacybridge.v1122.net.minecraftforge.common.animation.Event>> apply(float time);
    void transition(String newState);
    String currentState();
    default void shouldHandleSpecialEvents(boolean value) {}
}
