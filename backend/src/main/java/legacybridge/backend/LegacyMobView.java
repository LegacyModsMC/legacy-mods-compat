package legacybridge.backend;

import legacybridge.facade.world.NewerMob;
import legacybridge.v1122.net.minecraft.entity.EntityList;
import legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * A creature or projectile the game itself runs (not a player), as legacy code sees it on the server: a stand-in of the 1.12.2 class, always the
 * same one for the same creature. Damage, health, fire and effects go straight to the real one (Entity.legacyBridgeVanilla); a motion,
 * place or setDead that legacy code writes into the stand-in's fields goes over at the end of the tick, or when it is next asked for.
 * shortcut: held items, ages and targets legacy code sets on it stay here; add when a mod needs them.
 */
final class LegacyMobView {
    private static final Map<Entity, LegacyMobView> VIEWS = new IdentityHashMap<>(); // server thread; dropped when the creature leaves its level

    private final Entity modern;
    private final legacybridge.v1122.net.minecraft.entity.Entity legacy;
    private Vec3 pos, motion; // as last read
    private int cooldown;
    private float fall;
    private final Map<net.minecraft.world.entity.EquipmentSlot, net.minecraft.world.item.ItemStack> worn = new java.util.EnumMap<>(net.minecraft.world.entity.EquipmentSlot.class); // as last converted

    private LegacyMobView(Entity modern, legacybridge.v1122.net.minecraft.entity.Entity legacy) { this.modern = modern; this.legacy = legacy; }

    /** Vanilla entities renamed since 1.12.2 (modern id -> 1.12.2 id); a cat was a tamed ocelot. */
    static final Map<String, String> RENAMED = Map.of("iron_golem", "villager_golem", "snow_golem", "snowman", "zombified_piglin", "zombie_pigman",
            "evoker", "evocation_illager", "vindicator", "vindication_illager", "illusioner", "illusion_illager", "experience_orb", "xp_orb", "end_crystal", "ender_crystal", "cat", "ocelot");

