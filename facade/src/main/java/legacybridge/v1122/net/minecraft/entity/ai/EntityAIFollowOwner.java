// 1.12.2's AI for a pet that keeps up with its owner (hand-written): walks after them, and jumps to their side when left far behind.
package legacybridge.v1122.net.minecraft.entity.ai;

import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.entity.passive.EntityTameable;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIFollowOwner extends EntityAIBase {
    private EntityTameable field_75338_d; // tameable
    private EntityLivingBase field_75339_e; // owner
    private double speed;
    private float near, far; // stops this close, starts this far away
    private int wait;

    protected EntityAIFollowOwner() {}
    public EntityAIFollowOwner(EntityTameable pet, double speed, float far, float near) {
        field_75338_d = pet; this.speed = speed; this.far = far; this.near = near;
        func_75248_a(3);
    }
    @Override public boolean func_75250_a() {
        var owner = field_75338_d.func_70902_q();
        if (owner == null || owner instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && p.func_175149_v()) return false;
        if (field_75338_d.func_70906_o() || field_75338_d.func_70068_e(owner) < far * far) return false;
        field_75339_e = owner;
        return true;
    }
    @Override public boolean func_75253_b() { return !field_75338_d.func_70661_as().func_75500_f() && field_75338_d.func_70068_e(field_75339_e) > near * near && !field_75338_d.func_70906_o(); }
    @Override public void func_75249_e() { wait = 0; }
    @Override public void func_75251_c() { field_75339_e = null; field_75338_d.func_70661_as().func_75499_g(); }
    @Override public void func_75246_d() {
        field_75338_d.func_70671_ap().func_75651_a(field_75339_e, 10F, field_75338_d.func_70646_bf());
        if (field_75338_d.func_70906_o() || --wait > 0) return;
        wait = 10;
        if (field_75338_d.func_70661_as().func_75497_a(field_75339_e, speed) || field_75338_d.func_110167_bD() || field_75338_d.func_184218_aH() || field_75338_d.func_70068_e(field_75339_e) < 144) return;
        int x = (int) Math.floor(field_75339_e.field_70165_t), y = (int) Math.floor(field_75339_e.func_174813_aQ().field_72338_b), z = (int) Math.floor(field_75339_e.field_70161_v);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
            if (Math.abs(dx) < 2 && Math.abs(dz) < 2) continue; // not on top of them
            var at = new BlockPos(x + dx, y, z + dz);
            var w = field_75338_d.field_70170_p;
            if (!w.func_180495_p(at.func_177977_b()).func_185917_h() || !w.func_175623_d(at) || !w.func_175623_d(at.func_177984_a())) continue;
            field_75338_d.func_70012_b(x + dx + 0.5, y, z + dz + 0.5, field_75338_d.field_70177_z, field_75338_d.field_70125_A);
            field_75338_d.func_70661_as().func_75499_g();
            return;
        }
    }
}
