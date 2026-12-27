package legacybridge.backend;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.HashMap;
import java.util.Map;

/**
 * Modern entity holding one 1.12.2 mod entity (D20 note "mod entities"). One modern EntityType per legacy class registered
 * with EntityRegistry.registerModEntity (id = the legacy id). Server: each tick runs the legacy onUpdate, then the modern
 * entity takes the legacy position, rotation and motion (the game sends them to clients); setDead removes it; it saves the
 * legacy entity's own NBT. Client: the legacy entity is made from its class's (World) constructor in the client's legacy
 * world when the spawn packet arrives; each tick it takes the modern position (the server's, when one arrived) and runs its
 * onUpdate, as the 1.12.2 client did between server updates, and the modern entity follows it.
 */
public final class LegacyBridgeEntity extends Entity implements net.neoforged.neoforge.entity.IEntityWithComplexSpawn, net.minecraft.world.entity.Leashable {
    private static final Map<EntityType<?>, Class<?>> CLASSES = new HashMap<>();
    private static final Map<Class<?>, EntityType<LegacyBridgeEntity>> TYPES = new HashMap<>();
    static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet(); // logged once per class

    static synchronized void bind(EntityType<LegacyBridgeEntity> type, Class<?> legacy) { CLASSES.put(type, legacy); TYPES.put(legacy, type); }
    static synchronized EntityType<LegacyBridgeEntity> typeOf(Class<?> legacy) { return TYPES.get(legacy); }
    static synchronized java.util.Collection<EntityType<LegacyBridgeEntity>> types() { return java.util.List.copyOf(TYPES.values()); }

    private legacybridge.v1122.net.minecraft.entity.Entity legacy;

    public LegacyBridgeEntity(EntityType<? extends LegacyBridgeEntity> type, Level level) { super(type, level); }

    /** Server: a legacy entity legacy code spawned (World.spawnEntity). */
    LegacyBridgeEntity(EntityType<LegacyBridgeEntity> type, Level level, legacybridge.v1122.net.minecraft.entity.Entity legacy) {
        this(type, level);
        setUUID(legacy.func_110124_au()); // a mod may already have noted it
        attach(legacy);
        fromLegacy();
        setOldPosAndRot();
    }

    public legacybridge.v1122.net.minecraft.entity.Entity legacy() { return legacy; }

    @Override public void setUUID(java.util.UUID id) {
        super.setUUID(id);
        if (legacy != null) legacy.legacyBridgeUuid = id;
    }

    private void attach(legacybridge.v1122.net.minecraft.entity.Entity l) {
        legacy = l;
        l.field_70170_p = LegacyWorlds.get(level());
        l.legacyBridgeModern = this;
        l.legacyBridgeUuid = getUUID();
        l.field_71093_bK = l.field_70170_p.field_73011_w.getDimension();
        l.func_145769_d(getId()); // the same id on both sides, as 1.12.2 synced it
        refreshDimensions();
    }

    /** A new legacy entity of this type's class, from its (World) constructor; null (logged once) if it has none or it fails. */
    legacybridge.v1122.net.minecraft.entity.Entity create() {
        Class<?> c;
        synchronized (LegacyBridgeEntity.class) { c = CLASSES.get(getType()); }
        if (c == null) return null;
        try {
            return (legacybridge.v1122.net.minecraft.entity.Entity) c.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(LegacyWorlds.get(level()));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            if (FAILED.add(c.getName() + ":new")) LegacyBridgeMod.LOG.error("legacy entity {} can't be made from its (World) constructor (logged once)", c.getName(), e);
            return null;
        }
    }

    /** The modern entity takes the legacy position, rotation and motion. */
    private void fromLegacy() {
        setPos(legacy.field_70165_t, legacy.field_70163_u, legacy.field_70161_v);
        setYRot(legacy.field_70177_z);
        setXRot(legacy.field_70125_A);
        setDeltaMovement(legacy.field_70159_w, legacy.field_70181_x, legacy.field_70179_y);
        setOnGround(legacy.field_70122_E);
        placed = position();
    }

    /** Where the legacy entity last put this one. */
    private net.minecraft.world.phys.Vec3 placed;

    /** Server: the game moved it since (/tp, a piston, a portal), so the legacy entity goes there too; if legacy code moved it as well, that counts. */
    private void followGame() {
        if (placed == null || isPassenger() || position().equals(placed) || !placed.equals(new net.minecraft.world.phys.Vec3(legacy.field_70165_t, legacy.field_70163_u, legacy.field_70161_v))) return;
        legacy.func_70107_b(getX(), getY(), getZ());
        legacy.field_70177_z = getYRot(); legacy.field_70125_A = getXRot();
    }

