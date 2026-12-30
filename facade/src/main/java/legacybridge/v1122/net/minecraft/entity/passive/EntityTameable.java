// 1.12.2's tameable animal (hand-written): who owns it, tamed or not, told to sit or not.
package legacybridge.v1122.net.minecraft.entity.passive;

import com.google.common.base.Optional;
import java.util.UUID;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.entity.IEntityOwnable;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.network.datasync.DataParameter;
import legacybridge.v1122.net.minecraft.network.datasync.DataSerializers;
import legacybridge.v1122.net.minecraft.network.datasync.EntityDataManager;
import legacybridge.v1122.net.minecraft.world.World;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityTameable extends EntityAnimal implements IEntityOwnable {
    protected static DataParameter field_184755_bv = EntityDataManager.func_187226_a(EntityTameable.class, DataSerializers.field_187191_a); // TAMED: 1 sitting, 4 tamed
    protected static DataParameter field_184756_bw = EntityDataManager.func_187226_a(EntityTameable.class, DataSerializers.field_187203_m); // OWNER_UNIQUE_ID

    protected EntityTameable() {}
    public EntityTameable(World world) { super(world); func_175544_ck(); }
    /** setupTamedAI */
    protected void func_175544_ck() {}
    @Override protected void func_70088_a() {
        super.func_70088_a();
        field_70180_af.func_187214_a(field_184755_bv, (byte) 0);
        field_70180_af.func_187214_a(field_184756_bw, Optional.absent());
    }
    @Override public void func_70014_b(NBTTagCompound nbt) {
        super.func_70014_b(nbt);
        nbt.func_74778_a("OwnerUUID", func_184753_b() == null ? "" : func_184753_b().toString());
        nbt.func_74757_a("Sitting", func_70906_o());
    }
    @Override public void func_70037_a(NBTTagCompound nbt) {
        super.func_70037_a(nbt);
        String owner = nbt.func_74779_i("OwnerUUID");
        if (!owner.isEmpty()) try { // shortcut: the player names of worlds before 1.8 aren't looked up
            func_184754_b(UUID.fromString(owner));
            func_70903_f(true);
        } catch (IllegalArgumentException notAnId) { func_70903_f(false); }
        func_70904_g(nbt.func_74767_n("Sitting"));
    }
    private boolean flag(int bit) { return ((Byte) field_70180_af.func_187225_a(field_184755_bv) & bit) != 0; }
    private void flag(int bit, boolean on) {
        byte was = (Byte) field_70180_af.func_187225_a(field_184755_bv);
        field_70180_af.func_187227_b(field_184755_bv, (byte) (on ? was | bit : was & ~bit));
    }
    /** isTamed */
    public boolean func_70909_n() { return flag(4); }
    /** setTamed */
    public void func_70903_f(boolean tamed) { flag(4, tamed); func_175544_ck(); }
    /** isSitting */
    public boolean func_70906_o() { return flag(1); }
    /** setSitting */
    public void func_70904_g(boolean sitting) { flag(1, sitting); }
    /** getOwnerId */
    public UUID func_184753_b() { return (UUID) ((Optional) field_70180_af.func_187225_a(field_184756_bw)).orNull(); }
    /** setOwnerId */
    public void func_184754_b(UUID id) { field_70180_af.func_187227_b(field_184756_bw, Optional.fromNullable(id)); }
    /** setTamedBy */
    public void func_193101_c(EntityPlayer player) { func_70903_f(true); func_184754_b(player.func_110124_au()); }
    /** getOwner: null while they aren't in this world */
    public EntityLivingBase func_70902_q() { return func_184753_b() == null ? null : field_70170_p.func_152378_a(func_184753_b()); }
    /** isOwner */
    public boolean func_152114_e(EntityLivingBase who) { return who == func_70902_q(); }
    /** shouldAttackEntity */
    public boolean func_142018_a(EntityLivingBase target, EntityLivingBase owner) { return true; }
    /** playTameEffect: hearts, or smoke when it refused */
    protected void func_70908_e(boolean tamed) {
        var type = tamed ? legacybridge.v1122.net.minecraft.util.EnumParticleTypes.HEART : legacybridge.v1122.net.minecraft.util.EnumParticleTypes.SMOKE_NORMAL;
        for (int i = 0; i < 7; i++)
            field_70170_p.func_175688_a(type, field_70165_t + (field_70146_Z.nextFloat() * 2 - 1) * field_70130_N, field_70163_u + 0.5 + field_70146_Z.nextFloat() * field_70131_O, field_70161_v + (field_70146_Z.nextFloat() * 2 - 1) * field_70130_N,
                    field_70146_Z.nextGaussian() * 0.02, field_70146_Z.nextGaussian() * 0.02, field_70146_Z.nextGaussian() * 0.02, new int[0]);
    }
    /** handleStatusUpdate: 7 tamed, 6 not */
    @Override public void func_70103_a(byte state) {
        if (state == 7 || state == 6) func_70908_e(state == 7);
        else super.func_70103_a(state);
    }
}
