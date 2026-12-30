// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityLiving extends legacybridge.v1122.net.minecraft.entity.EntityLivingBase {
    /** getSlotForItemStack: armour in its slot, a shield in the off hand, else the main hand */
    public static legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot func_184640_d(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        var item = stack == null ? null : stack.func_77973_b();
        if (item instanceof legacybridge.v1122.net.minecraft.item.ItemArmor a && a.field_77881_a != null) return a.field_77881_a;
        if (item != null) { var s = item.getEquipmentSlot(stack); if (s != null) return s; }
        return legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.MAINHAND;
    }
    private final float[] legacyBridgeDropChances = {0.085F, 0.085F, 0.085F, 0.085F, 0.085F, 0.085F}; // by slot ordinal
    /** setDropChance */
    public void func_184642_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot, float chance) { legacyBridgeDropChances[slot.ordinal()] = chance; }
    /** dropEquipment: what it wears and holds, by chance if a player killed it (above 1: always, and undamaged) */
    protected void func_82160_b(boolean byPlayer, int looting) {
        for (var slot : legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values()) {
            var stack = func_184582_a(slot);
            float chance = legacyBridgeDropChances[slot.ordinal()];
            if (stack.func_190926_b() || !byPlayer && chance <= 1F || field_70146_Z.nextFloat() - looting * 0.01F >= chance
                    || legacybridge.v1122.net.minecraft.enchantment.EnchantmentHelper.func_77506_a(legacybridge.v1122.net.minecraft.enchantment.Enchantment.func_180305_b("vanishing_curse"), stack) > 0) continue;
            if (chance <= 1F && stack.func_77984_f()) stack.func_77964_b(stack.func_77958_k() - field_70146_Z.nextInt(1 + field_70146_Z.nextInt(Math.max(stack.func_77958_k() - 3, 1))));
            func_70099_a(stack, 0F);
        }
    }
    protected EntityLiving() {}
    public EntityLiving(legacybridge.v1122.net.minecraft.world.World world) {
        super(world);
        field_70714_bg = new legacybridge.v1122.net.minecraft.entity.ai.EntityAITasks();
        field_70715_bh = new legacybridge.v1122.net.minecraft.entity.ai.EntityAITasks();
        field_70765_h = new legacybridge.v1122.net.minecraft.entity.ai.EntityMoveHelper(this);
        legacyBridgeLook = new legacybridge.v1122.net.minecraft.entity.ai.EntityLookHelper(this);
        field_70699_by = func_175447_b(world);
        func_184651_r(); // initEntityAI (a mod's goals are added here, before its own fields are set, as in 1.12.2)
    }
    /** A stand-in for one of the game's own mobs: its helpers and task lists reach the real one (backend LegacyMobGoals). */
    public void legacyBridgeMind(legacybridge.v1122.net.minecraft.entity.ai.EntityLookHelper look, legacybridge.v1122.net.minecraft.entity.ai.EntityMoveHelper move, legacybridge.v1122.net.minecraft.entity.ai.EntityJumpHelper jump,
            legacybridge.v1122.net.minecraft.pathfinding.PathNavigate walk, legacybridge.v1122.net.minecraft.entity.ai.EntityAITasks tasks, legacybridge.v1122.net.minecraft.entity.ai.EntityAITasks targets) {
        legacyBridgeLook = look; field_70765_h = move; legacyBridgeJump = jump; field_70699_by = walk; field_70714_bg = tasks; field_70715_bh = targets;
    }
    /** getNewNavigator */
    protected legacybridge.v1122.net.minecraft.pathfinding.PathNavigate func_175447_b(legacybridge.v1122.net.minecraft.world.World world) { return new legacybridge.v1122.net.minecraft.pathfinding.PathNavigateGround(this, world); }
    private legacybridge.v1122.net.minecraft.entity.ai.EntityLookHelper legacyBridgeLook;
    private legacybridge.v1122.net.minecraft.entity.ai.EntityJumpHelper legacyBridgeJump = new legacybridge.v1122.net.minecraft.entity.ai.EntityJumpHelper(this);
    private legacybridge.v1122.net.minecraft.entity.EntityLivingBase legacyBridgeTarget;
    /** initEntityAI */
    protected void func_184651_r() {}
    /** getLookHelper */
    public legacybridge.v1122.net.minecraft.entity.ai.EntityLookHelper func_70671_ap() { return legacyBridgeLook; }
    /** getNavigator */
    public legacybridge.v1122.net.minecraft.pathfinding.PathNavigate func_70661_as() { return field_70699_by; }
    private legacybridge.v1122.net.minecraft.entity.ai.EntitySenses legacyBridgeSenses;
    /** getEntitySenses */
    public legacybridge.v1122.net.minecraft.entity.ai.EntitySenses func_70635_at() { if (legacyBridgeSenses == null) legacyBridgeSenses = new legacybridge.v1122.net.minecraft.entity.ai.EntitySenses(this); return legacyBridgeSenses; }
    /** getAttackTarget */
    public legacybridge.v1122.net.minecraft.entity.EntityLivingBase func_70638_az() { return legacyBridgeTarget; }
    /** setAttackTarget */
    public void func_70624_b(legacybridge.v1122.net.minecraft.entity.EntityLivingBase target) { legacyBridgeTarget = target; }
    /** canAttackClass */
    public boolean func_70686_a(Class type) { return true; }
    /** getTalkInterval */
    public int func_70627_aG() { return 80; }
    /** getExperiencePoints: more for each thing it wears or holds */
    protected int func_70693_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        int xp = field_70728_aV;
        if (xp > 0) for (var slot : legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values()) if (!func_184582_a(slot).func_190926_b()) xp += 1 + field_70146_Z.nextInt(3);
        return xp;
    }
    /** getAmbientSound */
    protected legacybridge.v1122.net.minecraft.util.SoundEvent func_184639_G() { return null; }
    /** setAIMoveSpeed */
    public void func_70659_e(float speed) { field_70746_aG = speed; field_191988_bg = speed; }
    /** canDespawn */
    protected boolean func_70692_ba() { return true; }
    /** updateAITasks (a mod's override: its own per-tick thinking) */
    protected void func_70619_bc() {}
    /** getVerticalFaceSpeed */
    public int func_70646_bf() { return 40; }
    /** faceEntity */
    public void func_70625_a(legacybridge.v1122.net.minecraft.entity.Entity target, float yawSpeed, float pitchSpeed) {
        double x = target.field_70165_t - field_70165_t, z = target.field_70161_v - field_70161_v;
        double y = target.field_70163_u + target.func_70047_e() - (field_70163_u + func_70047_e());
        field_70125_A = turn(field_70125_A, (float) -Math.toDegrees(Math.atan2(y, Math.sqrt(x * x + z * z))), pitchSpeed);
        field_70177_z = turn(field_70177_z, (float) Math.toDegrees(Math.atan2(z, x)) - 90F, yawSpeed); // the body, not just the head: a Swet hops where it faces
    }
    private static float turn(float from, float to, float max) { return from + Math.max(-max, Math.min(max, ((to - from) % 360F + 540F) % 360F - 180F)); }
    /** getCanSpawnHere: the block below lets mobs spawn on it */
    public boolean func_70601_bi() { return field_70170_p.func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(this).func_177977_b()).func_189884_a(this); }
    /** getMaxSpawnedInChunk */
    public int func_70641_bl() { return 4; }
    /** setEquipmentBasedOnDifficulty */
    protected void func_180481_a(legacybridge.v1122.net.minecraft.world.DifficultyInstance difficulty) {}
    /** onInitialSpawn */
    public legacybridge.v1122.net.minecraft.entity.IEntityLivingData func_180482_a(legacybridge.v1122.net.minecraft.world.DifficultyInstance difficulty, legacybridge.v1122.net.minecraft.entity.IEntityLivingData data) { return data; }

    /** onLivingUpdate, server side: the AI goals think, the move helper steers, then the body moves (travel). A client's copy only
     * follows the server's position, except the mount its own player steers, which travels here as 1.12.2's did. */
    @Override public void func_70636_d() {
        super.func_70636_d();
        if (field_70170_p == null || func_110143_aJ() <= 0.0F) return;
        if (field_70170_p.field_72995_K) {
            if (legacyBridgeSteered) func_191986_a(field_70702_br, field_70701_bs, field_191988_bg);
            return;
        }
        if (field_70714_bg == null) return; // (no task lists: made by the no-argument constructor)
        ++field_70708_bq;
        func_70623_bb();
        if (field_70128_L) return;
        field_70715_bh.func_75774_a();
        field_70714_bg.func_75774_a();
        field_70699_by.func_75501_e();
        func_70619_bc();
        field_70765_h.func_75641_c();
        boolean jumping = field_70703_bu; // setJumping calls that bypass the helper still count
        legacyBridgeJump.func_75661_b();
        field_70703_bu |= jumping;
        func_70671_ap().func_75649_a();
        legacyBridgeJumping();
        field_70703_bu = false;
        func_191986_a(field_70702_br, field_70701_bs, field_191988_bg);
        func_85033_bc();
    }

    /** dropLoot: the mod's loot table (a 1.12.2 JSON in its jar) when it names one, else dropFewItems */
    @Override protected void func_184610_a(boolean byPlayer, int looting, legacybridge.v1122.net.minecraft.util.DamageSource source) {
        var id = func_184647_J();
        if (id == null) { super.func_184610_a(byPlayer, looting, source); func_82160_b(byPlayer, looting); return; }
        var table = field_70170_p.func_184146_ak().func_186521_a(id);
        var onFire = legacybridge.v1122.net.minecraft.world.storage.loot.LootTable.ON_FIRE;
        onFire.set(func_70027_ad()); // a burning animal drops its meat cooked
        try { for (var stack : table.legacyBridgeGenerate(field_70146_Z, byPlayer, looting)) func_70099_a(stack, 0F); }
        finally { onFire.remove(); }
        func_82160_b(byPlayer, looting);
    }

    public enum SpawnPlacementType {
        ON_GROUND, IN_AIR, IN_WATER;
    }
    /** playLivingSound */
    public void func_70642_aH() {
        var sound = func_184639_G();
        if (sound != null) func_184185_a(sound, func_70599_aP(), func_70647_i());
    }
    /** canBeLeashedTo */
    public boolean func_184652_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) { return !func_110167_bD() && !(this instanceof legacybridge.v1122.net.minecraft.entity.monster.IMob); }
    // ---- added by tools/stubgen --merge
    /** spawnExplosionParticle: a puff of smoke; the server tells the clients */
    public void func_70656_aK() {
        if (!field_70170_p.field_72995_K) { field_70170_p.func_72960_a(this, (byte) 20); return; }
        for (int i = 0; i < 20; i++) {
            double dx = field_70146_Z.nextGaussian() * 0.02D, dy = field_70146_Z.nextGaussian() * 0.02D, dz = field_70146_Z.nextGaussian() * 0.02D;
            field_70170_p.func_175688_a(legacybridge.v1122.net.minecraft.util.EnumParticleTypes.EXPLOSION_NORMAL,
                    field_70165_t + field_70146_Z.nextFloat() * field_70130_N * 2.0F - field_70130_N - dx * 10.0D, field_70163_u + field_70146_Z.nextFloat() * field_70131_O - dy * 10.0D,
                    field_70161_v + field_70146_Z.nextFloat() * field_70130_N * 2.0F - field_70130_N - dz * 10.0D, dx, dy, dz, new int[0]);
        }
    }
    // ---- added by tools/stubgen --merge
    public int field_70728_aV;
    public legacybridge.v1122.net.minecraft.entity.ai.EntityMoveHelper field_70765_h;
    public legacybridge.v1122.net.minecraft.pathfinding.PathNavigate field_70699_by;
    public legacybridge.v1122.net.minecraft.entity.ai.EntityAITasks field_70714_bg;
    public legacybridge.v1122.net.minecraft.entity.ai.EntityAITasks field_70715_bh;
    /** getPathPriority: what the mob set, else the kind's own */
    public float func_184643_a(legacybridge.v1122.net.minecraft.pathfinding.PathNodeType p0) {
        Float set = legacyBridgePathPriority.get(p0);
        return set == null ? p0.func_186289_a() : set;
    }
    /** setPathPriority */
    public void func_184644_a(legacybridge.v1122.net.minecraft.pathfinding.PathNodeType p0, float p1) { legacyBridgePathPriority.put(p0, p1); }
    /** handleStatusUpdate: 20 = the puff of spawnExplosionParticle */
    @Override public void func_70103_a(byte p0) { if (p0 == 20) func_70656_aK(); else super.func_70103_a(p0); }
    public float func_70663_b(float p0, float p1, float p2) {
        legacybridge.facade.Stub.hit("EntityLiving.func_70663_b(FFF)F");
        return 0F;
    }
    /** isNotColliding */
    public boolean func_70058_J() { return !field_70170_p.func_72953_d(func_174813_aQ()) && field_70170_p.func_184144_a(this, func_174813_aQ()).isEmpty() && field_70170_p.func_72917_a(func_174813_aQ(), this); }
    /** getMaxFallHeight: 3 blocks, more while chasing with health to spare */
    public int func_82143_as() {
        if (func_70638_az() == null) return 3;
        int i = (int) (func_110143_aJ() - func_110138_aP() * 0.33F) - (3 - field_70170_p.func_175659_aa().ordinal()) * 4;
        return Math.max(i, 0) + 3;
    }
    /** setEnchantmentBasedOnDifficulty */
    protected void func_180483_b(legacybridge.v1122.net.minecraft.world.DifficultyInstance difficulty) {
        float f = difficulty.func_180170_c();
        for (var slot : legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values()) {
            if (slot == legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.OFFHAND) continue;
            var stack = func_184582_a(slot);
            if (!stack.func_190926_b() && field_70146_Z.nextFloat() < (slot == legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.MAINHAND ? 0.25F : 0.5F) * f)
                func_184201_a(slot, legacybridge.v1122.net.minecraft.enchantment.EnchantmentHelper.func_77504_a(field_70146_Z, stack, (int) (5F + f * field_70146_Z.nextInt(18)), false));
        }
    }
    /** enablePersistence */
    public void func_110163_bv() {
        legacyBridgePersistent = true;
        if (legacyBridgeVanilla) legacybridge.facade.backend.Backend.Holder.get().persist(this);
    }
    /** canPickUpLoot */
    public boolean func_98052_bS() { return legacyBridgePicksUpLoot; }
    /** setCanPickUpLoot */
    public void func_98053_h(boolean p0) { legacyBridgePicksUpLoot = p0; }
    /** processInteract: a right-click a mob handles itself (EntityAnimal: feeding) */
    protected boolean func_184645_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand) { return false; }
    /** processInitialInteract: final in 1.12.2; its lead comes first (off, or on), then processInteract */
    @Override public boolean func_184230_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand) {
        if (func_110167_bD() && func_110166_bE() == player) { func_110160_i(true, !player.func_184812_l_()); return true; }
        var held = player.func_184586_b(hand);
        if (held.func_190926_b() || held.func_77973_b() != legacybridge.v1122.net.minecraft.init.Items.field_151058_ca || !func_184652_a(player)) return func_184645_a(player, hand);
        func_110162_b(player, true);
        held.func_190918_g(1);
        return true;
    }
    /** getLeashed */
    public boolean func_110167_bD() { return legacybridge.facade.backend.Backend.Holder.get().leashed(this); }
    /** getLeashHolder. shortcut: null while tied to a fence (the knot has no legacy entity) */
    public legacybridge.v1122.net.minecraft.entity.Entity func_110166_bE() { return legacybridge.facade.backend.Backend.Holder.get().leashHolder(this); }
    /** clearLeashed (tell the clients, drop the lead) */
    public void func_110160_i(boolean send, boolean drop) { legacybridge.facade.backend.Backend.Holder.get().leash(this, null, drop); }
    private boolean legacyBridgeNoAi;
    /** setNoAI. shortcut: kept for isAIDisabled only, the mob still thinks; upgrade when a mod freezes its mobs */
    public void func_94061_f(boolean p0) { legacyBridgeNoAi = p0; }
    // ---- added by tools/stubgen --merge
    /** setJumping */
    public void func_70637_d(boolean jumping) { field_70703_bu = jumping; }
    private boolean legacyBridgePersistent;
    /** despawnEntity, as 1.12.2: never a persistent mob (name tag, saved flag); at once past 128 blocks from every player, now and then past 32 after 30 idle seconds, if the kind can despawn (animals can't) */
    protected void func_70623_bb() {
        if (legacyBridgePersistent) { field_70708_bq = 0; return; }
        if ((field_70708_bq & 31) == 31) {
            var event = new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingSpawnEvent.AllowDespawn(this);
            legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event);
            var result = event.getResult();
            if (result != legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DEFAULT) {
                if (result == legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DENY) field_70708_bq = 0; else func_70106_y();
                return;
            }
        }
        double distSq = field_70170_p.legacyBridgeNearestPlayerSq(this);
        if (distSq < 0) return; // nobody in this world
        if (func_70692_ba() && (distSq > 16384.0D || field_70708_bq > 600 && field_70146_Z.nextInt(800) == 0 && distSq > 1024.0D)) func_70106_y();
        else if (distSq < 1024.0D) field_70708_bq = 0;
    }
    /** isNoDespawnRequired */
    public boolean func_104002_bU() { return legacyBridgePersistent; }
    private static final legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot[] LEGACY_BRIDGE_ARMOR = {legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.FEET, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.LEGS, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.CHEST, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.HEAD}, LEGACY_BRIDGE_HANDS = {legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.MAINHAND, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.OFFHAND};
    /** writeEntityToNBT: what it wears and holds, too. The lead is saved by the bridge's entity. shortcut: no own loot table (nothing here has one) */
    @Override public void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        super.func_70014_b(nbt);
        nbt.func_74757_a("PersistenceRequired", legacyBridgePersistent);
        nbt.func_74757_a("CanPickUpLoot", legacyBridgePicksUpLoot);
        legacybridge.v1122.net.minecraft.nbt.NBTTagList armor = new legacybridge.v1122.net.minecraft.nbt.NBTTagList(), hands = new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
        for (var slot : LEGACY_BRIDGE_ARMOR) armor.func_74742_a(func_184582_a(slot).func_77955_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()));
        for (var slot : LEGACY_BRIDGE_HANDS) hands.func_74742_a(func_184582_a(slot).func_77955_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()));
        nbt.func_74782_a("ArmorItems", armor);
        nbt.func_74782_a("HandItems", hands);
        legacybridge.v1122.net.minecraft.nbt.NBTTagList armorChances = new legacybridge.v1122.net.minecraft.nbt.NBTTagList(), handChances = new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
        for (var slot : LEGACY_BRIDGE_ARMOR) armorChances.func_74742_a(new legacybridge.v1122.net.minecraft.nbt.NBTTagFloat(legacyBridgeDropChances[slot.ordinal()]));
        for (var slot : LEGACY_BRIDGE_HANDS) handChances.func_74742_a(new legacybridge.v1122.net.minecraft.nbt.NBTTagFloat(legacyBridgeDropChances[slot.ordinal()]));
        nbt.func_74782_a("ArmorDropChances", armorChances);
        nbt.func_74782_a("HandDropChances", handChances);
    }
    @Override public void func_70037_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        super.func_70037_a(nbt);
        legacyBridgePersistent |= nbt.func_74767_n("PersistenceRequired");
        if (nbt.func_74764_b("CanPickUpLoot")) legacyBridgePicksUpLoot = nbt.func_74767_n("CanPickUpLoot");
        legacybridge.v1122.net.minecraft.nbt.NBTTagList armor = nbt.func_150295_c("ArmorItems", 10), hands = nbt.func_150295_c("HandItems", 10);
        for (int i = 0; i < Math.min(4, armor.func_74745_c()); i++) func_184201_a(LEGACY_BRIDGE_ARMOR[i], new legacybridge.v1122.net.minecraft.item.ItemStack(armor.func_150305_b(i)));
        legacybridge.v1122.net.minecraft.nbt.NBTTagList armorChances = nbt.func_150295_c("ArmorDropChances", 5), handChances = nbt.func_150295_c("HandDropChances", 5);
        for (int i = 0; i < Math.min(4, armorChances.func_74745_c()); i++) func_184642_a(LEGACY_BRIDGE_ARMOR[i], armorChances.func_150308_e(i));
        for (int i = 0; i < Math.min(2, handChances.func_74745_c()); i++) func_184642_a(LEGACY_BRIDGE_HANDS[i], handChances.func_150308_e(i));
        for (int i = 0; i < Math.min(2, hands.func_74745_c()); i++) func_184201_a(LEGACY_BRIDGE_HANDS[i], new legacybridge.v1122.net.minecraft.item.ItemStack(hands.func_150305_b(i)));
    }
    /** getMoveHelper */
    public legacybridge.v1122.net.minecraft.entity.ai.EntityMoveHelper func_70605_aq() { return field_70765_h; }
    /** getJumpHelper */
    public legacybridge.v1122.net.minecraft.entity.ai.EntityJumpHelper func_70683_ar() { return legacyBridgeJump; }
    public void func_70615_aA() {
        legacybridge.facade.Stub.hit("EntityLiving.func_70615_aA()V");
    }
    public void func_175456_n() {
        legacybridge.facade.Stub.hit("EntityLiving.func_175456_n()V");
    }
    /** setMoveForward */
    public void func_191989_p(float p0) { field_191988_bg = p0; }
    /** canBeSteered: mounts say yes */
    public boolean func_82171_bF() { return false; }
    private final java.util.Map<legacybridge.v1122.net.minecraft.pathfinding.PathNodeType, Float> legacyBridgePathPriority = new java.util.EnumMap<>(legacybridge.v1122.net.minecraft.pathfinding.PathNodeType.class);
    private boolean legacyBridgePicksUpLoot;
    // ---- added by tools/stubgen --merge
    public void func_184646_p(float p0) {
        field_70702_br = p0; // setMoveStrafing
    }
    /** setLeashHolder (tell the clients) */
    public void func_110162_b(legacybridge.v1122.net.minecraft.entity.Entity holder, boolean send) { if (holder != null) legacybridge.facade.backend.Backend.Holder.get().leash(this, holder, false); }
    // ---- added by tools/stubgen --merge
    public int field_70757_a; // livingSoundTime
    /** isAIDisabled */
    public boolean func_175446_cd() { return legacyBridgeNoAi; }
    // ---- added by tools/stubgen --merge
    /** registerFixesMob: old saves aren't upgraded here */
    public static void func_189752_a(legacybridge.v1122.net.minecraft.util.datafix.DataFixer p0, java.lang.Class p1) {  }
}
