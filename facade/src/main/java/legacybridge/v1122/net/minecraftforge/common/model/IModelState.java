package legacybridge.v1122.net.minecraftforge.common.model;

import java.util.Optional;

public interface IModelState {
    default Optional apply(Optional p0) {
        return Optional.empty();
    }
}
