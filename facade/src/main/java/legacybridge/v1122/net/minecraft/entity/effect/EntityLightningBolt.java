// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.effect;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityLightningBolt extends legacybridge.v1122.net.minecraft.entity.effect.EntityWeatherEffect {
    /** a strike at that place; World.spawnEntity or addWeatherEffect makes it a real one (p4: only light and sound) */
    public EntityLightningBolt(legacybridge.v1122.net.minecraft.world.World p0, double p1, double p2, double p3, boolean p4) {
        field_70170_p = p0;
        func_70107_b(p1, p2, p3);
        legacyBridgeEffectOnly = p4;
    }
    protected EntityLightningBolt() {}
    public boolean legacyBridgeEffectOnly;
    // ---- added by tools/stubgen --merge
    public long field_70264_a;
}