    /** The players close by, each legacy copy given the real motion to work on. */
    private java.util.List<java.util.Map.Entry<net.minecraft.server.level.ServerPlayer, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer>> playersNear() {
        var near = new java.util.ArrayList<java.util.Map.Entry<net.minecraft.server.level.ServerPlayer, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer>>();
        for (var p : ((net.minecraft.server.level.ServerLevel) level()).players()) {
            if (p.isSpectator() || p.distanceToSqr(this) > 100 || !(LegacyMenus.existing(p) instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp)) continue;
            var m = p.getDeltaMovement();
            lp.field_70159_w = m.x; lp.field_70181_x = m.y; lp.field_70179_y = m.z;
            lp.field_70143_R = (float) p.fallDistance;
            near.add(java.util.Map.entry(p, lp));
        }
        return near;
    }

    private void pushed(net.minecraft.server.level.ServerPlayer p, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp) {
        if (lp.field_70143_R != (float) p.fallDistance) p.fallDistance = lp.field_70143_R; // it stopped the fall (the Aether's parachute)
        if (this == p.getFirstPassenger()) return; // it moves its carrier on that player's own client (Client.carried): the server's older motion undid the aerbunny's puffs
        var m = p.getDeltaMovement();
        if (lp.field_70159_w == m.x && lp.field_70181_x == m.y && lp.field_70179_y == m.z) return;
        p.setDeltaMovement(lp.field_70159_w, lp.field_70181_x, lp.field_70179_y);
        p.syncVelocity = true; // to the player itself too (needsSync only tells the others)
    }

    @Override
    public void tick() {
        if (legacy == null) { if (!level().isClientSide()) discard(); return; }
        var l = legacy;
        if (!level().isClientSide()) followGame();
        l.field_70142_S = l.field_70165_t; l.field_70137_T = l.field_70163_u; l.field_70136_U = l.field_70161_v; // lastTickPos, as World.updateEntity
        boolean driven = !level().isClientSide() && isClientAuthoritative(); // a player's client steers it
        double fall = fallDistance; // a mount its rider's client moves falls here, by its packets (causeFallDamage)
        if (driven) { l.field_70122_E = onGround(); l.field_70143_R = (float) fall; }
        if (level().isClientSide()) l.legacyBridgeSteered = isLocalInstanceAuthoritative() && getControllingPassenger() != null;
        var carrier = getVehicle() instanceof net.minecraft.world.entity.player.Player p ? p : null; // riding a player (the Aether's aerbunny)
        var carrierLegacy = carrier == null ? null : riderOf(carrier);
        if (carrierLegacy != null) legacybridge.v1122.net.minecraft.entity.Entity.legacyBridgeLink(l, carrierLegacy);
        else if (l.func_184187_bx() instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) legacybridge.v1122.net.minecraft.entity.Entity.legacyBridgeUnlink(l);
        // the modern position leads: on a client (the server's latest, or this client's own steering), and on the server while a
        // client steers it (its vehicle move packets move the modern entity, as 1.12.2's CPacketVehicleMove moved the boat)
        if (level().isClientSide() || isClientAuthoritative()) {
            l.field_70142_S = l.field_70169_q = xo; l.field_70137_T = l.field_70167_r = yo; l.field_70136_U = l.field_70166_s = zo;
            l.func_70107_b(getX(), getY(), getZ());
            l.field_70177_z = getYRot(); l.field_70125_A = getXRot();
            var v = getDeltaMovement();
            l.field_70159_w = v.x; l.field_70181_x = v.y; l.field_70179_y = v.z;
            if (level().isClientSide()) l.field_70122_E = onGround(); // wings and slimes' squish go by it
        }
        if (level().isClientSide()) followRiders(l);
        if (level().isClientSide() && l instanceof legacybridge.v1122.net.minecraft.entity.item.EntityBoat boat && isLocalInstanceAuthoritative()) Client.steer(boat);
        if (level().isClientSide()) {
            String d = entityData.get(LEGACY_DATA);
            if (!d.equals(appliedData)) { appliedData = d; l.field_70180_af.legacyBridgeApply(d); }
            if (l instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase living) applyGear(living);
        }
        // 1.12.2's client ran the entity too, so what it did to the player's motion (a Whirlwind's lift, a snowball's or a Slider's push)
        // happened there; here only the server's copy does it: hand the change over
        var near = level().isClientSide() ? java.util.List.<java.util.Map.Entry<net.minecraft.server.level.ServerPlayer, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer>>of() : playersNear();
        boolean mob = !level().isClientSide() && l instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
        if (mob) l.legacyBridgeInWall = !l.field_70145_X && isInWall();
        else if (level().isClientSide()) l.legacyBridgeFire = isOnFire() ? 1 : 0;
        try {
            if (level().isClientSide() && carrier != null && carrier.isLocalPlayer() && carrierLegacy instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer ep) Client.carried(carrier, ep, l);
            else l.func_70071_h_();
        }
        catch (RuntimeException | LinkageError e) {
            if (FAILED.add(l.getClass().getName() + (level().isClientSide() ? ":client" : ":tick"))) LegacyBridgeMod.LOG.error("legacy entity {} failed to tick (logged once)", l, e);
            if (!level().isClientSide()) l.func_70106_y();
        }
        if (driven) fallDistance = Math.min(fall, l.field_70143_R); // landed or slowed by its own code; what it fell in its own guess of the move doesn't count
        near.forEach(n -> pushed(n.getKey(), n.getValue()));
        if (!level().isClientSide()) { String d = l.field_70180_af.legacyBridgeSnapshot(); if (!d.equals(entityData.get(LEGACY_DATA))) entityData.set(LEGACY_DATA, d); }
        if (mob) { String g = gear((legacybridge.v1122.net.minecraft.entity.EntityLivingBase) l); if (!g.equals(entityData.get(LEGACY_GEAR))) entityData.set(LEGACY_GEAR, g); }
        // a mount that lets its sneaking rider stay on (flying: sneak = sink) clears the legacy flag, as 1.12.2: the game mustn't dismount them then
        if (!level().isClientSide()) for (var p : getPassengers())
            if (p instanceof net.minecraft.server.level.ServerPlayer sp && LegacyMenus.existing(sp) != null && !LegacyMenus.existing(sp).func_70093_af()) sp.setShiftKeyDown(false);
        if (Math.abs(getBbWidth() - l.field_70130_N) > 0.011F || Math.abs(getBbHeight() - l.field_70131_O) > 0.011F) refreshDimensions(); // it grew (a slime's size, a chick)
        if (!driven) fromLegacy(); // client: moves ahead until the server's next position arrives, as 1.12.2
        if (level().isClientSide()) return; // the client's copy never removes itself: the server does
        if (leashData != null) leash((ServerLevel) level(), l);
        // today's blocks act on it: fire and lava burn, water puts out, cactus pricks, webs hold, plates click, the mods' own blocks are told
        if (mob && !l.field_70128_L) applyEffectsFromBlocks(new net.minecraft.world.phys.Vec3(l.field_70169_q, l.field_70167_r, l.field_70166_s), position());
        super.setRemainingFireTicks(l.legacyBridgeFire);
        setSharedFlagOnFire(l.func_70027_ad()); // flames to see
        if (!l.func_95999_t().equals(getCustomName() == null ? "" : getCustomName().getString()))
            setCustomName(l.func_95999_t().isEmpty() ? null : net.minecraft.network.chat.Component.literal(l.func_95999_t()));
        if (l.field_70128_L) discard();
        else checkBelowWorld();
    }

