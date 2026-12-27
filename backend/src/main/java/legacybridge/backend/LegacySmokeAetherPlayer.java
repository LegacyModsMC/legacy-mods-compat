package legacybridge.backend;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

/**
 * The Aether's player side on the server (the real-client half is LegacyMpAetherPlayer): its advancements and start-up loot are loaded, life
 * shards stop at ten hearts and are saved, a flying cow gives milk, a sheepuff is sheared, two fed phygs breed and a moa egg hatches.
 */
final class LegacySmokeAetherPlayer {
    private LegacySmokeAetherPlayer() {}

    static final Map<String, Object> RESULT = new LinkedHashMap<>();
    private static final BlockPos FLOOR = new BlockPos(-904, 100, 600);
    private static ServerLevel level;

    private static ItemStack item(String name) { return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(name))); }

    static void start(ServerLevel l) {
        if (!legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("aether_legacy")) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: The Aether not loaded"); return; }
        level = l;
        try {
            l.setChunkForced(FLOOR.getX() >> 4, FLOOR.getZ() >> 4, true);
            l.getChunk(FLOOR);
            for (BlockPos p : BlockPos.betweenClosed(FLOOR.offset(-5, 0, -5), FLOOR.offset(5, 4, 5)))
                l.setBlock(p, p.getY() == FLOOR.getY() ? Blocks.STONE.defaultBlockState() : p.getY() < FLOOR.getY() + 3 && (Math.abs(p.getX() - FLOOR.getX()) == 5 || Math.abs(p.getZ() - FLOOR.getZ()) == 5) ? Blocks.GLASS.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            l.getEntitiesOfClass(LegacyBridgeEntity.class, area()).forEach(net.minecraft.world.entity.Entity::discard); // the smoke world is kept
            l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area()).forEach(net.minecraft.world.entity.Entity::discard);

            var server = l.getServer();
            long advancements = server.getAdvancements().getAllAdvancements().stream().filter(a -> a.id().getNamespace().equals("aether_legacy")).count();
            RESULT.put("advancements", advancements);
            var loot = server.reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, Identifier.parse("aether_legacy:travel/enter_aether")));
            var gift = loot.getRandomItems(new net.minecraft.world.level.storage.loot.LootParams.Builder(l).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.EMPTY));
            RESULT.put("startLoot", gift.stream().map(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).toString()).sorted().toList().toString());

            var p = net.neoforged.neoforge.common.util.FakePlayerFactory.get(l, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "[LegacyBridgeAether]"));
            p.snapTo(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, 0F, 0F);
            p.setItemInHand(InteractionHand.MAIN_HAND, item("aether_legacy:life_shard").copyWithCount(1));
            for (int i = 0; i < 11; i++) {
                if (p.getMainHandItem().isEmpty()) p.setItemInHand(InteractionHand.MAIN_HAND, item("aether_legacy:life_shard"));
                p.getMainHandItem().use(l, p, InteractionHand.MAIN_HAND);
            }
            RESULT.put("shardHealth", p.getMaxHealth());
            RESULT.put("shardLeft", p.getMainHandItem().getCount());
            LegacyPlayerCaps.save(p);
            RESULT.put("saved", String.valueOf(LegacyPlayerCaps.SAVED == null ? null : p.getData(LegacyPlayerCaps.SAVED)));

            var again = net.neoforged.neoforge.common.util.FakePlayerFactory.get(l, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "[LegacyBridgeAether2]"));
            if (LegacyPlayerCaps.SAVED != null) again.setData(LegacyPlayerCaps.SAVED, p.getData(LegacyPlayerCaps.SAVED).copy()); // as a relog reads it
            LegacyMenus.player(again);
            LegacyPlayerCaps.save(again);
            RESULT.put("reloaded", String.valueOf(LegacyPlayerCaps.SAVED == null ? null : again.getData(LegacyPlayerCaps.SAVED)));

            var cow = spawn("passive.mountable.EntityFlyingCow", 2, 2);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.BUCKET));
            cow.interact(p, InteractionHand.MAIN_HAND, cow.position());
            RESULT.put("milk", BuiltInRegistries.ITEM.getKey(p.getMainHandItem().getItem()).toString());

            var sheep = spawn("passive.EntitySheepuff", -2, 2);
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.SHEARS));
            sheep.interact(p, InteractionHand.MAIN_HAND, sheep.position());

            for (int i = 0; i < 2; i++) {
                var phyg = spawn("passive.mountable.EntityPhyg", i, -2);
                p.setItemInHand(InteractionHand.MAIN_HAND, item("aether_legacy:blue_berry"));
                phyg.interact(p, InteractionHand.MAIN_HAND, phyg.position());
            }

            p.getAbilities().instabuild = true; // 1.12.2: a creative egg hatches a grown moa at once
            var egg = item("aether_legacy:moa_egg");
            var type = new net.minecraft.nbt.CompoundTag(); // which moa it is: every egg in 1.12.2 names one
            type.putInt("typeId", 0);
            egg.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(type));
            p.setItemInHand(InteractionHand.MAIN_HAND, egg);
            var at = FLOOR.offset(-3, 0, -3);
            egg.useOn(new net.minecraft.world.item.context.UseOnContext(p, InteractionHand.MAIN_HAND,
                    new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(at).add(0, 0.5, 0), net.minecraft.core.Direction.UP, at, false)));
            p.getAbilities().instabuild = false;
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("smoke aetherPlayer failed", e);
            RESULT.put("status", "FAIL " + e);
        }
    }

    private static net.minecraft.server.level.ServerPlayer wearer;
    private static Object worn; // the wearer's IAccessoryInventory

    /** Wears just this one accessory, then runs the player's tick as the server would. */
    private static void wear(String name, int damage) throws ReflectiveOperationException {
        for (int i = 0; i < 8; i++) worn.getClass().getMethod("func_70299_a", int.class, legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(worn, i, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
        if (name == null) return;
        var stack = LegacyStacks.toLegacy(item("aether_legacy:" + name));
        stack.func_77964_b(damage);
        if (!(boolean) worn.getClass().getMethod("setAccessorySlot", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(worn, stack)) throw new IllegalStateException(name + " didn't go into its slot");
    }

    private static int accessorySlot() throws ReflectiveOperationException {
        for (int i = 0; i < 8; i++)
            if (!((legacybridge.v1122.net.minecraft.item.ItemStack) worn.getClass().getMethod("func_70301_a", int.class).invoke(worn, i)).func_190926_b()) return i;
        return -1;
    }

    private static void tick() {
        wearer.tickCount++;
        LegacyPlayerTick.onServer(wearer, true);
    }

    /** What the worn accessories do, on a player standing on the floor. */
    private static void effects(ServerLevel l) throws ReflectiveOperationException {
        var p = wearer = net.neoforged.neoforge.common.util.FakePlayerFactory.get(l, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "[LegacyBridgeAetherW]"));
        p.snapTo(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, 0F, 0F);
        p.setOnGround(true);
        var lp = LegacyMenus.player(p);
        Class<?> api = null;
        for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered())
            if (r.type().getName().startsWith("com.gildedgames.the_aether.")) api = Class.forName("com.gildedgames.the_aether.api.AetherAPI", true, r.type().getClassLoader());
        Object aether = api.getMethod("get", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class).invoke(api.getMethod("getInstance").invoke(null), lp);
        worn = aether.getClass().getMethod("getAccessoryInventory").invoke(aether);
        var at = p.blockPosition();
        var broken = new java.util.ArrayList<String>();

        wear(null, 0); tick();
        float bare = p.getDestroySpeed(Blocks.STONE.defaultBlockState(), at.below());
        wear("zanite_ring", 50);
        float zanite = p.getDestroySpeed(Blocks.STONE.defaultBlockState(), at.below());
        if (!(zanite > bare * 1.5F)) broken.add("zanite ring digs " + zanite + " against " + bare);

        wear("iron_bubble", 0); p.setAirSupply(100); tick();
        if (p.getAirSupply() != 0) broken.add("iron bubble air " + p.getAirSupply());

        wear("invisibility_cape", 0); tick();
        boolean hidden = p.isInvisible();
        wear(null, 0); tick();
        if (!hidden || p.isInvisible()) broken.add("invisibility cape: hidden " + hidden + ", after taking it off " + p.isInvisible());

        wear("agility_cape", 0); tick();
        if (p.maxUpStep() < 1F) broken.add("agility cape step " + p.maxUpStep());
        wear(null, 0); tick();

        wear("regeneration_stone", 0); p.setHealth(10F); tick();
        if (!p.hasEffect(net.minecraft.world.effect.MobEffects.REGENERATION)) broken.add("no regeneration from the stone");
        p.removeAllEffects();

        wear("golden_feather", 0); p.fallDistance = 10; tick();
        if (p.fallDistance > 0) broken.add("golden feather left fall distance " + p.fallDistance);

        l.setBlock(at.east(), Blocks.WATER.defaultBlockState(), 2);
        wear("ice_ring", 0); tick();
        if (!l.getBlockState(at.east()).is(Blocks.ICE)) broken.add("ice ring left " + l.getBlockState(at.east()).getBlock());
        l.setBlock(at.east(), Blocks.AIR.defaultBlockState(), 2);

        wear("repulsion_shield", 0); p.setHealth(20F);
        var arrow = new net.minecraft.world.entity.projectile.arrow.Arrow(net.minecraft.world.entity.EntityTypes.ARROW, l);
        arrow.snapTo(p.getX() + 2, p.getY() + 1, p.getZ(), 0F, 0F);
        arrow.setDeltaMovement(-0.5, 0, 0);
        l.addFreshEntity(arrow);
        if (p.hurtServer(l, l.damageSources().arrow(arrow, null), 4F) || p.getHealth() < 20F) broken.add("repulsion shield let an arrow hurt: health " + p.getHealth());
        tick();
        if (!(arrow.getDeltaMovement().x > 0) || arrow.getOwner() != p) broken.add("repulsion shield didn't turn a vanilla arrow: motion " + arrow.getDeltaMovement() + ", owner " + arrow.getOwner());
        arrow.discard();
        var shot = spawn("projectile.EntityZephyrSnowball", 2, 0);
        var ball = shot.legacy();
        ball.field_70159_w = -0.5;
        tick();
        if (!(ball.field_70159_w > 0)) broken.add("repulsion shield didn't turn a zephyr's snowball: motion " + ball.field_70159_w);
        shot.discard();
        wear(null, 0);

        wear("zanite_pendant", 50);
        float pendant = p.getDestroySpeed(Blocks.STONE.defaultBlockState(), at.below());
        if (!(pendant > bare * 1.5F)) broken.add("zanite pendant digs " + pendant + " against " + bare);

        l.setBlock(at.east(), Blocks.LAVA.defaultBlockState(), 2);
        wear("ice_pendant", 0); tick();
        if (!l.getBlockState(at.east()).is(Blocks.OBSIDIAN)) broken.add("ice pendant left lava as " + l.getBlockState(at.east()).getBlock());
        l.setBlock(at.east(), Blocks.AIR.defaultBlockState(), 2);

        // invisibility cape: mobs see the wearer no further than nothing
        wear(null, 0);
        double seen = p.getVisibilityPercent(l, null);
        wear("invisibility_cape", 0);
        double unseen = p.getVisibilityPercent(l, null);
        if (!(seen > 0 && unseen == 0)) broken.add("invisibility cape visibility " + unseen + " against " + seen);
        wear(null, 0); tick();

        // swet cape: a swet gives up on its wearer
        var swet = spawn("passive.mountable.EntitySwet", 2, 0);
        var hunter = (legacybridge.v1122.net.minecraft.entity.EntityLiving) swet.legacy();
        hunter.func_70624_b(lp);
        swet.tick();
        boolean hunted = hunter.func_70638_az() == lp;
        wear("swet_cape", 0);
        hunter.func_70624_b(lp);
        swet.tick();
        if (!hunted || hunter.func_70638_az() != null) broken.add("swet cape: hunted without it " + hunted + ", still after the wearer " + (hunter.func_70638_az() != null));
        swet.discard();

        // a mending accessory is repaired by the experience its wearer picks up
        wear("zanite_ring", 30);
        var ring = (legacybridge.v1122.net.minecraft.item.ItemStack) worn.getClass().getMethod("func_70301_a", int.class).invoke(worn, accessorySlot());
        ring.func_77966_a(legacybridge.v1122.net.minecraft.init.Enchantments.field_185296_A, 1);
        var orb = new net.minecraft.world.entity.ExperienceOrb(l, p.getX(), p.getY(), p.getZ(), 5);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerXpEvent.PickupXp(p, orb));
        if (!(ring.func_77952_i() < 30)) broken.add("mending ring not repaired: damage " + ring.func_77952_i());
        wear(null, 0);

        // water wears phoenix gloves out (checked every fifth tick of the world's time). The mod means to leave obsidian gloves, but looks for
        // its own empty stack where a worn-out one is merely empty, so in 1.12.2 too they just go
        var data = (net.minecraft.world.level.storage.ServerLevelData) l.getLevelData();
        long time = l.getGameTime();
        data.setGameTime(time - time % 5);
        l.setBlock(at, Blocks.WATER.defaultBlockState(), 2);
        var slot = worn.getClass().getMethod("func_70301_a", int.class);
        wear("phoenix_gloves", 100);
        tick();
        int wet = ((legacybridge.v1122.net.minecraft.item.ItemStack) slot.invoke(worn, 6)).func_77952_i();
        wear("phoenix_gloves", 152);
        tick();
        var left = (legacybridge.v1122.net.minecraft.item.ItemStack) slot.invoke(worn, 6);
        if (wet != 101 || !left.func_190926_b()) broken.add("phoenix gloves in water: damage 100 became " + wet + ", at the end " + left.func_190916_E() + " left");
        data.setGameTime(time);
        l.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
        wear(null, 0);

        // disable_startup_loot, as the data pack asks it
        try {
            var config = Class.forName("com.gildedgames.the_aether.AetherConfig", true, api.getClassLoader());
            var changes = config.getField("gameplay_changes").get(null);
            var off = changes.getClass().getField("disable_startup_loot");
            var entry = com.google.gson.JsonParser.parseString("{\"conditions\":[{\"condition\":\"entity_properties\",\"entity\":\"this\",\"properties\":{\"aether_loot_spawn\":true}}]}").getAsJsonObject();
            boolean on = LegacyAdvancements.allowed(entry, "smoke");
            off.setBoolean(changes, true);
            boolean disabled = !LegacyAdvancements.allowed(entry, "smoke");
            off.setBoolean(changes, false);
            if (!on || !disabled) broken.add("disable_startup_loot: given by default " + on + ", withheld when set " + disabled);
        } catch (ReflectiveOperationException e) { broken.add("disable_startup_loot: " + e); }

        // the other animals: a saddle goes on a moa and a flying cow, an aerbunny is picked up
        for (String name : new String[] {"EntityMoa", "EntityFlyingCow", "EntityAerbunny"}) {
            boolean bunny = name.equals("EntityAerbunny");
            var mob = spawn("passive.mountable." + name, 2, -1);
            if (name.equals("EntityMoa")) mob.legacy().getClass().getMethod("setPlayerGrown", boolean.class).invoke(mob.legacy(), true); // only a hatched moa takes a saddle
            p.setItemInHand(InteractionHand.MAIN_HAND, bunny ? ItemStack.EMPTY : new ItemStack(net.minecraft.world.item.Items.SADDLE));
            mob.interact(p, InteractionHand.MAIN_HAND, mob.position());
            if (bunny ? mob.getVehicle() != p : !p.getMainHandItem().isEmpty()) broken.add(name + (bunny ? " wasn't picked up: vehicle " + mob.getVehicle() : " didn't take the saddle"));
            if (bunny) { // its hop goal asks the jump controller; without one every aerbunny stopped at its first hop
                var living = (legacybridge.v1122.net.minecraft.entity.EntityLiving) mob.legacy();
                living.func_70683_ar().func_75660_a();
                living.func_70683_ar().func_75661_b();
                if (!living.field_70703_bu) broken.add("the aerbunny's jump controller didn't make it jump");
                living.field_70703_bu = false;
            }
            mob.stopRiding();
            mob.discard();
        }

        // a cloud parachute opens in a fast fall and is used up
        p.getInventory().clearContent();
        p.getInventory().setItem(8, item("aether_legacy:cold_parachute"));
        p.setOnGround(false);
        p.setKnownMovement(new net.minecraft.world.phys.Vec3(0, -2.5, 0));
        tick();
        if (!p.getInventory().getItem(8).isEmpty()) broken.add("the cloud parachute wasn't used: " + p.getInventory().getItem(8));
        if (l.getEntitiesOfClass(LegacyBridgeEntity.class, area(), e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals("parachute")).isEmpty()) broken.add("no parachute appeared");

        RESULT.put("effects", broken.isEmpty() ? "ok" : String.join("; ", broken));
    }

    private static net.minecraft.world.phys.AABB area() { return new net.minecraft.world.phys.AABB(FLOOR).inflate(8); }

    private static LegacyBridgeEntity spawn(String name, int dx, int dz) throws ReflectiveOperationException {
        Class<?> type = null;
        for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered())
            if (r.type().getName().equals("com.gildedgames.the_aether.entities." + name)) type = r.type();
        if (type == null) throw new IllegalStateException(name + " isn't registered");
        var w = LegacyWorlds.get(level);
        var e = (legacybridge.v1122.net.minecraft.entity.Entity) type.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(w);
        e.func_70012_b(FLOOR.getX() + 0.5 + dx, FLOOR.getY() + 1, FLOOR.getZ() + 0.5 + dz, 0F, 0F);
        if (!w.func_72838_d(e)) throw new IllegalStateException(name + " didn't spawn");
        return (LegacyBridgeEntity) LegacyTeleport.modern(e);
    }

    static void finish() {
        if (level == null || RESULT.containsKey("status")) return;
        // only now: an entity spawned in the tick that loaded its chunk isn't found by a search yet
        try { effects(level); }
        catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("smoke aetherPlayer effects failed", e);
            RESULT.put("effects", e.toString());
        }
        var mobs = new java.util.TreeMap<String, Integer>();
        for (var e : level.getEntitiesOfClass(LegacyBridgeEntity.class, area())) mobs.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(), 1, Integer::sum);
        RESULT.put("mobs", mobs.toString());
        var items = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area()).stream().map(d -> BuiltInRegistries.ITEM.getKey(d.getItem().getItem()).toString()).distinct().sorted().toList();
        RESULT.put("drops", items.toString());
        String why = (long) RESULT.get("advancements") < 9 ? "advancements missing (" + RESULT.get("advancements") + ")"
                : !String.valueOf(RESULT.get("startLoot")).equals("[aether_legacy:golden_parachute, aether_legacy:lore_book]") ? "start-up loot " + RESULT.get("startLoot")
                : (float) RESULT.get("shardHealth") != 40F || (int) RESULT.get("shardLeft") != 1 ? "ten life shards: health " + RESULT.get("shardHealth") + ", left " + RESULT.get("shardLeft")
                : !String.valueOf(RESULT.get("saved")).contains("shard_count:10.0f") ? "shards not saved"
                : !String.valueOf(RESULT.get("reloaded")).contains("shard_count:10.0f") ? "saved shards not read back"
                : !"minecraft:milk_bucket".equals(RESULT.get("milk")) ? "flying cow gave " + RESULT.get("milk")
                : !"ok".equals(RESULT.get("effects")) ? "accessory effects: " + RESULT.get("effects")
                : items.stream().noneMatch(i -> i.contains("wool")) ? "no wool from the sheared sheepuff: " + items
                : mobs.getOrDefault("phyg", 0) < 3 ? "fed phygs didn't breed: " + mobs
                : mobs.getOrDefault("moa", 0) < 1 ? "no moa from the egg: " + mobs
                : null;
        RESULT.put("status", why == null ? "ok" : "FAIL " + why);
        // the smoke world is kept: nothing of this run may count in the next
        level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, area(), x -> !(x instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
        level.setChunkForced(FLOOR.getX() >> 4, FLOOR.getZ() >> 4, false);
    }
}
