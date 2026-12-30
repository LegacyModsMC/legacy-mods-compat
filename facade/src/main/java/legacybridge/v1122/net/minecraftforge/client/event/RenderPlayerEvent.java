// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class RenderPlayerEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    public legacybridge.v1122.net.minecraft.client.renderer.entity.RenderPlayer getRenderer() {
        return (legacybridge.v1122.net.minecraft.client.renderer.entity.RenderPlayer) legacybridge.v1122.net.minecraft.client.renderer.entity.RenderManager.LEGACY_BRIDGE.getSkinMap().get("default");
    }
    protected RenderPlayerEvent() {}
    protected RenderPlayerEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { super(player); }

    public static class Post extends legacybridge.v1122.net.minecraftforge.client.event.RenderPlayerEvent {
        protected Post() {}
    }

    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class Pre extends legacybridge.v1122.net.minecraftforge.client.event.RenderPlayerEvent {
        protected Pre() {}
        public Pre(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { super(player); }
    }
    // ---- added by tools/stubgen --merge
    public float getPartialRenderTick() { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_184121_ak(); }
}