    /** Client: World.setEntityState's byte goes to the legacy entity (handleStatusUpdate), never to the game's own meanings of it. */
    @Override public void handleEntityEvent(byte state) {
        if (legacy == null) return;
        try { legacy.func_70103_a(state); }
        catch (RuntimeException | LinkageError e) {
            if (FAILED.add(legacy.getClass().getName() + ":state")) LegacyBridgeMod.LOG.error("legacy entity {} failed on entity state {} (logged once)", legacy, state, e);
        }
    }

    @Override public void onAddedToLevel() {
        super.onAddedToLevel();
        if (legacy == null && !level().isClientSide()) spawnedByTheGame();
        if (legacy != null) LegacyWorlds.get(level()).field_72996_f.add(legacy); // loadedEntityList
    }
    /** /summon and other modern spawns come without a legacy object: make one here, initialised as 1.12.2's /summon did. */
    private void spawnedByTheGame() {
        var l = create();
        if (l == null) return; // the first tick discards it
        l.func_70012_b(getX(), getY(), getZ(), getYRot(), getXRot());
        attach(l);
        if (!(l instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving living)) return;
        try { living.func_180482_a(l.field_70170_p.func_175649_E(new legacybridge.v1122.net.minecraft.util.math.BlockPos(getBlockX(), getBlockY(), getBlockZ())), null); }
        catch (RuntimeException | LinkageError e) {
            if (FAILED.add(l.getClass().getName() + ":spawn")) LegacyBridgeMod.LOG.error("legacy entity {} failed its spawn setup (logged once)", l, e);
        }
    }
    @Override public void onRemovedFromLevel() {
        super.onRemovedFromLevel();
        if (legacy != null) {
            LegacyWorlds.get(level()).field_72996_f.remove(legacy);
            // no more ticks to follow its mount and riders: a player must not go on "being ridden" by something gone (one only out of sight comes back)
            if (isRemoved()) legacybridge.v1122.net.minecraft.entity.Entity.legacyBridgeUnlink(legacy);
            if (isRemoved()) for (var o : legacy.func_184188_bt()) legacybridge.v1122.net.minecraft.entity.Entity.legacyBridgeUnlink((legacybridge.v1122.net.minecraft.entity.Entity) o);
            if (isRemoved() && getRemovalReason() != null && getRemovalReason().shouldDestroy()) legacy.field_70128_L = true;
        }
    }

    /** The mod's own English name (death messages, nameplates), not the raw "entity.modid.name" key. */
    @Override protected net.minecraft.network.chat.Component getTypeName() {
        String name = legacy == null ? null : legacy.func_70005_c_();
        return name == null || name.startsWith("entity.") ? super.getTypeName() : net.minecraft.network.chat.Component.literal(name);
    }

