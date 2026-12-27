package legacybridge.v1122.mezz.jei.api;

/** JEI 4.12+: the item list's search box. shortcut: the default does nothing (the bridge doesn't drive JEI's search yet). */
public interface IIngredientFilter {
    default void setFilterText(String filterText) {}
}
