package legacybridge.v1122.net.minecraftforge.client.event;

/** Forge 1.12.2: the outline of what the player looks at is about to be drawn; cancelled, the game draws none. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DrawBlockHighlightEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player;
    private legacybridge.v1122.net.minecraft.util.math.RayTraceResult target;
    private float partialTicks;
    protected DrawBlockHighlightEvent() {}
    public DrawBlockHighlightEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.math.RayTraceResult target, float partialTicks) { this.player = player; this.target = target; this.partialTicks = partialTicks; }
    public legacybridge.v1122.net.minecraft.client.renderer.RenderGlobal getContext() { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71438_f; }
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getPlayer() { return player; }
    public legacybridge.v1122.net.minecraft.util.math.RayTraceResult getTarget() { return target; }
    public int getSubID() { return 0; }
    public float getPartialTicks() { return partialTicks; }
}