    /** A player starts or stops seeing it (1.12.2 add/removeTrackingPlayer): Thaumcraft's bosses show their health bar this way. */
    @Override public void startSeenByPlayer(net.minecraft.server.level.ServerPlayer player) { super.startSeenByPlayer(player); tracked(player, true); }
    @Override public void stopSeenByPlayer(net.minecraft.server.level.ServerPlayer player) { super.stopSeenByPlayer(player); tracked(player, false); }
    private void tracked(net.minecraft.server.level.ServerPlayer player, boolean seen) {
        if (legacy == null) return;
        try { if (seen) legacy.func_184178_b(LegacyMenus.player(player)); else legacy.func_184203_c(LegacyMenus.player(player)); }
        catch (RuntimeException | LinkageError e) {
            if (FAILED.add(legacy.getClass().getName() + ":tracking")) LegacyBridgeMod.LOG.error("legacy entity {} failed on a player seeing it (logged once)", legacy, e);
        }
    }

    /** Client: the spawn packet; the legacy entity is made here, where the client's legacy world is. */
    @Override
    public void recreateFromPacket(net.minecraft.network.protocol.game.ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        var l = create();
        if (l == null) return;
        l.func_70012_b(getX(), getY(), getZ(), getYRot(), getXRot());
        var v = getDeltaMovement();
        l.func_70016_h(v.x, v.y, v.z);
        attach(l);
    }

    /** What a mod sends along with a spawn (IEntityAdditionalSpawnData): a Tinkers arrow's materials, a Thaumcraft spell, an item frame's wall. */
    @Override public void writeSpawnData(net.minecraft.network.RegistryFriendlyByteBuf buf) {
        if (!(legacy instanceof legacybridge.v1122.net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData extra)) return;
        int start = buf.writerIndex();
        try { extra.writeSpawnData(buf); }
        catch (RuntimeException | LinkageError e) {
            buf.writerIndex(start);
            if (FAILED.add(legacy.getClass().getName() + ":spawnData")) LegacyBridgeMod.LOG.error("legacy entity {} failed to write its spawn data (logged once)", legacy, e);
        }
    }
    @Override public void readSpawnData(net.minecraft.network.RegistryFriendlyByteBuf buf) {
        if (!buf.isReadable() || !(legacy instanceof legacybridge.v1122.net.minecraftforge.fml.common.registry.IEntityAdditionalSpawnData extra)) return;
        try { extra.readSpawnData(buf); }
        catch (RuntimeException | LinkageError e) {
            if (FAILED.add(legacy.getClass().getName() + ":spawnData")) LegacyBridgeMod.LOG.error("legacy entity {} failed to read its spawn data (logged once)", legacy, e);
        }
        fromLegacy();
        setOldPosAndRot();
    }

    /** A frame on a wall is as flat as 1.12.2 made it. */
    @Override protected net.minecraft.world.phys.AABB makeBoundingBox(net.minecraft.world.phys.Vec3 at) {
        if (!(legacy instanceof legacybridge.v1122.net.minecraft.entity.EntityHanging h) || h.field_174860_b == null) return super.makeBoundingBox(at);
        var b = h.func_174813_aQ();
        return new net.minecraft.world.phys.AABB(b.field_72340_a, b.field_72338_b, b.field_72339_c, b.field_72336_d, b.field_72337_e, b.field_72334_f);
    }

    // ---- leads: the game's own (range, fence knots, the rope), pulling the legacy entity

    private LeashData leashData;
    @Override public LeashData getLeashData() { return leashData; }
    @Override public void setLeashData(LeashData data) { leashData = data; }
    @Override public boolean canBeLeashed() { return legacy instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving; }

    /** The legacy entity leads, so the pull goes to its motion. */
    private void leash(ServerLevel level, legacybridge.v1122.net.minecraft.entity.Entity l) {
        if (!l.func_70089_S()) { dropLeash(); return; }
        var motion = getDeltaMovement();
        float yaw = getYRot();
        net.minecraft.world.entity.Leashable.tickLeash(level, this);
        var pull = getDeltaMovement().subtract(motion);
        l.field_70159_w += pull.x; l.field_70181_x += pull.y; l.field_70179_y += pull.z;
        l.field_70177_z += getYRot() - yaw;
    }

    /** Past 4 blocks it walks after its holder by itself, as 1.12.2's EntityCreature. */
    @Override public void closeRangeLeashBehaviour(Entity holder) {
        if (tickCount % 10 == 0 && distanceToSqr(holder) > 16 && legacy instanceof legacybridge.v1122.net.minecraft.entity.EntityCreature c && c.func_70661_as() != null) c.func_70661_as().func_75492_a(holder.getX(), holder.getY(), holder.getZ(), 1.0D);
    }

    // ---- riding (D20 note "boats and riding"): modern riding, with the legacy passenger lists following it

