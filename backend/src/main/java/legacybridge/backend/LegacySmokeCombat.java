package legacybridge.backend;

import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.entity.item.EntityItem;
import legacybridge.v1122.net.minecraft.entity.monster.EntityZombie;
import legacybridge.v1122.net.minecraft.util.DamageSource;
import legacybridge.v1122.net.minecraftforge.event.AnvilUpdateEvent;
import legacybridge.v1122.net.minecraftforge.event.entity.living.*;
import legacybridge.v1122.net.minecraftforge.event.entity.player.*;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.entity.EntityList;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.phys.AABB;

/** Smoke: legacy code and the base game fight each other (K36). Each part in its own check, and each hands back "ok" or what went wrong. */
final class LegacySmokeCombat {
    private LegacySmokeCombat() {}

    interface Check { String run() throws Throwable; }

    /** A player that can be hurt (FakePlayer can't). */
    static final class Victim extends net.neoforged.neoforge.common.util.FakePlayer {
        Victim(ServerLevel level, BlockPos at, long id) {
            super(level, new com.mojang.authlib.GameProfile(new UUID(0x1e9ac4b3L, id), "[LegacyBridgeV" + id + "]"));
            setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            snapTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0F, 0F);
        }
        @Override public boolean isInvulnerableTo(ServerLevel level, net.minecraft.world.damagesource.DamageSource source) { return false; }
        void raiseShield() {
            setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.SHIELD));
            startUsingItem(InteractionHand.OFF_HAND);
            useItemRemaining -= 20;
        }
        @Override public float getAttackStrengthScale(float partial) { return 1F; } // a fake player's swing never recovers
    }

    /** A 1.12.2 mod's handlers. */
    public static final class Listener {
        final List<String> seen = new ArrayList<>();
        boolean halve, cancel, soulbound, addDrop, xp, dig, carry, luck;
        final List<String> looting = new ArrayList<>();
        @SubscribeEvent public void onClone(PlayerEvent.Clone e) { // as Tinkers' soulbound: from the dead player's inventory into the new one's
            if (!carry) return;
            var from = e.getOriginal().field_71071_by.field_70462_a;
            seen.add("clone " + e.isWasDeath() + " " + (e.getOriginal() != e.getEntityPlayer()));
            for (int i = 0; i < from.size(); i++) {
                var s = (legacybridge.v1122.net.minecraft.item.ItemStack) from.get(i);
                if (s.func_77973_b() == legacybridge.v1122.net.minecraft.init.Items.field_151042_j && e.getEntityPlayer().field_71071_by.func_70441_a(s)) from.set(i, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
            }
        }
        @SubscribeEvent public void onLooting(legacybridge.v1122.net.minecraftforge.event.entity.living.LootingLevelEvent e) {
            if (!luck) return;
            looting.add("counted " + e.getLootingLevel());
            e.setLootingLevel(e.getLootingLevel() + 1);
        }
        @SubscribeEvent public void onHurt(LivingHurtEvent e) {
            var by = e.getSource().func_76346_g();
            var direct = e.getSource().func_76364_f();
            seen.add("hurt by " + (by == null ? "-" : by.getClass().getSimpleName()) + " with " + (direct == null ? "-" : direct.getClass().getSimpleName()) + (e.getSource().func_76347_k() ? " fire" : ""));
            if (halve) e.setAmount(e.getAmount() / 2F);
            if (cancel) e.setCanceled(true);
        }
        @SubscribeEvent public void onDeath(LivingDeathEvent e) { seen.add("death"); }
        @SuppressWarnings("unchecked")
        @SubscribeEvent public void onDrops(LivingDropsEvent e) {
            if (luck) looting.add("drops " + e.getLootingLevel());
            if (addDrop) e.getDrops().add(new EntityItem(e.getEntityLiving().field_70170_p, e.getEntityLiving().field_70165_t, e.getEntityLiving().field_70163_u, e.getEntityLiving().field_70161_v,
                    new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151166_bC))); // an emerald
        }
        @SubscribeEvent public void onPlayerDrops(PlayerDropsEvent e) { // as Tinkers' soulbound
            if (soulbound) e.getDrops().removeIf(o -> ((EntityItem) o).func_92059_d().func_77973_b() == legacybridge.v1122.net.minecraft.init.Items.field_151045_i && e.getEntityPlayer().field_71071_by.func_70441_a(((EntityItem) o).func_92059_d()));
        }
        @SubscribeEvent public void onXp(LivingExperienceDropEvent e) { if (xp) e.setDroppedExperience(40); }
        @SubscribeEvent public void onDig(PlayerEvent.BreakSpeed e) { if (dig) e.setNewSpeed(e.getOriginalSpeed() * 3F); }
        @SubscribeEvent public void onAnvil(AnvilUpdateEvent e) { if (e.getRight().func_77973_b() == legacybridge.v1122.net.minecraft.init.Items.field_151166_bC) e.setCanceled(true); }
    }

    static void run(ServerLevel level, BlockPos pos, Map<String, String> result) {
        level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true); // no peaceful: the zombies would vanish
        var listener = new Listener();
        legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.register(listener);
        try {
            check(result, "combatMobSeen", () -> mobSeen(level, pos));
            check(result, "thingsSeen", () -> thingsSeen(level, pos));
            check(result, "combatPlayerHurt", () -> playerHurt(level, pos, listener));
            check(result, "combatInventory", () -> inventory(level, pos));
            check(result, "combatMobMelee", () -> mobMelee(level, pos));
            check(result, "combatDrops", () -> drops(level, pos, listener));
            check(result, "combatSoulbound", () -> soulbound(level, pos, listener));
            check(result, "combatOther", () -> other(level, pos, listener));
            check(result, "combatTinkers", () -> tinkers(level, pos));
            check(result, "handTools", () -> handTools(level, pos));
            check(result, "combatThaumcraft", () -> thaumcraft(level, pos));
            check(result, "combatClone", () -> clone(level, pos, listener));
            check(result, "combatLooting", () -> looting(level, pos, listener));
            check(result, "mobCries", () -> cries(level, pos));
            check(result, "mobPaths", () -> paths(level, pos));
            check(result, "mobRevenge", () -> revenge(level, pos));
            check(result, "combatDeathWords", () -> deathWords(level, pos));
            check(result, "mobGear", () -> gear(level, pos));
            check(result, "serverParticles", () -> {
                int chest = Block.func_176210_f(((Block) Block.field_149771_c.func_82594_a(new legacybridge.v1122.net.minecraft.util.ResourceLocation("chest"))).func_176223_P());
                return LegacyParticles.options("HEART", 0, 0, 0, null) == net.minecraft.core.particles.ParticleTypes.HEART
                        && LegacyParticles.options("BLOCK_CRACK", 0, 0, 0, new int[] {chest}) instanceof net.minecraft.core.particles.BlockParticleOption b && b.getState().is(Blocks.CHEST) ? "ok" : "FAIL";
            });
        } finally {
            legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.unregister(listener);
            for (var e : level.getEntities((Entity) null, new AABB(pos).inflate(12), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
        }
    }

    private static void check(Map<String, String> result, String name, Check c) {
        String r;
        try { r = c.run(); } catch (Throwable t) { LegacyBridgeMod.LOG.error("SMOKE {} failed", name, t); r = "FAIL " + t; }
        result.put(name, r);
    }

    static <T extends net.minecraft.world.entity.Mob> T spawn(ServerLevel level, BlockPos pos, net.minecraft.world.entity.EntityType<T> type) {
        var m = type.create(level, EntitySpawnReason.COMMAND);
        m.setNoAi(true);
        m.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0F, 0F);
        m.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET)); // no burning in the sun
        level.addFreshEntity(m);
        return m;
    }

    /** What a wand, a torch or a teleporter does to a vanilla mob it finds near it. */
    private static String mobSeen(ServerLevel level, BlockPos pos) {
        var zombie = spawn(level, pos, EntityTypes.ZOMBIE);
        var drowned = spawn(level, pos.offset(2, 0, 0), EntityTypes.DROWNED);
        var world = LegacyWorlds.get(level);
        var box = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(pos.getX() - 1, pos.getY() - 1, pos.getZ() - 1, pos.getX() + 4, pos.getY() + 3, pos.getZ() + 2);
        var found = world.func_72872_a(EntityZombie.class, box);
        if (found.size() != 1) return "FAIL zombies found " + found;
        var view = (EntityZombie) found.get(0);
        if (world.func_72872_a(EntityZombie.class, box).get(0) != view || world.func_73045_a(zombie.getId()) != view) return "FAIL not the same stand-in twice";
        var newer = LegacyMobView.of(drowned);
        if (!newer.func_70662_br() || !(newer instanceof legacybridge.v1122.net.minecraft.entity.monster.IMob) || !world.func_72872_a(EntityLivingBase.class, box).contains(newer)) return "FAIL a drowned is " + newer;
        if (view.func_110143_aJ() != 20F || view.func_110138_aP() != 20F) return "FAIL health " + view.func_110143_aJ() + "/" + view.func_110138_aP();
        if (!view.func_70097_a(DamageSource.field_76376_m, 4F) || zombie.getHealth() != 16F || view.func_110143_aJ() != 16F) return "FAIL 4 magic damage left it at " + zombie.getHealth();
        view.func_70691_i(2F);
        if (zombie.getHealth() != 18F) return "FAIL healed by 2 to " + zombie.getHealth();
        view.field_70172_ad = 0; // hurtResistantTime: the next hit counts at once
        view.func_70097_a(new DamageSource("someModsOwn").func_76348_h(), 3F);
        if (zombie.getHealth() != 15F) return "FAIL a mod's own damage left it at " + zombie.getHealth();
        view.func_70015_d(5);
        if (!zombie.isOnFire() || !view.func_70027_ad()) return "FAIL setFire";
        view.func_70066_B();
        if (zombie.isOnFire()) return "FAIL extinguish";
        view.func_70690_d(new legacybridge.v1122.net.minecraft.potion.PotionEffect(legacybridge.v1122.net.minecraft.init.MobEffects.field_76421_d, 200, 1));
        if (!zombie.hasEffect(net.minecraft.world.effect.MobEffects.SLOWNESS)) return "FAIL no slowness";
        zombie.setDeltaMovement(0, 0, 0);
        LegacyMobView.of(zombie);
        view.field_70159_w += 0.5; // the interdiction torch pushes
        LegacyMobView.tick(level);
        if (Math.abs(zombie.getDeltaMovement().x - 0.5) > 1e-6) return "FAIL pushed to " + zombie.getDeltaMovement();
        view.func_70634_a(pos.getX() + 1.5, pos.getY(), pos.getZ() + 1.5);
        LegacyMobView.tick(level);
        if (Math.abs(zombie.getX() - pos.getX() - 1.5) > 1e-6) return "FAIL teleported to " + zombie.position();
        view.func_70106_y();
        LegacyMobView.tick(level);
        drowned.discard();
        if (!zombie.isRemoved()) return "FAIL setDead left it";
        var cow = LegacyMobView.standIn(EntityTypes.COW.create(level, EntitySpawnReason.COMMAND));
        cow.func_70107_b(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        cow.legacyBridgeModern = null;
        if (!world.func_72838_d(cow)) return "FAIL a cow made by a mod didn't spawn";
        return "ok";
    }

    /** Carts, boats, orbs, paintings and frames: a mod finds them, and what it does to them happens to the real ones. */
    private static String thingsSeen(ServerLevel level, BlockPos pos) {
        var world = LegacyWorlds.get(level);
        var reason = EntitySpawnReason.COMMAND;
        var wall = pos.above(4);
        for (int x = 0; x < 4; x++) level.setBlockAndUpdate(wall.offset(x, 0, 0), Blocks.STONE.defaultBlockState());
        var south = Direction.SOUTH;
        var frame = new net.minecraft.world.entity.decoration.ItemFrame(level, wall.south(), south);
        frame.setItem(new ItemStack(Items.DIAMOND), false);
        var variant = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.PAINTING_VARIANT).getOrThrow(net.minecraft.world.entity.decoration.painting.PaintingVariants.ALBAN);
        var painting = new net.minecraft.world.entity.decoration.painting.Painting(level, wall.offset(1, 0, 1), south, variant);
        var cart = EntityTypes.CHEST_MINECART.create(level, reason);
        var boat = EntityTypes.OAK_BOAT.create(level, reason);
        var orb = new net.minecraft.world.entity.ExperienceOrb(level, 0, 0, 0, 7);
        for (var m : new Entity[] {cart, boat, orb}) { m.setNoGravity(true); m.snapTo(pos.getX() + 0.5, pos.getY() + 4.2, pos.getZ() + 3.5, 0F, 0F); }
        for (var m : new Entity[] {frame, painting, cart, boat, orb}) level.addFreshEntity(m);
        try {
            var box = new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(pos.getX() - 1, pos.getY() + 3, pos.getZ() - 1, pos.getX() + 5, pos.getY() + 6, pos.getZ() + 5);
            for (Class<?> c : new Class<?>[] {legacybridge.v1122.net.minecraft.entity.item.EntityItemFrame.class, legacybridge.v1122.net.minecraft.entity.item.EntityPainting.class, legacybridge.v1122.net.minecraft.entity.item.EntityMinecart.class,
                    legacybridge.v1122.net.minecraft.entity.item.EntityBoat.class, EntityXPOrb.class})
                if (world.func_72872_a(c, box).size() != 1) return "FAIL " + c.getSimpleName() + " seen: " + world.func_72872_a(c, box);
            var f = (legacybridge.v1122.net.minecraft.entity.item.EntityItemFrame) world.func_73045_a(frame.getId());
            var p = (legacybridge.v1122.net.minecraft.entity.item.EntityPainting) world.func_73045_a(painting.getId());
            var c = (legacybridge.v1122.net.minecraft.entity.item.EntityMinecart) world.func_73045_a(cart.getId());
            var o = (EntityXPOrb) world.func_73045_a(orb.getId());
            if (o.func_70526_d() != 7) return "FAIL the orb is worth " + o.func_70526_d();
            if (LegacyStacks.toModern(c.getCartItem()).getItem() != Items.CHEST_MINECART) return "FAIL cart item " + c.getCartItem();
            LegacyMobView.tick(level);
            if (!frame.blockPosition().equals(wall.south()) || frame.isRemoved() || painting.isRemoved()) return "FAIL looking at a frame moved it";
            // a copy through 1.12.2's own saved form (BuildCraft's builder), two blocks along
            for (var e : new legacybridge.v1122.net.minecraft.entity.EntityHanging[] {f, p}) {
                var nbt = e.func_189511_e(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
                nbt.func_74778_a("id", EntityList.func_191301_a(e).toString());
                nbt.func_74768_a("TileX", nbt.func_74762_e("TileX") + 2);
                var copy = EntityList.func_75615_a(nbt, world);
                if (copy == null || !world.func_72838_d(copy)) return "FAIL " + e + " not put up again";
            }
            var area = new AABB(wall).inflate(4);
            var frames = level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class, area, m -> m != frame);
            var paintings = level.getEntitiesOfClass(net.minecraft.world.entity.decoration.painting.Painting.class, area, m -> m != painting);
            if (frames.size() != 1 || !frames.get(0).getItem().is(Items.DIAMOND) || !frames.get(0).getPos().equals(wall.offset(2, 0, 1)) || frames.get(0).getDirection() != south) return "FAIL frame copied as " + frames;
            if (paintings.size() != 1 || !paintings.get(0).getVariant().equals(variant) || !paintings.get(0).getPos().equals(wall.offset(3, 0, 1))) return "FAIL painting copied as " + paintings;
            // the first hit takes the item out, the second the frame, as the game itself does it
            if (!f.func_70097_a(DamageSource.field_76377_j, 1F) || !frame.getItem().isEmpty() || frame.isRemoved()) return "FAIL first hit on the frame: " + frame.getItem();
            if (!f.func_70097_a(DamageSource.field_76377_j, 1F) || !frame.isRemoved()) return "FAIL second hit left the frame";
            c.field_70159_w += 0.25;
            o.func_70106_y();
            if (!world.func_72872_a(EntityXPOrb.class, box).isEmpty() || !orb.isRemoved()) return "FAIL a taken orb is still there";
            LegacyMobView.tick(level);
            if (Math.abs(cart.getDeltaMovement().x - 0.25) > 1e-6) return "FAIL cart pushed to " + cart.getDeltaMovement();
            return "ok";
        } finally {
            for (var m : level.getEntities((Entity) null, new AABB(wall).inflate(4), m -> !(m instanceof net.minecraft.world.entity.LivingEntity))) m.discard();
            for (int x = 0; x < 4; x++) level.removeBlock(wall.offset(x, 0, 0), false);
        }
    }

    private static String playerHurt(ServerLevel level, BlockPos pos, Listener listener) {
        var p = new Victim(level, pos, 1);
        var lp = LegacyMenus.player(p);
        var bad = new ArrayList<String>();
        listener.seen.clear();
        if (!lp.func_70097_a(DamageSource.field_76376_m, 4F) || p.getHealth() != 16F || lp.func_110143_aJ() != 16F) bad.add("4 magic damage: " + p.getHealth());
        lp.func_70691_i(3F);
        if (p.getHealth() != 19F) bad.add("healed by 3: " + p.getHealth());
        p.damageCooldownTime = 0;
        listener.halve = true;
        var zombie = spawn(level, pos.offset(1, 0, 0), EntityTypes.ZOMBIE);
        p.hurtServer(level, level.damageSources().mobAttack(zombie), 6F);
        if (p.getHealth() != 16F) bad.add("a zombie's 6, halved by a mod: from 19 to " + p.getHealth());
        p.hurtServer(level, level.damageSources().mobAttack(zombie), 6F);
        if (p.getHealth() != 16F) bad.add("the same 6 again while blinking: to " + p.getHealth());
        listener.halve = false;
        p.damageCooldownTime = 0;
        p.raiseShield();
        var behind = spawn(level, pos.offset(0, 0, 1), EntityTypes.ZOMBIE); // in front: the player looks south
        p.hurtServer(level, level.damageSources().mobAttack(behind), 6F); // no event
        behind.discard();
        p.stopUsingItem();
        if (p.getHealth() != 16F) bad.add("6 on a raised shield: to " + p.getHealth());
        var seen = new ArrayList<>(listener.seen);
        p.damageCooldownTime = 0;
        listener.cancel = true;
        p.hurtServer(level, level.damageSources().mobAttack(zombie), 2F);
        listener.cancel = false;
        p.hurtServer(level, level.damageSources().mobAttack(zombie), 2F); // the cancelled one counted as a hit
        if (p.getHealth() != 16F || p.damageCooldownTime != 20) bad.add("2 cancelled, 2 again: to " + p.getHealth() + ", blinking " + p.damageCooldownTime);
        p.hurtServer(level, level.damageSources().mobAttack(zombie), 5F); // 3 more than it
        if (p.getHealth() != 13F) bad.add("then 5: to " + p.getHealth());
        listener.seen.clear();
        listener.seen.addAll(seen);
        p.damageCooldownTime = 0;
        var arrow = EntityTypes.ARROW.create(level, EntitySpawnReason.COMMAND);
        p.hurtServer(level, level.damageSources().arrow(arrow, zombie), 1F);
        p.damageCooldownTime = 0;
        p.hurtServer(level, level.damageSources().onFire(), 1F);
        p.hurtServer(level, level.damageSources().onFire(), 1F); // still blinking: no second event
        zombie.discard();
        if (!listener.seen.toString().equals("[hurt by - with -, hurt by EntityZombie with EntityZombie, hurt by EntityZombie with EntityTippedArrow, hurt by - with - fire]")) bad.add("events " + listener.seen);
        return bad.isEmpty() ? "ok" : "FAIL " + bad;
    }

    /** What legacy code does to the inventory never costs or doubles an item it can't see, also inside other legacy code or after a death. */
    private static String inventory(ServerLevel level, BlockPos pos) {
        var p = new Victim(level, pos, 8);
        var lp = LegacyMenus.player(p);
        var bad = new ArrayList<String>();
        p.getInventory().setItem(0, new ItemStack(Items.DIAMOND));
        p.getInventory().setItem(1, new ItemStack(Items.NETHERITE_PICKAXE)); // an empty slot to 1.12.2
        java.util.function.Supplier<String> has = () -> p.getInventory().countItem(Items.DIAMOND) + " " + p.getInventory().countItem(Items.NETHERITE_PICKAXE) + " " + p.getInventory().countItem(Items.EMERALD) + " " + p.getInventory().countItem(Items.GOLD_INGOT);
        var emerald = legacybridge.v1122.net.minecraft.init.Items.field_151166_bC;
        var outer = LegacyMenus.syncInventory(p, lp);
        var inner = LegacyMenus.syncInventory(p, lp);
        lp.field_71071_by.func_70441_a(new legacybridge.v1122.net.minecraft.item.ItemStack(emerald)); // into the pickaxe's slot
        lp.field_71071_by.func_70441_a(new legacybridge.v1122.net.minecraft.item.ItemStack(emerald)); // into a free one
        LegacyMenus.applyInventory(p, lp, inner, -1);
        ((legacybridge.v1122.net.minecraft.item.ItemStack) lp.field_71071_by.field_70462_a.get(2)).func_190920_e(3); // the outer code goes on with it
        p.getInventory().setItem(3, new ItemStack(Items.GOLD_INGOT)); // given by the game meanwhile
        lp.field_71071_by.func_70441_a(new legacybridge.v1122.net.minecraft.item.ItemStack(emerald)); // into that slot
        LegacyMenus.applyInventory(p, lp, outer, -1);
        if (!has.get().equals("1 1 5 1")) bad.add("nested: " + has.get());
        LegacyMenus.close(lp, LegacyMenus.syncInventory(p, lp)); // code that failed or changed nothing
        p.getInventory().setItem(0, ItemStack.EMPTY);
        var after = LegacyMenus.syncInventory(p, lp);
        if (!lp.field_71071_by.func_70301_a(0).func_190926_b()) bad.add("an old stack is still there");
        lp.field_71071_by.func_70299_a(0, new legacybridge.v1122.net.minecraft.item.ItemStack(emerald, 9));
        p.setHealth(0F);
        LegacyMenus.applyInventory(p, lp, after, -1);
        if (!has.get().equals("0 1 5 1")) bad.add("changed by code that killed the player: " + has.get());
        p.setHealth(20F);
        var died = LegacyMenus.syncInventory(p, lp);
        p.setHealth(0F);
        var event = LegacyMenus.syncInventory(p, lp); // the death told to mods
        p.setHealth(1F); // one revives the player
        lp.field_71071_by.func_70299_a(9, new legacybridge.v1122.net.minecraft.item.ItemStack(emerald, 2));
        LegacyMenus.applyInventory(p, lp, event, -1);
        LegacyMenus.applyInventory(p, lp, died, -1);
        if (!has.get().equals("0 1 7 1")) bad.add("revived: " + has.get());
        if (lp.legacyBridgeOpen != null || lp.legacyBridgeSnapshot != null) bad.add("left open");
        return bad.isEmpty() ? "ok" : "FAIL " + bad;
    }

    /** A mod's mob bites a player (its attackEntityAsMob) and a real zombie. */
    private static String mobMelee(ServerLevel level, BlockPos pos) {
        var type = java.util.stream.Stream.of("aether_legacy:zephyr", "thaumcraft:pech", "thaumcraft:cultistknight")
                .map(id -> (Class<?>) EntityList.func_192839_a(id)).filter(c -> c != null).findFirst().orElse(null);
        var p = new Victim(level, pos, 2);
        var lp = LegacyMenus.player(p);
        if (type == null) return "ok (skipped: no mod mob loaded)";
        EntityLivingBase mob;
        try { mob = (EntityLivingBase) type.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(LegacyWorlds.get(level)); }
        catch (ReflectiveOperationException e) { return "FAIL " + e; }
        mob.func_70107_b(pos.getX() + 1.5, pos.getY(), pos.getZ() + 0.5);
        if (!LegacyWorlds.get(level).func_72838_d(mob)) return "FAIL " + type.getSimpleName() + " didn't spawn";
        lp.func_70097_a(DamageSource.func_76358_a(mob), 5F);
        float player = p.getHealth();
        var zombie = spawn(level, pos, EntityTypes.ZOMBIE);
        LegacyMobView.of(zombie).func_70097_a(DamageSource.func_76358_a(mob), 5F);
        float z = zombie.getHealth();
        zombie.discard();
        mob.func_70106_y();
        return player == 15F && z < 20F ? "ok" : "FAIL after 5 from a " + type.getSimpleName() + " the player has " + player + ", a zombie " + z;
    }

    private static String drops(ServerLevel level, BlockPos pos, Listener listener) {
        var zombie = spawn(level, pos, EntityTypes.ZOMBIE);
        zombie.setDropChance(EquipmentSlot.MAINHAND, 2F);
        zombie.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.COBBLED_DEEPSLATE, 3)); // 1.12.2 never had it: no mod sees it, it must still drop
        var p = new Victim(level, pos.offset(1, 0, 0), 3);
        listener.seen.clear();
        listener.addDrop = listener.xp = true;
        try { zombie.hurtServer(level, level.damageSources().playerAttack(p), 100F); } finally { listener.addDrop = listener.xp = false; }
        var near = new AABB(pos).inflate(3);
        int emerald = 0, deepslate = 0, xp = 0;
        for (var i : level.getEntitiesOfClass(ItemEntity.class, near)) { if (i.getItem().is(Items.EMERALD)) emerald += i.getItem().getCount(); if (i.getItem().is(Items.COBBLED_DEEPSLATE)) deepslate += i.getItem().getCount(); i.discard(); }
        for (var o : level.getEntitiesOfClass(net.minecraft.world.entity.ExperienceOrb.class, near)) { xp += o.getValue(); o.discard(); }
        return emerald == 1 && deepslate == 3 && xp > 5 && listener.seen.contains("death") ? "ok" : "FAIL emeralds " + emerald + ", deepslate " + deepslate + ", xp " + xp + ", events " + listener.seen;
    }

    private static String soulbound(ServerLevel level, BlockPos pos, Listener listener) {
        var p = new Victim(level, pos, 4);
        p.getInventory().setItem(3, new ItemStack(Items.DIAMOND, 2));
        p.getInventory().setItem(4, new ItemStack(Items.IRON_INGOT, 5));
        p.getInventory().setItem(5, new ItemStack(Items.COBBLED_DEEPSLATE, 6));
        listener.soulbound = true;
        // OpenBlocks takes a dead player's drops into a grave (it can't tell this one is fake), but not under keepInventory
        var rules = level.getGameRules();
        var keep = net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY;
        boolean was = rules.get(keep);
        rules.set(keep, true, level.getServer());
        try { // a fake player's die() does nothing: the drops as LivingEntity.dropAllDeathLoot makes them
            p.captureDrops(new ArrayList<>());
            p.getInventory().dropAll();
            var drops = p.captureDrops(null);
            if (!net.neoforged.neoforge.common.CommonHooks.onLivingDrops(p, level.damageSources().generic(), drops, false)) drops.forEach(level::addFreshEntity);
        } finally { listener.soulbound = false; rules.set(keep, was, level.getServer()); }
        var seen = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(8)).stream().map(i -> i.getItem() + " " + i.position()).toList();
        var left = p.getInventory().getNonEquipmentItems().stream().filter(i -> !i.isEmpty()).toList();
        int iron = 0, diamond = 0, deepslate = 0;
        for (var i : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3))) {
            if (i.getItem().is(Items.IRON_INGOT)) iron += i.getItem().getCount();
            if (i.getItem().is(Items.DIAMOND)) diamond += i.getItem().getCount();
            if (i.getItem().is(Items.COBBLED_DEEPSLATE)) deepslate += i.getItem().getCount();
            i.discard();
        }
        var again = new Victim(level, pos, 4);
        net.neoforged.neoforge.event.EventHooks.onPlayerClone(again, p, true);
        int kept = again.getInventory().countItem(Items.DIAMOND);
        return iron == 5 && diamond == 0 && deepslate == 6 && kept == 2 && again.getInventory().countItem(Items.IRON_INGOT) == 0 ? "ok"
                : "FAIL dropped iron " + iron + ", diamonds " + diamond + ", deepslate " + deepslate + "; after the respawn " + kept + " diamonds; all drops " + seen + "; still held " + left;
    }

    /** The first mod tool some mod item repairs, half worn, on a real anvil: one piece takes a quarter of the wear off. */
    private static String mended(net.minecraft.world.inventory.AnvilMenu menu) {
        var stacks = new ArrayList<legacybridge.v1122.net.minecraft.item.ItemStack>();
        for (var i : BuiltInRegistries.ITEM) if (i instanceof LegacyBridgeItem b) stacks.add(new legacybridge.v1122.net.minecraft.item.ItemStack(b.legacy()));
        for (var tool : stacks) if (tool.func_77984_f() && tool.func_77958_k() >= 8) for (var piece : stacks) {
            try { if (tool.func_77973_b() == piece.func_77973_b() || !tool.func_77973_b().func_82789_a(tool, piece)) continue; } catch (RuntimeException e) { continue; }
            int max = tool.func_77958_k();
            tool.func_77964_b(max / 2);
            menu.setItemName("");
            menu.getSlot(0).set(LegacyStacks.toModern(tool));
            menu.getSlot(1).set(LegacyStacks.toModern(piece));
            menu.createResult();
            var made = LegacyStacks.toLegacy(menu.getSlot(2).getItem());
            LegacyBridgeMod.LOG.info("SMOKE combat: anvil {} + {} = {} for {} levels", tool, piece, made, menu.getCost());
            return made != null && made.func_77973_b() == tool.func_77973_b() && made.func_77952_i() == max / 2 - max / 4 && menu.getCost() == 1 ? null : "anvil repair: " + tool + " + " + piece + " gave " + made + " for " + menu.getCost();
        }
        return null; // no mod here has one
    }

    private static String other(ServerLevel level, BlockPos pos, Listener listener) {
        var bad = new ArrayList<String>();
        var p = new Victim(level, pos, 5);
        var stone = Blocks.STONE.defaultBlockState();
        float plain = p.getDestroySpeed(stone, pos.below());
        listener.dig = true;
        float fast;
        try { fast = p.getDestroySpeed(stone, pos.below()); } finally { listener.dig = false; }
        if (plain <= 0 || Math.abs(fast - plain * 3) > 1e-4) bad.add("digging " + plain + " times 3 is " + fast);
        var menu = new net.minecraft.world.inventory.AnvilMenu(1, p.getInventory(), net.minecraft.world.inventory.ContainerLevelAccess.create(level, pos));
        p.setExperienceLevels(30);
        menu.getSlot(0).set(new ItemStack(Items.IRON_SWORD));
        menu.setItemName("a");
        boolean named = !menu.getSlot(2).getItem().isEmpty();
        menu.getSlot(1).set(new ItemStack(Items.EMERALD));
        menu.createResult();
        if (!named || !menu.getSlot(2).getItem().isEmpty()) bad.add("anvil: named " + named + ", cancelled result " + menu.getSlot(2).getItem());
        String mended = mended(menu);
        if (mended != null) bad.add(mended);
        return bad.isEmpty() ? "ok" : "FAIL " + bad;
    }

    /** Tinkers' own attack code on a real zombie, with the pickaxe the Tinkers check built. */
    private static String tinkers(ServerLevel level, BlockPos pos) {
        if (LegacySmokeTinkers.TOOL == null) return "ok (skipped: no Tinkers tool)";
        var p = new Victim(level, pos.offset(1, 0, 0), 6);
        var stack = LegacyStacks.toModern(LegacySmokeTinkers.TOOL);
        p.setItemInHand(InteractionHand.MAIN_HAND, stack);
        stack.forEachModifier(EquipmentSlot.MAINHAND, (a, m) -> { if (p.getAttribute(a) != null) p.getAttribute(a).addOrUpdateTransientModifier(m); }); // a fake player doesn't tick
        double damage = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        var zombie = spawn(level, pos, EntityTypes.ZOMBIE);
        zombie.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        int before = LegacyStacks.toLegacy(p.getMainHandItem()).func_77952_i();
        p.attack(zombie);
        int after = LegacyStacks.toLegacy(p.getMainHandItem()).func_77952_i();
        float lost = 20F - zombie.getHealth();
        zombie.discard();
        return damage > 2 && lost > 1.5F && after > before ? "ok" : "FAIL attack damage " + damage + ", the zombie lost " + lost + ", wear " + before + " to " + after;
    }

    /** Every mod's sword, hoe and shovel that leaves these to the base class: a sword hits like one, a hoe tills, a shovel makes a path. */
    private static String handTools(ServerLevel level, BlockPos pos) {
        var bad = new ArrayList<String>();
        var p = new Victim(level, pos.offset(1, 1, 0), 9);
        int swords = 0, tilled = 0, paths = 0;
        for (var item : BuiltInRegistries.ITEM) {
            if (!(item instanceof LegacyBridgeItem b)) continue;
            var l = b.legacy();
            var stack = new ItemStack(item);
            if (l instanceof legacybridge.v1122.net.minecraft.item.ItemSword) {
                swords++;
                double damage = 0;
                for (var m : stack.getAttributeModifiers().modifiers()) if (m.attribute().equals(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)) damage += m.modifier().amount();
                if (damage < 3) bad.add(item + " attack damage +" + damage);
            }
            boolean hoe = l instanceof legacybridge.v1122.net.minecraft.item.ItemHoe;
            if (!hoe && !(l instanceof legacybridge.v1122.net.minecraft.item.ItemSpade) || ownUse(l.getClass())) continue;
            level.setBlock(pos, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 2);
            p.setItemInHand(InteractionHand.MAIN_HAND, stack);
            var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(pos).add(0, 0.5, 0), Direction.UP, pos, false);
            p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND, hit));
            var now = level.getBlockState(pos).getBlock();
            if (now != (hoe ? Blocks.FARMLAND : Blocks.DIRT_PATH)) bad.add(item + " made " + now);
            else if (LegacyStacks.toLegacy(p.getMainHandItem()).func_77952_i() != 1) bad.add(item + " wear " + LegacyStacks.toLegacy(p.getMainHandItem()).func_77952_i());
            else if (hoe) tilled++; else paths++;
        }
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
        if (swords == 0 || tilled == 0 || paths == 0) bad.add("found " + swords + " swords, " + tilled + " hoes, " + paths + " shovels");
        return bad.isEmpty() ? "ok (" + swords + " swords, " + tilled + " hoes, " + paths + " shovels)" : "FAIL " + bad;
    }

    private static boolean ownUse(Class<?> c) {
        for (; !c.getName().startsWith("legacybridge."); c = c.getSuperclass()) for (var m : c.getDeclaredMethods()) if (m.getName().equals("func_180614_a")) return true;
        return false;
    }

    /** "Burnt" and "shot" are things a Thaumcraft player learns only by being hurt; two research lines wait for them. */
    private static String thaumcraft(ServerLevel level, BlockPos pos) throws Throwable {
        if (!legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("thaumcraft")) return "ok (skipped: no Thaumcraft)";
        var p = new Victim(level, pos, 7);
        var lp = LegacyMenus.player(p);
        var cl = ((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("thaumcraft", "thaumonomicon"))).legacy().getClass().getClassLoader();
        var caps = Class.forName("thaumcraft.api.capabilities.ThaumcraftCapabilities", true, cl);
        var player = legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class;
        var knowledge = caps.getMethod("getKnowledge", player).invoke(null, lp);
        var api = Class.forName("thaumcraft.api.capabilities.IPlayerKnowledge", true, cl);
        for (String r : new String[] {"BASEAUROMANCY", "FOCUSPROJECTILE"}) {
            api.getMethod("addResearch", String.class).invoke(knowledge, r);
            api.getMethod("setResearchStage", String.class, int.class).invoke(knowledge, r, 2);
        }
        var knows = caps.getMethod("knowsResearch", player, String[].class);
        p.hurtServer(level, level.damageSources().onFire(), 1F);
        p.damageCooldownTime = 0;
        var skeleton = spawn(level, pos.offset(1, 0, 0), EntityTypes.SKELETON);
        p.hurtServer(level, level.damageSources().arrow(EntityTypes.ARROW.create(level, EntitySpawnReason.COMMAND), skeleton), 1F);
        skeleton.discard();
        boolean fire = (boolean) knows.invoke(null, lp, new String[] {"f_onfire"}), arrow = (boolean) knows.invoke(null, lp, new String[] {"f_arrow"});
        var again = respawn(level, pos, p, 7); // Thaumcraft's Clone handler copies the old player's knowledge over the new one's
        var after = LegacyMenus.player(again);
        boolean kept = (boolean) knows.invoke(null, after, new String[] {"f_onfire"}) && (boolean) knows.invoke(null, after, new String[] {"BASEAUROMANCY"});
        return fire && arrow && kept ? "ok" : "FAIL learned from burning " + fire + ", from an arrow " + arrow + ", still known after the respawn " + kept;
    }

    /** The player after a death: a new object with the old one's id, as the game makes it. */
    private static Victim respawn(ServerLevel level, BlockPos pos, Victim old, long id) {
        var again = new Victim(level, pos, id);
        again.setId(old.getId());
        net.neoforged.neoforge.event.EventHooks.onPlayerClone(again, old, true);
        return again;
    }

    private static String clone(ServerLevel level, BlockPos pos, Listener listener) {
        var p = new Victim(level, pos, 10);
        LegacyMenus.player(p);
        p.getInventory().setItem(3, new ItemStack(Items.IRON_INGOT, 5));
        p.getInventory().setItem(4, new ItemStack(Items.DIAMOND, 2));
        listener.seen.clear();
        listener.carry = true;
        Victim again;
        try { again = respawn(level, pos, p, 10); } finally { listener.carry = false; }
        int iron = again.getInventory().countItem(Items.IRON_INGOT), diamond = again.getInventory().countItem(Items.DIAMOND);
        return iron == 5 && diamond == 2 && p.getInventory().isEmpty() && listener.seen.equals(List.of("clone true true")) ? "ok"
                : "FAIL after the respawn iron " + iron + ", diamonds " + diamond + ", left on the dead one " + !p.getInventory().isEmpty() + ", events " + listener.seen;
    }

    private static EntityLivingBase knight(ServerLevel level, BlockPos at) throws ReflectiveOperationException {
        Class<?> type = EntityList.func_192839_a("thaumcraft:cultistknight");
        if (type == null) return null;
        var mob = (EntityLivingBase) type.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(LegacyWorlds.get(level));
        mob.func_70012_b(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0F, 0F);
        return mob;
    }

    /** A Looting III sword counts on a mod's mob too, and what a handler makes of it reaches the drops. */
    private static String looting(ServerLevel level, BlockPos pos, Listener listener) throws Throwable {
        var mob = knight(level, pos.offset(1, 0, 0));
        if (mob == null) return "ok (skipped: no Thaumcraft)";
        var p = new Victim(level, pos, 11);
        var sword = new ItemStack(Items.IRON_SWORD);
        sword.enchant(level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.LOOTING), 3);
        p.setItemInHand(InteractionHand.MAIN_HAND, sword);
        var lp = LegacyMenus.player(p);
        LegacyWorlds.get(level).func_72838_d(mob);
        listener.looting.clear();
        listener.luck = true;
        try { mob.func_70097_a(DamageSource.func_76365_a(lp), 500F); } finally { listener.luck = false; mob.func_70106_y(); }
        return listener.looting.equals(List.of("counted 3", "drops 4")) ? "ok" : "FAIL " + listener.looting;
    }

    /** A mod's mob cries out when hit and when killed (1.12.2's base classes, unless it names its own). */
    private static String cries(ServerLevel level, BlockPos pos) throws Throwable {
        var mob = knight(level, pos);
        if (mob == null) return "ok (skipped: no Thaumcraft)";
        LegacyWorlds.get(level).func_72838_d(mob);
        var heard = new ArrayList<String>();
        java.util.function.Consumer<net.neoforged.neoforge.event.PlayLevelSoundEvent.AtPosition> ear = e -> { if (e.getSound() != null) heard.add(e.getSound().value().location().getPath()); };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(ear);
        try {
            mob.func_70097_a(DamageSource.field_76377_j, 1F);
            mob.field_70172_ad = 0;
            mob.func_70097_a(DamageSource.field_76377_j, 500F);
        } finally { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(ear); mob.func_70106_y(); }
        return heard.equals(List.of("entity.hostile.hurt", "entity.hostile.death")) ? "ok" : "FAIL heard " + heard;
    }

    /** A mod's own damage kills with its own words; the game's kinds keep the game's. */
    private static String deathWords(ServerLevel level, BlockPos pos) {
        if (!legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_94522_b("death.attack.taint")) return "ok (skipped: no Thaumcraft)";
        var bad = new ArrayList<String>();
        for (var name : new String[] {"taint", "wither"}) {
            var p = new Victim(level, pos, name.equals("taint") ? 14 : 15); // two fake players with one id would be mixed up
            var lp = LegacyMenus.player(p);
            lp.func_70097_a(new DamageSource(name).func_76348_h(), 1F);
            var last = p.getLastDamageSource();
            var said = last == null ? "nothing" : last.getLocalizedDeathMessage(p).getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t ? t.getKey() : "no key";
            if (!said.equals("death.attack." + name)) bad.add(name + " said " + said);
        }
        return bad.isEmpty() ? "ok" : "FAIL " + bad;
    }

    /** A mod's mob drops its gear by its own chances, never for a fall; at the hardest it often wears enchanted gear, at the easiest none. */
    private static String gear(ServerLevel level, BlockPos pos) throws Throwable {
        var knight = (EntityLiving) knight(level, pos);
        if (knight == null) return "ok (skipped: no Thaumcraft)";
        var chest = legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.CHEST;
        var bad = new ArrayList<String>();
        for (float hard : new float[] {0F, 1F}) {
            int enchanted = 0;
            for (int i = 0; i < 40; i++) {
                var mob = (EntityLiving) knight(level, pos);
                mob.func_184201_a(chest, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151030_Z)); // iron
                var enchant = EntityLiving.class.getDeclaredMethod("func_180483_b", legacybridge.v1122.net.minecraft.world.DifficultyInstance.class);
                enchant.setAccessible(true);
                java.lang.invoke.MethodHandles.privateLookupIn(EntityLiving.class, java.lang.invoke.MethodHandles.lookup())
                        .unreflectSpecial(enchant, EntityLiving.class).invoke(mob, new legacybridge.v1122.net.minecraft.world.DifficultyInstance(hard)); // the knight's own does nothing
                if (mob.func_184582_a(chest).func_77948_v()) enchanted++;
            }
            if (hard == 0 ? enchanted != 0 : enchanted < 5 || enchanted > 35) bad.add("difficulty " + hard + ": " + enchanted + " of 40 enchanted"); // half of them on average
        }
        for (boolean byPlayer : new boolean[] {true, false}) {
            var mob = (EntityLiving) knight(level, pos);
            for (var slot : legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.values()) {
                mob.func_184201_a(slot, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
                mob.func_184642_a(slot, 0F);
            }
            mob.func_184201_a(chest, new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151030_Z));
            mob.func_184642_a(chest, 1F);
            LegacyWorlds.get(level).func_72838_d(mob);
            mob.func_70097_a(byPlayer ? DamageSource.func_76365_a(LegacyMenus.player(new Victim(level, pos, 13))) : DamageSource.field_76377_j, 500F);
            var dropped = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3), i -> i.getItem().is(Items.IRON_CHESTPLATE));
            if (dropped.size() != (byPlayer ? 1 : 0)) bad.add("killed by " + (byPlayer ? "a player" : "nobody") + ": dropped " + dropped.size());
            dropped.forEach(Entity::discard);
            mob.func_70106_y();
        }
        return bad.isEmpty() ? "ok" : "FAIL " + bad;
    }

    /** K36: a zombie hits back and a skeleton shoots back at the mod mob that hurt them, a golem hunts it unprovoked, a cow and an unhurt zombie leave it be. */
    private static String revenge(ServerLevel level, BlockPos pos) throws Throwable {
        if (knight(level, pos) == null) return "ok (skipped: no Thaumcraft)";
        var bad = new ArrayList<String>();
        record Case(net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.Mob> type, boolean hurt, boolean fights) {}
        for (var c : List.of(new Case(EntityTypes.ZOMBIE, true, true), new Case(EntityTypes.SKELETON, true, true), new Case(EntityTypes.IRON_GOLEM, false, true),
                new Case(EntityTypes.ZOMBIE, false, false), new Case(EntityTypes.COW, true, false))) {
            var foe = knight(level, pos.offset(4, 0, 0));
            LegacyWorlds.get(level).func_72838_d(foe);
            var mob = spawn(level, pos, c.type());
            if (c.type() == EntityTypes.SKELETON) mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
            mob.setNoAi(false);
            if (c.hurt()) LegacyMobView.of(mob).func_70097_a(DamageSource.func_76358_a(foe), 1F);
            float before = foe.func_110143_aJ();
            for (int i = 0; i < 200 && foe.func_110143_aJ() == before; i++) {
                mob.tick();
                for (var arrow : level.getEntitiesOfClass(net.minecraft.world.entity.projectile.arrow.AbstractArrow.class, new AABB(pos).inflate(12))) arrow.tick();
            }
            boolean fought = foe.func_110143_aJ() < before;
            if (fought != c.fights()) bad.add(mob.getType().toShortString() + (c.hurt() ? " hurt" : "") + " fought " + fought + " from " + mob.position().subtract(pos.getX(), pos.getY(), pos.getZ()));
            foe.func_70106_y();
            mob.discard();
        }
        return bad.isEmpty() ? "ok" : "FAIL " + bad;
    }

    /** K26: paths go round water and fire, and a cultist walks through a shut wooden door, opening and closing it (the mod's own OpenDoor goal). */
    private static String paths(ServerLevel level, BlockPos pos) throws Throwable {
        var at = pos.offset(0, 0, 1);
        if (knight(level, at) == null) return "ok (skipped: no Thaumcraft)";
        var bad = new ArrayList<String>();
        var goal = at.offset(6, 0, 0);
        for (var block : new net.minecraft.world.level.block.Block[] {Blocks.WATER, Blocks.FIRE}) {
            var mid = at.offset(3, 0, 0);
            level.setBlock(mid, block.defaultBlockState(), 2);
            var mob = (EntityLiving) knight(level, at);
            var path = mob.func_70661_as().func_75488_a(goal.getX() + 0.5, goal.getY(), goal.getZ() + 0.5);
            boolean through = path == null, arrived = false;
            for (int i = 0; path != null && i < path.func_75874_d(); i++) {
                var n = path.func_75877_a(i);
                if (n.field_75839_a == mid.getX() && n.field_75838_c == mid.getZ()) through = true;
                if (n.field_75839_a == goal.getX() && n.field_75838_c == goal.getZ()) arrived = true;
            }
            if (through || !arrived) bad.add(block + ": no path or through it " + through + ", arrived " + arrived);
            level.setBlock(mid, Blocks.AIR.defaultBlockState(), 2);
        }
        var wall = at.offset(3, 0, 0);
        for (int z = -3; z <= 5; z++) for (int y = 0; y <= 3; y++) level.setBlock(wall.offset(0, y, z), Blocks.STONE.defaultBlockState(), 2);
        var door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.EAST);
        level.setBlock(wall, door, 2);
        level.setBlock(wall.above(), door.setValue(DoorBlock.HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), 2);
        var mob = (EntityLiving) knight(level, at);
        boolean has = mob.field_70714_bg.field_75782_a.stream().anyMatch(t -> ((legacybridge.v1122.net.minecraft.entity.ai.EntityAITasks.EntityAITaskEntry) t).field_75733_a instanceof legacybridge.v1122.net.minecraft.entity.ai.EntityAIOpenDoor);
        mob.field_70714_bg.field_75782_a.clear(); // only the door goal: its wandering would change the path
        mob.field_70715_bh.field_75782_a.clear();
        mob.field_70714_bg.func_75776_a(1, new legacybridge.v1122.net.minecraft.entity.ai.EntityAIOpenDoor(mob, true));
        LegacyWorlds.get(level).func_72838_d(mob);
        mob.func_70661_as().func_75492_a(goal.getX() + 0.5, goal.getY(), goal.getZ() + 0.5, 1.0);
        boolean opened = false;
        for (int i = 0; i < 200; i++) {
            mob.func_70071_h_();
            opened |= level.getBlockState(wall).getValue(DoorBlock.OPEN);
        }
        boolean shut = !level.getBlockState(wall).getValue(DoorBlock.OPEN);
        if (!has || !opened || !shut || mob.field_70165_t < wall.getX() + 1)
            bad.add("door: knight has the goal " + has + ", opened " + opened + ", shut again " + shut + ", got to x " + (mob.field_70165_t - at.getX()) + " (door at 3)");
        mob.func_70106_y();
        for (int z = -3; z <= 5; z++) for (int y = 0; y <= 3; y++) level.setBlock(wall.offset(0, y, z), Blocks.AIR.defaultBlockState(), 2);
        return bad.isEmpty() ? "ok" : "FAIL " + bad;
    }
}
