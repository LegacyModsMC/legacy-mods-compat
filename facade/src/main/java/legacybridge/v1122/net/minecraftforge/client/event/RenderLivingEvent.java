package legacybridge.v1122.net.minecraftforge.client.event;

public abstract class RenderLivingEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected RenderLivingEvent() {}

    public static class Post<T> extends RenderLivingEvent {
        protected Post() {}
        public Post(legacybridge.v1122.net.minecraft.entity.EntityLivingBase e, legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLivingBase r, double x, double y, double z) {}
    }

    public static class Pre<T> extends RenderLivingEvent {
        protected Pre() {}
        public Pre(legacybridge.v1122.net.minecraft.entity.EntityLivingBase e, legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLivingBase r, double x, double y, double z) {}
    }
}