    /** The legacy entity standing for a modern one here: a bridged entity's own, a player's legacy player (server; on a client only its own player: {@link #riderOf}). */
    static legacybridge.v1122.net.minecraft.entity.Entity legacyOf(Entity e) {
        if (e instanceof LegacyBridgeEntity b) return b.legacy();
        if (!(e instanceof net.minecraft.world.entity.player.Player p)) return null;
        if (!p.level().isClientSide()) return LegacyMenus.player(p);
        return p.isLocalPlayer() ? legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g : null;
    }

    /** As legacyOf, for riders, mounts and lead holders: on a client another player too (LegacyPlayerLooks lists them in the legacy world, by the same id). */
    static legacybridge.v1122.net.minecraft.entity.Entity riderOf(Entity e) {
        if (!(e instanceof net.minecraft.world.entity.player.Player player) || !e.level().isClientSide() || player.isLocalPlayer()) return legacyOf(e);
        for (Object o : LegacyWorlds.get(e.level()).field_73010_i) if (o instanceof legacybridge.v1122.net.minecraft.entity.Entity p && p.func_145782_y() == e.getId()) return p;
        return null;
    }

    /** Client: another player's legacy player may be made (or made anew) after it got on. */
    private void followRiders(legacybridge.v1122.net.minecraft.entity.Entity l) {
        var riders = new java.util.HashSet<Object>();
        for (var p : getPassengers()) {
            var lp = riderOf(p);
            if (lp == null) continue;
            riders.add(lp);
            legacybridge.v1122.net.minecraft.entity.Entity.legacyBridgeLink(lp, l);
        }
        for (Object o : new java.util.ArrayList<Object>(l.func_184188_bt()))
            if (o instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && !riders.contains(p)) legacybridge.v1122.net.minecraft.entity.Entity.legacyBridgeUnlink(p);
    }

    /** On a player or another vehicle of the game's own it sits where 1.12.2 put it: the vehicle's mounted offset above its feet, plus its own (getYOffset). */
    @Override public net.minecraft.world.phys.Vec3 getVehicleAttachmentPoint(Entity vehicle) {
        if (legacy == null || vehicle instanceof LegacyBridgeEntity) return super.getVehicleAttachmentPoint(vehicle);
        // shortcut: 1.12.2's players, minecarts and boats; its few mobs with an offset of their own (spider, llama) take the common one
        double seat = vehicle instanceof net.minecraft.world.entity.vehicle.minecart.AbstractMinecart ? 0 : vehicle instanceof net.minecraft.world.entity.vehicle.boat.AbstractBoat ? -0.1
                : (vehicle instanceof net.minecraft.world.entity.player.Player && vehicle.isCrouching() ? 1.65 : vehicle.getBbHeight()) * 0.75;
        // the game subtracts this from its own seat
        return vehicle.getPassengerRidingPosition(this).subtract(vehicle.getX(), vehicle.getY() + seat + legacy.func_70033_W(), vehicle.getZ());
    }

    /** As 1.12.2's updateRidden: no motion or fall of its own while it rides, and the legacy entity is where its seat is. */
    @Override public void rideTick() {
        if (legacy != null) legacy.field_70159_w = legacy.field_70181_x = legacy.field_70179_y = 0;
        super.rideTick();
        if (legacy == null || !isPassenger()) return;
        legacy.func_70107_b(getX(), getY(), getZ());
        legacy.field_70143_R = 0F;
    }

    /** Its own fall decides, for itself and its riders (a flying or cushioned mount takes none); the game would hurt the riders as well. */
    @Override public boolean causeFallDamage(double distance, float multiplier, DamageSource source) {
        if (legacy == null) return super.causeFallDamage(distance, multiplier, source);
        if (level().isClientSide()) return false;
        try { legacy.func_180430_e((float) distance, multiplier); }
        catch (RuntimeException | LinkageError e) {
            if (FAILED.add(legacy.getClass().getName() + ":fall")) LegacyBridgeMod.LOG.error("legacy entity {} failed on a fall (logged once)", legacy, e);
        }
        return false;
    }

    @Override public boolean dismountsUnderwater() { return legacy == null || getFirstPassenger() == null || riderOf(getFirstPassenger()) == null ? super.dismountsUnderwater() : legacy.shouldDismountInWater(riderOf(getFirstPassenger())); }
    @Override public boolean canRiderInteract() { return legacy != null && legacy.canRiderInteract(); }

    /** A player touches it: the legacy onCollideWithPlayer, for the classes that have one (arrows are picked up, a Sentry blows up), on both sides. */
    @Override public void playerTouch(net.minecraft.world.entity.player.Player player) {
        if (legacy == null || !touches()) return;
        try {
            if (level().isClientSide()) {
                if (legacyOf(player) instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer own) legacy.func_70100_b_(own);
                return;
            }
            var lp = LegacyMenus.player(player);
            var before = LegacyMenus.syncInventory(player, lp);
            try {
                legacy.func_70100_b_(lp);
                LegacyMenus.applyInventory(player, lp, before, -1);
            } finally { LegacyMenus.close(lp, before); }
        } catch (RuntimeException | LinkageError e) {
            if (FAILED.add(legacy.getClass().getName() + ":touch")) LegacyBridgeMod.LOG.error("legacy entity {} failed on touching a player (logged once)", legacy, e);
        }
    }

