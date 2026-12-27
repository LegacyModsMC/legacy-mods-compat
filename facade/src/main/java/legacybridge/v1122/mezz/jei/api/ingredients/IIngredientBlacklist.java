package legacybridge.v1122.mezz.jei.api.ingredients;

/** Old JEI 4 ingredient blacklist; LegacyJei records it. */
public interface IIngredientBlacklist {
    default <V> void addIngredientToBlacklist(V ingredient) {}
    default <V> void removeIngredientFromBlacklist(V ingredient) {}
    default <V> boolean isIngredientBlacklisted(V ingredient) { return false; }
}
