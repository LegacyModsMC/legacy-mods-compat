// Started as a GENERATED STUB (tools/stubgen); now 1.12.2's EntityBoat (D20 note "boats and riding").
package legacybridge.v1122.net.minecraft.entity.item;

import legacybridge.v1122.net.minecraft.block.BlockLiquid;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.util.math.MathHelper;

/**
 * 1.12.2's boat, ported member for member under its SRG names: mods subclass it and reach its private fields and tickLerp
 * by those names (IC2's EntityIC2Boat reflects into them and runs its own copy of onUpdate). The controlling player's
 * client moves it (canPassengerSteer), as in 1.12.2; the backend sends that client's input here (updateInputs).
 * shortcut: no EntityDataManager, so the hit wobble, damage and paddle state are plain fields, not synced between server
 * and clients (other players don't see a rider's paddles or the wobble); add a data manager when a mod reads one.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityBoat extends Entity {
    // the data manager values (1.12.2: TIME_SINCE_HIT, FORWARD_DIRECTION, DAMAGE_TAKEN, BOAT_TYPE, the two paddle states)
    private int legacyBridgeTimeSinceHit, legacyBridgeForward = 1, legacyBridgeType;
    private float legacyBridgeDamage;
    private final boolean[] legacyBridgePaddles = new boolean[2];

    private final float[] field_184470_f = new float[2]; // paddlePositions
    private float field_184472_g;   // momentum
    private float field_184474_h;   // outOfControlTicks
    private float field_184475_as;  // deltaRotation
    private int field_184476_at;    // lerpSteps
    private double field_70281_h, field_184477_av, field_184478_aw, field_70273_g, field_184479_ay; // lerpX, Y, Z, yaw, pitch
    private boolean field_184480_az, field_184459_aA, field_184461_aB, field_184463_aC; // left, right, forward, back input down
    private double field_184465_aD; // waterLevel
    private float field_184467_aE;  // boatGlide
    private Status field_184469_aF; // status
    private Status field_184471_aG; // previousStatus
    private double field_184473_aH; // lastYd

    public EntityBoat(legacybridge.v1122.net.minecraft.world.World world) {
        super(world);
        field_70156_m = true; // preventEntitySpawning
        func_70105_a(1.375F, 0.5625F);
    }

    public EntityBoat(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z) {
        this(world);
        func_70107_b(x, y, z);
        field_70159_w = field_70181_x = field_70179_y = 0;
        field_70169_q = x; field_70167_r = y; field_70166_s = z;
    }

    protected EntityBoat() {}

    @Override protected boolean func_70041_e_() { return false; }
    @Override public AxisAlignedBB func_70114_g(Entity e) { return e.func_70104_M() ? e.func_174813_aQ() : null; }
    @Override public AxisAlignedBB func_70046_E() { return func_174813_aQ(); }
    @Override public boolean func_70104_M() { return true; }
    @Override public double func_70042_X() { return -0.1D; }

    /** attackEntityFrom: wobbles, and breaks into its item after enough damage (at once for a creative player, who gets nothing) */
    @Override public boolean func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource source, float amount) {
        if (func_180431_b(source)) return false;
        if (field_70170_p.field_72995_K || field_70128_L) return true;
        if (source instanceof legacybridge.v1122.net.minecraft.util.EntityDamageSourceIndirect && source.func_76346_g() != null && func_184196_w(source.func_76346_g())) return false;
        func_70269_c(-func_70267_i());
        func_70265_b(10);
        func_70266_a(func_70271_g() + amount * 10.0F);
        func_70018_K();
        boolean creative = source.func_76346_g() instanceof EntityPlayer p && p.field_71075_bZ != null && p.field_71075_bZ.field_75098_d;
        if (creative || func_70271_g() > 40.0F) {
            if (!creative && field_70170_p.func_82736_K().func_82766_b("doEntityDrops")) func_145778_a(func_184455_j(), 1, 0.0F);
            func_70106_y();
        }
        return true;
    }

    @Override public void func_70108_f(Entity e) {
        if (e instanceof EntityBoat) { if (e.func_174813_aQ().field_72338_b < func_174813_aQ().field_72337_e) super.func_70108_f(e); }
        else if (e.func_174813_aQ().field_72338_b <= func_174813_aQ().field_72338_b) super.func_70108_f(e);
    }

    /** getItemBoat */
    public legacybridge.v1122.net.minecraft.item.Item func_184455_j() {
        switch (func_184453_r()) {
            case SPRUCE: return legacybridge.v1122.net.minecraft.init.Items.field_185150_aH;
            case BIRCH: return legacybridge.v1122.net.minecraft.init.Items.field_185151_aI;
            case JUNGLE: return legacybridge.v1122.net.minecraft.init.Items.field_185152_aJ;
            case ACACIA: return legacybridge.v1122.net.minecraft.init.Items.field_185153_aK;
            case DARK_OAK: return legacybridge.v1122.net.minecraft.init.Items.field_185154_aL;
            default: return legacybridge.v1122.net.minecraft.init.Items.field_151124_az;
        }
    }

    @Override public void func_70057_ab() { func_70269_c(-func_70267_i()); func_70265_b(10); func_70266_a(func_70271_g() * 11.0F); }
    @Override public boolean func_70067_L() { return !field_70128_L; }

    @Override public void func_180426_a(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport) {
        field_70281_h = x; field_184477_av = y; field_184478_aw = z; field_70273_g = yaw; field_184479_ay = pitch;
        field_184476_at = 10;
    }

    @Override public legacybridge.v1122.net.minecraft.util.EnumFacing func_184172_bi() { return func_174811_aO().func_176746_e(); }

    @Override public void func_70071_h_() {
        field_184471_aG = field_184469_aF;
        field_184469_aF = func_184449_t();
        if (field_184469_aF != Status.UNDER_WATER && field_184469_aF != Status.UNDER_FLOWING_WATER) field_184474_h = 0.0F;
        else field_184474_h++;
        if (!field_70170_p.field_72995_K && field_184474_h >= 60.0F) func_184226_ay();
        if (func_70268_h() > 0) func_70265_b(func_70268_h() - 1);
        if (func_70271_g() > 0.0F) func_70266_a(func_70271_g() - 1.0F);
        field_70169_q = field_70165_t; field_70167_r = field_70163_u; field_70166_s = field_70161_v;
        super.func_70071_h_();
        func_184447_s();
        if (func_184186_bw()) {
            if (func_184188_bt().isEmpty() || !(func_184188_bt().get(0) instanceof EntityPlayer)) func_184445_a(false, false);
            func_184450_w();
            if (field_70170_p.field_72995_K) {
                func_184443_x();
                field_70170_p.func_184135_a(new legacybridge.v1122.net.minecraft.network.play.client.CPacketSteerBoat(func_184457_a(0), func_184457_a(1)));
            }
            func_70091_d(legacybridge.v1122.net.minecraft.entity.MoverType.SELF, field_70159_w, field_70181_x, field_70179_y);
        } else {
            field_70159_w = field_70181_x = field_70179_y = 0;
        }
        for (int i = 0; i <= 1; i++) {
            if (func_184457_a(i)) {
                if (!func_174814_R() && field_184470_f[i] % (float) (Math.PI * 2) <= (float) (Math.PI / 4) && (field_184470_f[i] + (float) (Math.PI / 8)) % (float) (Math.PI * 2) >= (float) (Math.PI / 4)) {
                    var sound = func_193047_k();
                    if (sound != null) {
                        var look = func_70676_i(1.0F);
                        double dx = i == 1 ? -look.field_72449_c : look.field_72449_c, dz = i == 1 ? look.field_72450_a : -look.field_72450_a;
                        field_70170_p.func_184148_a(null, field_70165_t + dx, field_70163_u, field_70161_v + dz, sound, func_184176_by(), 1.0F, 0.8F + 0.4F * field_70146_Z.nextFloat());
                    }
                }
                field_184470_f[i] = field_184470_f[i] + (float) (Math.PI / 8);
            } else field_184470_f[i] = 0.0F;
        }
        func_145775_I();
        java.util.List<Entity> near = field_70170_p.func_175674_a(this, func_174813_aQ().func_72314_b(0.2F, -0.01F, 0.2F), legacybridge.v1122.net.minecraft.util.EntitySelectors.func_188442_a(this));
        if (!near.isEmpty()) {
            boolean pickUp = !field_70170_p.field_72995_K && !(func_184179_bs() instanceof EntityPlayer);
            for (Entity e : near) {
                if (e.func_184196_w(this)) continue;
                if (pickUp && func_184188_bt().size() < 2 && !e.func_184218_aH() && e.field_70130_N < field_70130_N
                        && e instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase && !(e instanceof legacybridge.v1122.net.minecraft.entity.passive.EntityWaterMob) && !(e instanceof EntityPlayer))
                    e.func_184220_m(this);
                else func_70108_f(e);
            }
        }
    }

    /** getPaddleSound */
    protected legacybridge.v1122.net.minecraft.util.SoundEvent func_193047_k() {
        switch (func_184449_t()) {
            case IN_WATER: case UNDER_WATER: case UNDER_FLOWING_WATER: return legacybridge.v1122.net.minecraft.init.SoundEvents.field_193779_I;
            case ON_LAND: return legacybridge.v1122.net.minecraft.init.SoundEvents.field_193778_H;
            default: return null;
        }
    }

    /** tickLerp: the client eases toward the server's position */
    private void func_184447_s() {
        if (field_184476_at > 0 && !func_184186_bw()) {
            double x = field_70165_t + (field_70281_h - field_70165_t) / field_184476_at;
            double y = field_70163_u + (field_184477_av - field_70163_u) / field_184476_at;
            double z = field_70161_v + (field_184478_aw - field_70161_v) / field_184476_at;
            double dyaw = MathHelper.func_76138_g(field_70273_g - field_70177_z);
            field_70177_z = (float) (field_70177_z + dyaw / field_184476_at);
            field_70125_A = (float) (field_70125_A + (field_184479_ay - field_70125_A) / field_184476_at);
            field_184476_at--;
            func_70107_b(x, y, z);
            func_70101_b(field_70177_z, field_70125_A);
        }
    }

    /** setPaddleState */
    public void func_184445_a(boolean left, boolean right) { legacyBridgePaddles[0] = left; legacyBridgePaddles[1] = right; }

    /** getRowingTime */
    public float func_184448_a(int side, float partialTicks) {
        return func_184457_a(side) ? (float) MathHelper.func_151238_b(field_184470_f[side] - (float) (Math.PI / 8), field_184470_f[side], partialTicks) : 0.0F;
    }

    /** getBoatStatus */
    private Status func_184449_t() {
        Status under = func_184444_v();
        if (under != null) { field_184465_aD = func_174813_aQ().field_72337_e; return under; }
        if (func_184446_u()) return Status.IN_WATER;
        float glide = func_184441_l();
        if (glide > 0.0F) { field_184467_aE = glide; return Status.ON_LAND; }
        return Status.IN_AIR;
    }

    /** getWaterLevelAbove */
    public float func_184451_k() {
        AxisAlignedBB bb = func_174813_aQ();
        int x0 = MathHelper.func_76128_c(bb.field_72340_a), x1 = MathHelper.func_76143_f(bb.field_72336_d);
        int y0 = MathHelper.func_76128_c(bb.field_72337_e), y1 = MathHelper.func_76143_f(bb.field_72337_e - field_184473_aH);
        int z0 = MathHelper.func_76128_c(bb.field_72339_c), z1 = MathHelper.func_76143_f(bb.field_72334_f);
        layers:
        for (int y = y0; y < y1; y++) {
            float f = 0.0F;
            for (int x = x0; x < x1; x++)
                for (int z = z0; z < z1; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    var state = field_70170_p.func_180495_p(pos);
                    if (state.func_185904_a() == Material.field_151586_h) f = Math.max(f, BlockLiquid.func_190973_f(state, field_70170_p, pos));
                    if (f >= 1.0F) continue layers;
                }
            if (f < 1.0F) return y + f;
        }
        return y1 + 1;
    }

    /**
     * getBoatGlide: the mean slipperiness of the blocks under it.
     * shortcut: a block counts when the world has a collision box there (World.getCollisionBoxes), not through
     * IBlockState.addCollisionBoxToList, which the facade doesn't have yet.
     */
    public float func_184441_l() {
        AxisAlignedBB bb = func_174813_aQ();
        AxisAlignedBB below = new AxisAlignedBB(bb.field_72340_a, bb.field_72338_b - 0.001D, bb.field_72339_c, bb.field_72336_d, bb.field_72338_b, bb.field_72334_f);
        int x0 = MathHelper.func_76128_c(below.field_72340_a) - 1, x1 = MathHelper.func_76143_f(below.field_72336_d) + 1;
        int y0 = MathHelper.func_76128_c(below.field_72338_b) - 1, y1 = MathHelper.func_76143_f(below.field_72337_e) + 1;
        int z0 = MathHelper.func_76128_c(below.field_72339_c) - 1, z1 = MathHelper.func_76143_f(below.field_72334_f) + 1;
        float sum = 0.0F;
        int n = 0;
        for (int x = x0; x < x1; x++)
            for (int z = z0; z < z1; z++) {
                int edges = (x != x0 && x != x1 - 1 ? 0 : 1) + (z != z0 && z != z1 - 1 ? 0 : 1);
                if (edges == 2) continue;
                for (int y = y0; y < y1; y++) {
                    if (edges > 0 && (y == y0 || y == y1 - 1)) continue;
                    AxisAlignedBB cell = new AxisAlignedBB(Math.max(x, below.field_72340_a), Math.max(y, below.field_72338_b), Math.max(z, below.field_72339_c),
                            Math.min(x + 1, below.field_72336_d), Math.min(y + 1, below.field_72337_e), Math.min(z + 1, below.field_72334_f));
                    if (cell.field_72340_a >= cell.field_72336_d || cell.field_72338_b >= cell.field_72337_e || cell.field_72339_c >= cell.field_72334_f) continue;
                    if (!field_70170_p.func_184144_a(this, cell).isEmpty()) {
                        sum += field_70170_p.func_180495_p(new BlockPos(x, y, z)).func_177230_c().field_149765_K;
                        n++;
                    }
                }
            }
        return sum / n;
    }

    /** checkInWater */
    private boolean func_184446_u() {
        AxisAlignedBB bb = func_174813_aQ();
        int x0 = MathHelper.func_76128_c(bb.field_72340_a), x1 = MathHelper.func_76143_f(bb.field_72336_d);
        int y0 = MathHelper.func_76128_c(bb.field_72338_b), y1 = MathHelper.func_76143_f(bb.field_72338_b + 0.001D);
        int z0 = MathHelper.func_76128_c(bb.field_72339_c), z1 = MathHelper.func_76143_f(bb.field_72334_f);
        boolean in = false;
        field_184465_aD = Double.MIN_VALUE;
        for (int x = x0; x < x1; x++)
            for (int y = y0; y < y1; y++)
                for (int z = z0; z < z1; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    var state = field_70170_p.func_180495_p(pos);
                    if (state.func_185904_a() == Material.field_151586_h) {
                        float h = BlockLiquid.func_190972_g(state, field_70170_p, pos);
                        field_184465_aD = Math.max(h, field_184465_aD);
                        in |= bb.field_72338_b < h;
                    }
                }
        return in;
    }

    /** getUnderwaterStatus */
    private Status func_184444_v() {
        AxisAlignedBB bb = func_174813_aQ();
        double top = bb.field_72337_e + 0.001D;
        int x0 = MathHelper.func_76128_c(bb.field_72340_a), x1 = MathHelper.func_76143_f(bb.field_72336_d);
        int y0 = MathHelper.func_76128_c(bb.field_72337_e), y1 = MathHelper.func_76143_f(top);
        int z0 = MathHelper.func_76128_c(bb.field_72339_c), z1 = MathHelper.func_76143_f(bb.field_72334_f);
        boolean under = false;
        for (int x = x0; x < x1; x++)
            for (int y = y0; y < y1; y++)
                for (int z = z0; z < z1; z++) {
                    BlockPos pos = new BlockPos(x, y, z);
                    var state = field_70170_p.func_180495_p(pos);
                    if (state.func_185904_a() == Material.field_151586_h && top < BlockLiquid.func_190972_g(state, field_70170_p, pos)) {
                        if ((Integer) state.func_177229_b(BlockLiquid.field_176367_b) != 0) return Status.UNDER_FLOWING_WATER;
                        under = true;
                    }
                }
        return under ? Status.UNDER_WATER : null;
    }

    /** updateMotion */
    private void func_184450_w() {
        double gravity = func_189652_ae() ? 0.0D : -0.04D;
        double buoyancy = 0.0D;
        field_184472_g = 0.05F;
        if (field_184471_aG == Status.IN_AIR && field_184469_aF != Status.IN_AIR && field_184469_aF != Status.ON_LAND) {
            field_184465_aD = func_174813_aQ().field_72338_b + field_70131_O;
            func_70107_b(field_70165_t, func_184451_k() - field_70131_O + 0.101D, field_70161_v);
            field_70181_x = 0.0D;
            field_184473_aH = 0.0D;
            field_184469_aF = Status.IN_WATER;
        } else {
            if (field_184469_aF == Status.IN_WATER) { buoyancy = (field_184465_aD - func_174813_aQ().field_72338_b) / field_70131_O; field_184472_g = 0.9F; }
            else if (field_184469_aF == Status.UNDER_FLOWING_WATER) { gravity = -7.0E-4D; field_184472_g = 0.9F; }
            else if (field_184469_aF == Status.UNDER_WATER) { buoyancy = 0.01F; field_184472_g = 0.45F; }
            else if (field_184469_aF == Status.IN_AIR) field_184472_g = 0.9F;
            else if (field_184469_aF == Status.ON_LAND) { field_184472_g = field_184467_aE; if (func_184179_bs() instanceof EntityPlayer) field_184467_aE /= 2.0F; }
            field_70159_w *= field_184472_g;
            field_70179_y *= field_184472_g;
            field_184475_as *= field_184472_g;
            field_70181_x += gravity;
            if (buoyancy > 0.0D) { field_70181_x += buoyancy * 0.06153846016296973D; field_70181_x *= 0.75D; }
        }
    }

    /** controlBoat: the rider's keys turn and push it */
    private void func_184443_x() {
        if (!func_184207_aI()) return;
        float push = 0.0F;
        if (field_184480_az) field_184475_as += -1.0F;
        if (field_184459_aA) field_184475_as++;
        if (field_184459_aA != field_184480_az && !field_184461_aB && !field_184463_aC) push += 0.005F;
        field_70177_z += field_184475_as;
        if (field_184461_aB) push += 0.04F;
        if (field_184463_aC) push -= 0.005F;
        field_70159_w += MathHelper.func_76126_a(-field_70177_z * 0.017453292F) * push;
        field_70179_y += MathHelper.func_76134_b(field_70177_z * 0.017453292F) * push;
        func_184445_a(field_184459_aA && !field_184480_az || field_184461_aB, field_184480_az && !field_184459_aA || field_184461_aB);
    }

    /** updatePassenger: seats (two side by side), turning with the boat */
    @Override public void func_184232_k(Entity p) {
        if (!func_184196_w(p)) return;
        float along = 0.0F;
        float up = (float) ((field_70128_L ? 0.01D : func_70042_X()) + p.func_70033_W());
        if (func_184188_bt().size() > 1) {
            along = func_184188_bt().indexOf(p) == 0 ? 0.2F : -0.6F;
            if (p instanceof legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal) along += 0.2F;
        }
        var off = new legacybridge.v1122.net.minecraft.util.math.Vec3d(along, 0.0D, 0.0D).func_178785_b(-field_70177_z * 0.017453292F - (float) (Math.PI / 2));
        p.func_70107_b(field_70165_t + off.field_72450_a, field_70163_u + up, field_70161_v + off.field_72449_c);
        p.field_70177_z += field_184475_as;
        p.func_70034_d(p.func_70079_am() + field_184475_as);
        func_184454_a(p);
    }

    /** applyYawToEntity: the rider looks at most 105 degrees away from the bow */
    protected void func_184454_a(Entity p) {
        p.func_181013_g(field_70177_z);
        float d = MathHelper.func_76142_g(p.field_70177_z - field_70177_z);
        float c = MathHelper.func_76131_a(d, -105.0F, 105.0F);
        p.field_70126_B += c - d;
        p.field_70177_z += c - d;
        p.func_70034_d(p.field_70177_z);
    }

    @Override public void func_184190_l(Entity p) { func_184454_a(p); }

    @Override protected void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { nbt.func_74778_a("Type", func_184453_r().func_184980_a()); }
    @Override protected void func_70037_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { if (nbt.func_150297_b("Type", 8)) func_184458_a(Type.func_184981_a(nbt.func_74779_i("Type"))); }

    /** processInitialInteract: a player (not sneaking) gets in */
    @Override public boolean func_184230_a(EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand) {
        if (player.func_70093_af()) return false;
        if (!field_70170_p.field_72995_K && field_184474_h < 60.0F) player.func_184220_m(this);
        return true;
    }

    /** updateFallState: a hard landing on land breaks it into planks and sticks */
    protected void func_184231_a(double y, boolean onGround, legacybridge.v1122.net.minecraft.block.state.IBlockState state, BlockPos pos) {
        field_184473_aH = field_70181_x;
        if (func_184218_aH()) return;
        if (onGround) {
            if (field_70143_R > 3.0F) {
                if (field_184469_aF != Status.ON_LAND) { field_70143_R = 0.0F; return; }
                func_180430_e(field_70143_R, 1.0F);
                if (!field_70170_p.field_72995_K && !field_70128_L) {
                    func_70106_y();
                    if (field_70170_p.func_82736_K().func_82766_b("doEntityDrops")) {
                        for (int i = 0; i < 3; i++) func_70099_a(new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150344_f), 1, func_184453_r().func_184982_b()), 0.0F);
                        for (int i = 0; i < 2; i++) func_145778_a(legacybridge.v1122.net.minecraft.init.Items.field_151055_y, 1, 0.0F);
                    }
                }
            }
            field_70143_R = 0.0F;
        } else if (field_70170_p.func_180495_p(new BlockPos(this).func_177977_b()).func_185904_a() != Material.field_151586_h && y < 0.0D) {
            field_70143_R = (float) (field_70143_R - y);
        }
    }

    /** getPaddleState: paddling on that side, with someone aboard */
    public boolean func_184457_a(int side) { return legacyBridgePaddles[side] && func_184179_bs() != null; }
    public void func_70266_a(float damage) { legacyBridgeDamage = damage; }
    public float func_70271_g() { return legacyBridgeDamage; }
    public void func_70265_b(int ticks) { legacyBridgeTimeSinceHit = ticks; }
    public int func_70268_h() { return legacyBridgeTimeSinceHit; }
    public void func_70269_c(int dir) { legacyBridgeForward = dir; }
    public int func_70267_i() { return legacyBridgeForward; }
    public void func_184458_a(Type type) { legacyBridgeType = type.ordinal(); }
    public Type func_184453_r() { return Type.func_184979_a(legacyBridgeType); }

    @Override protected boolean func_184219_q(Entity p) { return func_184188_bt().size() < 2; }
    @Override public Entity func_184179_bs() { var l = func_184188_bt(); return l.isEmpty() ? null : (Entity) l.get(0); }

    /** updateInputs: the controlling player's keys (EntityPlayerSP.updateRidden; the backend calls it on the rider's client) */
    public void func_184442_a(boolean left, boolean right, boolean forward, boolean back) {
        field_184480_az = left; field_184459_aA = right; field_184461_aB = forward; field_184463_aC = back;
    }

    public enum Status {
        IN_WATER, UNDER_WATER, UNDER_FLOWING_WATER, ON_LAND, IN_AIR;
    }

    public enum Type {
        OAK(0, "oak"), SPRUCE(1, "spruce"), BIRCH(2, "birch"), JUNGLE(3, "jungle"), ACACIA(4, "acacia"), DARK_OAK(5, "dark_oak");
        private final String field_184990_g;
        private final int field_184991_h;
        Type(int meta, String name) { field_184991_h = meta; field_184990_g = name; }
        public String func_184980_a() { return field_184990_g; }
        public int func_184982_b() { return field_184991_h; }
        @Override public String toString() { return field_184990_g; }
        public static Type func_184979_a(int id) { return values()[id < 0 || id >= values().length ? 0 : id]; }
        public static Type func_184981_a(String name) { for (Type t : values()) if (t.field_184990_g.equals(name)) return t; return values()[0]; }
    }
}