    private boolean touches() {
        for (Class<?> c = legacy.getClass(); c != legacybridge.v1122.net.minecraft.entity.Entity.class; c = c.getSuperclass())
            for (var m : c.getDeclaredMethods()) if (m.getName().equals("func_70100_b_")) return true;
        return false;
    }

    /** A right-click: the legacy processInitialInteract (a boat lets the player in). */
    @Override public net.minecraft.world.InteractionResult interact(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.Vec3 location) {
        var lp = legacyOf(player);
        if (legacy == null || !(lp instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer ep)) return super.interact(player, hand, location);
        try {
            // the legacy player sees the held stack (feeding seeds) and what it did to it goes back to the real inventory
            boolean server = !player.level().isClientSide();
            var before = server ? LegacyMenus.syncInventory(player, ep) : null;
            boolean handled;
            var held = ep.func_184586_b(hand == net.minecraft.world.InteractionHand.MAIN_HAND ? legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND : legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND);
            int count = held.func_190916_E();
            if (ep instanceof legacybridge.facade.world.BridgedPlayer bp) bp.legacyBridgeClicked = this;
            try {
                handled = legacy.func_184230_a(ep, hand == net.minecraft.world.InteractionHand.MAIN_HAND ? legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND : legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND);
                // creative: a stack used up a little is whole again, if it is still the one in the hand
                if (handled && server && player.getAbilities().instabuild && (held == ep.func_184614_ca() || held == ep.func_184592_cb()) && !held.func_190926_b() && held.func_190916_E() < count) held.func_190920_e(count);
                if (server) LegacyMenus.applyInventory(player, ep, before, -1);
            } finally {
                if (ep instanceof legacybridge.facade.world.BridgedPlayer bp) bp.legacyBridgeClicked = null;
                if (server) LegacyMenus.close(ep, before);
            }
            if (handled) return net.minecraft.world.InteractionResult.SUCCESS;
            if (nameTag(player, hand)) return net.minecraft.world.InteractionResult.SUCCESS;
            if (shear(player, hand)) return net.minecraft.world.InteractionResult.SUCCESS;
            // 1.12.2 then asked the held item (Roost's chicken catcher); this entity isn't a LivingEntity, so the game won't
            return player.getItemInHand(hand).getItem() instanceof LegacyBridgeItem item ? item.interactMob(player, this, hand) : net.minecraft.world.InteractionResult.PASS;
        } catch (RuntimeException | LinkageError e) {
            if (FAILED.add(legacy.getClass().getName() + ":interact")) LegacyBridgeMod.LOG.error("legacy entity {} failed on a right-click (logged once)", legacy, e);
            return net.minecraft.world.InteractionResult.PASS;
        }
    }

    /** 1.12.2's ItemNameTag, asked like any item after the mob itself: the name, and the mob stays for good. The game won't do it: this isn't a LivingEntity. */
    private boolean nameTag(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        var tag = player.getItemInHand(hand);
        var name = tag.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
        if (tag.getItem() != net.minecraft.world.item.Items.NAME_TAG || name == null || !(legacy instanceof legacybridge.v1122.net.minecraft.entity.EntityLiving living)) return false;
        if (!player.level().isClientSide()) {
            living.func_96094_a(name.getString());
            living.func_110163_bv();
            if (!player.getAbilities().instabuild) tag.shrink(1);
        }
        return true;
    }

    /**
     * 1.12.2's ItemShears on a mob that is IShearable (the Aether's sheepuff): its drops fall from it and the shears wear.
     * shortcut: vanilla shears only and no fortune; add a mod's own shears and the enchantment when a mod needs them.
     */
    private boolean shear(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        if (!(legacy instanceof legacybridge.v1122.net.minecraftforge.common.IShearable sheared) || !player.getItemInHand(hand).is(net.minecraft.world.item.Items.SHEARS)) return false;
        var tool = LegacyStacks.toLegacy(player.getItemInHand(hand));
        var pos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(getX(), getY(), getZ());
        if (!sheared.isShearable(tool, legacy.field_70170_p, pos)) return false;
        if (level() instanceof net.minecraft.server.level.ServerLevel sl) {
            for (Object drop : sheared.onSheared(tool, legacy.field_70170_p, pos, 0)) {
                var stack = LegacyStacks.toModern((legacybridge.v1122.net.minecraft.item.ItemStack) drop);
                if (!stack.isEmpty()) spawnAtLocation(sl, stack, 1F);
            }
            player.getItemInHand(hand).hurtAndBreak(1, player, hand.asEquipmentSlot());
        }
        return true;
    }

    /** The crosshair can pick it (to ride or hit it) when the legacy entity can be collided with. */
    /** Middle click in creative: what the mob says it is (its spawn egg). */
    @Override public net.minecraft.world.item.ItemStack getPickResult() {
        if (legacy == null) return null;
        try { var l = legacy.getPickedResult(new legacybridge.v1122.net.minecraft.util.math.RayTraceResult(legacy)); return l == null || l.func_190926_b() ? null : LegacyStacks.toModern(l); }
        catch (RuntimeException | LinkageError e) { return null; }
    }
    @Override public boolean isPickable() { return legacy != null && legacy.func_70067_L(); }

