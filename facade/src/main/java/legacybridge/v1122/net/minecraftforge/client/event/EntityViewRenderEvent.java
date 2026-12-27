// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.event;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityViewRenderEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private IBlockState state;
    private double partialTicks;
    /** What the camera is in. */
    public IBlockState getState() { return state; }
    protected EntityViewRenderEvent() {}
    protected EntityViewRenderEvent(IBlockState state, double partialTicks) { this.state = state; this.partialTicks = partialTicks; }

    public static class FogColors extends EntityViewRenderEvent {
        private float red, green, blue;
        public FogColors(IBlockState state, double partialTicks, float red, float green, float blue) { super(state, partialTicks); this.red = red; this.green = green; this.blue = blue; }
        public float getRed() { return red; }
        public float getGreen() { return green; }
        public float getBlue() { return blue; }
        public void setRed(float p0) { red = p0; }
        public void setGreen(float p0) { green = p0; }
        public void setBlue(float p0) { blue = p0; }
        protected FogColors() {}
    }

    /** Cancelled: the density is the handler's. */
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class FogDensity extends EntityViewRenderEvent {
        private float density;
        public FogDensity(IBlockState state, double partialTicks, float density) { super(state, partialTicks); this.density = density; }
        public float getDensity() { return density; }
        public void setDensity(float p0) { density = p0; }
        protected FogDensity() {}
    }
    // ---- added by tools/stubgen --merge
    public static class RenderFogEvent extends legacybridge.v1122.net.minecraftforge.client.event.EntityViewRenderEvent {
        public RenderFogEvent(IBlockState state, double partialTicks) { super(state, partialTicks); }
        protected RenderFogEvent() {}
    }
    // ---- added by tools/stubgen --merge
    public double getRenderPartialTicks() { return partialTicks; }
    public static class CameraSetup extends legacybridge.v1122.net.minecraftforge.client.event.EntityViewRenderEvent {
        public CameraSetup(legacybridge.v1122.net.minecraft.client.renderer.EntityRenderer p0, legacybridge.v1122.net.minecraft.entity.Entity p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, double p3, float p4, float p5, float p6) {
            legacybridge.facade.Stub.hit("EntityViewRenderEvent$CameraSetup.<init>(Lnet/minecraft/client/renderer/EntityRenderer;Lnet/minecraft/entity/Entity;Lnet/minecraft/block/state/IBlockState;DFFF)V");
        }
        public float getYaw() {
            legacybridge.facade.Stub.hit("EntityViewRenderEvent$CameraSetup.getYaw()F");
            return 0F;
        }
        public float getPitch() {
            legacybridge.facade.Stub.hit("EntityViewRenderEvent$CameraSetup.getPitch()F");
            return 0F;
        }
        public float getRoll() {
            legacybridge.facade.Stub.hit("EntityViewRenderEvent$CameraSetup.getRoll()F");
            return 0F;
        }
        public void setRoll(float p0) {
            legacybridge.facade.Stub.hit("EntityViewRenderEvent$CameraSetup.setRoll(F)V");
        }
        protected CameraSetup() {}
    }
    /** shortcut: never posted (Portal Gun only corrects its see-through view's hand with it); post it from ViewportEvent.ComputeFov when a mod changes the view with it. */
    public static class FOVModifier extends legacybridge.v1122.net.minecraftforge.client.event.EntityViewRenderEvent {
        private float fov;
        public FOVModifier(legacybridge.v1122.net.minecraft.client.renderer.EntityRenderer renderer, legacybridge.v1122.net.minecraft.entity.Entity entity, legacybridge.v1122.net.minecraft.block.state.IBlockState state, double partialTicks, float fov) { this.fov = fov; }
        public float getFOV() { return fov; }
        public void setFOV(float fov) { this.fov = fov; }
        protected FOVModifier() {}
    }
}
