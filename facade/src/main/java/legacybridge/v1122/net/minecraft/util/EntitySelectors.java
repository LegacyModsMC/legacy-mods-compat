package legacybridge.v1122.net.minecraft.util;

import com.google.common.base.Predicate;
import legacybridge.v1122.net.minecraft.entity.Entity;

public class EntitySelectors {
    /** getTeamCollisionPredicate: entities that can be pushed. shortcut: no scoreboard team collision rules */
    public static Predicate func_188442_a(Entity p0) {
        return e -> e != null && ((Entity) e).func_70104_M();
    }
    protected EntitySelectors() {}
    /** IS_ALIVE */
    public static Predicate field_94557_a = e -> e != null && !((Entity) e).field_70128_L;
    public static final Predicate field_180132_d = e -> !(e instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && p.func_175149_v()); // NOT_SPECTATING, vanilla 1.12.2
    public static class ArmoredMob implements Predicate<Entity> {
        public ArmoredMob(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
            legacybridge.facade.Stub.hit("EntitySelectors$ArmoredMob.<init>(Lnet/minecraft/item/ItemStack;)V");
        }
        public boolean apply(Entity p0) {
            legacybridge.facade.Stub.hit("EntitySelectors$ArmoredMob.apply(Lnet/minecraft/entity/Entity;)Z");
            return false;
        }
        protected ArmoredMob() {}
    }
}
