package legacybridge.v1122.net.minecraftforge.common.property;

/** Forge 1.12.2's unlisted (render-only) block state property. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IUnlistedProperty<V> {
    String getName();
    boolean isValid(V value);
    Class<V> getType();
    String valueToString(V value);
}
