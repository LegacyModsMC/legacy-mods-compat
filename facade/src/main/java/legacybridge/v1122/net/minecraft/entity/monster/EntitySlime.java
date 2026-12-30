// Started as a GENERATED STUB (tools/stubgen); size, squish and splitting hand-implemented to 1.12.2 (read from the client jar).
// shortcut: doesn't go for iron golems (1.12.2's second target): add EntityAIFindEntityNearest + applyEntityCollision when a mod slime near a village matters.
package legacybridge.v1122.net.minecraft.entity.monster;

import legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntitySlime extends legacybridge.v1122.net.minecraft.entity.EntityLiving implements IMob {
    public float field_70813_a;    // squishAmount
    public float field_70811_b;    // squishFactor
    public float field_70812_c;    // prevSquishFactor
    public boolean field_175452_bi; // wasOnGround
    private static final legacybridge.v1122.net.minecraft.network.datasync.DataParameter field_184711_bt = // SLIME_SIZE
            legacybridge.v1122.net.minecraft.network.datasync.EntityDataManager.func_187226_a(EntitySlime.class, legacybridge.v1122.net.minecraft.network.datasync.DataSerializers.field_187192_b);
    private int legacyBridgeShownSize; // the size this client copy's box has

    public EntitySlime(legacybridge.v1122.net.minecraft.world.World world) { super(world); field_70765_h = new SlimeMoveHelper(this); }
    @Override protected void func_70088_a() { super.func_70088_a(); field_70180_af.func_187214_a(field_184711_bt, 1); }
    /** initEntityAI: swim up, go for the nearest player, turn now and then, keep hopping */
    @Override protected void func_184651_r() {
        field_70714_bg.func_75776_a(1, new AISlimeFloat(this));
        field_70714_bg.func_75776_a(2, new AISlimeAttack(this));
        field_70714_bg.func_75776_a(3, new AISlimeFaceRandom(this));
        field_70714_bg.func_75776_a(5, new AISlimeHop(this));
        field_70715_bh.func_75776_a(1, new legacybridge.v1122.net.minecraft.entity.ai.EntityAIFindEntityNearestPlayer(this));
    }
    /** getJumpDelay: ticks between hops */
    protected int func_70806_k() { return field_70146_Z.nextInt(20) + 10; }

    /** 1.12.2's slime steering: turns to its chosen direction and, on the ground, hops forward every jumpDelay ticks */
    static class SlimeMoveHelper extends legacybridge.v1122.net.minecraft.entity.ai.EntityMoveHelper {
        private float field_179922_g; // yRot
        private int field_179924_h;   // jumpDelay
        private final EntitySlime field_179925_i;
        private boolean field_179923_j; // isAggressive
        public SlimeMoveHelper(EntitySlime slime) { super(slime); field_179925_i = slime; field_179922_g = 180.0F * slime.field_70177_z / (float) Math.PI; }
        /** setDirection */
        public void func_179920_a(float yaw, boolean aggressive) { field_179922_g = yaw; field_179923_j = aggressive; }
        /** setSpeed */
        public void func_179921_a(double speed) { field_75645_e = speed; field_188491_h = Action.MOVE_TO; }
        @Override public void func_75641_c() {
            var e = field_179925_i;
            e.field_70177_z = func_75639_a(e.field_70177_z, field_179922_g, 90.0F);
            if (field_188491_h != Action.MOVE_TO) { e.field_191988_bg = 0.0F; return; }
            field_188491_h = Action.WAIT;
            float speed = (float) (field_75645_e * e.func_110148_a(SharedMonsterAttributes.field_111263_d).func_111126_e());
            if (!e.field_70122_E) { e.func_70659_e(speed); return; }
            e.func_70659_e(speed);
            if (field_179924_h-- <= 0) {
                field_179924_h = e.func_70806_k();
                if (field_179923_j) field_179924_h /= 3;
                e.field_70703_bu = true; // getJumpHelper().setJumping()
                if (e.func_70807_r()) e.func_184185_a(e.func_184710_cZ(), e.func_70599_aP(), e.legacyBridgePitch() * 0.8F);
            } else { e.field_70702_br = 0.0F; e.field_191988_bg = 0.0F; e.func_70659_e(0.0F); }
        }
    }
    static class AISlimeFloat extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
        private final EntitySlime slime;
        public AISlimeFloat(EntitySlime s) { slime = s; func_75248_a(5); }
        @Override public boolean func_75250_a() { return slime.func_70090_H() || slime.func_180799_ab(); }
        @Override public void func_75246_d() {
            if (slime.func_70681_au().nextFloat() < 0.8F) slime.field_70703_bu = true;
            ((SlimeMoveHelper) slime.field_70765_h).func_179921_a(1.2D);
        }
    }
    /** Turns to the target and hops at it, for up to 300 ticks */
    static class AISlimeAttack extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
        private final EntitySlime slime;
        private int growTieredTimer;
        public AISlimeAttack(EntitySlime s) { slime = s; func_75248_a(2); }
        @Override public boolean func_75250_a() {
            var t = slime.func_70638_az();
            return t != null && t.func_70089_S() && !(t instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && p.field_71075_bZ.field_75102_a);
        }
        @Override public void func_75249_e() { growTieredTimer = 300; }
        @Override public boolean func_75253_b() { return func_75250_a() && --growTieredTimer > 0; }
        @Override public void func_75246_d() {
            slime.func_70625_a(slime.func_70638_az(), 10.0F, 10.0F);
            ((SlimeMoveHelper) slime.field_70765_h).func_179920_a(slime.field_70177_z, slime.func_70800_m());
        }
    }
    static class AISlimeFaceRandom extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
        private final EntitySlime slime;
        private float chosenDegrees;
        private int nextRandomizeTime;
        public AISlimeFaceRandom(EntitySlime s) { slime = s; func_75248_a(2); }
        @Override public boolean func_75250_a() { return slime.func_70638_az() == null && (slime.field_70122_E || slime.func_70090_H() || slime.func_180799_ab()); }
        @Override public void func_75246_d() {
            if (--nextRandomizeTime <= 0) { nextRandomizeTime = 40 + slime.func_70681_au().nextInt(60); chosenDegrees = slime.func_70681_au().nextInt(360); }
            ((SlimeMoveHelper) slime.field_70765_h).func_179920_a(chosenDegrees, false);
        }
    }
    static class AISlimeHop extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase {
        private final EntitySlime slime;
        public AISlimeHop(EntitySlime s) { slime = s; func_75248_a(5); }
        @Override public boolean func_75250_a() { return true; }
        @Override public void func_75246_d() { ((SlimeMoveHelper) slime.field_70765_h).func_179921_a(1.0D); }
    }
    protected EntitySlime() {}

    /** setSlimeSize: size, health and speed follow it, as 1.12.2 */
    public void func_70799_a(int size, boolean resetHealth) {
        field_70180_af.func_187227_b(field_184711_bt, size);
        func_70105_a(0.51000005F * size, 0.51000005F * size);
        func_70107_b(field_70165_t, field_70163_u, field_70161_v);
        func_110148_a(SharedMonsterAttributes.field_111267_a).func_111128_a(size * size);
        func_110148_a(SharedMonsterAttributes.field_111263_d).func_111128_a(0.2F + 0.1F * size);
        if (resetHealth) func_70606_j(func_110138_aP());
        field_70728_aV = size;
    }
    /** getSlimeSize */
    public int func_70809_q() { return (Integer) field_70180_af.func_187225_a(field_184711_bt); }
    /** isSmallSlime */
    public boolean func_189101_db() { return func_70809_q() <= 1; }

    /** onUpdate: the squish eases toward its target; landing squashes, leaving the ground stretches */
    @Override public void func_70071_h_() {
        int size = func_70809_q();
        if (!field_70170_p.field_72995_K && field_70170_p.func_175659_aa().ordinal() == 0 && size > 0) field_70128_L = true; // peaceful
        if (field_70170_p.field_72995_K && legacyBridgeShownSize != size) { legacyBridgeShownSize = size; func_70105_a(0.51000005F * size, 0.51000005F * size); } // notifyDataManagerChange
        field_70811_b += (field_70813_a - field_70811_b) * 0.5F;
        field_70812_c = field_70811_b;
        super.func_70071_h_();
        if (field_70122_E && !field_175452_bi) {
            for (int k = spawnCustomParticles() ? size * 8 : 0; k < size * 8; k++) {
                float angle = field_70146_Z.nextFloat() * 6.2831855F, far = (field_70146_Z.nextFloat() * 0.5F + 0.5F) * size * 0.5F;
                field_70170_p.func_175688_a(func_180487_n(), field_70165_t + Math.sin(angle) * far, func_174813_aQ().field_72338_b, field_70161_v + Math.cos(angle) * far, 0.0D, 0.0D, 0.0D, new int[0]);
            }
            func_184185_a(func_184709_cY(), func_70599_aP(), legacyBridgePitch() / 0.8F);
            field_70813_a = -0.5F;
        }
        else if (!field_70122_E && field_175452_bi) field_70813_a = 1.0F;
        field_175452_bi = field_70122_E;
        func_70808_l();
    }
    /** alterSquishAmount */
    protected void func_70808_l() { field_70813_a *= 0.6F; }

    /** setDead: a slime bigger than 1 that died splits into 2 to 4 half-size ones, as 1.12.2 */
    @Override public void func_70106_y() {
        int size = func_70809_q();
        if (!field_70170_p.field_72995_K && size > 1 && func_110143_aJ() <= 0.0F) {
            java.util.Random rand = new java.util.Random();
            int n = 2 + rand.nextInt(3);
            for (int k = 0; k < n; k++) {
                float dx = ((float) (k % 2) - 0.5F) * (float) size / 4.0F, dz = ((float) (k / 2) - 0.5F) * (float) size / 4.0F;
                EntitySlime child = func_70802_j();
                child.func_70799_a(size / 2, true);
                child.func_70012_b(field_70165_t + dx, field_70163_u + 0.5D, field_70161_v + dz, rand.nextFloat() * 360.0F, 0.0F);
                field_70170_p.func_72838_d(child);
            }
        }
        super.func_70106_y();
    }

    /** createInstance: a new slime of this kind (subclasses return theirs) */
    protected EntitySlime func_70802_j() { return new EntitySlime(field_70170_p); }

    /** onInitialSpawn: 1, 2 or 4, bigger more often where it is harder */
    @Override public legacybridge.v1122.net.minecraft.entity.IEntityLivingData func_180482_a(legacybridge.v1122.net.minecraft.world.DifficultyInstance difficulty, legacybridge.v1122.net.minecraft.entity.IEntityLivingData data) {
        int i = field_70146_Z.nextInt(3);
        if (i < 2 && field_70146_Z.nextFloat() < 0.5F * difficulty.func_180170_c()) i++;
        func_70799_a(1 << i, true);
        return super.func_180482_a(difficulty, data);
    }
    @Override public void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        super.func_70014_b(nbt);
        nbt.func_74768_a("Size", func_70809_q() - 1);
        nbt.func_74757_a("wasOnGround", field_175452_bi);
    }
    @Override public void func_70037_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        super.func_70037_a(nbt);
        func_70799_a(Math.max(0, nbt.func_74762_e("Size")) + 1, false);
        field_175452_bi = nbt.func_74767_n("wasOnGround");
    }

    /** onCollideWithPlayer */
    @Override public void func_70100_b_(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { if (func_70800_m()) func_175451_e(player); }
    /** canDamagePlayer */
    protected boolean func_70800_m() { return !func_189101_db(); }
    /** getAttackStrength */
    protected int func_70805_n() { return func_70809_q(); }
    /** dealDamage */
    protected void func_175451_e(legacybridge.v1122.net.minecraft.entity.EntityLivingBase target) {
        double reach = 0.6D * func_70809_q();
        if (func_70685_l(target) && func_70068_e(target) < reach * reach && target.func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.func_76358_a(this), func_70805_n())) {
            func_184185_a(legacybridge.v1122.net.minecraft.init.SoundEvents.field_187870_fk, 1.0F, legacyBridgePitch());
            func_174815_a(this, target);
        }
    }

    /** getLootTable */
    @Override protected legacybridge.v1122.net.minecraft.util.ResourceLocation func_184647_J() {
        return func_70809_q() == 1 ? new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft", "entities/slime") : legacybridge.v1122.net.minecraft.world.storage.loot.LootTableList.field_186419_a;
    }
    /** getDropItem */
    @Override protected legacybridge.v1122.net.minecraft.item.Item func_146068_u() { return func_70809_q() == 1 ? legacybridge.v1122.net.minecraft.init.Items.field_151123_aH : null; }
    /** getCanSpawnHere. shortcut: 1.12.2 asks for a slime chunk or a swamp; the mods' slimes bring their own rule */
    public boolean func_70601_bi() { return false; }
    /** Forge: a subclass's own landing particles instead of vanilla's */
    protected boolean spawnCustomParticles() { return false; }
    /** getParticleType */
    protected legacybridge.v1122.net.minecraft.util.EnumParticleTypes func_180487_n() { return legacybridge.v1122.net.minecraft.util.EnumParticleTypes.SLIME; }
    @Override public float func_70047_e() { return 0.625F * field_70131_O; }
    @Override protected float func_70599_aP() { return 0.4F * func_70809_q(); }
    private float legacyBridgePitch() { return (field_70146_Z.nextFloat() - field_70146_Z.nextFloat()) * 0.2F + 1.0F; }
    /** makesSoundOnJump */
    protected boolean func_70807_r() { return func_70809_q() > 0; }
    @Override protected legacybridge.v1122.net.minecraft.util.SoundEvent func_184601_bQ(legacybridge.v1122.net.minecraft.util.DamageSource source) { return func_189101_db() ? legacybridge.v1122.net.minecraft.init.SoundEvents.field_187898_fy : legacybridge.v1122.net.minecraft.init.SoundEvents.field_187880_fp; }
    @Override protected legacybridge.v1122.net.minecraft.util.SoundEvent func_184615_bR() { return func_189101_db() ? legacybridge.v1122.net.minecraft.init.SoundEvents.field_187896_fx : legacybridge.v1122.net.minecraft.init.SoundEvents.field_187874_fm; }
    /** getSquishSound */
    protected legacybridge.v1122.net.minecraft.util.SoundEvent func_184709_cY() { return func_189101_db() ? legacybridge.v1122.net.minecraft.init.SoundEvents.field_187900_fz : legacybridge.v1122.net.minecraft.init.SoundEvents.field_187886_fs; }
    /** getJumpSound */
    protected legacybridge.v1122.net.minecraft.util.SoundEvent func_184710_cZ() { return func_189101_db() ? legacybridge.v1122.net.minecraft.init.SoundEvents.field_189110_fE : legacybridge.v1122.net.minecraft.init.SoundEvents.field_187882_fq; }
}
