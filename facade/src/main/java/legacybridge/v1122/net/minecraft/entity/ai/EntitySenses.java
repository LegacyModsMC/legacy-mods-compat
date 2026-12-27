// Started as a GENERATED STUB (tools/stubgen); hand-implemented (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntitySenses {
    private final legacybridge.v1122.net.minecraft.entity.EntityLiving entity;
    public EntitySenses(legacybridge.v1122.net.minecraft.entity.EntityLiving entity) { this.entity = entity; }
    protected EntitySenses() { this(null); }
    /** canSee: the entity's own line-of-sight test */
    public boolean func_75522_a(legacybridge.v1122.net.minecraft.entity.Entity target) { return entity.func_70685_l(target); }
    /** clearSensingCache */
    public void func_75523_a() {}
}
