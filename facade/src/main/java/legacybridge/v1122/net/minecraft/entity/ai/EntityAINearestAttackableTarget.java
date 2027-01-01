// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21/K26: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.EntityCreature;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;

public class EntityAINearestAttackableTarget<T extends EntityLivingBase> extends EntityAITarget {
    protected final Class field_75307_b; // targetClass
    private final int targetChance;
    protected final Sorter field_75306_g;
    protected EntityLivingBase field_75309_a; // targetEntity
    protected com.google.common.base.Predicate field_82643_g; // targetEntitySelector
    public EntityAINearestAttackableTarget(EntityCreature creature, Class target, boolean checkSight) { this(creature, target, checkSight, false); }
    public EntityAINearestAttackableTarget(EntityCreature creature, Class target, boolean checkSight, boolean onlyNearby) { this(creature, target, 10, checkSight, onlyNearby, null); }
    public EntityAINearestAttackableTarget(EntityCreature creature, Class target, int chance, boolean checkSight, boolean onlyNearby, com.google.common.base.Predicate selector) {
        super(creature, checkSight, onlyNearby);
        field_75307_b = target; targetChance = chance; field_75306_g = new Sorter(creature); field_82643_g = selector; func_75248_a(1);
    }
    protected EntityAINearestAttackableTarget() { this(null, null, false); }
    @Override public boolean func_75250_a() {
        if (targetChance > 0 && field_75299_d.func_70681_au().nextInt(targetChance) != 0) return false;
        double r = func_111175_f();
        var list = new java.util.ArrayList<Entity>(field_75299_d.field_70170_p.func_72872_a(field_75307_b, field_75299_d.func_174813_aQ().func_72314_b(r, 4D, r)));
        list.removeIf(e -> (field_82643_g != null && !field_82643_g.apply(e)) || !(e instanceof EntityLivingBase l) || !func_75296_a(l, false));
        if (list.isEmpty()) return false;
        list.sort(field_75306_g);
        field_75309_a = (EntityLivingBase) list.get(0);
        return true;
    }
    @Override public void func_75249_e() { field_75299_d.func_70624_b(field_75309_a); field_188509_g = field_75309_a; super.func_75249_e(); }
    public static class Sorter implements java.util.Comparator<Entity> {
        private final Entity entity;
        public Sorter(Entity entity) { this.entity = entity; }
        public int compare(Entity a, Entity b) { return Double.compare(entity.func_70068_e(a), entity.func_70068_e(b)); }
        protected Sorter() { this(null); }
    }
}
