// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.entity;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityLivingBase extends legacybridge.v1122.net.minecraft.entity.Entity {
    public java.util.Collection func_70651_bq() { // a copy: the effects the real one has, of the potions 1.12.2 knows (Thaumcraft scans them)
        java.util.List<legacybridge.v1122.net.minecraft.potion.PotionEffect> out = new java.util.ArrayList<>();
        if (legacyBridgeVanilla) for (Object k : legacybridge.v1122.net.minecraft.potion.Potion.field_188414_b.func_148742_b()) {
            var e = func_70660_b((legacybridge.v1122.net.minecraft.potion.Potion) legacybridge.v1122.net.minecraft.potion.Potion.field_188414_b.func_82594_a(k));
            if (e != null) out.add(e);
        }
        else out.addAll(legacyBridgeEffects.values());
        return out;
    }
    /** isPotionActive (players: their modern effect of that name) */
    public boolean func_70644_a(legacybridge.v1122.net.minecraft.potion.Potion p) { return func_70660_b(p) != null; }
    /** getActivePotionEffect */
    public legacybridge.v1122.net.minecraft.potion.PotionEffect func_70660_b(legacybridge.v1122.net.minecraft.potion.Potion p) {
        if (!legacyBridgeVanilla) return legacyBridgeEffects.get(p);
        if (p == null || p.getRegistryName() == null) return null;
        int[] e = legacybridge.facade.backend.Backend.Holder.get().effect(this, p.getRegistryName().toString());
        return e == null ? null : new legacybridge.v1122.net.minecraft.potion.PotionEffect(p, e[0], e[1]);
    }
    // ---- a mod mob's own effects (the game keeps a player's and a vanilla mob's). shortcut: no swirls around the mob
    private final java.util.Map<legacybridge.v1122.net.minecraft.potion.Potion, legacybridge.v1122.net.minecraft.potion.PotionEffect> legacyBridgeEffects = new java.util.LinkedHashMap<>();
    /** updatePotionEffects: each works when it is ready, and wears off */
    private void legacyBridgeTickEffects() {
        for (var e : java.util.List.copyOf(legacyBridgeEffects.values())) {
            if (legacyBridgeEffects.get(e.func_188419_a()) != e) continue; // gone by another's doing
            if (e.func_76459_b() > 0 && e.func_188419_a().func_76397_a(e.func_76459_b(), e.func_76458_c())) e.func_188419_a().func_76394_a(this, e.func_76458_c());
            if (!e.legacyBridgeAge() && legacyBridgeEffects.get(e.func_188419_a()) == e) func_184589_d(e.func_188419_a());
        }
    }
    private void legacyBridgeEffectAttributes(legacybridge.v1122.net.minecraft.potion.PotionEffect e, boolean on) {
        e.func_188419_a().field_111188_I.forEach((attribute, m) -> {
            var a = func_110148_a(attribute);
            a.func_111124_b(m);
            if (on) a.func_111121_a(new legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier(m.func_111167_a(), m.func_111166_b(), m.func_111164_d() * (e.func_76458_c() + 1), m.func_111169_c()));
        });
        if (func_110143_aJ() > func_110138_aP()) func_70606_j(func_110138_aP());
    }
    private int legacyBridgeEffect(String id) { // its level from 1, 0 without it
        for (var e : legacyBridgeEffects.values()) if (e.func_188419_a().getRegistryName() != null && e.func_188419_a().getRegistryName().toString().equals("minecraft:" + id)) return e.func_76458_c() + 1;
        return 0;
    }
    /** addPotionEffect: the game applies its effect of that name; a mod mob keeps its own */
    public void func_70690_d(legacybridge.v1122.net.minecraft.potion.PotionEffect e) {
        if (e == null || e.func_188419_a() == null) return;
        if (!legacyBridgeVanilla) {
            if (field_70170_p == null || field_70170_p.field_72995_K || !func_70687_e(e)) return;
            var has = legacyBridgeEffects.get(e.func_188419_a());
            if (has == null) legacyBridgeEffects.put(e.func_188419_a(), has = new legacybridge.v1122.net.minecraft.potion.PotionEffect(e)); else has.func_76452_a(e);
            legacyBridgeEffectAttributes(has, true);
            return;
        }
        if (e.func_188419_a().getRegistryName() == null) return;
        legacybridge.facade.backend.Backend.Holder.get().addEffect(this, e.func_188419_a().getRegistryName().toString(), e.func_76459_b(), e.func_76458_c(), e.func_82720_e(), e.func_188418_e());
    }
    /** isEntityUndead */
    public boolean func_70662_br() { return func_70668_bt() == legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute.UNDEAD; }
    /** removePotionEffect */
    public void func_184589_d(legacybridge.v1122.net.minecraft.potion.Potion p) {
        if (!legacyBridgeVanilla) { var gone = legacyBridgeEffects.remove(p); if (gone != null) legacyBridgeEffectAttributes(gone, false); return; }
        if (p != null && p.getRegistryName() != null) legacybridge.facade.backend.Backend.Holder.get().removeEffect(this, p.getRegistryName().toString());
    }
    /** getHealth */
    public float func_110143_aJ() {
        Float real = legacyBridgeVanilla ? legacybridge.facade.backend.Backend.Holder.get().health(this) : null;
        return real == null ? legacyBridgeHealth : real;
    }
    /** attackEntityFrom, as 1.12.2: half a second of invulnerability after a hit, then only bigger hits count.
     * shortcut: no shield or combat tracker */
    public boolean func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource source, float amount) {
        if (legacyBridgeVanilla) return legacybridge.facade.backend.Backend.Holder.get().hurt(this, source, amount);
        if (func_180431_b(source) || field_70170_p.field_72995_K || func_110143_aJ() <= 0.0F) return false;
        if (source.func_76347_k() && legacyBridgeEffect("fire_resistance") > 0) return false;
        field_70708_bq = 0; // entityAge: a mob being fought doesn't despawn
        if (legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingAttackEvent(this, source, amount))) return false;
        if (source.func_76346_g() instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { field_70717_bb = p; field_70718_bc = 100; } // a player's hit: loot is "killed by player"
        if (source.func_76346_g() instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase attacker) func_70604_c(attacker);
        if ((float) field_70172_ad > (float) field_70771_an / 2.0F) {
            if (amount <= field_110153_bc) return false;
            func_70665_d(source, amount - field_110153_bc);
            field_110153_bc = amount;
        } else {
            field_110153_bc = amount;
            field_70172_ad = field_70771_an;
            func_70665_d(source, amount);
            field_70738_aO = field_70737_aN = 10;
            field_70170_p.func_72960_a(this, (byte) 2);
            if (func_110143_aJ() > 0.0F) legacyBridgeCry(func_184601_bQ(source));
            var from = source.func_76346_g();
            if (from != null) { // pushed away from who hit it
                double dx = from.field_70165_t - field_70165_t, dz = from.field_70161_v - field_70161_v;
                while (dx * dx + dz * dz < 1.0E-4) { dx = (Math.random() - Math.random()) * 0.01; dz = (Math.random() - Math.random()) * 0.01; }
                func_70653_a(from, 0.4F, dx, dz);
            }
        }
        if (func_110143_aJ() <= 0.0F) {
            if (!field_70729_aU) legacyBridgeCry(func_184615_bR()); // 1.12.2: the killing hit plays the death sound instead
            func_70645_a(source);
        }
        return true;
    }
    /** A hurt or death sound, at this mob's loudness and pitch (a mod that names none stays quiet, as in 1.12.2). */
    private void legacyBridgeCry(legacybridge.v1122.net.minecraft.util.SoundEvent sound) {
        if (sound != null) func_184185_a(sound, func_70599_aP(), func_70647_i());
    }
    /** damageEntity: less what the armour takes, then absorption. shortcut: no protection enchantments or LivingDamageEvent (no mod in the set listens) */
    protected void func_70665_d(legacybridge.v1122.net.minecraft.util.DamageSource source, float amount) {
        if (func_180431_b(source)) return;
        var hurt = new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingHurtEvent(this, source, amount);
        if (legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(hurt) || hurt.getAmount() <= 0) return;
        amount = hurt.getAmount();
        if (!source.func_76363_c()) { // CombatRules.getDamageAfterAbsorb
            float armor = func_70658_aO(), toughness = (float) func_110148_a(SharedMonsterAttributes.field_189429_h).func_111126_e();
            amount *= 1.0F - Math.max(armor * 0.2F, Math.min(20.0F, armor - amount / (2.0F + toughness / 4.0F))) / 25.0F;
        }
        if (source != legacybridge.v1122.net.minecraft.util.DamageSource.field_76380_i) amount *= Math.max(0, 25 - 5 * legacyBridgeEffect("resistance")) / 25.0F;
        float absorbed = Math.min(amount, func_110139_bj());
        if (absorbed > 0) func_110149_m(func_110139_bj() - absorbed);
        func_70606_j(func_110143_aJ() - (amount - absorbed));
    }
    /** onDeath: drops (dropLoot) once; the experience falls when it is gone (onDeathUpdate). shortcut: no death message */
    public void func_70645_a(legacybridge.v1122.net.minecraft.util.DamageSource source) {
        if (field_70729_aU) return;
        boolean server = field_70170_p != null && !field_70170_p.field_72995_K;
        if (server && legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingDeathEvent(this, source))) return;
        field_70729_aU = true;
        if (server && source.func_76346_g() instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP killer)
            legacybridge.v1122.net.minecraft.advancements.CriteriaTriggers.legacyBridgeKilled(killer, this);
        if (server) {
            // Forge: what dies collects its drops, handlers change the list, then they fall
            capturedDrops = new java.util.ArrayList();
            captureDrops = true;
            int looting = legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgeLooting(this, source);
            try { if (legacyBridgeLoots()) func_184610_a(field_70718_bc > 0, looting, source); } finally { captureDrops = false; }
            if (!legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingDropsEvent(this, source, capturedDrops, looting, field_70718_bc > 0)))
                for (Object drop : capturedDrops) field_70170_p.func_72838_d((legacybridge.v1122.net.minecraft.entity.Entity) drop);
            field_70170_p.func_72960_a(this, (byte) 3);
        }
    }
    /** handleStatusUpdate: 2 (33 thorns, 36 drowning, 37 fire) = hurt, 3 = died. shortcut: no shield (29, 30); the server plays the sounds */
    @Override public void func_70103_a(byte state) {
        switch (state) {
            case 2, 33, 36, 37 -> { field_70721_aZ = 1.5F; field_70172_ad = field_70771_an; field_70738_aO = field_70737_aN = 10; }
            case 3 -> { func_70606_j(0.0F); func_70645_a(legacybridge.v1122.net.minecraft.util.DamageSource.field_76377_j); }
            default -> super.func_70103_a(state);
        }
    }
    /** dropLoot */
    protected void func_184610_a(boolean byPlayer, int looting, legacybridge.v1122.net.minecraft.util.DamageSource source) { func_70628_a(byPlayer, looting); }
    /** dropFewItems */
    protected void func_70628_a(boolean byPlayer, int looting) {}
    /** getLootTable */
    protected legacybridge.v1122.net.minecraft.util.ResourceLocation func_184647_J() { return null; }
    /** getDropItem */
    protected legacybridge.v1122.net.minecraft.item.Item func_146068_u() { return null; }
    /** isEntityAlive */
    public boolean func_70089_S() { return !field_70128_L && func_110143_aJ() > 0.0F; }
    /** getCreatureAttribute */
    public legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute func_70668_bt() { return legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute.UNDEFINED; }
    /** Held stacks. shortcut: kept here, not in the inventory's current slot; Tier 3 sets them around each use. */
    public legacybridge.v1122.net.minecraft.item.ItemStack legacyBridgeMainHand = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a, legacyBridgeOffHand = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
    /** getHeldItemMainhand */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_184614_ca() { return func_184586_b(legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND); } // a player's: its selected slot
    /** getHeldItemOffhand */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_184592_cb() { return legacyBridgeOffHand; }
    /** getHeldItem */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_184586_b(legacybridge.v1122.net.minecraft.util.EnumHand hand) { return hand == legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND ? legacyBridgeOffHand : legacyBridgeMainHand; }
    /** setHeldItem */
    public void func_184611_a(legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.item.ItemStack s) { if (s == null) s = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; if (hand == legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND) legacyBridgeOffHand = s; else legacyBridgeMainHand = s; }
    /** armour worn by a non-player (hands live in legacyBridgeMainHand/OffHand) */
    private final legacybridge.v1122.net.minecraft.item.ItemStack[] legacyBridgeArmor = {legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a};
    /** getItemStackFromSlot */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_184582_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot) {
        if (slot == legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.MAINHAND) return legacyBridgeMainHand;
        if (slot == legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.OFFHAND) return legacyBridgeOffHand;
        return legacyBridgeArmor[slot.func_188454_b()];
    }
    /** setItemStackToSlot */
    public void func_184201_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot, legacybridge.v1122.net.minecraft.item.ItemStack s) {
        if (s == null) s = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        if (slot == legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.MAINHAND) legacyBridgeMainHand = s;
        else if (slot == legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.OFFHAND) legacyBridgeOffHand = s;
        else legacyBridgeArmor[slot.func_188454_b()] = s;
    }
    /** The hand in use (1.12.2 activeHand) and its stack; set by setActiveHand */
    public legacybridge.v1122.net.minecraft.util.EnumHand legacyBridgeActiveHand;
    /** setActiveHand: start using the item in that hand (eating, drawing a bow) */
    public void func_184598_c(legacybridge.v1122.net.minecraft.util.EnumHand hand) {
        legacyBridgeActiveHand = hand;
        legacyBridgeUseSince = field_70173_aa;
        if (this instanceof legacybridge.facade.world.BridgedPlayer bp) legacybridge.facade.backend.Backend.Holder.get().startUsing(bp.legacyBridgeId(), hand == legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND);
    }
    /** getActiveItemStack */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_184607_cu() { return legacyBridgeActiveHand == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : func_184586_b(legacyBridgeActiveHand); }
    protected EntityLivingBase() {}
    public EntityLivingBase(legacybridge.v1122.net.minecraft.world.World world) {
        super(world);
        field_70138_W = 0.6F; // stepHeight
        func_110147_ax(); // applyEntityAttributes
        func_70606_j(func_110138_aP()); // 1.12.2: full health
        field_70761_aq = field_70759_as = field_70177_z;
    }

    private float legacyBridgeHealth = 20.0F;
    public float field_70761_aq, field_70760_ar;   // renderYawOffset, prev
    public float field_70759_as, field_70758_at;   // rotationYawHead, prev
    public float field_184619_aG;                  // limbSwing
    public float field_70721_aZ, field_184618_aE;  // limbSwingAmount, prev
    public float field_70733_aJ, field_70732_aI;   // swingProgress, prev
    public int field_70725_aQ;                     // deathTime
    public int field_70738_aO;                     // maxHurtTime
    public int field_70771_an = 20;                // maxHurtResistantTime
    protected boolean field_70729_aU;              // dead

    /** setHealth: clamped to 0..max */
    public void func_70606_j(float health) {
        if (legacyBridgeVanilla) legacybridge.facade.backend.Backend.Holder.get().setHealth(this, health);
        legacyBridgeHealth = Math.max(0.0F, Math.min(health, func_110138_aP()));
    }
    /** isChild */
    public boolean func_70631_g_() { return legacyBridgeBaby; }
    public boolean legacyBridgeBaby;
    /** getSwingProgress */
    public float func_70678_g(float partialTicks) {
        float f = field_70733_aJ - field_70732_aI;
        if (f < 0.0F) ++f;
        return field_70732_aI + f * partialTicks;
    }
    /** canBeCollidedWith: a living entity can be hit until it's removed */
    @Override public boolean func_70067_L() { return !field_70128_L; }
    /** canBePushed: the living bump into each other (a Sun Spirit's ice ball hits it, a Swet catches a player) */
    @Override public boolean func_70104_M() { return !field_70128_L && !func_70617_f_(); }

    /** onUpdate, as 1.12.2's EntityLivingBase: timers, dying, then onLivingUpdate; limb swing from the distance moved.
     * shortcut: the body and head face rotationYaw (1.12.2's updateDistance turns the body toward its motion) */
    @Override public void func_70071_h_() {
        if (!(this instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) // players: the bridge posts theirs
                && legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent(this))) return;
        super.func_70071_h_();
        if (field_70737_aN > 0) --field_70737_aN;
        if (field_70172_ad > 0) --field_70172_ad;
        if (field_70718_bc > 0 && --field_70718_bc == 0) field_70717_bb = null;
        if (legacyBridgeRevenge != null && (!legacyBridgeRevenge.func_70089_S() || field_70173_aa - legacyBridgeRevengeTimer > 100)) func_70604_c(null); // revenge is forgotten after 5 seconds (ends a panic)
        if (func_110143_aJ() <= 0.0F) func_70609_aI();
        field_70732_aI = field_70733_aJ;
        field_70760_ar = field_70761_aq;
        field_70758_at = field_70759_as;
        func_70636_d();
        field_70761_aq = field_70759_as = field_70177_z;
        field_184618_aE = field_70721_aZ;
        double dx = field_70165_t - field_70169_q, dz = field_70161_v - field_70166_s;
        float f = Math.min(1.0F, (float) Math.sqrt(dx * dx + dz * dz) * 4.0F);
        field_70721_aZ += (f - field_70721_aZ) * 0.4F;
        field_184619_aG += field_70721_aZ;
    }
    /** onLivingUpdate: nothing in the base (no movement physics, AI or item pickup yet) */
    public void func_70636_d() {}
    /** onDeathUpdate: removed 20 ticks after dying, in a puff of smoke, leaving experience if a player had hit it */
    protected void func_70609_aI() {
        if (++field_70725_aQ != 20) return;
        if (!field_70170_p.field_72995_K) {
            if (field_70718_bc > 0 && legacyBridgeLoots()) {
                var event = new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingExperienceDropEvent(this, field_70717_bb, func_70693_a(field_70717_bb));
                if (!legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event) && event.getDroppedExperience() > 0)
                    field_70170_p.func_72838_d(new legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb(field_70170_p, field_70165_t, field_70163_u, field_70161_v, event.getDroppedExperience()));
            }
            field_70170_p.func_72960_a(this, (byte) 20); // the client's copy may be gone before its own twentieth tick
        }
        func_70106_y();
    }
    private boolean legacyBridgeLoots() { return func_146066_aG() && field_70170_p.func_82736_K().func_82766_b("doMobLoot"); }
    /** getExperiencePoints */
    protected int func_70693_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { return 0; }
    /** onEntityUpdate: it suffocates in walls and drowns. shortcut: no world border damage */
    @Override public void func_70030_z() {
        super.func_70030_z();
        if (legacyBridgeVanilla || field_70170_p == null || field_70170_p.field_72995_K || !func_70089_S()) return;
        if (func_70094_T()) func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.field_76368_d, 1.0F);
        if (!func_70055_a(legacybridge.v1122.net.minecraft.block.material.Material.field_151586_h)) func_70050_g(300);
        else if (!func_70648_aU() && legacyBridgeEffect("water_breathing") == 0) {
            func_70050_g(func_70682_h(func_70086_ai()));
            if (func_70086_ai() == -20) { func_70050_g(0); func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.field_76369_e, 2.0F); }
        }
        legacyBridgeTickEffects();
    }
    /** fall: half a heart for every block past three */
    @Override public void func_180430_e(float distance, float multiplier) {
        if (field_70170_p == null || field_70170_p.field_72995_K) return;
        var event = new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingFallEvent(this, distance, multiplier);
        if (legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event)) return;
        super.func_180430_e(event.getDistance(), event.getDamageMultiplier());
        int hurt = (int) Math.ceil((event.getDistance() - 3.0F - legacyBridgeEffect("jump_boost")) * event.getDamageMultiplier());
        if (hurt <= 0) return;
        func_184185_a(func_184588_d(hurt), 1.0F, 1.0F);
        func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.field_76379_h, hurt);
    }
    private int legacyBridgeJumpTicks;
    /** The jumping part of onLivingUpdate: up in water and lava, a jump from the ground every ten ticks at most */
    protected void legacyBridgeJumping() {
        if (legacyBridgeJumpTicks > 0) legacyBridgeJumpTicks--;
        if (!field_70703_bu) { legacyBridgeJumpTicks = 0; return; }
        if (func_70090_H()) func_70629_bd();
        else if (func_180799_ab()) func_180466_bG();
        else if (field_70122_E && legacyBridgeJumpTicks == 0) { func_70664_aZ(); legacyBridgeJumpTicks = 10; }
    }
    /** handleJumpWater */
    protected void func_70629_bd() { field_70181_x += 0.03999999910593033D; }
    /** handleJumpLava */
    protected void func_180466_bG() { field_70181_x += 0.03999999910593033D; }
    /** getWaterSlowDown */
    protected float func_189749_co() { return 0.8F; }
    // ---- added by tools/stubgen --merge
    /** getRNG */
    public java.util.Random func_70681_au() { return field_70146_Z; }
    /** swingArm. shortcut: no animation (no swing packet) */
    public void func_184609_a(legacybridge.v1122.net.minecraft.util.EnumHand hand) {
        if (field_82175_bq && field_110158_av < 3 && field_110158_av >= 0) return; // half way through the last one
        field_110158_av = -1;
        field_82175_bq = true;
        legacyBridgeSwings++;
    }
    /** Arm swings begun: the bridge tells clients when it changes. */
    public int legacyBridgeSwings;
    /** isServerWorld */
    public boolean func_70613_aW() { return !field_70170_p.field_72995_K; }
    /** getActiveHand: never null in 1.12.2 (the main hand unless the off hand is in use); BuildCraft's filler hands its fake player blocks this way */
    public legacybridge.v1122.net.minecraft.util.EnumHand func_184600_cs() {
        return legacyBridgeActiveHand == null ? legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND : legacyBridgeActiveHand;
    }
    /** isHandActive */
    public boolean func_184587_cr() { return legacyBridgeActiveHand != null; }
    /** resetActiveHand */
    public void func_184602_cy() { legacyBridgeActiveHand = null; }
    // ---- added by tools/stubgen --merge
    public boolean field_82175_bq;
    public int field_110158_av;
    public int field_70737_aN;
    public float field_110153_bc;
    /** getLastAttackedEntity */
    public legacybridge.v1122.net.minecraft.entity.EntityLivingBase func_110144_aD() { return legacyBridgeLastAttacked; }
    /** setLastAttackedEntity */
    public void func_130011_c(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        legacyBridgeLastAttacked = p0 instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l ? l : null;
        legacyBridgeLastAttackedTime = field_70173_aa;
    }
    /** heal */
    public void func_70691_i(float amount) { if (func_110143_aJ() > 0.0F) func_70606_j(func_110143_aJ() + amount); }
    /** renderBrokenItemStack: the snap, and five bits of the item flying */
    public void func_70669_a(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        if (p0.func_190926_b() || field_70170_p == null) return;
        func_184185_a(legacybridge.v1122.net.minecraft.init.SoundEvents.field_187635_cQ, 0.8F, 0.8F + field_70170_p.field_73012_v.nextFloat() * 0.4F);
        var look = func_70040_Z();
        for (int i = 0; i < 5; i++) field_70170_p.func_175688_a(legacybridge.v1122.net.minecraft.util.EnumParticleTypes.ITEM_CRACK,
                field_70165_t + look.field_72450_a * 0.6 + (field_70146_Z.nextFloat() - 0.5) * 0.3, field_70163_u + func_70047_e() - 0.3, field_70161_v + look.field_72449_c * 0.6 + (field_70146_Z.nextFloat() - 0.5) * 0.3,
                (field_70146_Z.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, (field_70146_Z.nextFloat() - 0.5) * 0.1, new int[] {legacybridge.v1122.net.minecraft.item.Item.func_150891_b(p0.func_77973_b()), p0.func_77960_j()});
    }
    /** knockBack: pushed away along (p2, p3), as 1.12.2 */
    public void func_70653_a(legacybridge.v1122.net.minecraft.entity.Entity p0, float p1, double p2, double p3) {
        if (field_70146_Z.nextDouble() < func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111266_c).func_111126_e()) return;
        field_70160_al = true;
        double f = Math.sqrt(p2 * p2 + p3 * p3);
        if (f == 0) return;
        field_70159_w = field_70159_w / 2 - p2 / f * p1;
        field_70179_y = field_70179_y / 2 - p3 / f * p1;
        if (field_70122_E) field_70181_x = Math.min(field_70181_x / 2 + p1, 0.4000000059604645D);
    }
    /** isOnLadder. shortcut: vanilla's climbable blocks by name (their legacy stand-ins are plain Blocks) */
    public boolean func_70617_f_() {
        if (field_70170_p == null) return false;
        var pos = func_180425_c();
        var state = field_70170_p.func_180495_p(pos);
        var id = state.func_177230_c().getRegistryName();
        return id != null && (id.toString().equals("minecraft:ladder") || id.toString().equals("minecraft:vine")) || state.func_177230_c().isLadder(state, field_70170_p, pos, this);
    }
    /** getTotalArmorValue: the armour attribute plus what the worn pieces give. shortcut: ItemArmor's own points only, no attribute modifiers from other items */
    public int func_70658_aO() {
        int worn = 0;
        for (var slot : legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values())
            if (func_184582_a(slot).func_77973_b() instanceof legacybridge.v1122.net.minecraft.item.ItemArmor a && a.field_77881_a == slot) worn += a.field_77879_b;
        return (int) Math.floor(func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_188791_g).func_111126_e()) + worn;
    }
    /** getMaxHealth */
    public float func_110138_aP() { return (float) func_110148_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111267_a).func_111126_e(); }
    public int func_85035_bI() {
        legacybridge.facade.Stub.hit("EntityLivingBase.func_85035_bI()I");
        return 0;
    }
    public void func_85034_r(int p0) {
        legacybridge.facade.Stub.hit("EntityLivingBase.func_85034_r(I)V");
    }
    private final java.util.Map<String, legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttributeInstance> legacyBridgeAttributes = new java.util.HashMap<>();
    /** getEntityAttribute. shortcut: every attribute exists, made on first use at its default (1.12.2 registered them in applyEntityAttributes) */
    public legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttributeInstance func_110148_a(legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttribute attribute) {
        var a = legacyBridgeAttributes.computeIfAbsent(attribute.func_111108_a(), k -> {
            boolean own = legacyBridgeOwnAttribute(k);
            var made = new legacybridge.v1122.net.minecraft.entity.ai.attributes.ModifiableAttributeInstance(null, attribute).legacyBridgeReal(legacyBridgeVanilla && !own ? this : null);
            if (own) made.legacyBridgeOnChange(this::legacyBridgeKeepAttributes);
            var saved = legacyBridgeSavedAttributes.remove(k);
            return saved == null ? made : made.legacyBridgeLoad(saved);
        });
        Double real = legacyBridgeVanilla ? legacybridge.facade.backend.Backend.Holder.get().attribute(this, attribute.func_111108_a()) : null; // Tinkers' weapons hit with the player's attack damage
        if (real != null) a.func_111128_a(real);
        return a;
    }
    /** One the game has no counterpart of (Thaumcraft's champion mark) */
    private static boolean legacyBridgeOwnAttribute(String name) { return !name.startsWith("generic.") && !name.startsWith("zombie.") && !name.startsWith("horse."); }
    /** The mods' own attributes go with the real creature: saved there, and sent to its clients. */
    public void legacyBridgeKeepAttributes() {
        if (field_70170_p == null || field_70170_p.field_72995_K) return;
        var list = new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
        legacyBridgeAttributes.forEach((k, a) -> {
            var m = (legacybridge.v1122.net.minecraft.entity.ai.attributes.ModifiableAttributeInstance) a;
            if (legacyBridgeOwnAttribute(k) && m.legacyBridgeSet()) list.func_74742_a(m.legacyBridgeSave());
        });
        if (list.func_82582_d()) return;
        var tag = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        tag.func_74782_a("Attributes", list);
        legacybridge.facade.backend.Backend.Holder.get().keepAttributes(this, tag);
    }
    public void legacyBridgeLoadAttributes(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        var list = tag.func_150295_c("Attributes", 10);
        for (int i = 0; i < list.func_74745_c(); i++) {
            var saved = list.func_150305_b(i);
            var a = legacyBridgeAttributes.get(saved.func_74779_i("Name"));
            if (a == null) legacyBridgeSavedAttributes.put(saved.func_74779_i("Name"), saved);
            else ((legacybridge.v1122.net.minecraft.entity.ai.attributes.ModifiableAttributeInstance) a).legacyBridgeReload(saved);
        }
    }
    /** Saved attributes this entity hasn't made yet, by name: a mod's own appear on first use */
    private final java.util.Map<String, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound> legacyBridgeSavedAttributes = new java.util.HashMap<>();
    /** writeEntityToNBT: health, hurt and death times, absorption, attributes with their saved modifiers, effects (by name: there are no numeric ids here) */
    @Override public void func_70014_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        super.func_70014_b(nbt);
        nbt.func_74776_a("Health", func_110143_aJ());
        nbt.func_74777_a("HurtTime", (short) field_70737_aN);
        nbt.func_74777_a("DeathTime", (short) field_70725_aQ);
        nbt.func_74776_a("AbsorptionAmount", func_110139_bj());
        if (legacyBridgeVanilla) return; // the game saves the real one's own
        var list = new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
        legacyBridgeAttributes.values().forEach(a -> list.func_74742_a(((legacybridge.v1122.net.minecraft.entity.ai.attributes.ModifiableAttributeInstance) a).legacyBridgeSave()));
        legacyBridgeSavedAttributes.values().forEach(list::func_74742_a);
        nbt.func_74782_a("Attributes", list);
        if (legacyBridgeEffects.isEmpty()) return;
        var effects = new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
        for (var e : legacyBridgeEffects.values()) if (e.func_188419_a().getRegistryName() != null) {
            var j = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
            j.func_74778_a("Id", e.func_188419_a().getRegistryName().toString());
            j.func_74768_a("Duration", e.func_76459_b());
            j.func_74768_a("Amplifier", e.func_76458_c());
            effects.func_74742_a(j);
        }
        nbt.func_74782_a("ActiveEffects", effects);
    }
    /** readEntityFromNBT: attributes before health, which the maximum limits */
    @Override public void func_70037_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        super.func_70037_a(nbt);
        func_110149_m(nbt.func_74760_g("AbsorptionAmount"));
        if (!legacyBridgeVanilla) {
            var list = nbt.func_150295_c("Attributes", 10);
            for (int i = 0; i < list.func_74745_c(); i++) {
                var saved = list.func_150305_b(i);
                var a = legacyBridgeAttributes.get(saved.func_74779_i("Name"));
                if (a == null) legacyBridgeSavedAttributes.put(saved.func_74779_i("Name"), saved);
                else ((legacybridge.v1122.net.minecraft.entity.ai.attributes.ModifiableAttributeInstance) a).legacyBridgeLoad(saved);
            }
        }
        var effects = nbt.func_150295_c("ActiveEffects", 10);
        for (int i = 0; i < effects.func_74745_c(); i++) { // their attribute modifiers were saved with the attributes
            var j = effects.func_150305_b(i);
            var potion = (legacybridge.v1122.net.minecraft.potion.Potion) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.POTIONS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation(j.func_74779_i("Id")));
            if (potion == null) potion = (legacybridge.v1122.net.minecraft.potion.Potion) legacybridge.v1122.net.minecraft.potion.Potion.field_188414_b.func_82594_a(new legacybridge.v1122.net.minecraft.util.ResourceLocation(j.func_74779_i("Id")));
            if (potion != null) legacyBridgeEffects.put(potion, new legacybridge.v1122.net.minecraft.potion.PotionEffect(potion, j.func_74762_e("Duration"), j.func_74762_e("Amplifier")));
        }
        if (nbt.func_150297_b("Health", 99)) func_70606_j(nbt.func_74760_g("Health"));
        field_70737_aN = nbt.func_74765_d("HurtTime");
        field_70725_aQ = nbt.func_74765_d("DeathTime");
    }
    /** applyEntityAttributes: the base sets nothing (every attribute exists at its default); mods register and set theirs in their override */
    protected void func_110147_ax() {}
    /** getAttributeMap: registering an attribute makes it, as getEntityAttribute does */
    public legacybridge.v1122.net.minecraft.entity.ai.attributes.AbstractAttributeMap func_110140_aT() {
        var self = this;
        return new legacybridge.v1122.net.minecraft.entity.ai.attributes.AbstractAttributeMap() {
            @Override public legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttributeInstance func_111150_b(legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttribute a) { return self.func_110148_a(a); }
        };
    }
    /** setSprinting */
    public void func_70031_b(boolean p0) { legacyBridgeSprinting = p0; }
    /** getAIMoveSpeed */
    public float func_70689_ay() { return field_70746_aG; }
    /** onItemPickup: everyone sees it fly to its taker */
    public void func_71001_a(legacybridge.v1122.net.minecraft.entity.Entity item, int count) { legacybridge.facade.backend.Backend.Holder.get().pickedUp(this, item, count); }
    /** getItemInUseCount: ticks left (a player's are the real one's) */
    public int func_184605_cv() {
        if (!func_184587_cr()) return 0;
        return this instanceof legacybridge.facade.world.BridgedPlayer ? legacybridge.facade.backend.Backend.Holder.get().useTicksLeft(this) : Math.max(0, func_184607_cu().func_77988_m() - (field_70173_aa - legacyBridgeUseSince));
    }
    private int legacyBridgeUseSince;
    /** isActiveItemStackBlocking. shortcut: no five-tick raise delay */
    public boolean func_184585_cz() {
        return func_184587_cr() && !func_184607_cu().func_190926_b()
                && func_184607_cu().func_77975_n() == legacybridge.v1122.net.minecraft.item.EnumAction.BLOCK;
    }
    // shortcut: always false until elytra flight is bridged from the modern entity
    public boolean func_184613_cA() { return false; }
    // ---- added by tools/stubgen --merge
    public float field_191988_bg;       // moveForward
    public float field_70701_bs;        // moveVertical
    public boolean field_70703_bu;      // isJumping
    /** setJumping */
    public void func_70637_d(boolean jumping) { field_70703_bu = jumping; }
    public float field_70746_aG;        // aiMoveSpeed
    // ---- added by tools/stubgen --merge
    public float field_70702_br;
    public boolean func_184595_k(double p0, double p1, double p2) {
        legacybridge.facade.Stub.hit("EntityLivingBase.func_184595_k(DDD)Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    public int field_70720_be;
    public float field_70747_aH = 0.02F; // jumpMovementFactor: steering in the air
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer field_70717_bb;
    public int field_70718_bc;
    public int field_70773_bE;
    public void func_174812_G() {
        legacybridge.facade.Stub.hit("EntityLivingBase.func_174812_G()V");
    }
    /** canBreatheUnderwater */
    public boolean func_70648_aU() { return false; }
    /** decreaseAirSupply. shortcut: no Respiration */
    protected int func_70682_h(int p0) { return p0 - 1; }
    /** isPlayer */
    protected boolean func_70684_aJ() { return false; }
    /** getRevengeTarget */
    public legacybridge.v1122.net.minecraft.entity.EntityLivingBase func_70643_av() { return legacyBridgeRevenge; }
    /** getRevengeTimer */
    public int func_142015_aE() { return legacyBridgeRevengeTimer; }
    /** setRevengeTarget */
    public void func_70604_c(legacybridge.v1122.net.minecraft.entity.EntityLivingBase t) { legacyBridgeRevenge = t; legacyBridgeRevengeTimer = t == null ? 0 : field_70173_aa; }
    private legacybridge.v1122.net.minecraft.entity.EntityLivingBase legacyBridgeRevenge;
    private int legacyBridgeRevengeTimer;
    /** getLastAttackedEntityTime */
    public int func_142013_aG() { return legacyBridgeLastAttackedTime; }
    public void func_70674_bp() {
        if (legacyBridgeVanilla) legacybridge.facade.backend.Backend.Holder.get().clearEffects(this); // clearActivePotions
        else for (var p : java.util.List.copyOf(legacyBridgeEffects.keySet())) func_184589_d(p);
    }
    /** isPotionApplicable: undead take no regeneration or poison */
    public boolean func_70687_e(legacybridge.v1122.net.minecraft.potion.PotionEffect p0) {
        var id = p0.func_188419_a() == null ? null : p0.func_188419_a().getRegistryName();
        return !(func_70662_br() && id != null && (id.toString().equals("minecraft:regeneration") || id.toString().equals("minecraft:poison")));
    }
    /** getHurtSound */
    protected legacybridge.v1122.net.minecraft.util.SoundEvent func_184601_bQ(legacybridge.v1122.net.minecraft.util.DamageSource p0) { return legacyBridgeSound("entity.generic.hurt"); }
    /** getDeathSound */
    protected legacybridge.v1122.net.minecraft.util.SoundEvent func_184615_bR() { return legacyBridgeSound("entity.generic.death"); }
    protected static legacybridge.v1122.net.minecraft.util.SoundEvent legacyBridgeSound(String name) {
        return new legacybridge.v1122.net.minecraft.util.SoundEvent(new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft", name));
    }
    /** getCombatTracker */
    public legacybridge.v1122.net.minecraft.util.CombatTracker func_110142_aN() {
        if (legacyBridgeCombat == null) legacyBridgeCombat = new legacybridge.v1122.net.minecraft.util.CombatTracker(this);
        return legacyBridgeCombat;
    }
    /** updateArmSwingProgress */
    protected void func_82168_bl() {
        if (field_82175_bq) {
            if (++field_110158_av >= 6) { field_110158_av = 0; field_82175_bq = false; }
        } else field_110158_av = 0;
        field_70733_aJ = field_110158_av / 6F;
    }
    /** getSoundVolume */
    protected float func_70599_aP() { return 1F; }
    /** getSoundPitch */
    protected float func_70647_i() { return (field_70146_Z.nextFloat() - field_70146_Z.nextFloat()) * 0.2F + (func_70631_g_() ? 1.5F : 1F); }
    /** attackEntityAsMob: a plain living thing only remembers whom it went for */
    public boolean func_70652_k(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        if (p0 instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l) func_130011_c(l);
        return false;
    }
    /** collideWithEntity */
    protected void func_82167_n(legacybridge.v1122.net.minecraft.entity.Entity p0) { p0.func_70108_f(this); }
    /** canEntityBeSeen: no block between this entity's eyes and the target's eyes */
    public boolean func_70685_l(legacybridge.v1122.net.minecraft.entity.Entity target) {
        if (field_70170_p == null || target == null) return true;
        return field_70170_p.func_147447_a(new legacybridge.v1122.net.minecraft.util.math.Vec3d(field_70165_t, field_70163_u + func_70047_e(), field_70161_v),
                new legacybridge.v1122.net.minecraft.util.math.Vec3d(target.field_70165_t, target.field_70163_u + target.func_70047_e(), target.field_70161_v), false, true, false) == null;
    }
    /** getAbsorptionAmount */
    public float func_110139_bj() {
        Float real = legacyBridgeVanilla ? legacybridge.facade.backend.Backend.Holder.get().absorption(this) : null;
        return real != null ? real : legacyBridgeAbsorption;
    }
    /** setAbsorptionAmount */
    public void func_110149_m(float p0) {
        legacyBridgeAbsorption = Math.max(p0, 0F);
        if (legacyBridgeVanilla) legacybridge.facade.backend.Backend.Holder.get().setAbsorption(this, legacyBridgeAbsorption);
    }
    /** getPrimaryHand */
    public legacybridge.v1122.net.minecraft.util.EnumHandSide func_184591_cq() { return legacybridge.v1122.net.minecraft.util.EnumHandSide.RIGHT; }
    /** stopActiveHand */
    public void func_184597_cx() { func_184602_cy(); }
    public int func_184599_cB() {
        legacybridge.facade.Stub.hit("EntityLivingBase.func_184599_cB()I");
        return 0;
    }
    /** canBeHitWithPotion */
    public boolean func_184603_cC() { return true; }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.network.datasync.DataParameter field_184633_f;
    public int field_184617_aD;
    public boolean func_70608_bn() {
        legacybridge.facade.Stub.hit("EntityLivingBase.func_70608_bn()Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    public int field_70708_bq;
    /** canDropLoot: young ones leave nothing */
    protected boolean func_146066_aG() { return !func_70631_g_(); }
    /** getFallSound */
    protected legacybridge.v1122.net.minecraft.util.SoundEvent func_184588_d(int p0) { return legacyBridgeSound(p0 > 4 ? "entity.generic.big_fall" : "entity.generic.small_fall"); }
    /** jump */
    protected void func_70664_aZ() {
        field_70181_x = 0.41999998688697815D + legacyBridgeEffect("jump_boost") * 0.1F;
        field_70160_al = true;
    }
    /** travel: walk, fall, swim or climb along the yaw, as 1.12.2 (ridden mounts override it to steer by the rider's keys and call this).
     * shortcut: no elytra, levitation or depth strider */
    public void func_191986_a(float strafe, float vertical, float forward) {
        double fromY = field_70163_u;
        boolean water = func_70090_H();
        if (water || func_180799_ab()) {
            func_191958_b(strafe, vertical, forward, 0.02F);
            func_70091_d(legacybridge.v1122.net.minecraft.entity.MoverType.SELF, field_70159_w, field_70181_x, field_70179_y);
            double slow = water ? func_189749_co() : 0.5;
            field_70159_w *= slow; field_70181_x *= water ? 0.8 : 0.5; field_70179_y *= slow;
            if (!func_189652_ae()) field_70181_x -= 0.02;
            if (field_70123_F && func_70038_c(field_70159_w, field_70181_x + 0.6 - field_70163_u + fromY, field_70179_y)) field_70181_x = 0.3; // out onto the bank
            return;
        }
        float friction = legacyBridgeFriction();
        func_191958_b(strafe, vertical, forward, field_70122_E ? func_70689_ay() * 0.16277136F / (friction * friction * friction) : field_70747_aH);
        if (func_70617_f_()) {
            field_70159_w = Math.max(-0.15, Math.min(0.15, field_70159_w));
            field_70179_y = Math.max(-0.15, Math.min(0.15, field_70179_y));
            field_70143_R = 0F;
            if (field_70181_x < -0.15) field_70181_x = -0.15;
        }
        func_70091_d(legacybridge.v1122.net.minecraft.entity.MoverType.SELF, field_70159_w, field_70181_x, field_70179_y);
        if (field_70123_F && func_70617_f_()) field_70181_x = 0.2;
        if (!func_189652_ae()) field_70181_x -= 0.08;
        field_70181_x *= 0.98;
        friction = legacyBridgeFriction();
        field_70159_w *= friction; field_70179_y *= friction;
    }
    /** What is left of its speed after a tick: 0.91 in the air, less on the ground by the block's slipperiness */
    protected float legacyBridgeFriction() {
        return field_70122_E ? field_70170_p.func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos((int) Math.floor(field_70165_t), (int) Math.floor(func_174813_aQ().field_72338_b) - 1, (int) Math.floor(field_70161_v))).func_177230_c().field_149765_K * 0.91F : 0.91F;
    }
    /** collideWithNearbyEntities: everything pushable it overlaps is told (the Slider crushes this way) */
    protected void func_85033_bc() {
        var box = func_174813_aQ();
        if (box == null) return;
        var near = field_70170_p.func_72839_b(this, box.func_72321_a(0.2D, 0.0D, 0.2D));
        if (near != null) for (Object o : near) if (o instanceof legacybridge.v1122.net.minecraft.entity.Entity e && e.func_70104_M()) func_82167_n(e);
    }
    public void func_70098_U() {
        legacybridge.facade.Stub.hit("EntityLivingBase.func_70098_U()V");
    }
    public void curePotionEffects(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        // shortcut: milk clears everything, also a mod effect 1.12.2 milk left alone
        if (p0.func_77973_b() == legacybridge.v1122.net.minecraft.init.Items.field_151117_aB) { legacybridge.facade.backend.Backend.Holder.get().clearEffects(this); return; }
        for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.POTIONS.getValuesCollection()) { // a mod effect names what cures it (The Aether: the remedy bucket)
            var potion = (legacybridge.v1122.net.minecraft.potion.Potion) o;
            if (func_70644_a(potion)) for (Object c : potion.getCurativeItems())
                if (((legacybridge.v1122.net.minecraft.item.ItemStack) c).func_77969_a(p0)) { func_184589_d(potion); break; }
        }
    }
    public boolean shouldRiderFaceForward(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0) {
        legacybridge.facade.Stub.hit("EntityLivingBase.shouldRiderFaceForward(Lnet/minecraft/entity/player/EntityPlayer;)Z");
        return false;
    }
    /** getItemInUseMaxCount: ticks in use so far */
    public int func_184612_cw() { return func_184587_cr() ? func_184607_cu().func_77988_m() - func_184605_cv() : 0; }
    /** getHeldEquipment: main hand, off hand */
    @Override public java.lang.Iterable func_184214_aD() { return java.util.Arrays.asList(func_184614_ca(), func_184592_cb()); }
    /** getEquipmentAndArmor: hands, then feet to head */
    @Override public java.lang.Iterable func_184209_aF() {
        var out = new java.util.ArrayList<Object>();
        for (Object s : func_184214_aD()) out.add(s);
        for (var slot : legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values())
            if (slot != legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.MAINHAND && slot != legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.OFFHAND) out.add(func_184582_a(slot));
        return out;
    }
    private legacybridge.v1122.net.minecraft.entity.EntityLivingBase legacyBridgeLastAttacked;
    private int legacyBridgeLastAttackedTime;
    private legacybridge.v1122.net.minecraft.util.CombatTracker legacyBridgeCombat;
    private float legacyBridgeAbsorption;
    // ---- added by tools/stubgen --merge
    public float field_70739_aP;
    public int field_70744_aE;
    public float field_70704_bt;
    public int func_70654_ax() {
        return field_70708_bq; // getIdleTime
    }
    // ---- added by tools/stubgen --merge
    /** getArmorInventoryList: feet to head */
    public java.lang.Iterable func_184193_aE() { var all = new java.util.ArrayList<Object>(); for (Object s : func_184209_aF()) all.add(s); return all.subList(2, all.size()); }
    // ---- added by tools/stubgen --merge
    public int field_70716_bi;
}
