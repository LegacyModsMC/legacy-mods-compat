package legacybridge.v1122.mezz.jei.api.recipe;

/** What the player looked up: an ingredient, as a recipe's input or output. */
public interface IFocus<V> {
    enum Mode { INPUT, OUTPUT }
    V getValue();
    Mode getMode();
}
