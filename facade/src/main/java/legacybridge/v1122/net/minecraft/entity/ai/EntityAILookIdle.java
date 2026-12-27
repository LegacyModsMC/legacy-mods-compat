// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21/K26: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAILookIdle extends EntityAIBase {
    private final legacybridge.v1122.net.minecraft.entity.EntityLiving entity;
    private double lookX, lookZ;
    private int idleTime;
    public EntityAILookIdle(legacybridge.v1122.net.minecraft.entity.EntityLiving entity) { this.entity = entity; func_75248_a(3); }
    protected EntityAILookIdle() { this(null); }
    @Override public boolean func_75250_a() { return entity.func_70681_au().nextFloat() < 0.02F; }
    @Override public boolean func_75253_b() { return idleTime >= 0; }
    @Override public void func_75249_e() {
        double a = Math.PI * 2D * entity.func_70681_au().nextDouble();
        lookX = Math.cos(a); lookZ = Math.sin(a);
        idleTime = 20 + entity.func_70681_au().nextInt(20);
    }
    @Override public void func_75246_d() {
        --idleTime;
        entity.func_70671_ap().func_75650_a(entity.field_70165_t + lookX, entity.field_70163_u + entity.func_70047_e(), entity.field_70161_v + lookZ, 10F, entity.func_70646_bf());
    }
}
