// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2's GuiHopper.
package legacybridge.v1122.net.minecraft.client.gui;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiHopper extends legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer {
    private static final legacybridge.v1122.net.minecraft.util.ResourceLocation TEXTURE = new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/gui/container/hopper.png");
    public legacybridge.v1122.net.minecraft.inventory.IInventory field_147084_v; // playerInventory
    public legacybridge.v1122.net.minecraft.inventory.IInventory field_147083_w; // hopperInventory

    public GuiHopper(legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer player, legacybridge.v1122.net.minecraft.inventory.IInventory hopper) {
        super(new legacybridge.v1122.net.minecraft.inventory.ContainerHopper(player, hopper, legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g));
        field_147084_v = player;
        field_147083_w = hopper;
        field_147000_g = 133;
    }
    protected GuiHopper() {}

    /** drawGuiContainerForegroundLayer */
    @Override protected void func_146979_b(int mouseX, int mouseY) {
        field_146289_q.func_78276_b(field_147083_w.func_145748_c_().func_150260_c(), 8, 6, 4210752);
        field_146289_q.func_78276_b(field_147084_v.func_145748_c_().func_150260_c(), 8, field_147000_g - 96 + 2, 4210752);
    }

    /** drawGuiContainerBackgroundLayer */
    @Override protected void func_146976_a(float partialTicks, int mouseX, int mouseY) {
        field_146297_k.func_110434_K().func_110577_a(TEXTURE);
        func_73729_b(field_147003_i, field_147009_r, 0, 0, field_146999_f, field_147000_g);
    }
}
