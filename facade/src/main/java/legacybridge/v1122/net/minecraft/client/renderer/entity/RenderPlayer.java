package legacybridge.v1122.net.minecraft.client.renderer.entity;

import legacybridge.v1122.net.minecraft.client.model.ModelPlayer;

public class RenderPlayer extends RenderLivingBase {
    private ModelPlayer model;
    public ModelPlayer func_177087_b() { return model; }
    protected RenderPlayer() { this(false); }
    RenderPlayer(boolean slim) {
        model = new ModelPlayer(0F, slim);
        model.field_78091_s = false;
    }
}
