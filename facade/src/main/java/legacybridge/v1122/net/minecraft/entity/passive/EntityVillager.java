package legacybridge.v1122.net.minecraft.entity.passive;

import java.util.Random;
import legacybridge.v1122.net.minecraft.entity.IMerchant;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.village.MerchantRecipeList;

public class EntityVillager extends legacybridge.v1122.net.minecraft.entity.EntityAgeable implements legacybridge.v1122.net.minecraft.entity.INpc, IMerchant {
    /** canDespawn */
    @Override protected boolean func_70692_ba() { return false; }
    public EntityVillager(legacybridge.v1122.net.minecraft.world.World p0) {
        super(p0);
        func_70105_a(0.6F, 1.95F);
    }
    protected EntityVillager() {}
    /** canBeLeashedTo: never */
    @Override public boolean func_184652_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) { return false; }

    public interface ITradeList {
        default void func_190888_a(IMerchant p0, MerchantRecipeList p1, Random p2) {
            legacybridge.facade.Stub.hit("EntityVillager$ITradeList.func_190888_a(Lnet/minecraft/entity/IMerchant;Lnet/minecraft/village/MerchantRecipeList;Ljava/util/Random;)V");
        }
    }

    /** how many, from the first to the second */
    public static class PriceInfo extends legacybridge.v1122.net.minecraft.util.Tuple<Integer, Integer> {
        public PriceInfo(int from, int to) { super(from, to); }
        protected PriceInfo() {}
        /** getPrice */
        public int func_179412_a(Random random) { return func_76341_a() >= func_76340_b() ? func_76341_a() : func_76341_a() + random.nextInt(func_76340_b() - func_76341_a() + 1); }
    }
    private static int count(EntityVillager.PriceInfo price, Random random) { return price == null ? 1 : price.func_179412_a(random); }
    private static Item EMERALD() { return legacybridge.v1122.net.minecraft.init.Items.field_151166_bC; }
    public static class EmeraldForItems implements ITradeList {
        public Item field_179405_a; // buyingItem
        public PriceInfo field_179404_b;
        public EmeraldForItems(Item p0, PriceInfo p1) { field_179405_a = p0; field_179404_b = p1; }
        protected EmeraldForItems() {}
        @Override public void func_190888_a(IMerchant merchant, MerchantRecipeList recipes, Random random) {
            recipes.add(new legacybridge.v1122.net.minecraft.village.MerchantRecipe(new ItemStack(field_179405_a, count(field_179404_b, random), 0), ItemStack.field_190927_a, new ItemStack(EMERALD())));
        }
    }
    public static class ListItemForEmeralds implements ITradeList {
        public ItemStack field_179403_a; // itemToBuy
        public PriceInfo field_179402_b;
        public ListItemForEmeralds(Item p0, PriceInfo p1) { this(new ItemStack(p0), p1); }
        public ListItemForEmeralds(ItemStack p0, PriceInfo p1) { field_179403_a = p0; field_179402_b = p1; }
        protected ListItemForEmeralds() {}
        /** a price below nothing: that many of the item for one emerald */
        @Override public void func_190888_a(IMerchant merchant, MerchantRecipeList recipes, Random random) {
            int price = count(field_179402_b, random);
            var pay = new ItemStack(EMERALD(), Math.max(1, price), 0);
            var get = field_179403_a.func_77946_l();
            if (price < 0) get.func_190920_e(-price);
            recipes.add(new legacybridge.v1122.net.minecraft.village.MerchantRecipe(pay, ItemStack.field_190927_a, get));
        }
    }
}
