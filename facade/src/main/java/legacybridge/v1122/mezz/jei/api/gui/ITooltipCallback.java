package legacybridge.v1122.mezz.jei.api.gui;

/** Changes the tooltip of a slot's ingredient (Tinkers: a fluid's amount in ingots). */
public interface ITooltipCallback<T> {
    void onTooltip(int slotIndex, boolean input, T ingredient, java.util.List<String> tooltip);
}
