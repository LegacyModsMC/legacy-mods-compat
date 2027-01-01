package legacybridge.v1122.net.minecraft.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import legacybridge.facade.Stub;
import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.item.EntityItem;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.nbt.NBTTagList;
import legacybridge.v1122.net.minecraft.network.datasync.EntityDataManager;
import legacybridge.v1122.net.minecraft.util.DamageSource;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.util.math.Vec3d;
import legacybridge.v1122.net.minecraft.world.World;
import legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityDispatcher;

public abstract class Entity implements legacybridge.v1122.net.minecraft.command.ICommandSender, legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilitySerializable {
    public boolean field_70156_m;
    public World field_70170_p;
    public double field_70169_q;
    public double field_70167_r;
    public double field_70166_s;
    public double field_70165_t;
    public double field_70163_u;
    public double field_70161_v;
    public double field_70159_w;
    public double field_70181_x;
    public double field_70179_y;
    public float field_70177_z;
    public float field_70125_A;
    public float field_70126_B;
    public float field_70127_C;
    public boolean field_70122_E;
    public boolean field_70123_F;
    public boolean field_70128_L;
    public float field_70130_N = 0.6F; // width
    public float field_70131_O = 1.8F; // height
    public float field_70140_Q;
    public float field_70143_R;
    /** velocityChanged: the server sends the new motion to the client (players move themselves otherwise) */
    public boolean field_70133_I;
    public double field_70142_S;
    public double field_70137_T;
    public double field_70136_U;
    public float field_70138_W;
    public boolean field_70145_X;
    public java.util.Random field_70146_Z = new java.util.Random(); // rand
    private static int legacyBridgeNextId = 1; // 1.12.2 nextEntityID
    private int field_145783_c = legacyBridgeNextId++; // entityId
    private AxisAlignedBB field_70121_D = new AxisAlignedBB(0, 0, 0, 0, 0, 0); // boundingBox
    public int field_70173_aa; // ticksExisted
    public boolean field_70124_G, field_70132_H; // collided, collidedVertically
    /** 1.12.2's "fire": ticks it still burns (a client's copy: 1 while the server says it burns) */
    public int legacyBridgeFire;
    /** Set by Tier 3 each tick: its head is inside a full block */
    public boolean legacyBridgeInWall;
    /** Set by Tier 3: a cobweb or berry bush holds it for its next move (what is left of x, y and z) */
    public double[] legacyBridgeStuck;
    /** The modern entity standing for this one (Tier 3), or null. */
    public Object legacyBridgeModern;
    /** It stands for a creature the game itself runs (a player, a vanilla mob): what is done to it is done to that one (Backend.hurt and on). */
    public boolean legacyBridgeVanilla;
    public boolean field_70178_ae;
    /** 1.12.2's constructor: in its world at 0,0,0, then the subclass's entityInit. */
    public Entity(World p0) {
        field_70170_p = p0;
        var data = field_70180_af;
        field_70180_af = null; // 1.12.2 made the data manager after this first setPosition; mods test for null there (Thaumcraft's flux rift)
        func_70107_b(0, 0, 0);
        field_70180_af = data;
        if (p0 != null && p0.field_73011_w != null) field_71093_bK = p0.field_73011_w.getDimension(); // dimension, as 1.12.2
        func_70088_a();
    }
    /** entityInit (abstract in 1.12.2) */
    protected void func_70088_a() {}
    /** setDead: Tier 3 removes the modern entity at the end of its tick. */
    public void func_70106_y() { field_70128_L = true; }
    /** setSize */
    protected void func_70105_a(float w, float h) {
        if (w == field_70130_N && h == field_70131_O) return;
        field_70130_N = w; field_70131_O = h;
        var bb = field_70121_D;
        field_70121_D = new AxisAlignedBB(bb.field_72340_a, bb.field_72338_b, bb.field_72339_c, bb.field_72340_a + w, bb.field_72338_b + h, bb.field_72339_c + w);
    }
    /** setPosition: also the box around it */
    public void func_70107_b(double x, double y, double z) {
        field_70165_t = x; field_70163_u = y; field_70161_v = z;
        field_70176_ah = (int) Math.floor(x / 16); field_70162_ai = (int) Math.floor(y / 16); field_70164_aj = (int) Math.floor(z / 16); // chunkCoordX/Y/Z
        float f = field_70130_N / 2F;
        field_70121_D = new AxisAlignedBB(x - f, y, z - f, x + f, y + field_70131_O, z + f);
    }
    /** onUpdate */
    public void func_70071_h_() { func_70030_z(); }
    /** onEntityUpdate: last position and rotation, age, portal cooldown, burning. Tier 3 lights it (fire, lava) and puts it out.
     * shortcut: no nether-portal handling (the modern entity falls out of the world itself); add as mods need it. */
    public void func_70030_z() {
        if (field_71088_bW > 0) field_71088_bW--; // timeUntilPortal (mods' portal blocks set it)
        field_70169_q = field_70165_t; field_70167_r = field_70163_u; field_70166_s = field_70161_v;
        field_70127_C = field_70125_A; field_70126_B = field_70177_z;
        field_70173_aa++;
        if (legacyBridgeVanilla || field_70170_p == null || field_70170_p.field_72995_K) return;
        if (legacyBridgeFire > 0) {
            if (func_70045_F()) legacyBridgeFire = Math.max(0, legacyBridgeFire - 4);
            else if (legacyBridgeFire-- % 20 == 0) func_70097_a(DamageSource.field_76370_b, 1.0F);
        }
        if (field_70143_R > 0) { if (func_70090_H()) field_70143_R = 0F; else if (func_180799_ab()) field_70143_R *= 0.5F; }
    }
    /** setFire */
    public void func_70015_d(int seconds) { if (legacyBridgeVanilla) Backend.Holder.get().burn(this, seconds * 20); else legacyBridgeFire = Math.max(legacyBridgeFire, seconds * 20); }
    /** extinguish */
    public void func_70066_B() { if (legacyBridgeVanilla) Backend.Holder.get().burn(this, 0); else legacyBridgeFire = 0; }
    /**
     * move, as 1.12.2: the box is pushed along y, then x, then z, stopped by the block collision boxes in its way.
     * shortcut: no sneaking edge check; add when a mod's entity sneaks.
     */
    public void func_70091_d(MoverType type, double x, double y, double z) {
        if (field_70145_X) { // noClip
            func_174826_a(func_174813_aQ().func_72317_d(x, y, z));
            legacyBridgeResetPosition();
            return;
        }
        if (legacyBridgeStuck != null) {
            x *= legacyBridgeStuck[0]; y *= legacyBridgeStuck[1]; z *= legacyBridgeStuck[2];
            field_70159_w = field_70181_x = field_70179_y = 0;
            legacyBridgeStuck = null;
        }
        double ox = x, oy = y, oz = z;
        boolean wasOnGround = field_70122_E;
        List<AxisAlignedBB> boxes = field_70170_p.func_184144_a(this, func_174813_aQ().func_72321_a(x, y, z));
        var bb = func_174813_aQ();
        if (y != 0) { for (var b : boxes) y = b.func_72323_b(bb, y); bb = bb.func_72317_d(0, y, 0); }
        if (x != 0) { for (var b : boxes) x = b.func_72316_a(bb, x); if (x != 0) bb = bb.func_72317_d(x, 0, 0); }
        if (z != 0) { for (var b : boxes) z = b.func_72322_c(bb, z); if (z != 0) bb = bb.func_72317_d(0, 0, z); }
        // step up a ledge of at most stepHeight, as 1.12.2 (a mount walks up one block)
        if (field_70138_W > 0 && (ox != x || oz != z) && (wasOnGround || oy != y && oy < 0)) {
            var up = func_174813_aQ();
            List<AxisAlignedBB> around = field_70170_p.func_184144_a(this, up.func_72321_a(ox, field_70138_W, oz));
            double ux = ox, uz = oz, rise = field_70138_W, down = -field_70138_W;
            for (var b : around) rise = b.func_72323_b(up, rise);
            up = up.func_72317_d(0, rise, 0);
            for (var b : around) ux = b.func_72316_a(up, ux);
            up = up.func_72317_d(ux, 0, 0);
            for (var b : around) uz = b.func_72322_c(up, uz);
            up = up.func_72317_d(0, 0, uz);
            for (var b : around) down = b.func_72323_b(up, down);
            if (ux * ux + uz * uz > x * x + z * z) { bb = up.func_72317_d(0, down, 0); x = ux; z = uz; }
        }
        func_174826_a(bb);
        legacyBridgeResetPosition();
        field_70123_F = ox != x || oz != z;      // collidedHorizontally
        field_70132_H = oy != y;                 // collidedVertically
        field_70122_E = field_70132_H && oy < 0; // onGround
        field_70124_G = field_70123_F || field_70132_H;
        if (ox != x) field_70159_w = 0;
        if (oz != z) field_70179_y = 0;
        var below = new BlockPos((int) Math.floor(field_70165_t), (int) Math.floor(field_70163_u - 0.2D), (int) Math.floor(field_70161_v));
        func_184231_a(y, field_70122_E, field_70170_p.func_180495_p(below), below);
        var block = field_70170_p.func_180495_p(below).func_177230_c();
        if (oy != y) block.func_176216_a(field_70170_p, this); // onLanded: stops it, or throws it back up (Tinkers' slime)
        if (!func_70041_e_() || func_184218_aH()) return; // canTriggerWalking
        if (field_70122_E) block.func_176199_a(field_70170_p, below, this); // onEntityWalk
        field_70140_Q += (float) Math.sqrt(x * x + z * z) * 0.6F;
        field_82151_R += (float) Math.sqrt(x * x + z * z) * 0.6F; // shortcut: climbing a ladder makes no steps
        if (field_82151_R <= legacyBridgeNextStep || field_70170_p.func_175623_d(below)) return;
        legacyBridgeNextStep = (int) field_82151_R + 1;
        if (!func_70090_H()) func_180429_a(below, block); // shortcut: no swimming sound
    }
    /** updateFallState: fall distance grows while falling and resets on landing, where the block decides what the fall does (onFallenUpon). shortcut: vanilla's hay, slime and beds don't soften it */
    protected void func_184231_a(double y, boolean onGround, IBlockState state, BlockPos pos) {
        if (onGround) {
            float fell = field_70143_R;
            field_70143_R = 0F;
            if (fell > 0F) state.func_177230_c().func_180658_a(field_70170_p, pos, this, fell);
        }
        else if (y < 0) field_70143_R = (float) (field_70143_R - y);
    }
    /** resetPositionToBB */
    private void legacyBridgeResetPosition() {
        var bb = func_174813_aQ();
        field_70165_t = (bb.field_72340_a + bb.field_72336_d) / 2; field_70163_u = bb.field_72338_b; field_70161_v = (bb.field_72339_c + bb.field_72334_f) / 2;
    }
    /** setEntityBoundingBox */
    public void func_174826_a(AxisAlignedBB bb) { field_70121_D = bb; }
    /** getEntityId */
    public int func_145782_y() { return field_145783_c; }
    /** setEntityId */
    public void func_145769_d(int id) { field_145783_c = id; }
    /** writeToNBT: position, motion, rotation, ground, then the entity's own data (writeEntityToNBT). shortcut: no fire, air, UUID, passengers or capabilities */
    public NBTTagCompound func_189511_e(NBTTagCompound nbt) {
        if (func_145818_k_()) nbt.func_74778_a("CustomName", func_95999_t());
        nbt.func_74782_a("Pos", legacyBridgeDoubles(field_70165_t, field_70163_u, field_70161_v));
        nbt.func_74782_a("Motion", legacyBridgeDoubles(field_70159_w, field_70181_x, field_70179_y));
        var rot = new NBTTagList();
        rot.func_74742_a(new legacybridge.v1122.net.minecraft.nbt.NBTTagFloat(field_70177_z));
        rot.func_74742_a(new legacybridge.v1122.net.minecraft.nbt.NBTTagFloat(field_70125_A));
        nbt.func_74782_a("Rotation", rot);
        nbt.func_74757_a("OnGround", field_70122_E);
        if (legacyBridgeForgeData != null) nbt.func_74782_a("ForgeData", legacyBridgeForgeData);
        byte[] real = legacyBridgeVanilla ? Backend.Holder.get().creatureData(this) : legacyBridgeCreature;
        if (real != null) nbt.func_74773_a("legacybridge:creature", real);
        func_70014_b(nbt);
        return nbt;
    }
    private static NBTTagList legacyBridgeDoubles(double... v) {
        var l = new NBTTagList();
        for (double d : v) l.func_74742_a(new legacybridge.v1122.net.minecraft.nbt.NBTTagDouble(d));
        return l;
    }
    /** What the game saved of the creature this one was read from (a sheep's wool, a wolf's owner): it comes back when this one is spawned. */
    public byte[] legacyBridgeCreature;
    /** Today's id of a creature 1.12.2 never had, for one a mod makes again from its id. */
    public String legacyBridgeNewer;
    /** readFromNBT */
    public void func_70020_e(NBTTagCompound nbt) {
        if (nbt.func_150297_b("CustomName", 8)) func_96094_a(nbt.func_74779_i("CustomName"));
        var pos = nbt.func_150295_c("Pos", 6);
        var motion = nbt.func_150295_c("Motion", 6);
        var rot = nbt.func_150295_c("Rotation", 5);
        if (motion.func_74745_c() == 3) { field_70159_w = motion.func_150309_d(0); field_70181_x = motion.func_150309_d(1); field_70179_y = motion.func_150309_d(2); }
        if (pos.func_74745_c() == 3) {
            field_70169_q = field_70142_S = field_70165_t = pos.func_150309_d(0);
            field_70167_r = field_70137_T = field_70163_u = pos.func_150309_d(1);
            field_70166_s = field_70136_U = field_70161_v = pos.func_150309_d(2);
        }
        if (rot.func_74745_c() == 2) { field_70126_B = field_70177_z = rot.func_150308_e(0); field_70127_C = field_70125_A = rot.func_150308_e(1); }
        field_70122_E = nbt.func_74767_n("OnGround");
        func_70107_b(field_70165_t, field_70163_u, field_70161_v);
        if (nbt.func_74764_b("ForgeData")) legacyBridgeForgeData = nbt.func_74775_l("ForgeData");
        if (nbt.func_74764_b("legacybridge:creature")) legacyBridgeCreature = nbt.func_74770_j("legacybridge:creature");
        func_70037_a(nbt);
    }
    /** writeToNBTAtomically: with its id; false (nothing written) for a dead one or one without an id */
    public boolean func_184198_c(NBTTagCompound nbt) {
        var id = EntityList.func_191301_a(this);
        if (field_70128_L || id == null) return false;
        nbt.func_74778_a("id", id.toString());
        func_189511_e(nbt);
        return true;
    }
    /** writeToNBTOptional: the same, and not for a rider (its mount saves it) */
    public boolean func_70039_c(NBTTagCompound nbt) { return !func_184218_aH() && func_184198_c(nbt); }
    /** playSound: at the entity, for everyone near */
    public void func_184185_a(legacybridge.v1122.net.minecraft.util.SoundEvent sound, float volume, float pitch) {
        if (field_70170_p != null && !func_174814_R()) field_70170_p.func_184148_a(null, field_70165_t, field_70163_u, field_70161_v, sound, func_184176_by(), volume, pitch);
    }
    /** isSilent */
    public boolean func_174814_R() { return false; }
    /** isInWater: the block it is in is water. shortcut: that one block, not the whole box */
    public boolean func_70090_H() {
        try { return field_70171_ac = field_70170_p != null && field_70170_p.func_180495_p(func_180425_c()).func_185904_a() == Material.field_151586_h; }
        catch (RuntimeException e) { return false; }
    }
    /** isInsideOfMaterial: the block at the eyes is of that material. shortcut: a fluid's surface height is ignored (the whole block counts) */
    public boolean func_70055_a(Material material) {
        var pos = new BlockPos((int) Math.floor(field_70165_t), (int) Math.floor(field_70163_u + func_70047_e()), (int) Math.floor(field_70161_v));
        return field_70170_p != null && field_70170_p.func_180495_p(pos).func_185904_a() == material;
    }
    /** moveRelative(strafe, up, forward, friction): push along where it faces, as 1.12.2 */
    public void func_191958_b(float strafe, float up, float forward, float friction) {
        float f = strafe * strafe + up * up + forward * forward;
        if (f < 1.0E-4F) return;
        f = (float) Math.sqrt(f);
        if (f < 1.0F) f = 1.0F;
        f = friction / f;
        strafe *= f; up *= f; forward *= f;
        float sin = (float) Math.sin(field_70177_z * 0.017453292F), cos = (float) Math.cos(field_70177_z * 0.017453292F);
        field_70159_w += strafe * cos - forward * sin;
        field_70181_x += up;
        field_70179_y += forward * cos + strafe * sin;
    }
    /** getBrightness: the light where it is, 0..1 */
    public float func_70013_c() { return field_70170_p == null ? 1F : field_70170_p.func_175699_k(func_180425_c()) / 15F; }
    /** setPositionAndRotation */
    public void func_70080_a(double x, double y, double z, float yaw, float pitch) {
        field_70169_q = x; field_70167_r = y; field_70166_s = z;
        field_70177_z = yaw; field_70125_A = pitch;
        func_70107_b(x, y, z);
    }
    /** setLocationAndAngles */
    public void func_70012_b(double x, double y, double z, float yaw, float pitch) {
        field_70169_q = field_70142_S = field_70165_t = x;
        field_70167_r = field_70137_T = field_70163_u = y;
        field_70166_s = field_70136_U = field_70161_v = z;
        field_70126_B = field_70177_z = yaw; field_70127_C = field_70125_A = pitch;
        func_70107_b(x, y, z);
    }
    /** getDistanceSq */
    public double func_70092_e(double x, double y, double z) { double dx = field_70165_t - x, dy = field_70163_u - y, dz = field_70161_v - z; return dx * dx + dy * dy + dz * dz; }
    /** getDistanceSq(BlockPos) */
    public double func_174818_b(BlockPos p) { return func_70092_e(p.func_177958_n(), p.func_177956_o(), p.func_177952_p()); }
    /** getDistance */
    public double func_70011_f(double x, double y, double z) { return Math.sqrt(func_70092_e(x, y, z)); }
    /** attackEntityFrom: a plain entity takes no damage (1.12.2) */
    public boolean func_70097_a(DamageSource p0, float p1) { return legacyBridgeVanilla && Backend.Holder.get().hurt(this, p0, p1); }
    /** getLook. shortcut: no interpolation between ticks */
    public Vec3d func_70676_i(float p0) {
        return func_70040_Z();
    }
    /** canBeCollidedWith */
    public boolean func_70067_L() { return false; }
    /** canBePushed */
    public boolean func_70104_M() { return false; }
    /** getCollisionBox (against another entity) */
    public AxisAlignedBB func_70114_g(Entity other) { return null; }
    /** getCollisionBoundingBox */
    public AxisAlignedBB func_70046_E() { return null; }
    /** getCollisionBorderSize */
    public float func_70111_Y() { return 0F; }
    /** doBlockCollisions. shortcut: blocks aren't told an entity touches them (onEntityCollidedWithBlock); add when a mod's block reacts to entities */
    protected void func_145775_I() {}
    /** hasNoGravity. shortcut: not saved (no NoGravity tag) */
    public boolean func_189652_ae() { return legacyBridgeNoGravity; }
    /** canTriggerWalking */
    protected boolean func_70041_e_() { return true; }
    /** isGlowing. shortcut: never (no glowing outline) */
    public boolean func_184202_aL() { return false; }
    /** setFlag. shortcut: the shared flags (burning, sneaking, sprinting, invisible, glowing) aren't kept here; the modern entity has its own */
    protected void func_70052_a(int flag, boolean set) {}
    /** isEntityInvulnerable. shortcut: the flag isn't saved */
    public boolean func_180431_b(DamageSource source) { return field_83001_bt && source != DamageSource.field_76380_i && !source.func_180136_u(); }
    /** performHurtAnimation (client) */
    public void func_70057_ab() {}
    /** markVelocityChanged */
    protected void func_70018_K() { field_70133_I = true; }
    /** addVelocity */
    public void func_70024_g(double x, double y, double z) { field_70159_w += x; field_70181_x += y; field_70179_y += z; }
    /** applyEntityCollision: both are pushed apart, as 1.12.2 */
    public void func_70108_f(Entity e) {
        if (func_184223_x(e) || e.field_70145_X || field_70145_X) return;
        double dx = e.field_70165_t - field_70165_t, dz = e.field_70161_v - field_70161_v, max = Math.max(Math.abs(dx), Math.abs(dz));
        if (max < 0.01) return;
        max = Math.sqrt(max);
        dx /= max; dz /= max;
        double f = Math.min(1, 1 / max);
        dx *= f * 0.05; dz *= f * 0.05;
        if (!func_184207_aI()) func_70024_g(-dx, 0, -dz);
        if (!e.func_184207_aI()) e.func_70024_g(dx, 0, dz);
    }
    /** isRidingSameEntity */
    public boolean func_184223_x(Entity e) { return func_184208_bv() == e.func_184208_bv(); }
    /** getLowestRidingEntity */
    public Entity func_184208_bv() { Entity e = this; while (e.func_184218_aH()) e = e.func_184187_bx(); return e; }
    /** setRotation */
    protected void func_70101_b(float yaw, float pitch) { field_70177_z = yaw % 360F; field_70125_A = pitch % 360F; }
    /** setPositionAndRotationDirect: the client's new position from the server (1.12.2 smooths it in subclasses) */
    public void func_180426_a(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) { func_70107_b(x, y, z); func_70101_b(yaw, pitch); }
    /** getAdjustedHorizontalFacing */
    public EnumFacing func_184172_bi() { return func_174811_aO(); }
    /** dropItemWithOffset */
    public EntityItem func_145778_a(legacybridge.v1122.net.minecraft.item.Item item, int size, float offsetY) { return func_70099_a(new ItemStack(item, size, 0), offsetY); }
    /** Set while a block is asked what a fall onto it does to one of the game's own entities: fall() then only notes {distance, multiplier}, and the game deals the damage. */
    public float[] legacyBridgeFall;
    /** fall: what landing does: its riders land too */
    public void func_180430_e(float distance, float multiplier) { if (legacyBridgeFall != null) { legacyBridgeFall[0] = distance; legacyBridgeFall[1] = multiplier; return; } for (Object rider : new ArrayList<Object>(func_184188_bt())) ((Entity) rider).func_180430_e(distance, multiplier); }
    /** isOffsetPositionInLiquid: free of blocks and liquid there (1.12.2's name means the opposite), so a swimmer can climb out */
    public boolean func_70038_c(double x, double y, double z) {
        var bb = func_174813_aQ().func_72317_d(x, y, z);
        return field_70170_p.func_184144_a(this, bb).isEmpty() && !field_70170_p.func_72953_d(bb);
    }
    /** setRotationYawHead (living entities keep a head yaw) */
    public void func_70034_d(float yaw) {}
    /** getRotationYawHead */
    public float func_70079_am() { return 0F; }
    /** setRenderYawOffset */
    public void func_181013_g(float yaw) {}
    /** processInitialInteract: a player right-clicked it; nothing by default */
    public boolean func_184230_a(EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand) { return false; }

