package legacybridge.v1122.net.minecraftforge.client.event;

/** shortcut: never posted (Portal Gun hides the hand in its see-through view with it); post it when a mod needs the hand hidden. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class RenderHandEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final legacybridge.v1122.net.minecraft.client.renderer.RenderGlobal context;
    private final float partialTicks;
    private final int renderPass;
    public RenderHandEvent(legacybridge.v1122.net.minecraft.client.renderer.RenderGlobal context, float partialTicks, int renderPass) {
        this.context = context; this.partialTicks = partialTicks; this.renderPass = renderPass;
    }
    public legacybridge.v1122.net.minecraft.client.renderer.RenderGlobal getContext() { return context; }
    public float getPartialTicks() { return partialTicks; }
    public int getRenderPass() { return renderPass; }
}
