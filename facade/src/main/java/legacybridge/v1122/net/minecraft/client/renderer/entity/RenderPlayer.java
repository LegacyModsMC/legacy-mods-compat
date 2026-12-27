// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderPlayer extends legacybridge.v1122.net.minecraft.client.renderer.entity.RenderLivingBase {
    private legacybridge.v1122.net.minecraft.client.model.ModelPlayer model;
    public legacybridge.v1122.net.minecraft.client.model.ModelPlayer func_177087_b() { return model; }
    protected RenderPlayer() { this(false); }
    RenderPlayer(boolean slim) {
        model = new legacybridge.v1122.net.minecraft.client.model.ModelPlayer(0F, slim);
        model.field_78091_s = false;
    }
}