    @Override protected boolean canAddPassenger(Entity passenger) {
        var lp = riderOf(passenger);
        return legacy == null || lp == null ? super.canAddPassenger(passenger) : legacy.legacyBridgeCanFit(lp);
    }

    @Override protected void addPassenger(Entity passenger) {
        super.addPassenger(passenger);
        var lp = riderOf(passenger);
        if (legacy != null && lp != null) legacybridge.v1122.net.minecraft.entity.Entity.legacyBridgeLink(lp, legacy);
    }

    @Override protected void removePassenger(Entity passenger) {
        super.removePassenger(passenger);
        var lp = riderOf(passenger);
        if (lp != null && lp.func_184187_bx() == legacy) legacybridge.v1122.net.minecraft.entity.Entity.legacyBridgeUnlink(lp);
    }

    /** The legacy controlling passenger's modern entity (a boat's: its first rider); a player's client then moves this entity. */
    @Override public net.minecraft.world.entity.@org.jspecify.annotations.Nullable LivingEntity getControllingPassenger() {
        if (legacy == null) return null;
        var c = legacy.func_184179_bs();
        if (c == null) return null;
        for (var p : getPassengers()) if (p instanceof net.minecraft.world.entity.LivingEntity living && riderOf(p) == c) return living;
        return null;
    }

    /** The passenger sits where the legacy updatePassenger puts it, turning as it says (a boat turns its rider with it). */
    @Override protected void positionRider(Entity passenger, Entity.MoveFunction move) {
        var lp = riderOf(passenger);
        if (legacy == null || lp == null || !legacy.func_184196_w(lp)) { super.positionRider(passenger, move); return; }
        lp.func_70107_b(passenger.getX(), passenger.getY(), passenger.getZ());
        lp.field_70126_B = passenger.yRotO;
        lp.field_70177_z = passenger.getYRot();
        try { legacy.func_184232_k(lp); }
        catch (RuntimeException | LinkageError e) {
            if (FAILED.add(legacy.getClass().getName() + ":passenger")) LegacyBridgeMod.LOG.error("legacy entity {} failed to place its passenger (logged once)", legacy, e);
            super.positionRider(passenger, move);
            return;
        }
        // where the legacy code puts its passenger's feet (a player in a boat: 0.45 below the boat; today's boats seat it 0.41 below)
        move.accept(passenger, lp.field_70165_t, lp.field_70163_u, lp.field_70161_v);
        float turn = lp.field_70177_z - passenger.getYRot();
        if (turn != 0) { passenger.setYRot(lp.field_70177_z); passenger.yRotO += turn; passenger.setYHeadRot(passenger.getYHeadRot() + turn); }
    }

    /** Client-only: the local player's movement keys go to the boat it steers, as 1.12.2's EntityPlayerSP.updateRidden. */
    static final class Client {
        /** The legacy entity riding the local player ticks with that player's motion shared, so it can slow the fall. */
        static void carried(net.minecraft.world.entity.player.Player p, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp, legacybridge.v1122.net.minecraft.entity.Entity rider) {
            var m = p.getDeltaMovement();
            float fall = (float) p.fallDistance;
            LegacyPlayerTick.in(p, lp, m, fall);
            rider.func_70071_h_();
            LegacyPlayerTick.out(p, lp, m, fall, true);
        }

        static void steer(legacybridge.v1122.net.minecraft.entity.item.EntityBoat boat) {
            var p = net.minecraft.client.Minecraft.getInstance().player;
            if (p == null || !(p.getVehicle() instanceof LegacyBridgeEntity v) || v.legacy != boat) return;
            var k = p.input.keyPresses;
            boat.func_184442_a(k.left(), k.right(), k.forward(), k.backward());
        }
    }

    @Override public EntityDimensions getDimensions(Pose pose) {
        return legacy == null ? super.getDimensions(pose) : EntityDimensions.scalable(Math.max(legacy.field_70130_N, 0.01F), Math.max(legacy.field_70131_O, 0.01F));
    }

    /** The legacy entity's plain data parameters (chicken type, slime size...), server to client: 1.12.2's EntityDataManager sync. */
    private static final net.minecraft.network.syncher.EntityDataAccessor<String> LEGACY_DATA = SynchedEntityData.defineId(LegacyBridgeEntity.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    private String appliedData = "";
    /** A mob's arm swings and what it holds and wears (hands, then feet to head), server to client: 1.12.2's animation and equipment packets. */
    private static final net.minecraft.network.syncher.EntityDataAccessor<String> LEGACY_GEAR = SynchedEntityData.defineId(LegacyBridgeEntity.class, net.minecraft.network.syncher.EntityDataSerializers.STRING);
    private String appliedGear = "0";
    private final legacybridge.v1122.net.minecraft.item.ItemStack[] gearSent = new legacybridge.v1122.net.minecraft.item.ItemStack[6];
    private final String[] gearText = {"", "", "", "", "", ""};

    private String gear(legacybridge.v1122.net.minecraft.entity.EntityLivingBase l) {
        var out = new StringBuilder().append(l.legacyBridgeSwings);
        for (var slot : legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values()) {
            int i = slot.ordinal();
            var now = l.func_184582_a(slot);
            if (gearSent[i] == null || !legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(gearSent[i], now)) { // text only when it changed
                gearSent[i] = now.func_77946_l();
                gearText[i] = now.func_190926_b() ? "" : now.func_77955_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()).toString();
            }
            out.append('\u0001').append(gearText[i]);
        }
        return out.toString();
    }

