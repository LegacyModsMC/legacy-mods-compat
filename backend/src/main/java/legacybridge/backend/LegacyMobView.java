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
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;

/**
 * A creature, projectile or thing (minecart, boat, painting, experience orb...) the game itself runs (not a player or dropped item), as legacy code sees it on the server: a stand-in of the 1.12.2 class, always the
 * same one for the same creature. Damage, health, fire and effects go straight to the real one (Entity.legacyBridgeVanilla); a motion,
 * place or setDead that legacy code writes into the stand-in's fields goes over at the end of the tick, or when it is next asked for.
 * AI tasks a mod adds to it run on the real one ({@link LegacyMobGoals}); an animal's age and love mode go both ways.
 * shortcut: held items and targets legacy code sets on it stay here; add when a mod needs them.
 */
final class LegacyMobView {
    private static final Map<Entity, LegacyMobView> VIEWS = new IdentityHashMap<>(); // server thread; dropped when the creature leaves its level

    private final Entity modern;
    private final legacybridge.v1122.net.minecraft.entity.Entity legacy;
    private Vec3 pos, motion; // as last read
    private int cooldown, age, love;
    private float fall;
    private final Map<EquipmentSlot, ItemStack> worn = new java.util.EnumMap<>(EquipmentSlot.class); // as last converted

    private LegacyMobView(Entity modern, legacybridge.v1122.net.minecraft.entity.Entity legacy) { this.modern = modern; this.legacy = legacy; }

    /** Vanilla entities renamed since 1.12.2 (modern id -> 1.12.2 id); a cat was a tamed ocelot. */
    static final Map<String, String> RENAMED = Map.of("iron_golem", "villager_golem", "snow_golem", "snowman", "zombified_piglin", "zombie_pigman",
            "evoker", "evocation_illager", "vindicator", "vindication_illager", "illusioner", "illusion_illager", "experience_orb", "xp_orb", "end_crystal", "ender_crystal", "cat", "ocelot");

