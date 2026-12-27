// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ISpecialArmor {
    default legacybridge.v1122.net.minecraftforge.common.ISpecialArmor.ArmorProperties getProperties(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, legacybridge.v1122.net.minecraft.util.DamageSource p2, double p3, int p4) {
        legacybridge.facade.Stub.hit("ISpecialArmor.getProperties(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/DamageSource;DI)Lnet/minecraftforge/common/ISpecialArmor$ArmorProperties;");
        return null;
    }
    default int getArmorDisplay(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, int p2) {
        legacybridge.facade.Stub.hit("ISpecialArmor.getArmorDisplay(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;I)I");
        return 0;
    }
    default void damageArmor(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, legacybridge.v1122.net.minecraft.util.DamageSource p2, int p3, int p4) {
        legacybridge.facade.Stub.hit("ISpecialArmor.damageArmor(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/DamageSource;II)V");
    }

    public static class ArmorProperties implements java.lang.Comparable<legacybridge.v1122.net.minecraftforge.common.ISpecialArmor.ArmorProperties> {
        public int Priority = 0;
        public int AbsorbMax = Integer.MAX_VALUE;
        public double AbsorbRatio = 0;
        public double Armor = 0;
        public double Toughness = 0;
        public int Slot = 0;
        public ArmorProperties(int priority, double ratio, int max) { Priority = priority; AbsorbRatio = ratio; AbsorbMax = max; }
        protected ArmorProperties() {}
        /** Higher priority first, as Forge sorted them. */
        public int compareTo(legacybridge.v1122.net.minecraftforge.common.ISpecialArmor.ArmorProperties o) { return Integer.compare(o.Priority, Priority); }
        public java.lang.String toString() { return String.format("%d, %d, %f, %d", Priority, AbsorbMax, AbsorbRatio, Slot); }
        public legacybridge.v1122.net.minecraftforge.common.ISpecialArmor.ArmorProperties copy() {
            var c = new ArmorProperties(Priority, AbsorbRatio, AbsorbMax);
            c.Armor = Armor; c.Toughness = Toughness; c.Slot = Slot;
            return c;
        }
    }
}