    // ---- riding (D20 note "boats and riding"): 1.12.2's passenger list; a bridged entity's passengers follow the modern ones
    private final List<Entity> field_184244_h = new ArrayList<>(); // riddenByEntities
    public Entity field_184239_as; // ridingEntity
    /** getPassengers */
    public List func_184188_bt() { return field_184244_h.isEmpty() ? java.util.Collections.emptyList() : new ArrayList<>(field_184244_h); }
    /** getControllingPassenger: none by default (a boat's is its first passenger) */
    public Entity func_184179_bs() { return null; }
    /** canPassengerSteer: a player rider steers on its own client; otherwise the server moves it */
    public boolean func_184186_bw() {
        Entity e = func_184179_bs();
        return e instanceof EntityPlayer p ? p.func_175144_cb() : field_70170_p != null && !field_70170_p.field_72995_K;
    }
    /** isBeingRidden */
    public boolean func_184207_aI() { return !field_184244_h.isEmpty(); }
    /** isRiding */
    public boolean func_184218_aH() { return field_184239_as != null; }
    /** getRidingEntity */
    public Entity func_184187_bx() { return field_184239_as; }
    /** isPassenger */
    public boolean func_184196_w(Entity e) { return field_184244_h.contains(e); }
    /** getRecursivePassengers */
    public java.util.Collection func_184182_bu() {
        java.util.Set<Entity> out = new java.util.HashSet<>();
        for (Entity p : field_184244_h) { out.add(p); out.addAll(p.func_184182_bu()); }
        return out;
    }
    /** Client: the local player steers it, so it moves here (set by the bridge each tick). */
    public boolean legacyBridgeSteered;
    /** startRiding */
    public boolean func_184220_m(Entity e) { return func_184205_a(e, false); }
    /** startRiding(entity, force). A rider and vehicle that stand for modern entities ride the modern way (the legacy lists follow it). */
    public boolean func_184205_a(Entity e, boolean force) {
        for (Entity v = e; v.field_184239_as != null; v = v.field_184239_as) if (v.field_184239_as == this) return false;
        if (field_70170_p != null) { Boolean bridged = field_70170_p.legacyBridgeStartRiding(this, e, force); if (bridged != null) return bridged; }
        if (!force && (!func_184228_n(e) || !e.func_184219_q(this))) return false;
        if (func_184218_aH()) func_184210_p();
        legacyBridgeLink(this, e);
        return true;
    }
    /** dismountRidingEntity */
    public void func_184210_p() {
        if (field_184239_as == null) return;
        if (field_70170_p != null && field_70170_p.legacyBridgeDismount(this)) return;
        legacyBridgeUnlink(this);
    }
    /** removePassengers */
    public void func_184226_ay() { for (int i = field_184244_h.size() - 1; i >= 0; i--) field_184244_h.get(i).func_184210_p(); }
    /** canBeRidden */
    protected boolean func_184228_n(Entity e) { return true; }
    /** canFitPassenger */
    protected boolean func_184219_q(Entity passenger) { return field_184244_h.size() < 1; }
    /** addPassenger: a player goes first on the server, as 1.12.2 */
    protected void func_184200_o(Entity p) {
        boolean server = field_70170_p != null && !field_70170_p.field_72995_K;
        if (server && p instanceof EntityPlayer && !(func_184179_bs() instanceof EntityPlayer)) field_184244_h.add(0, p);
        else field_184244_h.add(p);
    }
    /** removePassenger */
    protected void func_184225_p(Entity p) { field_184244_h.remove(p); }
    /** updatePassenger: the passenger sits on top */
    public void func_184232_k(Entity p) { if (func_184196_w(p)) p.func_70107_b(field_70165_t, field_70163_u + func_70042_X() + p.func_70033_W(), field_70161_v); }
    /** applyOrientationToEntity */
    public void func_184190_l(Entity p) {}
    /** getMountedYOffset */
    public double func_70042_X() { return field_70131_O * 0.75D; }
    /** getYOffset: how far below the vehicle's seat this entity sits */
    public double func_70033_W() { return 0D; }
    /** Tier 3: the legacy lists follow a modern mount (rider now rides vehicle). */
    public static void legacyBridgeLink(Entity rider, Entity vehicle) {
        if (rider.field_184239_as == vehicle && vehicle.field_184244_h.contains(rider)) return;
        if (rider.field_184239_as != null) legacyBridgeUnlink(rider);
        rider.field_184239_as = vehicle;
        vehicle.func_184200_o(rider);
    }
    /** Tier 3: the legacy lists follow a modern dismount. */
    public static void legacyBridgeUnlink(Entity rider) {
        Entity v = rider.field_184239_as;
        if (v == null) return;
        rider.field_184239_as = null;
        v.func_184225_p(rider);
    }
    /** Tier 3: canFitPassenger, for the modern entity's canAddPassenger. */
    public boolean legacyBridgeCanFit(Entity passenger) { return func_184219_q(passenger); }
    /** readEntityFromNBT (abstract in 1.12.2) */
    protected void func_70037_a(NBTTagCompound p0) {}
    /** writeEntityToNBT (abstract in 1.12.2) */
    protected void func_70014_b(NBTTagCompound p0) {}
    /** entityDropItem: an item dropped where it stands, offset up (1.12.2: default pickup delay 10) */
    public EntityItem func_70099_a(ItemStack stack, float offsetY) {
        if (stack == null || stack.func_190926_b() || field_70170_p == null || field_70170_p.field_72995_K) return null;
        var item = new EntityItem(field_70170_p, field_70165_t, field_70163_u + offsetY, field_70161_v, stack);
        item.legacyBridgePickupDelay = 10;
        if (captureDrops) capturedDrops.add(item); // Forge: a dying mob's drops (LivingDropsEvent)
        else field_70170_p.func_72838_d(item);
        return item;
    }
    /** isEntityAlive */
    public boolean func_70089_S() { return !field_70128_L; }
    /** getLookVec, as 1.12.2 (from rotationPitch and rotationYaw) */
    public Vec3d func_70040_Z() {
        float f = (float) Math.cos(-field_70177_z * 0.017453292F - (float) Math.PI), f1 = (float) Math.sin(-field_70177_z * 0.017453292F - (float) Math.PI);
        float f2 = -(float) Math.cos(-field_70125_A * 0.017453292F), f3 = (float) Math.sin(-field_70125_A * 0.017453292F);
        return new Vec3d(f1 * f2, f3, f * f2);
    }
    /** setVelocity */
    public void func_70016_h(double x, double y, double z) { field_70159_w = x; field_70181_x = y; field_70179_y = z; }
    /** getEquipmentAndArmor: none for a plain entity */
    public Iterable func_184209_aF() { return List.of(); }
    /** isBurning */
    public boolean func_70027_ad() { return legacyBridgeVanilla ? Backend.Holder.get().burning(this) : !func_70045_F() && legacyBridgeFire > 0; }
    /** Set by Tier 3 from the modern player (D17). */
    public boolean legacyBridgeSneaking;
    /** isSneaking */
    public boolean func_70093_af() { return legacyBridgeSneaking; }
    /** isSprinting */
    public boolean func_70051_ag() { return legacyBridgeSprinting; }
    private int legacyBridgeAir = 300;
    /** getAir (players: their modern air supply) */
    public int func_70086_ai() { return this instanceof legacybridge.facade.world.BridgedPlayer bp ? Backend.Holder.get().air(bp.legacyBridgeId()) : legacyBridgeAir; }
    /** setAir */
    public void func_70050_g(int air) { if (this instanceof legacybridge.facade.world.BridgedPlayer bp) Backend.Holder.get().setAir(bp.legacyBridgeId(), air); else legacyBridgeAir = air; }
    /** getName: the custom name, else the entity type's translated name */
    public String func_70005_c_() {
        if (func_145818_k_()) return func_95999_t();
        String real = legacyBridgeVanilla ? Backend.Holder.get().entityName(this) : null;
        if (real != null) return real;
        String s = EntityList.func_75621_b(this);
        String key = "entity." + (s == null ? "generic" : s) + ".name", name = legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a(key);
        if (name.equals(key) && s != null && s.indexOf('.') > 0) // 1.12.2's mod entity name carries no mod id (the Aether's "entity.cockatrice.name")
            name = legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a("entity." + s.substring(s.indexOf('.') + 1) + ".name");
        return name;
    }
    /** getHorizontalFacing */
    public EnumFacing func_174811_aO() { return EnumFacing.func_176733_a(field_70177_z); }
    /** getEntityBoundingBox */
    public AxisAlignedBB func_174813_aQ() { return field_70121_D; }
    /** Players' eye height, set by the bridge from the modern player; 0 = not set. */
    public float legacyBridgeEyeHeight;
    /** getEyeHeight: as 1.12.2, 85% of the height (iChunUtil portals teleport an entity when its eye crosses the portal) */
    public float func_70047_e() { return legacyBridgeEyeHeight > 0 ? legacyBridgeEyeHeight : field_70131_O * 0.85F; }
    /** getPosition: the block it stands in */
    public BlockPos func_180425_c() {
        return new BlockPos((int) Math.floor(field_70165_t), (int) Math.floor(field_70163_u), (int) Math.floor(field_70161_v));
    }
    /** getPositionVector */
    public Vec3d func_174791_d() {
        return new Vec3d(field_70165_t, field_70163_u, field_70161_v);
    }
    /** getEntityWorld */
    public World func_130014_f_() { return field_70170_p; }
    /** getServer: the server, on the server side (null in a client world, as 1.12.2) */
    public legacybridge.v1122.net.minecraft.server.MinecraftServer func_184102_h() {
        return field_70170_p == null || field_70170_p.field_72995_K ? null : legacybridge.facade.world.BridgedWorld.server();
    }
    public ItemStack getPickedResult(legacybridge.v1122.net.minecraft.util.math.RayTraceResult p0) {
        return legacybridge.v1122.net.minecraft.item.ItemMonsterPlacer.legacyBridgeEgg(EntityList.func_191301_a(this)); // its spawn egg
    }
    /** getSoundCategory */
    public legacybridge.v1122.net.minecraft.util.SoundCategory func_184176_by() { return legacybridge.v1122.net.minecraft.util.SoundCategory.NEUTRAL; }
    protected Entity() {}
    /** getDistanceSqToCenter */
    public double func_174831_c(BlockPos p) { return func_70092_e(p.func_177958_n() + 0.5, p.func_177956_o() + 0.5, p.func_177952_p() + 0.5); }
    /** getPositionEyes: interpolated from the last tick's position, as 1.12.2 (BuildCraft's lasers start their matrix at the interpolated feet). */
    public Vec3d func_174824_e(float pt) {
        if (pt == 1F) return new Vec3d(field_70165_t, field_70163_u + func_70047_e(), field_70161_v);
        return new Vec3d(field_70169_q + (field_70165_t - field_70169_q) * pt, field_70167_r + (field_70163_u - field_70167_r) * pt + func_70047_e(), field_70166_s + (field_70161_v - field_70166_s) * pt);
    }
    public void func_70110_aj() {
        Stub.hit("Entity.func_70110_aj()V");
    }
    public String toString() { return getClass().getSimpleName() + "[id=" + field_145783_c + ", " + field_70165_t + ", " + field_70163_u + ", " + field_70161_v + "]"; }
    public NBTTagCompound serializeNBT() {
        Stub.hit("Entity.serializeNBT()Lnet/minecraft/nbt/NBTTagCompound;");
        return null;
    }
    /** getTransformedRotation */
    public float func_184229_a(legacybridge.v1122.net.minecraft.util.Rotation p0) {
        float yaw = legacybridge.v1122.net.minecraft.util.math.MathHelper.func_76142_g(field_70177_z);
        return switch (p0) { case CLOCKWISE_180 -> yaw + 180F; case COUNTERCLOCKWISE_90 -> yaw + 270F; case CLOCKWISE_90 -> yaw + 90F; default -> yaw; };
    }
    public float field_70141_P;
    public int field_70172_ad;
    public boolean field_70160_al;
    private boolean legacyBridgeNoGravity;
    /** setNoGravity */
    public void func_189654_d(boolean noGravity) { legacyBridgeNoGravity = noGravity; }
    /** isImmuneToFire */
    public boolean func_70045_F() { return field_70178_ae; }
    /** isWet: in water or rained on */
    public boolean func_70026_G() { return func_70090_H() || field_70170_p != null && field_70170_p.func_72896_J() && field_70170_p.func_175678_i(func_180425_c()); }
    public float func_70032_d(Entity e) { return (float) Math.sqrt(func_70068_e(e)); }
    /** getDistanceSq(Entity) */
    public double func_70068_e(Entity e) {
        double dx = field_70165_t - e.field_70165_t, dy = field_70163_u - e.field_70163_u, dz = field_70161_v - e.field_70161_v;
        return dx * dx + dy * dy + dz * dz;
    }
    /** rayTrace: the block it looks at within p0 blocks */
    public legacybridge.v1122.net.minecraft.util.math.RayTraceResult func_174822_a(double p0, float p1) {
        var eyes = func_174824_e(p1);
        return field_70170_p.func_147447_a(eyes, eyes.func_178787_e(func_70676_i(p1).func_186678_a(p0)), false, false, true);
    }
    /** getHeldEquipment: none for a plain entity */
    public Iterable func_184214_aD() { return List.of(); }
    /** isInvisible: what legacy code set (potions aren't seen here) */
    public boolean func_82150_aj() { return legacyBridgeInvisible; }
    /** isOnSameTeam. shortcut: scoreboard teams aren't seen here; mods' own rules (cultists) are their overrides */
    public boolean func_184191_r(Entity p0) { return false; }
    /** canBeAttackedWithItem */
    public boolean func_70075_an() { return true; }
    public boolean func_85031_j(Entity p0) {
        Stub.hit("Entity.func_85031_j(Lnet/minecraft/entity/Entity;)Z");
        return false;
    }
    /** getExplosionResistance: the block's own */
    public float func_180428_a(legacybridge.v1122.net.minecraft.world.Explosion p0, World p1, BlockPos p2, IBlockState p3) { return p3.func_177230_c().getExplosionResistance(p1, p2, this, p0); }
    /** canExplosionDestroyBlock */
    public boolean func_174816_a(legacybridge.v1122.net.minecraft.world.Explosion p0, World p1, BlockPos p2, IBlockState p3, float p4) { return true; }
    /** The real entity's id, once it has one. */
    public UUID legacyBridgeUuid;
    /** getUniqueID */
    public UUID func_110124_au() {
        if (legacyBridgeUuid == null) legacyBridgeUuid = UUID.randomUUID();
        return legacyBridgeUuid;
    }
    /** getCustomNameTag */
    public String func_95999_t() { return legacyBridgeCustomName; }
    /** hasCustomName */
    public boolean func_145818_k_() { return !legacyBridgeCustomName.isEmpty(); }
    private NBTTagCompound legacyBridgeForgeData;
    /** Forge's per-entity custom data (iChunUtil marks entities it has seen). */
    public NBTTagCompound getEntityData() {
        if (legacyBridgeForgeData == null) legacyBridgeForgeData = new NBTTagCompound();
        return legacyBridgeForgeData;
    }
    /** Forge: whether its rider can click it */
    public boolean canRiderInteract() { return false; }
    public EntityDataManager field_70180_af = new EntityDataManager();
    /** handleWaterMovement: whether it is in water */
    public boolean func_70072_I() { return func_70090_H(); }
    /** setPositionAndUpdate */
    public void func_70634_a(double x, double y, double z) { func_70107_b(x, y, z); }