    /** A bare 1.12.2 entity for a vanilla one, placed where it is; null if 1.12.2 had none such. */
    static legacybridge.v1122.net.minecraft.entity.Entity standIn(Entity m) {
        var id = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType());
        // one boat and cart class for all kinds. shortcut: a chest cart's contents stay unseen; add when a mod looks inside one
        var old = m instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat ? "boat" : m instanceof net.minecraft.world.entity.vehicle.minecart.AbstractMinecart ? "minecart" : RENAMED.getOrDefault(id.getPath(), id.getPath());
        var e = !id.getNamespace().equals("minecraft") ? null : EntityList.legacyBridgeStandIn(old, LegacyWorlds.get(m.level()));
        if (e != null) place(m, e);
        return e;
    }

    /** A left level: its views hold their legacy world, which holds the level, which holds the creatures that are the (weak) keys. */
    static void unloaded(net.minecraft.world.level.Level level) { if (level.isClientSide()) SEEN.clear(); } // all of it: also what a level already left put in late

    /** Kept while the creature lives and its level is there ({@link #unloaded}). */
    private static final Map<Entity, legacybridge.v1122.net.minecraft.entity.Entity> SEEN = new com.google.common.collect.MapMaker().weakKeys().makeMap(); // by identity: Entity.equals only compares ids, which another world reuses

    /** A client's picture of a vanilla creature, for a mod that looks around there (the Valkyrie lance picks its target on the client). Read only. */
    static legacybridge.v1122.net.minecraft.entity.Entity clientView(Entity m) {
        if (!(m instanceof LivingEntity) || m instanceof Player) return null;
        var e = SEEN.get(m);
        if (e != null) { place(m, e); return e; }
        e = view((LivingEntity) m);
        if (e != null) { e.legacyBridgeVanilla = true; SEEN.put(m, e); }
        return e;
    }

    /** standIn, or a plain creature for one 1.12.2 never had (a fox is still something to look at); null for an armour stand. */
    private static legacybridge.v1122.net.minecraft.entity.Entity view(LivingEntity m) {
        var e = standIn(m);
        if (e instanceof EntityLivingBase || m instanceof net.minecraft.world.entity.decoration.ArmorStand) return e;
        var n = NewerMob.of(m instanceof net.minecraft.world.entity.monster.Enemy, m instanceof Animal,
                m.is(EntityTypeTags.UNDEAD) ? EnumCreatureAttribute.UNDEAD : m.is(EntityTypeTags.ARTHROPOD) ? EnumCreatureAttribute.ARTHROPOD : EnumCreatureAttribute.UNDEFINED);
        n.field_70170_p = LegacyWorlds.get(m.level());
        place(m, n);
        return n;
    }

    /** All the game saves of it, but for what belongs to the one standing there now: who it is, where, its lead and riders. */
    static byte[] save(Entity m) {
        try {
            var out = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, m.registryAccess());
            m.saveWithoutId(out);
            var tag = out.buildResult();
            for (String k : new String[] {"UUID", "Pos", "Motion", "Rotation", "leash", "Passengers"}) tag.remove(k);
            tag.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).toString());
            var bytes = new java.io.ByteArrayOutputStream();
            net.minecraft.nbt.NbtIo.write(tag, new java.io.DataOutputStream(bytes)); // bytes: today's lists may mix types, 1.12.2's can't
            return bytes.toByteArray();
        } catch (java.io.IOException | RuntimeException e) {
            LegacyBridgeMod.LOG.error("{} can't be saved for legacy code", m, e);
            return null;
        }
    }

    /** The game's kind for a legacy entity of its own kinds, by today's name; null for a mod's. */
    static net.minecraft.world.entity.EntityType<?> kindOf(legacybridge.v1122.net.minecraft.entity.Entity e) {
        var key = EntityList.func_191301_a(e);
        if (key == null) return e instanceof legacybridge.v1122.net.minecraft.entity.item.EntityItem ? net.minecraft.world.entity.EntityTypes.ITEM : null;
        var path = RENAMED.entrySet().stream().filter(r -> r.getValue().equals(key.func_110623_a()) && !r.getKey().equals("cat")).map(Map.Entry::getKey).findFirst().orElse(key.func_110623_a());
        return BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.fromNamespaceAndPath(key.func_110624_b(), path)).orElse(null);
    }

    /** The creature {@link #save} stored, new, not yet in the level; null if the data doesn't read or its kind is gone. */
    static Entity load(byte[] data, ServerLevel level) {
        try {
            var tag = net.minecraft.nbt.NbtIo.read(new java.io.DataInputStream(new java.io.ByteArrayInputStream(data)), net.minecraft.nbt.NbtAccounter.unlimitedHeap());
            var type = BuiltInRegistries.ENTITY_TYPE.getOptional(Identifier.parse(tag.getStringOr("id", ""))).orElse(null);
            return type == null ? null : net.minecraft.world.entity.EntityType.create(type, net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), tag), level, net.minecraft.world.entity.EntitySpawnReason.LOAD).orElse(null);
        } catch (java.io.IOException | RuntimeException e) {
            LegacyBridgeMod.LOG.error("a creature legacy code kept can't be read back", e);
            return null;
        }
    }

    /** A bare stand-in for a creature 1.12.2 never had, by today's id. */
    static legacybridge.v1122.net.minecraft.entity.Entity newer(String id, legacybridge.v1122.net.minecraft.world.World world) {
        var key = Identifier.tryParse(id);
        var type = key == null ? null : BuiltInRegistries.ENTITY_TYPE.getOptional(key).orElse(null);
        var level = LegacyWorlds.modern(world);
        if (type == null || level == null || !(type.create(level, net.minecraft.world.entity.EntitySpawnReason.LOAD) instanceof Mob m)) return null;
        var e = view(m);
        e.legacyBridgeNewer = id;
        return e;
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
        if (e instanceof legacybridge.v1122.net.minecraft.entity.monster.EntityCreeper c && m instanceof net.minecraft.world.entity.monster.Creeper mc) c.legacyBridgePowered(mc.isPowered());
    }

    /** The stand-in of a living creature on the server, up to date; null for players, clients and what isn't alive in that sense. */
    static EntityLivingBase of(Entity m) {
        if (!(m instanceof LivingEntity living) || m instanceof Player || !(m.level() instanceof ServerLevel level)) return null;
        var v = VIEWS.get(m);
        if (v == null) {
            var e = view(living);
            if (!(e instanceof EntityLivingBase)) return null; // an armour stand 1.12.2 didn't have
            e.legacyBridgeModern = m;
            e.legacyBridgeVanilla = true;
            if (m instanceof Mob mob && e instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving l) LegacyMobGoals.mind(mob, l);
            LegacyMobEvents.load(living, (EntityLivingBase) e);
            v = new LegacyMobView(m, e);
            // also one that is only just joining: a mod gives this very stand-in its AI tasks. One that never comes in is dropped by tick
            if (!m.isRemoved() && level.getServer().isSameThread()) VIEWS.put(m, v);
        } else v.commit();
        v.read(living);
        return (EntityLivingBase) v.legacy;
    }

    private void read() {
        if (modern instanceof LivingEntity m) { read(m); return; }
        place(modern, legacy);
        thing();
        pos = new Vec3(legacy.field_70165_t, legacy.field_70163_u, legacy.field_70161_v); // a hanging one goes by its own wall
        motion = modern.getDeltaMovement();
        if (!(modern instanceof Projectile shot)) return;
        var owner = shot.getOwner();
        shooter = owner instanceof LivingEntity o ? owner instanceof Player ? LegacyBridgeEntity.legacyOf(o) : owner instanceof LegacyBridgeEntity b ? b.legacy() : of(o) : null;
        shooter(shooter instanceof EntityLivingBase s ? s : null);
    }

    /** What mods ask a thing that isn't alive. */
    private void thing() {
        switch (legacy) {
            case legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb orb when modern instanceof net.minecraft.world.entity.ExperienceOrb o -> {
                try { orb.field_70530_e = o.getValue() * ORBS.getInt(o); } // today one entity can be several equal orbs
                catch (IllegalAccessException e) { throw new IllegalStateException(e); }
            }
            case legacybridge.v1122.net.minecraft.entity.EntityHanging h when modern instanceof net.minecraft.world.entity.decoration.HangingEntity m -> {
                h.legacyBridgeHang(new legacybridge.v1122.net.minecraft.util.math.BlockPos(m.getPos().getX(), m.getPos().getY(), m.getPos().getZ()), legacybridge.v1122.net.minecraft.util.EnumFacing.func_82600_a(m.getDirection().get3DDataValue()));
                if (h instanceof legacybridge.v1122.net.minecraft.entity.item.EntityItemFrame f && m instanceof net.minecraft.world.entity.decoration.ItemFrame frame) f.legacyBridgeHolds(converted(frame.getItem()), frame.getRotation());
            }
            case legacybridge.v1122.net.minecraft.entity.item.EntityMinecart c -> c.legacyBridgeItem = converted(modern.getPickResult());
            case legacybridge.v1122.net.minecraft.entity.item.EntityTNTPrimed t when modern instanceof net.minecraft.world.entity.item.PrimedTnt m -> t.func_184534_a(m.getFuse());
            default -> {}
        }
    }
    private static final java.lang.reflect.Field ORBS;
    static {
        try { ORBS = net.minecraft.world.entity.ExperienceOrb.class.getDeclaredField("count"); ORBS.setAccessible(true); }
        catch (NoSuchFieldException e) { throw new ExceptionInInitializerError(e); }
    }
    private ItemStack carried = ItemStack.EMPTY; // as last converted: every tick, and converting is the slow part
    private legacybridge.v1122.net.minecraft.item.ItemStack carriedLegacy = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
    private legacybridge.v1122.net.minecraft.item.ItemStack converted(ItemStack s) {
        if (!ItemStack.matches(s, carried)) {
            carried = s.copy();
            var l = LegacyStacks.toLegacy(s);
            carriedLegacy = l == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : l;
        }
        return carriedLegacy;
    }

    /** The 1.12.2 field each kind of projectile keeps its shooter in. */
    private legacybridge.v1122.net.minecraft.entity.Entity shooter(EntityLivingBase set) {
        if (legacy instanceof legacybridge.v1122.net.minecraft.entity.projectile.EntityArrow a) { if (set != null) a.field_70250_c = set; return a.field_70250_c; }
        if (legacy instanceof legacybridge.v1122.net.minecraft.entity.projectile.EntityFireball f) { if (set != null) f.field_70235_a = set; return f.field_70235_a; }
        return legacy instanceof legacybridge.v1122.net.minecraft.entity.projectile.EntityThrowable t ? t.func_85052_h() : null;
    }

    private void read(LivingEntity m) {
        place(m, legacy);
        pos = m.position();
        motion = m.getDeltaMovement();
        legacy.field_70128_L = m.isRemoved();
        var l = (EntityLivingBase) legacy;
        l.field_70172_ad = cooldown = m.damageCooldownTime;
        fall = l.field_70143_R;
        l.field_70737_aN = m.hurtTime; // a weapon's hitEntity asks whether the hit landed (gravitite sword, candy cane)
        l.field_70725_aQ = m.deathTime;
        l.legacyBridgeBaby = m.isBaby();
        if (l instanceof legacybridge.v1122.net.minecraft.entity.EntityAgeable a) {
            if (m instanceof net.minecraft.world.entity.AgeableMob g) { if (a.func_70874_b() != g.getAge()) a.func_70873_a(g.getAge()); age = a.func_70874_b(); }
            else if (a.func_70631_g_() != m.isBaby()) a.func_70873_a(m.isBaby() ? -24000 : 0);
        }
        if (l instanceof legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal a && m instanceof Animal g) {
            a.field_70881_d = love = g.getInLoveTime();
            if (love > 0) a.legacyBridgeLoveCause(g.getLoveCause() == null ? null : g.getLoveCause().getUUID());
        }
        for (var slot : EquipmentSlot.values()) {
            if (slot.getType() == EquipmentSlot.Type.ANIMAL_ARMOR || slot.getType() == EquipmentSlot.Type.SADDLE) continue;
            var s = m.getItemBySlot(slot);
            if (ItemStack.matches(s, worn.getOrDefault(slot, ItemStack.EMPTY))) continue; // every tick: converting is the slow part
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
            if (!(modern instanceof Projectile shot)) return;
            var now = shooter(null);
            if (now != shooter && now != null && LegacyTeleport.modern(now) instanceof Entity by) {
                shooter = now;
                var arrow = modern instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow a ? a : null;
                var pickup = arrow == null ? null : arrow.pickup;
                shot.setOwner(by);
                if (arrow != null) arrow.pickup = pickup; // 1.12.2 changed who shot it, not who may pick it up
            }
            return;
        }
        var l = (EntityLivingBase) legacy;
        if (l.field_70143_R != fall) modern.fallDistance = fall = l.field_70143_R;
        if (l instanceof legacybridge.v1122.net.minecraft.entity.EntityAgeable a && modern instanceof net.minecraft.world.entity.AgeableMob g && a.func_70874_b() != age) g.setAge(age = a.func_70874_b());
        if (l instanceof legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal a && modern instanceof Animal g && a.field_70881_d != love) g.setInLoveTime(love = a.field_70881_d);
        if (l.field_70172_ad != cooldown) ((LivingEntity) modern).damageCooldownTime = cooldown = l.field_70172_ad; // hurtResistantTime = 0: the next hit counts too (Tinkers)
    }

    private legacybridge.v1122.net.minecraft.entity.Entity shooter; // as last read

    /**
     * The stand-in of anything the game runs on the server but a player or dropped item, up to date: a creature's, an arrow's (the Aether's
     * repulsion shield turns it back), an experience orb's (OpenBlocks' vacuum hopper takes it); null once it is gone.
     * shortcut: kinds with no 1.12.2 class in the facade (eggs, tridents, glow item frames) stay unseen.
     */
    static legacybridge.v1122.net.minecraft.entity.Entity any(Entity m) {
        if (m instanceof LivingEntity) return of(m);
        if (!(m.level() instanceof ServerLevel level) || m.isRemoved() || m instanceof net.minecraft.world.entity.decoration.HangingEntity h && h.getDirection().getAxis().isVertical()) return null; // 1.12.2 had none on floors and ceilings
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
        if (m.isRemoved()) return null; // legacy code took it a moment ago
        v.read();
        return v.legacy;
    }

    /** What legacy code wrote to the projectiles, now: players tick after the levels, and an arrow must not fly on unturned. */
    static void commitShots() {
        for (var v : java.util.List.copyOf(VIEWS.values())) if (v.modern instanceof Projectile) v.commit();
    }

    /** Before the real creature is hurt through its stand-in. */
    static void commit(Entity m) { var v = VIEWS.get(m); if (v != null) v.commit(); }

    /** After it was: the stand-in keeps what the game did, without giving it back later. */
    static void refresh(Entity m) { if (VIEWS.containsKey(m)) of(m); }

    /** At the end of a level's tick: every write goes over, and the stand-ins legacy code holds on to (a mob's target) are where the creatures are. */
    static void tick(ServerLevel level) {
        for (var v : java.util.List.copyOf(VIEWS.values()))
            if (v.modern.level() == level) {
                if (level.getEntity(v.modern.getId()) != v.modern) { left(v.modern); continue; }
                v.commit();
                if (!v.modern.isRemoved()) v.read();
            }
    }

    static void left(Entity m) {
        if (m.level().isClientSide()) return;
        var v = VIEWS.remove(m);
        if (v == null) return;
        v.legacy.field_70128_L = true;
        if (m instanceof Mob mob) LegacyMobGoals.clear(mob);
    }
}
