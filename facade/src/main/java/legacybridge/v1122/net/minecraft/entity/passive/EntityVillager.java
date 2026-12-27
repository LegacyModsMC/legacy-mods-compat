// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity.passive;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityVillager extends legacybridge.v1122.net.minecraft.entity.EntityAgeable implements legacybridge.v1122.net.minecraft.entity.INpc, legacybridge.v1122.net.minecraft.entity.IMerchant {
    /** canDespawn */
    @Override protected boolean func_70692_ba() { return false; }
    protected EntityVillager() {}
    /** canBeLeashedTo: never */
    @Override public boolean func_184652_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) { return false; }

    public interface ITradeList {
        default void func_190888_a(legacybridge.v1122.net.minecraft.entity.IMerchant p0, legacybridge.v1122.net.minecraft.village.MerchantRecipeList p1, java.util.Random p2) {
            legacybridge.facade.Stub.hit("EntityVillager$ITradeList.func_190888_a(Lnet/minecraft/entity/IMerchant;Lnet/minecraft/village/MerchantRecipeList;Ljava/util/Random;)V");
        }
    }

    public static class PriceInfo extends legacybridge.v1122.net.minecraft.util.Tuple {
        public int func_179412_a(java.util.Random p0) {
            legacybridge.facade.Stub.hit("EntityVillager$PriceInfo.func_179412_a(Ljava/util/Random;)I");
            return 0;
        }
        protected PriceInfo() {}
    }
}