    // ---- capabilities: what mods attach through AttachCapabilitiesEvent<Entity> (ProjectE's knowledge, timers, abilities)
    private CapabilityDispatcher legacyBridgeCaps;
    private boolean legacyBridgeCapsGathered;
    /** Asks the mods for their capabilities, once (Forge did in the entity's constructor; here the first time anything asks, when the event bus is ready). */
    private synchronized CapabilityDispatcher legacyBridgeDispatcher() {
        if (!legacyBridgeCapsGathered) {
            legacyBridgeCapsGathered = true;
            var event = new legacybridge.v1122.net.minecraftforge.event.AttachCapabilitiesEvent<Entity>(Entity.class, this);
            legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);
            if (!event.getCapabilities().isEmpty()) legacyBridgeCaps = new CapabilityDispatcher(event.getCapabilities());
        }
        return legacyBridgeCaps;
    }
    @Override public boolean hasCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, EnumFacing side) { return getCapability(cap, side) != null; }
    @Override public Object getCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, EnumFacing side) {
        var d = legacyBridgeDispatcher();
        return d == null ? null : d.getCapability(cap, side);
    }
    /** The attached capabilities' own saved data ({key: data}), for the bridge to keep with the modern entity; null when there are none. */
    public NBTTagCompound legacyBridgeSaveCaps() { var d = legacyBridgeDispatcher(); return d == null ? null : d.serializeNBT(); }
    public void legacyBridgeLoadCaps(NBTTagCompound tag) { var d = legacyBridgeDispatcher(); if (d != null && tag != null) d.deserializeNBT(tag); }
    public int field_71093_bK;
    /** getDataManager */
    public EntityDataManager func_184212_Q() { return field_70180_af; }
    /** isInLava. shortcut: eye position, not the whole box */
    /** isInLava: lava anywhere in the middle of the body, not only at the eyes */
    public boolean func_180799_ab() {
        if (field_70170_p == null) return false;
        double r = field_70130_N / 2 - 0.1;
        for (var p : BlockPos.func_177975_b(new BlockPos(field_70165_t - r, field_70163_u + 0.4, field_70161_v - r),
                new BlockPos(field_70165_t + r, field_70163_u + Math.max(0.4, field_70131_O - 0.4), field_70161_v + r)))
            if (field_70170_p.func_180495_p(p).func_185904_a() == Material.field_151587_i) return true;
        return false;
    }
    /** setWorld */
    public void func_70029_a(World p0) { field_70170_p = p0; }
    public int field_71088_bW;
    public boolean captureDrops;
    public ArrayList capturedDrops = new ArrayList();
    protected void func_180429_a(BlockPos p0, legacybridge.v1122.net.minecraft.block.Block p1) {
        // playStepSound: the block's own, or the snow's lying on it
        var above = field_70170_p.func_180495_p(p0.func_177984_a());
        var type = above.func_177230_c() == legacybridge.v1122.net.minecraft.init.Blocks.field_150431_aC ? above.func_177230_c().func_185467_w() : p1.getSoundType(field_70170_p.func_180495_p(p0), field_70170_p, p0, this);
        if (type != null && type.func_185844_d() != null && !field_70170_p.func_180495_p(p0).func_185904_a().func_76224_d()) func_184185_a(type.func_185844_d(), type.func_185843_a() * 0.15F, type.func_185847_b());
    }
    /** getBrightnessForRender: sky and block light at its eyes, packed */
    public int func_70070_b() { return field_70170_p == null ? 0 : field_70170_p.func_175626_b(new BlockPos(field_70165_t, field_70163_u + func_70047_e(), field_70161_v), 0); }
    /** onCollideWithPlayer: nothing by default */
    public void func_70100_b_(EntityPlayer p0) {}
    /** dropItem */
    public EntityItem func_145779_a(legacybridge.v1122.net.minecraft.item.Item p0, int p1) { return func_145778_a(p0, p1, 0F); }
    /** setSneaking */
    public void func_70095_a(boolean p0) { legacyBridgeSneaking = p0; }
    /** handleStatusUpdate: nothing in the base */
    public void func_70103_a(byte p0) {}
    public legacybridge.v1122.net.minecraft.scoreboard.Team func_96124_cp() {
        return null; // getTeam. shortcut: no scoreboard teams for bridged entities
    }
    /** pushOutOfBlocks: stuck in a block, it moves to the nearest open side */
    protected boolean func_145771_j(double p0, double p1, double p2) {
        var at = new BlockPos(p0, p1, p2);
        if (!field_70170_p.func_184143_b(func_174813_aQ())) return false;
        double[] in = {p0 - at.func_177958_n(), p1 - at.func_177956_o(), p2 - at.func_177952_p()};
        EnumFacing out = EnumFacing.UP;
        double near = Double.MAX_VALUE;
        for (var f : EnumFacing.values()) {
            if (f == EnumFacing.DOWN || field_70170_p.func_175665_u(at.func_177972_a(f))) continue;
            double d = in[f.func_176740_k().ordinal()];
            if (f.func_176743_c() == EnumFacing.AxisDirection.POSITIVE) d = 1 - d;
            if (d < near) { near = d; out = f; }
        }
        double push = (field_70146_Z.nextFloat() * 0.2F + 0.1F) * out.func_176743_c().func_179524_a();
        field_70159_w *= 0.75; field_70181_x *= 0.75; field_70179_y *= 0.75;
        switch (out.func_176740_k()) { case X -> field_70159_w = push; case Y -> field_70181_x = push; case Z -> field_70179_y = push; }
        return true;
    }
    /** isNonBoss */
    public boolean func_184222_aU() { return true; }
    /** getDisplayName */
    public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_145748_c_() { return new legacybridge.v1122.net.minecraft.util.text.TextComponentString(func_70005_c_()); }
    /** setCustomNameTag (the modern entity shows it) */
    public void func_96094_a(String p0) {
        legacyBridgeCustomName = p0 == null ? "" : p0;
        if (legacyBridgeVanilla) Backend.Holder.get().setEntityName(this, legacyBridgeCustomName);
    }
    /** The name the real creature has now */
    public void legacyBridgeNamed(String name) { legacyBridgeCustomName = name; }
    /** applyEnchantments. shortcut: the victim's Thorns and the weapon's Bane don't answer a legacy mob's hit */
    protected void func_174815_a(EntityLivingBase p0, Entity p1) {}
    /** Forge's default */
    public boolean shouldRiderSit() { return true; }
    /** addTrackingPlayer: nothing by default (a boss shows its health bar) */
    public void func_184178_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0) {}
    /** removeTrackingPlayer: nothing by default */
    public void func_184203_c(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0) {}
    /** getRecursivePassengersByType */
    public java.util.Collection func_184180_b(Class p0) {
        var out = new java.util.HashSet<Object>();
        for (Object e : func_184182_bu()) if (p0.isInstance(e)) out.add(e);
        return out;
    }
    /** isRidingOrBeingRiddenBy */
    public boolean func_184215_y(Entity p0) { return func_184182_bu().contains(p0); }
    public boolean field_70148_d;
    public boolean field_70175_ag;
    public boolean field_70158_ak;
    /** dealFireDamage */
    protected void func_70081_e(int p0) { if (!func_70045_F()) func_70097_a(DamageSource.field_76372_a, p0); }
    /** setInvisible */
    public void func_82142_c(boolean p0) { legacyBridgeInvisible = p0; Backend.Holder.get().setInvisible(this, p0); }
    private boolean legacyBridgeInvisible;
    /** changeDimension(dim): no teleporter, the entity keeps its x/z. */
    public Entity func_184204_a(int p0) { return changeDimension(p0, null); }
    public boolean shouldRenderInPass(int p0) { return p0 == 0; } // Forge default
    public float field_70144_Y;
    /** moveToBlockPosAndAngles */
    public void func_174828_a(BlockPos p0, float p1, float p2) { func_70012_b(p0.func_177958_n() + 0.5, p0.func_177956_o(), p0.func_177952_p() + 0.5, p1, p2); }
    /** newDoubleNBTList */
    protected NBTTagList func_70087_a(double[] p0) {
        var list = new NBTTagList();
        for (double d : p0) list.func_74742_a(new legacybridge.v1122.net.minecraft.nbt.NBTTagDouble(d));
        return list;
    }
    /** isEntityInsideOpaqueBlock */
    public boolean func_70094_T() { return legacyBridgeInWall; }
    /** getPortalCooldown */
    public int func_82147_ab() { return 300; }
    /** invulnerable, under its own name: the Aether sets it by reflection on a dropped dungeon key */
    private boolean field_83001_bt;
    /** setEntityInvulnerable */
    public void func_184224_h(boolean p0) { field_83001_bt = p0; }
    /** getIsInvulnerable */
    public boolean func_190530_aW() { return field_83001_bt; }
    /** Forge changeDimension (D22): the bridge moves the modern entity; the teleporter places this one on the other side. The entity now standing for it, or null. */
    public Entity changeDimension(int p0, legacybridge.v1122.net.minecraftforge.common.util.ITeleporter p1) {
        return Backend.Holder.get().changeDimension(this, p0, p1);
    }
    /** Forge: a rider whose eyes go under gets off (not a boat's) */
    public boolean shouldDismountInWater(Entity p0) { return this instanceof EntityLivingBase; }
    /** Set by Tier 3 from the modern player, as legacyBridgeSneaking. */
    public boolean legacyBridgeSprinting;
    private String legacyBridgeCustomName = "";
    public boolean field_70171_ac; // inWater, as last asked (func_70090_H)
    public int field_70176_ah;
    public int field_70162_ai;
    public int field_70164_aj;
    public void func_191956_a(Entity p0, int p1, DamageSource p2) {
        // awardKillScore: advancement triggers, which the modern entity fires itself
    }
    /** setGlowing. shortcut: remembered, no outline is drawn */
    private boolean legacyBridgeGlowing;
    public void func_184195_f(boolean p0) {
        legacyBridgeGlowing = p0;
        func_70052_a(6, p0);
    }
    public void func_70074_a(EntityLivingBase p0) {
        // onKillEntity: nothing by default, as 1.12.2
    }
    public boolean func_96092_aw() {
        return true; // isPushedByWater
    }
    /** Forge: is it that kind; a mob that never despawns does not count towards the spawn cap */
    public boolean isCreatureType(EnumCreatureType p0, boolean p1) {
        return !(p1 && this instanceof EntityLiving l && l.func_104002_bU()) && p0.func_75598_a().isAssignableFrom(getClass());
    }
    public float field_82151_R; // distanceWalkedOnStepModified
    private int legacyBridgeNextStep = 1;
    /** resetPositionToBB */
    public void func_174829_m() { var b = func_174813_aQ(); field_70165_t = (b.field_72340_a + b.field_72336_d) / 2; field_70163_u = b.field_72338_b; field_70161_v = (b.field_72339_c + b.field_72334_f) / 2; }
    /** onStruckByLightning. shortcut: today's lightning acts on the real creature, not through here */
    public void func_70077_a(legacybridge.v1122.net.minecraft.entity.effect.EntityLightningBolt p0) {  }
    public boolean field_70134_J;
}
