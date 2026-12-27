package legacybridge.backend;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.block.Blocks;

/**
 * The Aether's player side by a real client: its accessories key and inventory button open its window, clicks equip a pendant, a life shard adds
 * a heart, a Phyg is saddled and ridden with the movement and jump keys (and earns the mount advancement), a golden parachute opens in a long
 * fall, and death drops the accessories but keeps the shard. Then a saddled Moa and flying cow are flown and left, an aerbunny slows two
 * falls, the valkyrie and agility capes act on the client, and the creative inventory's accessories button opens the window.
 */
final class LegacyMpAetherPlayer {
    private LegacyMpAetherPlayer() {}

    static final BlockPos FLOOR = LegacyMultiplayerTest.BASE.offset(-40, 0, 40);
    static final int LENGTH = 2180;

    static boolean loaded() { return legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("aether_legacy"); }

    private static LegacyBridgeEntity phyg, bunny, mount;
    private static double x0, z0, y0, peak;
    private static int fellAt = -1;

    private static LegacyBridgeEntity spawn(net.minecraft.server.level.ServerLevel l, String name, double x, double y, double z) throws ReflectiveOperationException {
        var w = LegacyWorlds.get(l);
        for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered())
            if (r.type().getName().equals("com.gildedgames.the_aether.entities.passive.mountable." + name)) {
                var e = (legacybridge.v1122.net.minecraft.entity.Entity) r.type().getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(w);
                e.func_70012_b(x, y, z, 0F, 0F);
                if (name.equals("EntityMoa")) e.getClass().getMethod("setPlayerGrown", boolean.class).invoke(e, true); // only a hatched moa takes a saddle
                w.func_72838_d(e);
                return (LegacyBridgeEntity) LegacyTeleport.modern(e);
            }
        throw new IllegalStateException(name + " isn't registered");
    }

    /** Wears just this accessory (or none), set by the server; the mod's inventory tells the client. */
    static void equip(Object legacyPlayer, String name) {
        try {
            var cl = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("aether_legacy:life_shard")).getClass().getClassLoader();
            var api = Class.forName("com.gildedgames.the_aether.api.AetherAPI", true, cl);
            var get = java.util.Arrays.stream(api.getMethods()).filter(m -> m.getName().equals("get") && m.getParameterCount() == 1).findFirst().orElseThrow();
            Object player = get.invoke(api.getMethod("getInstance").invoke(null), legacyPlayer);
            var type = Class.forName("com.gildedgames.the_aether.api.player.IPlayerAether", true, cl);
            var inv = (legacybridge.v1122.net.minecraft.inventory.IInventory) type.getMethod("getAccessoryInventory").invoke(player);
            for (int i = 0; i < inv.func_70302_i_(); i++)
                if (!inv.func_70301_a(i).func_190926_b()) inv.func_70299_a(i, legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
            if (name != null) {
                var stack = LegacyStacks.toLegacy(item("aether_legacy:" + name));
                inv.getClass().getMethod("setAccessorySlot", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(inv, stack);
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.error("could not equip {}", name, e); }
    }

    private static void fall(ServerPlayer sp, double height) {
        sp.setHealth(sp.getMaxHealth());
        sp.connection.teleport(FLOOR.getX() + 0.5, FLOOR.getY() + 1 + height, FLOOR.getZ() + 0.5, 0F, 0F);
    }

    /** A fall from a teleport at {@code from}: how many ticks to the ground, and the health left. */
    private static void landed(ServerPlayer sp, int t, int from, String key, Map<String, Object> out) {
        if (t > from + 4 && sp.onGround() && !out.containsKey(key)) {
            out.put(key, t - from);
            out.put(key + "Health", sp.getHealth() >= sp.getMaxHealth() ? "ok" : sp.getHealth() + "/" + sp.getMaxHealth());
        }
    }

    /** The second half: mounts, the aerbunny's falls, the capes, creative. */
    private static void more(ServerPlayer sp, int t, Map<String, Object> out) throws ReflectiveOperationException {
        var l = sp.level();
        var floor = FLOOR;
        double x = floor.getX() + 0.5, y = floor.getY() + 1, z = floor.getZ() + 0.5;
        if (t == 970) {
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            sp.getInventory().clearContent();
            equip(LegacyMenus.player(sp), null);
        }
        for (var ride : new Object[][] {{975, "EntityMoa", "apMoa"}, {1240, "EntityFlyingCow", "apCow"}}) {
            int at = (int) ride[0];
            String key = (String) ride[2];
            if (t == at) {
                sp.connection.teleport(x, y, z, 0F, 30F);
                sp.getInventory().setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SADDLE));
                mount = spawn(l, (String) ride[1], x, y, z + 2.5);
            }
            if (t > at && t < at + 45 && mount != null && sp.getVehicle() != mount) mount.snapTo(x, y, z + 2.5, 0F, 0F);
            if (t == at + 45) out.put(key + "Riding", sp.getVehicle() == mount ? "ok" : "vehicle " + sp.getVehicle() + ", holding " + sp.getMainHandItem());
            if (t == at + 220) {
                out.put(key + "Down", sp.getVehicle() == null ? "ok" : "still on " + sp.getVehicle() + " at " + (mount.getY() - y) + " above the floor");
                sp.stopRiding();
                mount.discard();
            }
        }
        if (t == 1470) {
            sp.connection.teleport(x, y, z, 0F, 0F);
            sp.getInventory().clearContent();
            bunny = spawn(l, "EntityAerbunny", x + 1, y, z);
        }
        if (t == 1490) bunny.interact(sp, InteractionHand.MAIN_HAND, bunny.position());
        if (t == 1500) { out.put("apFallBunny", bunny.getVehicle() == sp ? "ok" : "vehicle " + bunny.getVehicle()); fall(sp, 30); }
        if (t > 1500 && t < 1580) landed(sp, t, 1500, "apBunnyFall", out);
        if (t == 1579 && bunny.getVehicle() != sp) out.put("apFallBunny", "lost in the first fall (did the player die?)");
        if (t == 1580) fall(sp, 8); // the client holds jump: the bunny puffs
        if (t > 1580 && t < 1750) landed(sp, t, 1580, "apPuffFall", out);
        if (t == 1755) {
            bunny.interact(sp, InteractionHand.MAIN_HAND, bunny.position());
            bunny.discard();
            sp.connection.teleport(x, y, z, 0F, 0F);
            equip(LegacyMenus.player(sp), "valkyrie_cape");
        }
        if (t == 1780) fall(sp, 12);
        if (t > 1780 && t < 1870) landed(sp, t, 1780, "apCapeFall", out);
        if (t == 1870) equip(LegacyMenus.player(sp), "agility_cape");
        if (t == 1900) {
            equip(LegacyMenus.player(sp), null);
            sp.getInventory().clearContent();
            sp.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        }
        if (t == 2175) sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
    }

    private static net.minecraft.world.item.ItemStack item(String name) {
        return new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(name)));
    }

    /** The accessory inventory of a legacy player (server's or client's), as "pendant,cape,..." registry names. */
    static String worn(Object legacyPlayer) {
        try {
            var cl = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("aether_legacy:life_shard")).getClass().getClassLoader();
            var api = Class.forName("com.gildedgames.the_aether.api.AetherAPI", true, cl);
            var get = java.util.Arrays.stream(api.getMethods()).filter(m -> m.getName().equals("get") && m.getParameterCount() == 1).findFirst().orElseThrow();
            Object player = get.invoke(api.getMethod("getInstance").invoke(null), legacyPlayer);
            if (player == null) return "no Aether player";
            var type = Class.forName("com.gildedgames.the_aether.api.player.IPlayerAether", true, cl);
            var inv = (legacybridge.v1122.net.minecraft.inventory.IInventory) type.getMethod("getAccessoryInventory").invoke(player);
            var out = new StringBuilder("shards " + type.getMethod("getShardsUsed").invoke(player));
            for (int i = 0; i < inv.func_70302_i_(); i++)
                if (!inv.func_70301_a(i).func_190926_b()) out.append(' ').append(i).append('=').append(inv.func_70301_a(i).func_77973_b().getRegistryName());
            return out.toString();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { return e.toString(); }
    }

    /** The player of an earlier run of this kept world still has its life shards (saved, as 1.12.2): back to none. */
    private static void noShards(Object legacyPlayer) {
        try {
            var cl = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("aether_legacy:life_shard")).getClass().getClassLoader();
            var api = Class.forName("com.gildedgames.the_aether.api.AetherAPI", true, cl);
            var get = java.util.Arrays.stream(api.getMethods()).filter(m -> m.getName().equals("get") && m.getParameterCount() == 1).findFirst().orElseThrow();
            Object player = get.invoke(api.getMethod("getInstance").invoke(null), legacyPlayer);
            var type = Class.forName("com.gildedgames.the_aether.api.player.IPlayerAether", true, cl);
            type.getMethod("updateShardCount", int.class).invoke(player, -((Number) type.getMethod("getShardsUsed").invoke(player)).intValue());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { LegacyBridgeMod.LOG.error("could not reset life shards", e); }
    }

    private static String advancement(ServerPlayer sp, String name) {
        var a = sp.level().getServer().getAdvancements().get(Identifier.parse(name));
        return a == null ? "no such advancement" : sp.getAdvancements().getOrStartProgress(a).isDone() ? "done" : "not done";
    }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        var floor = FLOOR;
        // the floor is out in the overworld: at night a creeper blew the player up mid-test
        l.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(floor).inflate(48, 48, 48), e -> e instanceof net.minecraft.world.entity.monster.Enemy && !LegacyBridgeEntity.class.isInstance(e))
                .forEach(net.minecraft.world.entity.Entity::discard);
        more(sp, t, out);
        if (t == 0) {
            phyg = null;
            if (l.getServer() instanceof net.minecraft.server.dedicated.DedicatedServer ds) ds.setAllowFlight(true);
            for (BlockPos p : BlockPos.betweenClosed(floor.offset(-20, 0, -20), floor.offset(20, 6, 20)))
                l.setBlock(p, p.getY() == floor.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            sp.getInventory().clearContent();
            noShards(LegacyMenus.player(sp));
            equip(LegacyMenus.player(sp), null); // a run cut short leaves the last cape on
            sp.setHealth(sp.getMaxHealth());
            sp.getInventory().setItem(0, item("aether_legacy:zanite_pendant"));
            sp.getInventory().setItem(1, item("aether_legacy:life_shard"));
            sp.getInventory().setItem(2, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SADDLE));
            sp.getInventory().setItem(8, item("aether_legacy:golden_parachute"));
            out.put("apMaxBefore", sp.getMaxHealth());
            sp.connection.teleport(floor.getX() + 0.5, floor.getY() + 1, floor.getZ() + 0.5, 0F, 0F);
        }
        if (t == 140) {
            out.put("apWorn", worn(LegacyMenus.player(sp)));
            out.put("apMaxAfter", sp.getMaxHealth());
        }
        if (t == 150) {
            var lw = LegacyWorlds.get(l);
            Class<?> type = null;
            for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered())
                if (r.type().getName().equals("com.gildedgames.the_aether.entities.passive.mountable.EntityPhyg")) type = r.type();
            var e = (legacybridge.v1122.net.minecraft.entity.Entity) type.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(lw);
            e.func_70012_b(floor.getX() + 0.5, floor.getY() + 1, floor.getZ() + 2.5, 0F, 0F);
            lw.func_72838_d(e);
            phyg = (LegacyBridgeEntity) LegacyTeleport.modern(e);
            sp.connection.teleport(floor.getX() + 0.5, floor.getY() + 1, floor.getZ() + 0.5, 0F, 30F);
        }
        if (phyg == null) return;
        if (t > 150 && t < 190) { // keep it beside the player until it is ridden
            phyg.snapTo(floor.getX() + 0.5, floor.getY() + 1, floor.getZ() + 2.5, 0F, 0F);
        }
        if (t == 215) {
            out.put("apRiding", sp.getVehicle() == phyg ? "ok" : "vehicle " + sp.getVehicle());
            out.put("apMountAdvancement", advancement(sp, "aether_legacy:mount_phyg"));
            x0 = phyg.getX(); z0 = phyg.getZ();
        }
        if (t == 260) { out.put("apRode", Math.hypot(phyg.getX() - x0, phyg.getZ() - z0)); }
        if (t == 285) { y0 = phyg.getY(); peak = y0; }
        if (t > 285 && t < 320) peak = Math.max(peak, phyg.getY());
        if (t == 320) out.put("apJumped", peak - y0);
        if (t == 360) phyg.snapTo(floor.getX() + 0.5, floor.getY() + 1, floor.getZ() + 2.5, 0F, 0F); // it glides down slowly: put it on the ground before the rider sneaks off
        if (t == 405) {
            out.put("apDismounted", sp.getVehicle() == null ? "ok" : "still on " + sp.getVehicle());
            phyg.discard();
        }
        if (t == 410) {
            out.put("apParachuteDamageBefore", LegacyContent.metaOf(sp.getInventory().getItem(8))); // a bridged item keeps its 1.12.2 damage as its metadata
            sp.setHealth(sp.getMaxHealth());
            sp.connection.teleport(floor.getX() + 0.5, floor.getY() + 70, floor.getZ() + 0.5, 0F, 0F);
        }
        if (t > 440 && t < 620 && sp.onGround() && !out.containsKey("apLanded")) {
            out.put("apLanded", t + " health " + sp.getHealth() + "/" + sp.getMaxHealth() + " parachute damage " + LegacyContent.metaOf(sp.getInventory().getItem(8)));
        }
        if (t == 630) {
            out.put("apBeforeDeath", worn(LegacyMenus.player(sp)));
            sp.getInventory().clearContent();
            sp.kill(l);
        }
        if (t == 680) {
            var drops = l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(floor).inflate(8, 8, 8));
            out.put("apDropped", drops.stream().map(d -> BuiltInRegistries.ITEM.getKey(d.getItem().getItem()).toString()).sorted().reduce("", (a, b) -> a + " " + b));
            out.put("apAfterDeath", worn(LegacyMenus.player(sp)) + " max " + sp.getMaxHealth());
            drops.forEach(net.minecraft.world.entity.Entity::discard);
        }
        if (t == 690) { // the first way into the Aether brings its advancement and the start-up loot
            var entered = sp.level().getServer().getAdvancements().get(Identifier.parse("aether_legacy:enter_aether"));
            if (entered != null) for (String criterion : entered.value().criteria().keySet()) sp.getAdvancements().revoke(entered, criterion);
            sp.getInventory().clearContent();
            for (var other : l.getServer().getAllLevels()) if (other.dimension().identifier().toString().contains("aether")) {
                BlockPos there = new BlockPos(floor.getX(), 150, floor.getZ());
                for (BlockPos p : BlockPos.betweenClosed(there.offset(-3, 0, -3), there.offset(3, 0, 3))) other.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
                sp.teleportTo(other, there.getX() + 0.5, there.getY() + 1, there.getZ() + 0.5, java.util.Set.of(), 0F, 0F, true);
                break;
            }
        }
        if (t == 740) {
            out.put("apEntered", advancement(sp, "aether_legacy:enter_aether") + " in " + sp.level().dimension().identifier() + ":" + sp.getInventory().getNonEquipmentItems().stream()
                    .filter(s -> !s.isEmpty()).map(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).getPath()).sorted().reduce("", (a, b) -> a + " " + b));
        }
        if (t == 865) { // an aerbunny is picked up: the only way anything rides a player
            var lw = LegacyWorlds.get(l);
            Class<?> type = null;
            for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered())
                if (r.type().getName().equals("com.gildedgames.the_aether.entities.passive.mountable.EntityAerbunny")) type = r.type();
            var e = (legacybridge.v1122.net.minecraft.entity.Entity) type.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(lw);
            e.func_70012_b(sp.getX() + 1, sp.getY(), sp.getZ(), 0F, 0F);
            lw.func_72838_d(e);
            bunny = (LegacyBridgeEntity) LegacyTeleport.modern(e);
        }
        if (t == 885) { sp.getInventory().clearContent(); bunny.interact(sp, InteractionHand.MAIN_HAND, bunny.position()); }
        if (t == 920) {
            out.put("apBunny", bunny.getVehicle() == sp ? "ok" : "vehicle " + bunny.getVehicle());
            bunny.interact(sp, InteractionHand.MAIN_HAND, bunny.position()); // and put down again
        }
        if (t == 950) { out.put("apBunnyDown", bunny.getVehicle() == null ? "ok" : "still on " + bunny.getVehicle()); bunny.discard(); }
        if (t == 960) sp.teleportTo(l.getServer().overworld(), floor.getX() + 0.5, floor.getY() + 1, floor.getZ() + 0.5, java.util.Set.of(), 0F, 0F, true);
    }

    static final class Client {
        private Client() {}

        private static double lastY, lastDy, low, high;
        private static int rebounds;

        private static void use(net.minecraft.client.Minecraft mc, String type) {
            for (var e : mc.level.entitiesForRendering())
                if (BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals("aether_legacy:" + type) && e.distanceTo(mc.player) < 6) {
                    mc.gameMode.interact(mc.player, e, new net.minecraft.world.phys.EntityHitResult(e), InteractionHand.MAIN_HAND);
                    return;
                }
        }

        private static void hold(net.minecraft.client.KeyMapping k, boolean down) { net.minecraft.client.KeyMapping.set(k.getKey(), down); }

        private static void tab(net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen s, String name) {
            try {
                var select = s.getClass().getDeclaredMethod("selectTab", net.minecraft.world.item.CreativeModeTab.class);
                select.setAccessible(true);
                select.invoke(s, BuiltInRegistries.CREATIVE_MODE_TAB.getValue(Identifier.parse(name)));
            } catch (ReflectiveOperationException e) { LegacyBridgeMod.LOG.error("no creative tab {}", name, e); }
        }

        /** Every Aether item's lore text, as the lore book looks it up: how many resolve, and which keys don't. */
        private static void lore(Map<String, Object> out) {
            try {
                var missing = new java.util.TreeSet<String>();
                var none = new java.util.TreeSet<String>();
                String lang = LegacyContent.jarText("assets/aether_legacy/lang/en_US.lang").replace("\r", "");
                int found = 0;
                for (var id : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getKeys()) {
                    if (!id.toString().startsWith("aether_legacy:")) continue;
                    var item = (legacybridge.v1122.net.minecraft.item.Item) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue((legacybridge.v1122.net.minecraft.util.ResourceLocation) id);
                    var subs = legacybridge.v1122.net.minecraft.util.NonNullList.<legacybridge.v1122.net.minecraft.item.ItemStack>func_191196_a();
                    item.func_150895_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs.field_78027_g, subs);
                    var lore = Class.forName("com.gildedgames.the_aether.registry.AetherLore", true, legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS
                            .getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("aether_legacy:life_shard")).getClass().getClassLoader());
                    for (var stack : subs) {
                        String key = (String) lore.getMethod("getLoreEntryKey", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(null, stack);
                        if (!legacybridge.v1122.net.minecraft.client.resources.I18n.func_135052_a(key, new Object[0]).equals(key)) found++;
                        else (lang.contains("\n" + key + "=") ? missing : none).add(key); // none: the mod has no text, 1.12.2 shows the key too
                    }
                }
                out.put("apLoreFound", found);
                out.put("apLoreMissing", String.join(" ", missing));
                out.put("apLoreNone", String.join(" ", none));
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) { out.put("apLoreMissing", e.toString()); }
        }

        /** The second half, as LegacyMpAetherPlayer.more. */
        private static void more(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) {
            var options = mc.options;
            for (var ride : new Object[][] {{975, "moa", "apMoa"}, {1240, "flying_cow", "apCow"}}) {
                int at = (int) ride[0];
                String type = (String) ride[1], key = (String) ride[2];
                if (t == at + 10) mc.player.getInventory().setSelectedSlot(0);
                if (t == at + 20 || t == at + 35) use(mc, type); // saddle it, then get on
                var v = mc.player.getVehicle();
                if (t == at + 50) {
                    out.put(key + "Client", String.valueOf(v == null ? null : BuiltInRegistries.ENTITY_TYPE.getKey(v.getType()).getPath()));
                    if (v != null) { low = high = lastY = v.getY(); lastDy = 0; rebounds = 0; }
                    mc.player.setYRot(0);
                    hold(options.keyUp, true);
                    hold(options.keyJump, true);
                }
                if (t == at + 56) hold(options.keyUp, false);
                if (t > at + 50 && t < at + 130 && v != null) {
                    double dy = v.getY() - lastY;
                    if (dy > 0.3 && dy > lastDy + 0.2) rebounds++; // a sudden push up: the take-off, then each jump in the air (held, it jumps again as soon as it starts to fall)
                    high = Math.max(high, v.getY());
                    lastDy = dy;
                    lastY = v.getY();
                }
                if (t == at + 70) net.minecraft.client.Screenshot.grab(mc, false); // in the air
                if (t == at + 105) { hold(options.keyJump, false); out.put(key + "Rose", high - low); out.put(key + "Rebounds", rebounds); }
                if (t == at + 120) hold(options.keyShift, true); // sink, and off on landing
                if (t > at + 125 && t < at + 215 && v == null) hold(options.keyShift, false);
                if (t == at + 215) hold(options.keyShift, false);
                if (t == at + 218) out.put(key + "ClientDown", v == null ? "ok" : "still on " + v);
            }
            if (t == 1582) hold(options.keyJump, true);
            if (t > 1500 && t < 1575 || t > 1586 && t < 1750) // the fastest fall on the client, which moves the player
                if (!mc.player.onGround()) out.merge(t < 1578 ? "apBunnySpeed" : "apPuffSpeed", mc.player.getY() - mc.player.yo, (a, b) -> Math.min((double) a, (double) b));
            if (t == 1749) hold(options.keyJump, false);
            if (t > 1784 && t < 1868 && !mc.player.onGround()) out.merge("apCapeSpeed", mc.player.getY() - mc.player.yo, (a, b) -> Math.min((double) a, (double) b));
            if (t == 1890) out.put("apStep", mc.player.maxUpStep());
            if (t == 1915 || t == 2045) key(mc, options.keyInventory.getKey().getValue());
            if ((t == 1925 || t == 2055) && mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen s)
                tab(s, t == 1925 ? "building_blocks" : "inventory");
            if (t == 2066) net.minecraft.client.Screenshot.grab(mc, false); // the button on the creative inventory
            if ((t == 1937 || t == 2068) && mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen s) {
                out.put(t == 1937 ? "apCreativeInventory" : "apCreativeOther", "open");
                tab(s, t == 1937 ? "inventory" : "building_blocks"); // clicked with no frame between, as on a slow machine: the open tab counts, not the one last drawn
                click(s, s.getLeftPos() + 73 + 7, s.getTopPos() + 38 + 7);
            }
            // the server opens the window, a busy one late: five seconds for it to come, and as long for it to stay away
            if (t > 1937 && t <= 2037 && !out.containsKey("apCreativeButton") && (t == 2037 || screen(mc).equals("GuiAccessories"))) { out.put("apCreativeButton", screen(mc)); if (mc.gui.screen() != null) mc.player.closeContainer(); }
            if (t == 2168) { out.put("apCreativeOtherClick", screen(mc)); mc.gui.setScreen(null); }
        }

        private static void key(net.minecraft.client.Minecraft mc, int key) {
            mc.keyboardHandler.keyPress(mc.getWindow().handle(), 1, new net.minecraft.client.input.KeyEvent(key, 0, 0));
            mc.keyboardHandler.keyPress(mc.getWindow().handle(), 0, new net.minecraft.client.input.KeyEvent(key, 0, 0));
        }

        private static String screen(net.minecraft.client.Minecraft mc) {
            var s = mc.gui.screen();
            return s == null ? "none" : s instanceof LegacyScreen ls ? ls.gui == null ? "plain slots" : ls.gui.getClass().getSimpleName() : s.getClass().getSimpleName();
        }

        private static void click(net.minecraft.client.gui.screens.Screen s, double x, double y) {
            var e = new net.minecraft.client.input.MouseButtonEvent(x, y, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0));
            if (!net.neoforged.neoforge.client.ClientHooks.onScreenMouseClickedPre(s, e, false)) s.mouseClicked(e, false); // as the game's mouse handler: mods' inventory buttons take it first
            s.mouseReleased(e);
        }

        private static void clickSlot(net.minecraft.client.Minecraft mc, java.util.function.Predicate<net.minecraft.world.inventory.Slot> which) {
            if (mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> s) {
                var slot = s.getMenu().slots.stream().filter(which).findFirst().orElse(null);
                if (slot == null) return;
                click(s, s.getLeftPos() + slot.x + 8, s.getTopPos() + slot.y + 8);
            }
        }

        static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) {
            if (mc.player == null) return;
            var options = mc.options;
            more(mc, t, out);
            if (t == 495) options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            if (t == 501) {
                out.put("apClientParachutes", java.util.stream.StreamSupport.stream(mc.level.entitiesForRendering().spliterator(), false)
                        .filter(e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals("parachute") && e.distanceTo(mc.player) < 4).count());
                options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            }
            if (t == 30) {
                for (var k : options.keyMappings)
                    if (k.getName().equals("key.aether.accessory_menu")) {
                        out.put("apKey", k.getKey().toString() + " currentScreen " + legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71462_r);
                        key(mc, k.getKey().getValue());
                    }
            }
            if (t == 50) {
                out.put("apKeyScreen", screen(mc));
                net.minecraft.client.Screenshot.grab(mc, false);
                clickSlot(mc, slot -> BuiltInRegistries.ITEM.getKey(slot.getItem().getItem()).getPath().equals("zanite_pendant"));
            }
            if (t == 55) clickSlot(mc, slot -> slot.x == 77 && slot.y == 8); // the pendant's accessory slot (ContainerAccessories)
            if (t == 70) {
                net.minecraft.client.Screenshot.grab(mc, false);
                for (var k : options.keyMappings) if (k.getName().equals("key.aether.accessory_menu")) key(mc, k.getKey().getValue());
            }
            if (t == 80) { out.put("apKeyClosed", screen(mc)); key(mc, options.keyInventory.getKey().getValue()); }
            if (t == 95) {
                out.put("apInventory", screen(mc));
                net.minecraft.client.Screenshot.grab(mc, false); // the mod's button on the inventory
                if (mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.InventoryScreen s) click(s, s.getLeftPos() + 30, s.getTopPos() + 69);
            }
            if (t == 110) { out.put("apButtonScreen", screen(mc)); if (mc.gui.screen() != null) mc.player.closeContainer(); }
            if (t == 115) mc.player.getInventory().setSelectedSlot(1);
            if (t == 120) mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); // the life shard
            if (t == 135) {
                var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
                out.put("apClientWorn", worn(lp));
                out.put("apClientMax", mc.player.getMaxHealth());
                net.minecraft.client.Screenshot.grab(mc, false); // the hearts
            }
            if (t == 165) mc.player.getInventory().setSelectedSlot(2); // the saddle
            if (t == 175 || t == 190) for (var e : mc.level.entitiesForRendering())
                if (BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).toString().equals("aether_legacy:phyg") && e.distanceTo(mc.player) < 5) {
                    mc.gameMode.interact(mc.player, e, new net.minecraft.world.phys.EntityHitResult(e), InteractionHand.MAIN_HAND);
                    break;
                }
            if (t == 205) out.put("apClientRiding", String.valueOf(mc.player.getVehicle()));
            if (t == 218) { mc.player.setYRot(0); mc.player.setXRot(20); net.minecraft.client.KeyMapping.set(options.keyUp.getKey(), true); }
            if (t == 258) net.minecraft.client.KeyMapping.set(options.keyUp.getKey(), false);
            if (t == 262) net.minecraft.client.Screenshot.grab(mc, false); // on the phyg
            if (t == 290) net.minecraft.client.KeyMapping.set(options.keyJump.getKey(), true);
            if (t == 296) net.minecraft.client.KeyMapping.set(options.keyJump.getKey(), false);
            if (t == 390) net.minecraft.client.KeyMapping.set(options.keyShift.getKey(), true);
            if (t >= 398 && t < 420 && mc.player.getVehicle() == null || t == 420) net.minecraft.client.KeyMapping.set(options.keyShift.getKey(), false); // held until off the phyg
            if (t == 500) net.minecraft.client.Screenshot.grab(mc, false); // under the parachute
            if (t == 650) mc.player.respawn();
            // the lore book it was given, once the client is there with it (the way into a new dimension takes a while)
            if (t > 700 && t < 800 && !out.containsKey("apBookAt") && mc.level.dimension().identifier().toString().contains("aether"))
                for (int i = 0; i < 9; i++)
                    if (BuiltInRegistries.ITEM.getKey(mc.player.getInventory().getItem(i).getItem()).getPath().equals("lore_book")) {
                        mc.player.getInventory().setSelectedSlot(i);
                        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                        out.put("apBookAt", t);
                        break;
                    }
            if (t == 915) {
                out.put("apClientBunny", mc.player.getPassengers().stream().map(e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath()).toList().toString());
                net.minecraft.client.Screenshot.grab(mc, false);
            }
            if (t == 945) out.put("apClientBunnyDown", mc.player.getPassengers().size());
            if (out.get("apBookAt") instanceof Integer at) {
                if (t == at + 25) { out.put("apBookScreen", screen(mc)); lore(out); }
                // the parachute into the book's slot, for its lore text: well after the server has counted the start-up loot (its t 740)
                if (t == 832) clickSlot(mc, slot -> BuiltInRegistries.ITEM.getKey(slot.getItem().getItem()).getPath().equals("golden_parachute"));
                if (t == 836) clickSlot(mc, slot -> slot.index == 0); // ContainerLore's first slot: the book's
                if (t == 848 && mc.gui.screen() instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> s) {
                    out.put("apLoreSlot", BuiltInRegistries.ITEM.getKey(s.getMenu().slots.get(0).getItem().getItem()).getPath());
                    if (s instanceof LegacyScreen ls && ls.legacyContainer != null) out.put("apLoreSeen", !ls.legacyContainer.func_75139_a(0).func_75211_c().func_190926_b()); // what the book draws from
                    net.minecraft.client.Screenshot.grab(mc, false); // the lore text
                }
                if (t == 852 && mc.gui.screen() != null) mc.player.closeContainer();
            }
        }
    }
}
