// Forge 1.12.2's state of a model made of several (hand-written): one state for each part.
package legacybridge.v1122.net.minecraftforge.client.model;

import java.util.Optional;
import legacybridge.v1122.net.minecraftforge.common.model.IModelPart;
import legacybridge.v1122.net.minecraftforge.common.model.IModelState;
import org.apache.commons.lang3.tuple.Pair;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public final class MultiModelState implements IModelState {
    private record Part(IModel model, int index) implements IModelPart {}
    private final java.util.Map<Part, IModelState> states = new java.util.HashMap<>();
    public MultiModelState(com.google.common.collect.ImmutableList parts) {
        int i = 0;
        for (Object o : parts) { var p = (Pair<IModel, IModelState>) o; states.put(new Part(p.getLeft(), i++), p.getRight()); }
    }
    public static IModelState getPartState(IModelState state, IModel model, int index) {
        if (state instanceof MultiModelState m) { var s = m.states.get(new Part(model, index)); return s == null ? legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation.identity() : s; }
        return state;
    }
    @Override public Optional apply(Optional part) { return part.isPresent() && states.get(part.get()) instanceof IModelState s ? s.apply(Optional.empty()) : Optional.empty(); }
}