    private void applyGear(legacybridge.v1122.net.minecraft.entity.EntityLivingBase l) {
        String d = entityData.get(LEGACY_GEAR);
        if (d.equals(appliedGear)) return;
        String[] now = d.split("\u0001", -1), before = appliedGear.split("\u0001", -1);
        appliedGear = d;
        if (!now[0].equals(before[0]) && before.length > 1) l.func_184609_a(legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND); // not for the swings before it came into view
        var slots = legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values();
        for (int i = 0; i < slots.length && i + 1 < now.length; i++) {
            if (i + 1 < before.length && now[i + 1].equals(before[i + 1])) continue;
            try { l.func_184201_a(slots[i], now[i + 1].isEmpty() ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.nbt.JsonToNBT.func_180713_a(now[i + 1]))); }
            catch (legacybridge.v1122.net.minecraft.nbt.NBTException e) { LegacyBridgeMod.LOG.warn("legacy entity {}: can't read what it wears: {}", l, now[i + 1]); }
        }
    }

    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) { builder.define(LEGACY_DATA, ""); builder.define(LEGACY_GEAR, "0"); }

    /** 1.12.2 also ran attackEntityFrom on the client that hit (the Aether's Slider picks the boss bar's boss there). */
    @Override public boolean hurtClient(DamageSource source) {
        if (legacy == null) return false;
        try { return legacy.func_70097_a(LegacyDamage.source(source), 1F); } // shortcut: the game tells no amount here
        catch (RuntimeException | LinkageError e) {
            if (FAILED.add(legacy.getClass().getName() + ":hurtClient")) LegacyBridgeMod.LOG.error("legacy entity {} failed on a hit seen by the client (logged once)", legacy, e);
            return false;
        }
    }

    /** Server: fire that catches it (a burning block, lava, Fire Aspect) or goes out is the legacy entity's. */
    @Override public void setRemainingFireTicks(int ticks) {
        super.setRemainingFireTicks(ticks);
        if (legacy != null && !level().isClientSide()) legacy.legacyBridgeFire = Math.max(0, ticks);
    }
    @Override public boolean fireImmune() { return legacy == null ? super.fireImmune() : legacy.func_70045_F(); }
    /** Server: a push from outside (a sprinting hit, Knockback, an explosion) moves the legacy entity, which leads. */
    @Override public void push(double x, double y, double z) {
        super.push(x, y, z);
        if (legacy != null && !level().isClientSide()) legacy.func_70024_g(x, y, z);
    }
    @Override public void makeStuckInBlock(net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.phys.Vec3 left) {
        if (legacy == null) return;
        legacy.field_70143_R = 0F;
        legacy.legacyBridgeStuck = new double[] {left.x, left.y, left.z};
    }

    /** Damage goes to the legacy entity (attackEntityFrom). */
    @Override public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        if (legacy == null || !legacy.func_70097_a(LegacyDamage.source(source), damage)) return false;
        // not a LivingEntity to the game, so it won't tell the weapon it hit
        if (source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK) && source.getDirectEntity() instanceof net.minecraft.world.entity.player.Player p && p.getMainHandItem().getItem() instanceof LegacyBridgeItem item)
            item.hit(p.getMainHandItem(), this, p);
        return true;
    }

    @Override protected void addAdditionalSaveData(ValueOutput out) {
        if (legacy == null) return;
        if (leashData != null && (leashData.leashHolder != null || leashData.delayedLeashInfo != null)) writeLeashData(out, leashData);
        try { out.store("legacy", CompoundTag.CODEC, (CompoundTag) LegacyNbt.toModern(legacy.func_189511_e(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()))); }
        catch (RuntimeException e) { LegacyBridgeMod.LOG.error("couldn't save legacy entity {}", legacy, e); }
    }

    @Override protected void readAdditionalSaveData(ValueInput in) {
        var tag = in.read("legacy", CompoundTag.CODEC).orElse(null);
        readLeashData(in);
        if (tag == null || legacy != null) return;
        var l = create();
        if (l == null) return;
        try { l.func_70020_e((legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) LegacyNbt.toLegacy(tag)); }
        catch (RuntimeException e) { LegacyBridgeMod.LOG.error("couldn't load legacy entity {}", l, e); }
        attach(l);
        fromLegacy();
    }
}
