// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21/K26: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAISwimming extends EntityAIBase {
    private final legacybridge.v1122.net.minecraft.entity.EntityLiving entity;
    public EntityAISwimming(legacybridge.v1122.net.minecraft.entity.EntityLiving entity) { this.entity = entity; func_75248_a(4); }
    protected EntityAISwimming() { this(null); }
    @Override public boolean func_75250_a() { return entity.func_70090_H() || entity.func_180799_ab(); }
    @Override public void func_75246_d() { if (entity.func_70681_au().nextFloat() < 0.8F) entity.field_70703_bu = true; }
}
