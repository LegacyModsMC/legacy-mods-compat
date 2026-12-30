// Forge 1.12.2's two states, one after the other (hand-written).
package legacybridge.v1122.net.minecraftforge.client.model;

import java.util.Optional;
import legacybridge.v1122.net.minecraftforge.common.model.IModelState;
import legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelStateComposition implements IModelState {
    private final IModelState first, second;
    public ModelStateComposition(IModelState first, IModelState second) { this.first = first; this.second = second; }
    @Override public Optional apply(Optional part) {
        Optional<TRSRTransformation> a = first.apply(part), b = second.apply(part);
        return a.isPresent() && b.isPresent() ? Optional.of(a.get().compose(b.get())) : a.isPresent() ? a : b;
    }
}
