// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2's EntityItemFrame. shortcut: a framed map isn't told about its frame (no marker on the map).
package legacybridge.v1122.net.minecraft.entity.item;

import legacybridge.v1122.net.minecraft.init.SoundEvents;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.network.datasync.DataParameter;
import legacybridge.v1122.net.minecraft.network.datasync.DataSerializers;
import legacybridge.v1122.net.minecraft.network.datasync.EntityDataManager;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;

public class EntityItemFrame extends legacybridge.v1122.net.minecraft.entity.EntityHanging {
    private static final DataParameter field_184525_c = EntityDataManager.func_187226_a(EntityItemFrame.class, DataSerializers.field_187196_f); // ITEM
    private static final DataParameter field_184526_d = EntityDataManager.func_187226_a(EntityItemFrame.class, DataSerializers.field_187192_b); // ROTATION
    private float field_82337_e = 1.0F; // itemDropChance

    protected EntityItemFrame() {}
    public EntityItemFrame(legacybridge.v1122.net.minecraft.world.World world) { super(world); }
    public EntityItemFrame(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing facing) { super(world, pos); func_174859_a(facing); }

    @Override protected void func_70088_a() {
        func_184212_Q().func_187214_a(field_184525_c, ItemStack.field_190927_a);
        func_184212_Q().func_187214_a(field_184526_d, 0);
    }
    @Override public float func_70111_Y() { return 0.0F; }
    @Override public int func_82329_d() { return 12; }
    @Override public int func_82330_g() { return 12; }
    /** attackEntityFrom: the first hit only takes the item out */
    @Override public boolean func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource source, float amount) {
        if (legacyBridgeVanilla) return super.func_70097_a(source, amount);
        if (func_180431_b(source)) return false;
        if (source.func_94541_c() || func_82335_i().func_190926_b()) return super.func_70097_a(source, amount);
        if (!field_70170_p.field_72995_K) {
            func_146065_b(source.func_76346_g(), false);
            func_184185_a(SoundEvents.field_187629_cO, 1.0F, 1.0F);
            func_82334_a(ItemStack.field_190927_a);
        }
        return true;
    }
    @Override public void func_110128_b(legacybridge.v1122.net.minecraft.entity.Entity breaker) { func_184185_a(SoundEvents.field_187623_cM, 1.0F, 1.0F); func_146065_b(breaker, true); }
    @Override public void func_184523_o() { func_184185_a(SoundEvents.field_187626_cN, 1.0F, 1.0F); }
    /** dropItemOrSelf */
    public void func_146065_b(legacybridge.v1122.net.minecraft.entity.Entity breaker, boolean self) {
        if (!field_70170_p.func_82736_K().func_82766_b("doEntityDrops")) return;
        var held = func_82335_i();
        if (breaker instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && p.field_71075_bZ.field_75098_d) { func_110131_b(held); return; }
        if (self) func_70099_a(new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151160_bD), 0.0F);
        if (!held.func_190926_b() && field_70146_Z.nextFloat() < field_82337_e) { held = held.func_77946_l(); func_110131_b(held); func_70099_a(held, 0.0F); }
    }
    /** removeFrameFromMap */
    public void func_110131_b(ItemStack stack) { if (!stack.func_190926_b()) func_82334_a(ItemStack.field_190927_a); }
    /** What the game's own frame holds, for its stand-in. */
    public void legacyBridgeHolds(ItemStack stack, int turn) { func_184212_Q().func_187227_b(field_184525_c, stack); func_184212_Q().func_187227_b(field_184526_d, turn); }
    /** getDisplayedItem */
    public ItemStack func_82335_i() { return (ItemStack) func_184212_Q().func_187225_a(field_184525_c); }
    /** setDisplayedItem */
    public void func_82334_a(ItemStack stack) { show(stack, true); }
    private void show(ItemStack stack, boolean news) {
        if (!stack.func_190926_b()) { stack = stack.func_77946_l(); stack.func_190920_e(1); }
        func_184212_Q().func_187227_b(field_184525_c, stack);
        if (!stack.func_190926_b()) func_184185_a(SoundEvents.field_187620_cL, 1.0F, 1.0F);
        if (news && field_174861_a != null) field_70170_p.func_175666_e(field_174861_a, legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a);
    }
    /** getRotation, setItemRotation */
    public int func_82333_j() { return (Integer) func_184212_Q().func_187225_a(field_184526_d); }
    public void func_82336_g(int turn) {
        func_184212_Q().func_187227_b(field_184526_d, turn % 8);
        if (field_174861_a != null) field_70170_p.func_175666_e(field_174861_a, legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a);
    }
    @Override public void func_70014_b(NBTTagCompound tag) {
        if (!func_82335_i().func_190926_b()) {
            tag.func_74782_a("Item", func_82335_i().func_77955_b(new NBTTagCompound()));
            tag.func_74774_a("ItemRotation", (byte) func_82333_j());
            tag.func_74776_a("ItemDropChance", field_82337_e);
        }
        super.func_70014_b(tag);
    }
    @Override public void func_70037_a(NBTTagCompound tag) {
        var item = tag.func_74775_l("Item");
        if (!item.func_82582_d()) {
            var stack = new ItemStack(item);
            func_184212_Q().func_187227_b(field_184525_c, stack);
            func_184212_Q().func_187227_b(field_184526_d, tag.func_74771_c("ItemRotation") % 8);
            if (tag.func_150297_b("ItemDropChance", 99)) field_82337_e = tag.func_74760_g("ItemDropChance");
        }
        super.func_70037_a(tag);
    }
    /** processInitialInteract: put the held item in, or turn the one inside */
    @Override public boolean func_184230_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand) {
        if (field_70170_p.field_72995_K) return true;
        var held = player.func_184586_b(hand);
        if (func_82335_i().func_190926_b()) {
            if (held.func_190926_b()) return true;
            func_82334_a(held);
            if (!player.field_71075_bZ.field_75098_d) held.func_190918_g(1);
        } else {
            func_184185_a(SoundEvents.field_187632_cP, 1.0F, 1.0F);
            func_82336_g(func_82333_j() + 1);
        }
        return true;
    }
    /** getAnalogOutput */
    public int func_174866_q() { return func_82335_i().func_190926_b() ? 0 : func_82333_j() % 8 + 1; }
}
