// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntitySelectors {
    /** getTeamCollisionPredicate: entities that can be pushed. shortcut: no scoreboard team collision rules */
    public static com.google.common.base.Predicate func_188442_a(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        return e -> e != null && ((legacybridge.v1122.net.minecraft.entity.Entity) e).func_70104_M();
    }
    protected EntitySelectors() {}
    // ---- added by tools/stubgen --merge
    /** IS_ALIVE */
    public static com.google.common.base.Predicate field_94557_a = e -> e != null && !((legacybridge.v1122.net.minecraft.entity.Entity) e).field_70128_L;
    // ---- added by tools/stubgen --merge
    public static final com.google.common.base.Predicate field_180132_d = e -> !(e instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && p.func_175149_v()); // NOT_SPECTATING, vanilla 1.12.2
    // ---- added by tools/stubgen --merge
    public static class ArmoredMob implements com.google.common.base.Predicate<legacybridge.v1122.net.minecraft.entity.Entity> {
        public ArmoredMob(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
            legacybridge.facade.Stub.hit("EntitySelectors$ArmoredMob.<init>(Lnet/minecraft/item/ItemStack;)V");
        }
        public boolean apply(legacybridge.v1122.net.minecraft.entity.Entity p0) {
            legacybridge.facade.Stub.hit("EntitySelectors$ArmoredMob.apply(Lnet/minecraft/entity/Entity;)Z");
            return false;
        }
        protected ArmoredMob() {}
    }
}
