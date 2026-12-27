// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2's GuiChest (generic_54.png, rows from the chest's size).
package legacybridge.v1122.net.minecraft.client.gui.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiChest extends legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer {
    private static final legacybridge.v1122.net.minecraft.util.ResourceLocation TEXTURE = new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/gui/container/generic_54.png");
    private final legacybridge.v1122.net.minecraft.inventory.IInventory upper, lower;
    private final int rows;

    /** (playerInventory, chest): the slots come from the modern menu, so no container is made here (initGui and onGuiClosed accept none). */
    public GuiChest(legacybridge.v1122.net.minecraft.inventory.IInventory upper, legacybridge.v1122.net.minecraft.inventory.IInventory lower) {
        super((legacybridge.v1122.net.minecraft.inventory.Container) null);
        this.upper = upper;
        this.lower = lower;
        this.rows = lower.func_70302_i_() / 9;
        field_146999_f = 176;
        field_147000_g = 114 + rows * 18;
    }
    protected GuiChest() { upper = lower = null; rows = 0; }

    private static String name(legacybridge.v1122.net.minecraft.inventory.IInventory inv) {
        var c = inv.func_145748_c_();
        return c == null ? "" : c.func_150260_c();
    }

    /** drawGuiContainerForegroundLayer */
    @Override protected void func_146979_b(int mouseX, int mouseY) {
        field_146289_q.func_78276_b(name(lower), 8, 6, 4210752);
        field_146289_q.func_78276_b(name(upper), 8, field_147000_g - 96 + 2, 4210752);
    }

    /** drawGuiContainerBackgroundLayer */
    @Override protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
        field_146297_k.func_110434_K().func_110577_a(TEXTURE);
        func_73729_b(field_147003_i, field_147009_r, 0, 0, field_146999_f, rows * 18 + 17);
        func_73729_b(field_147003_i, field_147009_r + rows * 18 + 17, 0, 126, field_146999_f, 96);
    }
}