    /** A bare 1.12.2 entity for a vanilla one, placed where it is; null if 1.12.2 had none such. */
    static legacybridge.v1122.net.minecraft.entity.Entity standIn(Entity m) {
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType());
        var e = !id.getNamespace().equals("minecraft") ? null : EntityList.legacyBridgeStandIn(RENAMED.getOrDefault(id.getPath(), id.getPath()), LegacyWorlds.get(m.level()));
        if (e != null) place(m, e);
        return e;
    }

    /** A left level: its views hold their legacy world, which holds the level, which holds the creatures that are the (weak) keys. */
    static void unloaded(net.minecraft.world.level.Level level) { if (level.isClientSide()) SEEN.clear(); } // all of it: also what a level already left put in late

    /** Kept while the creature lives and its level is there ({@link #unloaded}). */
    private static final Map<Entity, legacybridge.v1122.net.minecraft.entity.Entity> SEEN = new com.google.common.collect.MapMaker().weakKeys().makeMap(); // by identity: Entity.equals only compares ids, which another world reuses

    /** A client's picture of a vanilla creature, for a mod that looks around there (the Valkyrie lance picks its target on the client). Read only. */
    static legacybridge.v1122.net.minecraft.entity.Entity clientView(Entity m) {
        if (!(m instanceof LivingEntity) || m instanceof net.minecraft.world.entity.player.Player) return null;
        var e = SEEN.get(m);
        if (e != null) { place(m, e); return e; }
        e = view((LivingEntity) m);
        if (e != null) { e.legacyBridgeVanilla = true; SEEN.put(m, e); }
        return e;
    }

    /** standIn, or a plain creature for one 1.12.2 never had (a fox is still something to look at); null for an armour stand. */
    private static legacybridge.v1122.net.minecraft.entity.Entity view(LivingEntity m) {
        var e = standIn(m);
        if (e instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase || m instanceof net.minecraft.world.entity.decoration.ArmorStand) return e;
        var n = NewerMob.of(m instanceof net.minecraft.world.entity.monster.Enemy, m instanceof net.minecraft.world.entity.animal.Animal,
                m.is(EntityTypeTags.UNDEAD) ? EnumCreatureAttribute.UNDEAD : m.is(EntityTypeTags.ARTHROPOD) ? EnumCreatureAttribute.ARTHROPOD : EnumCreatureAttribute.UNDEFINED);
        n.field_70170_p = LegacyWorlds.get(m.level());
        place(m, n);
        return n;
    }

    private static void place(Entity m, legacybridge.v1122.net.minecraft.entity.Entity e) {
        e.func_145769_d(m.getId());
        e.legacyBridgeUuid = m.getUUID();
        e.field_70130_N = m.getBbWidth();
        e.field_70131_O = m.getBbHeight();
        e.legacyBridgeEyeHeight = m.getEyeHeight();
        e.func_70107_b(m.getX(), m.getY(), m.getZ());
        e.field_70169_q = e.field_70142_S = m.xo; e.field_70167_r = e.field_70137_T = m.yo; e.field_70166_s = e.field_70136_U = m.zo;
        var v = m.getDeltaMovement();
        e.field_70159_w = v.x; e.field_70181_x = v.y; e.field_70179_y = v.z;
        e.field_70177_z = m.getYRot(); e.field_70125_A = m.getXRot();
        e.field_70122_E = m.onGround();
        e.field_70143_R = (float) m.fallDistance;
        e.legacyBridgeNamed(m.hasCustomName() ? m.getCustomName().getString() : "");
        if (e instanceof legacybridge.v1122.net.minecraft.entity.monster.EntityCreeper c && m instanceof net.minecraft.world.entity.monster.Creeper mc) c.legacyBridgePowered = mc.isPowered();
    }

    /** The stand-in of a living creature on the server, up to date; null for players, clients and what isn't alive in that sense. */
    static legacybridge.v1122.net.minecraft.entity.EntityLivingBase of(Entity m) {
        if (!(m instanceof LivingEntity living) || m instanceof net.minecraft.world.entity.player.Player || !(m.level() instanceof net.minecraft.server.level.ServerLevel level)) return null;
        var v = VIEWS.get(m);
        if (v == null) {
            var e = view(living);
            if (!(e instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase)) return null; // an armour stand 1.12.2 didn't have
            e.legacyBridgeModern = m;
            e.legacyBridgeVanilla = true;
            LegacyMobEvents.load(living, (legacybridge.v1122.net.minecraft.entity.EntityLivingBase) e);
            v = new LegacyMobView(m, e);
            // one that isn't in the level (a drop event of a creature already gone) isn't kept: nothing would ever drop it
            if (level.getEntity(m.getId()) == m) VIEWS.put(m, v);
        } else v.commit();
        v.read(living);
        return (legacybridge.v1122.net.minecraft.entity.EntityLivingBase) v.legacy;
    }

    private void read() {
        if (modern instanceof LivingEntity m) { read(m); return; }
        place(modern, legacy);
        pos = modern.position();
        motion = modern.getDeltaMovement();
        var owner = ((net.minecraft.world.entity.projectile.Projectile) modern).getOwner();
        shooter = owner instanceof LivingEntity o ? owner instanceof net.minecraft.world.entity.player.Player ? LegacyBridgeEntity.legacyOf(o) : owner instanceof LegacyBridgeEntity b ? b.legacy() : of(o) : null;
        shooter(shooter instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase s ? s : null);
    }

    /** The 1.12.2 field each kind of projectile keeps its shooter in. */
    private legacybridge.v1122.net.minecraft.entity.Entity shooter(legacybridge.v1122.net.minecraft.entity.EntityLivingBase set) {
        if (legacy instanceof legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow a) { if (set != null) a.field_70250_c = set; return a.field_70250_c; }
        if (legacy instanceof legacybridge.v1122.net.minecraft.entity.projectile.EntityFireball f) { if (set != null) f.field_70235_a = set; return f.field_70235_a; }
        return legacy instanceof legacybridge.v1122.net.minecraft.entity.projectile.EntityThrowable t ? t.func_85052_h() : null;
    }

    private void read(LivingEntity m) {
        place(m, legacy);
        pos = m.position();
        motion = m.getDeltaMovement();
        legacy.field_70128_L = m.isRemoved();
        var l = (legacybridge.v1122.net.minecraft.entity.EntityLivingBase) legacy;
        l.field_70172_ad = cooldown = m.damageCooldownTime;
        fall = l.field_70143_R;
        l.field_70737_aN = m.hurtTime; // a weapon's hitEntity asks whether the hit landed (gravitite sword, candy cane)
        l.field_70725_aQ = m.deathTime;
        l.legacyBridgeBaby = m.isBaby();
        if (l instanceof legacybridge.v1122.net.minecraft.entity.EntityAgeable a && a.func_70631_g_() != m.isBaby()) a.func_70873_a(m.isBaby() ? -24000 : 0);
        for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            if (slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.ANIMAL_ARMOR || slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.SADDLE) continue;
            var s = m.getItemBySlot(slot);
            if (net.minecraft.world.item.ItemStack.matches(s, worn.getOrDefault(slot, net.minecraft.world.item.ItemStack.EMPTY))) continue; // every tick: converting is the slow part
            worn.put(slot, s.copy());
            var was = s.isEmpty() ? null : LegacyStacks.toLegacy(s);
            l.func_184201_a(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.valueOf(slot.name()), was == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : was);
        }
    }

    /** What legacy code wrote into the stand-in's fields since the last read goes to the real creature. */
    private void commit() {
        if (modern.isRemoved()) { legacy.field_70128_L = true; return; }
        if (legacy.field_70128_L) { modern.discard(); return; }
        double dx = legacy.field_70159_w - motion.x, dy = legacy.field_70181_x - motion.y, dz = legacy.field_70179_y - motion.z;
        if (dx != 0 || dy != 0 || dz != 0) {
            modern.setDeltaMovement(modern.getDeltaMovement().add(dx, dy, dz)); // the game may have pushed it too
            modern.needsSync = true;
            motion = motion.add(dx, dy, dz);
        }
        if (legacy.field_70165_t != pos.x || legacy.field_70163_u != pos.y || legacy.field_70161_v != pos.z) {
            pos = new Vec3(legacy.field_70165_t, legacy.field_70163_u, legacy.field_70161_v);
            modern.teleportTo(pos.x, pos.y, pos.z);
        }
        if (!(modern instanceof LivingEntity)) {
            var now = shooter(null);
            if (now != shooter && now != null && LegacyTeleport.modern(now) instanceof Entity by) {
                shooter = now;
                var arrow = modern instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow a ? a : null;
                var pickup = arrow == null ? null : arrow.pickup;
                ((net.minecraft.world.entity.projectile.Projectile) modern).setOwner(by);
                if (arrow != null) arrow.pickup = pickup; // 1.12.2 changed who shot it, not who may pick it up
            }
            return;
        }
        var l = (legacybridge.v1122.net.minecraft.entity.EntityLivingBase) legacy;
        if (l.field_70143_R != fall) modern.fallDistance = fall = l.field_70143_R;
        if (l.field_70172_ad != cooldown) ((LivingEntity) modern).damageCooldownTime = cooldown = l.field_70172_ad; // hurtResistantTime = 0: the next hit counts too (Tinkers)
    }

    private legacybridge.v1122.net.minecraft.entity.Entity shooter; // as last read

    /**
     * A vanilla projectile's stand-in (arrows, snowballs, fireballs: the Aether's repulsion shield turns them back); null for anything else.
     * shortcut: kinds with no 1.12.2 class in the facade (eggs, ender pearls, tridents) stay unseen.
     */
    static legacybridge.v1122.net.minecraft.entity.Entity shot(Entity m) {
        if (!(m instanceof net.minecraft.world.entity.projectile.Projectile) || !(m.level() instanceof net.minecraft.server.level.ServerLevel level) || m.isRemoved()) return null;
        var v = VIEWS.get(m);
        if (v == null) {
            var path = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath();
            var e = path.equals("splash_potion") || path.equals("lingering_potion")
                    ? EntityList.legacyBridgeStandIn("potion", LegacyWorlds.get(level)) : standIn(m);
            if (e == null) return null;
            place(m, e);
            e.legacyBridgeModern = m;
            e.legacyBridgeVanilla = true;
            v = new LegacyMobView(m, e);
            if (level.getEntity(m.getId()) == m) VIEWS.put(m, v);
        } else v.commit();
        v.read();
        return v.legacy;
    }

    /** What legacy code wrote to the projectiles, now: players tick after the levels, and an arrow must not fly on unturned. */
    static void commitShots() {
        for (var v : java.util.List.copyOf(VIEWS.values())) if (v.modern instanceof net.minecraft.world.entity.projectile.Projectile) v.commit();
    }

    /** Before the real creature is hurt through its stand-in. */
    static void commit(Entity m) { var v = VIEWS.get(m); if (v != null) v.commit(); }

    /** After it was: the stand-in keeps what the game did, without giving it back later. */
    static void refresh(Entity m) { if (VIEWS.containsKey(m)) of(m); }

    /** At the end of a level's tick: every write goes over, and the stand-ins legacy code holds on to (a mob's target) are where the creatures are. */
    static void tick(net.minecraft.server.level.ServerLevel level) {
        for (var v : java.util.List.copyOf(VIEWS.values()))
            if (v.modern.level() == level) { v.commit(); if (!v.modern.isRemoved()) v.read(); }
    }

    static void left(Entity m) {
        if (m.level().isClientSide()) return;
        var v = VIEWS.remove(m);
        if (v != null) v.legacy.field_70128_L = true;
    }
}
