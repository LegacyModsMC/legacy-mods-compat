// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class RenderLivingEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    public legacybridge.v1122.net.minecraft.entity.EntityLivingBase getEntity() {
        legacybridge.facade.Stub.hit("RenderLivingEvent.getEntity()Lnet/minecraft/entity/EntityLivingBase;");
        return null;
    }
    public legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLivingBase getRenderer() {
        legacybridge.facade.Stub.hit("RenderLivingEvent.getRenderer()Lnet/minecraft/client/renderer/entity/RenderLivingBase;");
        return null;
    }
    protected RenderLivingEvent() {}

    public static class Post<T> extends legacybridge.v1122.net.minecraftforge.client.event.RenderLivingEvent {
        protected Post() {}
        public Post(legacybridge.v1122.net.minecraft.entity.EntityLivingBase e, legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLivingBase r, double x, double y, double z) {}
    }

    public static class Pre<T> extends legacybridge.v1122.net.minecraftforge.client.event.RenderLivingEvent {
        protected Pre() {}
        public Pre(legacybridge.v1122.net.minecraft.entity.EntityLivingBase e, legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLivingBase r, double x, double y, double z) {}
    }
}
