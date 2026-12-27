package legacybridge.v1122.net.minecraft.client.gui.inventory;

/** Stands for the game's own creative screen while its survival inventory tab shows: mods add buttons to it (the Aether's accessories). */
public class GuiContainerCreative extends legacybridge.v1122.net.minecraft.client.renderer.InventoryEffectRenderer {
    public GuiContainerCreative(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { super(player == null ? null : player.field_71069_bz); }
    /** getSelectedTabIndex: the bridge only makes one for the inventory tab */
    public int func_147056_g() { return legacybridge.v1122.net.minecraft.creativetab.CreativeTabs.field_78036_m.func_78021_a(); }
    protected GuiContainerCreative() {}
}
