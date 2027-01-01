package legacybridge.v1122.net.minecraftforge.event.entity.player;

import java.util.List;
import legacybridge.v1122.net.minecraft.client.util.ITooltipFlag;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.item.ItemStack;

/** Forge's tooltip event, as 1.12.2 posted it after the item's addInformation: handlers add lines to getToolTip. */
public class ItemTooltipEvent extends PlayerEvent {
    private final ITooltipFlag flags;
    private final EntityPlayer player; // null outside a world, as 1.12.2
    private final ItemStack stack;
    private final List<String> toolTip;

    public ItemTooltipEvent(ItemStack stack, EntityPlayer player, List<String> toolTip, ITooltipFlag flags) {
        this.stack = stack; this.player = player; this.toolTip = toolTip; this.flags = flags;
    }
    public ITooltipFlag getFlags() { return flags; }
    public ItemStack getItemStack() { return stack; }
    public List getToolTip() { return toolTip; }
    @Override public EntityPlayer getEntityPlayer() { return player; }
    @Override public legacybridge.v1122.net.minecraft.entity.EntityLivingBase getEntityLiving() { return player; }
    @Override public legacybridge.v1122.net.minecraft.entity.Entity getEntity() { return player; }
    protected ItemTooltipEvent() { this(null, null, new java.util.ArrayList<>(), null); }
}
