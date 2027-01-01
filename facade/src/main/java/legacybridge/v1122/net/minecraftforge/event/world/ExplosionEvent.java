package legacybridge.v1122.net.minecraftforge.event.world;

public class ExplosionEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected ExplosionEvent() {}

    public static class Start extends ExplosionEvent {
        public Start(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.world.Explosion p1) {
            legacybridge.facade.Stub.hit("ExplosionEvent$Start.<init>(Lnet/minecraft/world/World;Lnet/minecraft/world/Explosion;)V");
        }
        protected Start() {}
    }
}
