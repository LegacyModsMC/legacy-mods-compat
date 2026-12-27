// Forge 1.12.2: before each first-person hand is drawn (the Aether draws its gloves here).
package legacybridge.v1122.net.minecraftforge.client.event;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.EnumHand;

@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class RenderSpecificHandEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private EnumHand hand;
    private ItemStack stack;
    private float partialTicks, pitch, swing, equip;
    protected RenderSpecificHandEvent() {}
    public RenderSpecificHandEvent(EnumHand hand, float partialTicks, float pitch, float swing, float equip, ItemStack stack) {
        this.hand = hand; this.partialTicks = partialTicks; this.pitch = pitch; this.swing = swing; this.equip = equip; this.stack = stack;
    }
    public EnumHand getHand() { return hand; }
    public float getPartialTicks() { return partialTicks; }
    public float getInterpolatedPitch() { return pitch; }
    public float getSwingProgress() { return swing; }
    public float getEquipProgress() { return equip; }
    public ItemStack getItemStack() { return stack; }
}
