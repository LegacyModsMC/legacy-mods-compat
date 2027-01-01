package legacybridge.v1122.net.minecraftforge.client.event;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.util.math.RayTraceResult;

/** Forge 1.12.2: the outline of what the player looks at is about to be drawn; cancelled, the game draws none. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class DrawBlockHighlightEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private EntityPlayer player;
    private RayTraceResult target;
    private float partialTicks;
    protected DrawBlockHighlightEvent() {}
    public DrawBlockHighlightEvent(EntityPlayer player, RayTraceResult target, float partialTicks) { this.player = player; this.target = target; this.partialTicks = partialTicks; }
    public legacybridge.v1122.net.minecraft.client.renderer.RenderGlobal getContext() { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71438_f; }
    public EntityPlayer getPlayer() { return player; }
    public RayTraceResult getTarget() { return target; }
    public int getSubID() { return 0; }
    public float getPartialTicks() { return partialTicks; }
}
