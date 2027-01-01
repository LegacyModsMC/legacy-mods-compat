package legacybridge.v1122.net.minecraftforge.client.event;

public class RenderWorldLastEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private float partialTicks;
    protected RenderWorldLastEvent() {}
    public RenderWorldLastEvent(float partialTicks) { this.partialTicks = partialTicks; }
    public float getPartialTicks() {
        return partialTicks;
    }
    public legacybridge.v1122.net.minecraft.client.renderer.RenderGlobal getContext() {
        return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71438_f;
    }
}
