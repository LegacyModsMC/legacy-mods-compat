package legacybridge.v1122.net.minecraftforge.event.entity.player;

/** Forge's tooltip event, as 1.12.2 posted it after the item's addInformation: handlers add lines to getToolTip. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemTooltipEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    private final legacybridge.v1122.net.minecraft.client.util.ITooltipFlag flags;
    private final legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player; // null outside a world, as 1.12.2
    private final legacybridge.v1122.net.minecraft.item.ItemStack stack;
    private final java.util.List<String> toolTip;

    public ItemTooltipEvent(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, java.util.List<String> toolTip, legacybridge.v1122.net.minecraft.client.util.ITooltipFlag flags) {
        this.stack = stack; this.player = player; this.toolTip = toolTip; this.flags = flags;
    }
    public legacybridge.v1122.net.minecraft.client.util.ITooltipFlag getFlags() { return flags; }
    public legacybridge.v1122.net.minecraft.item.ItemStack getItemStack() { return stack; }
    public java.util.List getToolTip() { return toolTip; }
    @Override public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getEntityPlayer() { return player; }
    @Override public legacybridge.v1122.net.minecraft.entity.EntityLivingBase getEntityLiving() { return player; }
    @Override public legacybridge.v1122.net.minecraft.entity.Entity getEntity() { return player; }
    protected ItemTooltipEvent() { this(null, null, new java.util.ArrayList<>(), null); }
}
