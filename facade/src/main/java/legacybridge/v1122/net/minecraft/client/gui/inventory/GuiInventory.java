// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.gui.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiInventory extends legacybridge.v1122.net.minecraft.client.renderer.InventoryEffectRenderer implements legacybridge.v1122.net.minecraft.client.gui.recipebook.IRecipeShownListener {
    /** Stands for the game's own inventory screen: mods add buttons to it, and displayGuiScreen of one opens it. */
    public GuiInventory(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { super(player == null ? null : player.field_71069_bz); }
    public static void func_147046_a(int p0, int p1, int p2, float p3, float p4, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p5) {
        // drawEntityOnScreen. shortcut: the player only (mods' windows show the wearer); other entities stay undrawn
        if (p5 instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) legacybridge.facade.backend.Backend.Holder.get().drawPlayer(p0, p1, p2, p0 - p3, p1 - 50 - p4);
    }
    protected GuiInventory() {}
}
