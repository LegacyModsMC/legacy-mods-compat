// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderWorldLastEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private float partialTicks;
    protected RenderWorldLastEvent() {}
    public RenderWorldLastEvent(float partialTicks) { this.partialTicks = partialTicks; }
    // ---- added by tools/stubgen --merge
    public float getPartialTicks() {
        return partialTicks;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.renderer.RenderGlobal getContext() {
        return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71438_f;
    }
}
