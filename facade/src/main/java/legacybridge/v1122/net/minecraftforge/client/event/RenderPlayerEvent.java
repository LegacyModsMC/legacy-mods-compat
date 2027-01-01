package legacybridge.v1122.net.minecraftforge.client.event;

public abstract class RenderPlayerEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    public legacybridge.v1122.net.minecraft.client.renderer.entity.RenderPlayer getRenderer() {
        return (legacybridge.v1122.net.minecraft.client.renderer.entity.RenderPlayer) legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager.LEGACY_BRIDGE.getSkinMap().get("default");
    }
    protected RenderPlayerEvent() {}
    protected RenderPlayerEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { super(player); }

    public static class Post extends RenderPlayerEvent {
        protected Post() {}
    }

    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class Pre extends RenderPlayerEvent {
        protected Pre() {}
        public Pre(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { super(player); }
    }
    public float getPartialRenderTick() { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_184121_ak(); }
}
