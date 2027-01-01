package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;

/**
 * Multiplayer, OpenBlocks as a player uses it: every machine window opened by a right-click and filled by slot clicks, the XP
 * drain, the healer, the elevator by jump and sneak, a grave and its items, sleeping bag, hang glider, crane and item cannon.
 * Each check is out "ob:name" = "ok" or the reason, on the server and on the client; both must say ok.
 */
final class LegacyMpOpenBlocks {
    private LegacyMpOpenBlocks() {}

    private static final BlockPos FLOOR = LegacyMultiplayerTest.BASE.offset(40, 0, 60);
    private static final BlockPos AT = FLOOR.above(); // where a machine stands

    /** A window: the block, what is clicked into which of its slots, and what a slot must hold after (slot:item). */
    private record Window(String block, String[][] put, String... expect) {}

    private static final Window[] WINDOWS = {
        new Window("vacuum_hopper", new String[][] {{"minecraft:apple", "0"}}, "0:apple"),
        new Window("block_placer", new String[][] {{"minecraft:cobblestone", "0"}}, "0:cobblestone"),
        new Window("item_dropper", new String[][] {{"minecraft:apple", "0"}}, "0:apple"),
        new Window("auto_anvil", new String[][] {{"minecraft:diamond_pickaxe", "0"}, {"minecraft:diamond", "1"}}, "2:diamond_pickaxe"),
        new Window("auto_enchantment_table", new String[][] {{"minecraft:iron_sword", "0"}, {"minecraft:lapis_lazuli", "1"}}, "1:lapis_lazuli"),
        new Window("xp_bottler", new String[][] {{"minecraft:glass_bottle", "0"}}, "1:experience_bottle"),
        new Window("paint_mixer", new String[][] {{"openblocks:paint_can", "0"}}, "0:paint_can"),
        new Window("sprinkler", new String[][] {{"minecraft:bone_meal", "0"}}, "0:bone_meal"),
        new Window("projector", new String[][] {}),
        new Window("donation_station", new String[][] {{"minecraft:apple", "0"}}, "0:apple"),
        new Window("drawing_table", new String[][] {}),
        new Window("big_button", new String[][] {{"minecraft:apple", "0"}}, "0:apple"),
    };
    private static final int SETTLE = 100, EACH = 100, XP = SETTLE + WINDOWS.length * EACH, HEAL = XP + 80, LIFT = HEAL + 100, GRAVE = LIFT + 100,
            BAG = GRAVE + 400, GLIDER = BAG + 220, CRANE = GLIDER + 160, CANNON = CRANE + 200;
    private static final int SHOWER = CANNON + 160, SKY = SHOWER + 140;
    static final int LENGTH = SKY + 80;
    private static final BlockPos BACK = AT.above(), SPOUT = BACK.south(); // the XP shower hangs on the tank behind it

    static boolean loaded() { return BuiltInRegistries.ITEM.containsKey(id("openblocks:tank")); }

    private static Identifier id(String s) { return Identifier.parse(s); }
    private static net.minecraft.world.level.block.Block block(String path) { return BuiltInRegistries.BLOCK.getValue(id("openblocks:" + path)); }
    private static ItemStack item(String name, int n) { return new ItemStack(BuiltInRegistries.ITEM.getValue(id(name)), n); }
    private static String name(ItemStack s) { return s.isEmpty() ? "empty" : BuiltInRegistries.ITEM.getKey(s.getItem()).getPath(); }
    private static int count(Player p, net.minecraft.world.item.Item i) { return p.getInventory().countItem(i); }
    private static void check(Map<String, Object> out, String name, boolean ok, String why) { out.put("ob:" + name, ok ? "ok" : why); }

    /** The machine's own slots of the open window: index:item. */
    private static String slots(Player p) {
        var out = new ArrayList<String>();
        var menu = p.containerMenu;
        for (int i = 0; i < menu.slots.size(); i++) if (menu.getSlot(i).container != p.getInventory()) out.add(i + ":" + name(menu.getSlot(i).getItem()));
        return out + (menu.getCarried().isEmpty() ? "" : " carried " + name(menu.getCarried()));
    }

    private static Object tile(Level l, BlockPos at) {
        return l.getBlockEntity(at) instanceof LegacyBridgeBlockEntity be ? be.legacy() : null;
    }
    private static int fluid(Object te) {
        try { return te == null ? -1 : (int) call(field(te, "tank"), "getFluidAmount"); }
        catch (ReflectiveOperationException e) { return -2; }
    }

    private static BlockPos grave;
    private static double fallFrom;
    private static int xpFrom;

    /** A stone floor, air above it, nothing loose: every station starts clean. */
    private static void clear(net.minecraft.server.level.ServerLevel l) {
        for (var p : BlockPos.betweenClosed(FLOOR.offset(-10, -1, -10), FLOOR.offset(10, 8, 10)))
            l.setBlock(p, p.getY() <= FLOOR.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
        for (var e : l.getEntities((Entity) null, new AABB(FLOOR).inflate(14), e -> !(e instanceof Player))) e.discard();
    }

    private static void stand(ServerPlayer sp, double dx, double dy, double dz, float yaw, float pitch) {
        sp.connection.teleport(AT.getX() + 0.5 + dx, AT.getY() + dy, AT.getZ() + 0.5 + dz, yaw, pitch);
    }

    private static void hold(ServerPlayer sp, ItemStack s) {
        sp.getInventory().setSelectedSlot(0);
        sp.getInventory().setItem(0, s);
    }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        if (t == 0) {
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            sp.removeAllEffects();
            sp.setHealth(20F);
            clear(l);
            stand(sp, 0, 0, 2, 180F, 30F);
        }
        if (t < SETTLE) return;
        if (t < XP) window(sp, (t - SETTLE) / EACH, (t - SETTLE) % EACH, out);
        else if (t < HEAL) xp(sp, t - XP, out);
        else if (t < LIFT) heal(sp, t - HEAL, out);
        else if (t < GRAVE) lift(sp, t - LIFT, out);
        else if (t < BAG) grave(sp, t - GRAVE, out);
        else if (t < GLIDER) bag(sp, t - BAG, out);
        else if (t < CRANE) glider(sp, t - GLIDER, out);
        else if (t < CANNON) crane(sp, t - CRANE, out);
        else if (t < SHOWER) cannon(sp, t - CANNON, out);
        else if (t < SKY) shower(sp, t - SHOWER, out);
        else sky(sp, t - SKY);
    }

    private static void window(ServerPlayer sp, int k, int t, Map<String, Object> out) throws Throwable {
        var w = WINDOWS[k];
        var l = sp.level();
        if (t == 0) {
            sp.closeContainer();
            clear(l);
            sp.getInventory().clearContent();
            stand(sp, 0, 0, 2, 180F, 30F);
            hold(sp, item("openblocks:" + w.block(), 1));
        }
        if (t == 20) { // placed by the client; now what goes into it (never emptying the hand: a slow client places late)
            int slot = 9;
            for (var put : w.put()) {
                var s = item(put[0], 1);
                if (put[0].equals("minecraft:diamond_pickaxe")) s.setDamageValue(1000);
                sp.getInventory().setItem(slot++, s);
            }
            var te = tile(l, AT);
            if (w.block().equals("auto_anvil") || w.block().equals("xp_bottler"))
                call(field(te, "tank"), "fill", new FluidStack(FluidRegistry.getFluid("xpjuice"), 100000), true);
        }
        if (t == 86) {
            var menu = sp.containerMenu;
            var got = new ArrayList<String>();
            boolean ok = menu != sp.inventoryMenu;
            for (String e : w.expect()) {
                var want = e.split(":");
                int i = Integer.parseInt(want[0]);
                String has = ok && i < menu.slots.size() ? name(menu.getSlot(i).getItem()) : "no window";
                got.add(i + ":" + has);
                ok &= has.equals(want[1]);
            }
            if (w.block().equals("auto_anvil") && ok) ok = menu.getSlot(2).getItem().getDamageValue() < 1000;
            check(out, "window_" + w.block(), ok, "placed " + l.getBlockState(AT) + ", slots " + got + ", all " + slots(sp) + ", tank " + fluid(tile(l, AT)));
        }
    }

    private static void xp(ServerPlayer sp, int t, Map<String, Object> out) {
        var l = sp.level();
        if (t == 0) {
            sp.closeContainer();
            clear(l);
            sp.getInventory().clearContent();
            l.setBlock(AT, block("tank").defaultBlockState(), 3);
            l.setBlock(AT.above(), block("xp_drain").defaultBlockState(), 3);
            sp.giveExperienceLevels(-1000);
            sp.giveExperienceLevels(10);
            xpFrom = sp.totalExperience;
            stand(sp, 0, 1.1, 0, 180F, 30F);
        }
        if (t == 60) {
            int in = fluid(tile(l, AT));
            check(out, "xpDrain", sp.experienceLevel < 10 && in > 0, "level " + sp.experienceLevel + " (from 10, total " + xpFrom + " -> " + sp.totalExperience + "), tank " + in + " mB");
        }
    }

    private static void heal(ServerPlayer sp, int t, Map<String, Object> out) {
        var l = sp.level();
        if (t == 0) {
            clear(l);
            sp.getFoodData().setFoodLevel(10); // too hungry to heal by itself
            sp.getFoodData().setSaturation(0);
            sp.setHealth(6F);
            l.setBlock(AT, block("heal").defaultBlockState(), 3);
            stand(sp, 0, 1, 0, 90F, 0F);
        }
        if (t % 5 == 0) out.merge("healLog", t + ":" + sp.getHealth() + "/" + sp.getFoodData().getFoodLevel() + (sp.getActiveEffects().isEmpty() ? "" : " " + sp.getActiveEffects()), (a, b) -> a + " " + b);
        if (t == 80) {
            check(out, "healer", sp.getHealth() >= 9F && sp.getFoodData().getFoodLevel() > 10, out.get("healLog") + ", creative " + LegacyMenus.player(sp).field_71075_bZ.field_75098_d + ", tile " + tile(l, AT));
            l.setBlock(AT, Blocks.AIR.defaultBlockState(), 3);
            sp.getFoodData().setFoodLevel(20);
            sp.removeAllEffects();
            sp.setHealth(20F);
        }
    }

    private static void lift(ServerPlayer sp, int t, Map<String, Object> out) {
        var l = sp.level();
        if (t == 0) {
            clear(l);
            l.setBlock(FLOOR, block("elevator").defaultBlockState(), 3);
            l.setBlock(FLOOR.above(5), block("elevator").defaultBlockState(), 3);
            stand(sp, 0, 0, 0, 180F, 0F);
        }
        if (t == 35) check(out, "elevatorUp", Math.abs(sp.getY() - (AT.getY() + 5)) < 0.2, "y " + sp.getY() + ", the upper elevator's top " + (AT.getY() + 5));
        if (t == 80) check(out, "elevatorDown", Math.abs(sp.getY() - AT.getY()) < 0.2, "y " + sp.getY() + ", the lower elevator's top " + AT.getY());
    }

    private static void grave(ServerPlayer sp, int t, Map<String, Object> out) {
        var l = sp.level();
        if (t == 0) {
            clear(l);
            l.getGameRules().set(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY, false, l.getServer());
            sp.getInventory().clearContent();
            sp.getInventory().setItem(0, new ItemStack(Items.IRON_SWORD));
            sp.getInventory().setItem(10, new ItemStack(Items.DIAMOND, 7));
            sp.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.GOLDEN_HELMET));
            stand(sp, 0, 0, 0, 180F, 0F);
        }
        if (t == 20) sp.hurtServer(l, sp.damageSources().genericKill(), Float.MAX_VALUE);
        if (t == 60) {
            grave = null;
            for (var p : BlockPos.betweenClosed(FLOOR.offset(-6, -1, -6), FLOOR.offset(6, 6, 6))) if (l.getBlockState(p).is(block("grave"))) grave = p.immutable();
            var loose = l.getEntitiesOfClass(ItemEntity.class, new AABB(FLOOR).inflate(8)).size();
            check(out, "graveMade", grave != null && loose == 0, "grave " + grave + ", " + loose + " items loose");
        }
        if (t == 80) { // respawned by the client: back beside the grave, empty handed
            var p = sp.level().getServer().getPlayerList().getPlayer(sp.getUUID());
            if (grave != null) p.connection.teleport(grave.getX() + 0.5, grave.getY(), grave.getZ() + 1.8, 180F, 45F);
            p.getInventory().setSelectedSlot(8);
        }
        if (t > 240 && t <= 380 && grave != null && l.getBlockState(grave).isAir()) { // the last seconds: what lies where, and where the player walks
            var lying = l.getEntitiesOfClass(ItemEntity.class, new AABB(FLOOR).inflate(12)).stream().map(e -> name(e.getItem()) + String.format(" %.2f %.2f %.2f", e.getX(), e.getY(), e.getZ())).toList();
            log(out, "graveLog", t, String.format("player %.2f %.2f %.2f, lying ", sp.getX(), sp.getY(), sp.getZ()) + lying);
        }
        if (t == 344 && grave != null) // they fly off at random, now and then just out of reach of the player, who walks over the grave's place from 345
            for (var e : l.getEntitiesOfClass(ItemEntity.class, new AABB(grave).inflate(4))) { e.setPos(Vec3.atBottomCenterOf(grave)); e.setDeltaMovement(Vec3.ZERO); }
        if (t == 380) {
            int diamonds = count(sp, Items.DIAMOND), swords = count(sp, Items.IRON_SWORD), helmets = count(sp, Items.GOLDEN_HELMET);
            check(out, "graveItemsBack", diamonds == 7 && swords == 1 && helmets == 1, diamonds + " diamonds, " + swords + " swords, " + helmets + " helmets; grave block " + (grave == null ? "none" : l.getBlockState(grave)));
        }
    }

    private static void bag(ServerPlayer sp, int t, Map<String, Object> out) {
        var l = sp.level();
        if (t == 0) {
            clear(l);
            sp.getInventory().clearContent();
            hold(sp, item("openblocks:sleeping_bag", 1));
            sp.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            stand(sp, 0, 0, 0, 180F, 0F);
            night(l, 18000);
        }
        if (t == 60) check(out, "bagSleeps", sp.isSleeping() && name(sp.getItemBySlot(EquipmentSlot.CHEST)).equals("sleeping_bag"),
                "sleeping " + sp.isSleeping() + ", chest " + name(sp.getItemBySlot(EquipmentSlot.CHEST)) + ", hand " + name(sp.getMainHandItem()) + ", bags " + count(sp, item("openblocks:sleeping_bag", 1).getItem())
                + ", day " + LegacyWorlds.get(l).func_72935_r() + ", monsters " + l.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, sp.getBoundingBox().inflate(8)));
        if (t == 200) check(out, "bagWakes", !sp.isSleeping() && name(sp.getItemBySlot(EquipmentSlot.CHEST)).equals("iron_chestplate") && count(sp, Items.IRON_CHESTPLATE) == 1 && count(sp, item("openblocks:sleeping_bag", 1).getItem()) == 1,
                "sleeping " + sp.isSleeping() + ", chest " + name(sp.getItemBySlot(EquipmentSlot.CHEST)) + ", bags " + count(sp, item("openblocks:sleeping_bag", 1).getItem()) + ", chestplates in all " + count(sp, Items.IRON_CHESTPLATE) + ", time of day " + LegacyWorlds.get(l).func_72912_H().func_76073_f() % 24000);
    }

    private static void night(net.minecraft.server.level.ServerLevel l, long time) {
        LegacyWorlds.get(l).func_72912_H().func_76068_b(time);
        l.environmentAttributes().invalidateTickCache();
        l.updateSkyBrightness();
    }

    private static void glider(ServerPlayer sp, int t, Map<String, Object> out) {
        var l = sp.level();
        if (t == 0) {
            night(l, 6000);
            clear(l);
            sp.getInventory().clearContent();
            hold(sp, item("openblocks:hang_glider", 1));
            sp.setHealth(20F);
            sp.getAbilities().flying = false;
            sp.onUpdateAbilities();
            stand(sp, 0, 60, 0, 0F, 0F);
        }
        if (t == 14) fallFrom = sp.getY();
        if (t == 54) { // 40 ticks of free fall are over 40 blocks
            double fell = fallFrom - sp.getY();
            check(out, "gliderFlies", fell > 0.5 && fell < 14, "fell " + fell + " blocks in 40 ticks");
        }
        if (t == 62) { stand(sp, 0, 0, 0, 0F, 0F); sp.fallDistance = 0; }
    }

    private static void crane(ServerPlayer sp, int t, Map<String, Object> out) {
        var l = sp.level();
        if (t == 0) {
            clear(l);
            sp.getInventory().clearContent();
            hold(sp, item("openblocks:crane_control", 1));
            sp.setItemSlot(EquipmentSlot.CHEST, item("openblocks:crane_backpack", 1));
            stand(sp, 0, 6, 0, 0F, 45F);
            l.setBlock(AT.above(5), Blocks.GLASS.defaultBlockState(), 3); // to stand on, the magnet hanging in front
        }
        if (t == 30) fallFrom = magnet(l, sp);
        if (t >= 20 && t <= 90) log(out, "craneLog", t, String.format("magnet %.2f, using %s, sneaking %s", magnet(l, sp), sp.isUsingItem(), sp.isShiftKeyDown()));
        if (t == 90) {
            double now = magnet(l, sp);
            check(out, "craneMagnet", !Double.isNaN(fallFrom) && fallFrom - now > 0.5, "magnet height " + fallFrom + " -> " + now + ", using " + sp.isUsingItem() + ", sneaking " + sp.isShiftKeyDown());
        }
        // the control's left click: the magnet grabs what hangs under it
        if (t == 91) for (var e : l.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(sp.blockPosition()).inflate(24)))
            if (e.legacy() != null && e.legacy().getClass().getName().contains("EntityMagnet")) {
                var pig = net.minecraft.world.entity.EntityTypes.PIG.create(l, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
                pig.setPos(e.getX(), e.getY() - 1, e.getZ());
                pig.setNoGravity(true);
                pig.setNoAi(true);
                l.addFreshEntity(pig);
            }
        // the client clicks at 94 of its own clock, which can lag: seen at any tick of the next two seconds counts
        if (t >= 95 && t <= 135 && !"ok".equals(out.get("ob:craneGrabs"))) check(out, "craneGrabs", held(l, sp), "no pig hangs on the magnet");
        if (t == 190) {
            sp.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            for (var pig : l.getEntitiesOfClass(Pig.class, new AABB(sp.blockPosition()).inflate(24))) pig.discard();
        }
    }

    /** One line for each change, with its tick. */
    private static void log(Map<String, Object> out, String name, int t, String now) {
        String all = (String) out.getOrDefault(name, "");
        if (!all.endsWith(": " + now)) out.put(name, (all.isEmpty() ? "" : all + " | ") + t + ": " + now);
    }

    private static boolean held(Level l, Player p) {
        return l.getEntitiesOfClass(Pig.class, new AABB(p.blockPosition()).inflate(24)).stream().anyMatch(pig -> pig.isPassenger());
    }

    private static double magnet(Level l, Player p) {
        for (var e : l.getEntitiesOfClass(LegacyBridgeEntity.class, new AABB(p.blockPosition()).inflate(24)))
            if (e.legacy() != null && e.legacy().getClass().getName().contains("EntityMagnet")) return e.getY();
        return Double.NaN;
    }

    private static final BlockPos CANNON_AT = AT.offset(0, 0, 0), TARGET = FLOOR.offset(0, 0, -7);

    private static void cannon(ServerPlayer sp, int t, Map<String, Object> out) {
        var l = sp.level();
        if (t == 0) {
            clear(l);
            sp.getInventory().clearContent();
            sp.setItemSlot(EquipmentSlot.CHEST, ItemStack.EMPTY);
            l.setBlock(CANNON_AT, block("cannon").defaultBlockState(), 3);
            hold(sp, pointer());
            stand(sp, 0, 0, 2, 180F, 40F);
        }
        if (t == 14 || t == 28 || t == 44) { // what the pointer and the server saw, to explain a failure without another run
            var lp = LegacyMenus.player(sp);
            var eye = sp.position().add(0, 1.62, 0);
            var hit = l.clip(new ClipContext(eye, eye.add(sp.getLookAngle().scale(10)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, sp));
            out.merge("pointerLog", t + ": held " + sp.getMainHandItem().getHoverName().getString() + " " + sp.getMainHandItem().getComponentsPatch() + ", sneaking " + sp.isShiftKeyDown() + "/" + lp.func_70093_af()
                    + ", pitch " + sp.getXRot() + " yaw " + sp.getYRot() + ", ray " + hit.getBlockPos() + " " + l.getBlockState(hit.getBlockPos()).getBlock(), (a, b) -> a + " | " + b);
        }
        if (t == 50) { l.setBlock(CANNON_AT.east(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3); stand(sp, 6, 0, 2, 180F, 30F); }
        if (t == 70) { // it takes what it shoots out of an inventory beside it
            l.setBlock(CANNON_AT.west(), Blocks.CHEST.defaultBlockState(), 3);
            ((net.minecraft.world.level.block.entity.ChestBlockEntity) l.getBlockEntity(CANNON_AT.west())).setItem(0, new ItemStack(Items.GOLD_INGOT));
        }
        if (t == 140) {
            var shot = l.getEntities((Entity) null, new AABB(FLOOR).inflate(14), e -> !(e instanceof Player));
            boolean near = shot.stream().anyMatch(e -> e.position().distanceTo(Vec3.atCenterOf(TARGET.above())) < 2.5);
            var chest = l.getBlockEntity(CANNON_AT.west()) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity c ? name(c.getItem(0)) : "none";
            check(out, "cannonShoots", near && chest.equals("empty"), "entities " + shot.stream().map(e -> e.getType().toShortString() + e.position()).toList() + ", target " + TARGET + ", chest " + chest);
            l.setBlock(CANNON_AT.east(), Blocks.AIR.defaultBlockState(), 3);
        }
    }

    private static void shower(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        if (t == 0) {
            clear(l);
            sp.getInventory().clearContent();
            l.setBlock(BACK, block("tank").defaultBlockState(), 3);
            hold(sp, item("openblocks:xp_shower", 1));
            sp.giveExperienceLevels(-1000);
            stand(sp, 0, 0, 3, 180F, 0F);
        }
        if (t == 5) {
            call(field(tile(l, BACK), "tank"), "fill", new FluidStack(FluidRegistry.getFluid("xpjuice"), 8000), true);
            xpFrom = fluid(tile(l, BACK));
        }
        if (t == 30) { l.setBlock(SPOUT.east(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3); stand(sp, 0, 0, 1, 180F, -60F); }
        if (t == 100) {
            int left = fluid(tile(l, BACK));
            check(out, "xpShower", l.getBlockState(SPOUT).is(block("xp_shower")) && sp.totalExperience > 0 && left >= 0 && left < xpFrom,
                    "shower " + l.getBlockState(SPOUT) + ", player xp " + sp.totalExperience + ", tank " + xpFrom + " -> " + left);
            l.setBlock(SPOUT.east(), Blocks.AIR.defaultBlockState(), 3);
        }
    }

    /** Sky blocks, plain and powered (the powered ones show the sky through), for a picture. */
    private static void sky(ServerPlayer sp, int t) {
        var l = sp.level();
        if (t != 0) return;
        clear(l);
        sp.getInventory().clearContent();
        for (int x = -3; x <= 3; x++) for (int y = 0; y <= 2; y++) if (x != 0) l.setBlock(AT.offset(x, y, -3), block("sky").defaultBlockState(), 3);
        for (int y = 0; y <= 2; y++) l.setBlock(AT.offset(3, y, -4), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        for (int x = 1; x <= 3; x++) for (int y = 0; y <= 2; y++) l.setBlock(AT.offset(x, y, -4), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        stand(sp, 0, 0, 2, 180F, -5F);
    }

    /** OpenBlocks' pointer: one of the metadata items of openblocks:generic. */
    private static ItemStack pointer() {
        var generic = BuiltInRegistries.ITEM.getValue(id("openblocks:generic_unstackable"));
        for (int meta = 0; meta < 32; meta++) {
            var s = LegacyContent.stack(generic, meta);
            if (LegacyStacks.toLegacy(s).func_77977_a().endsWith("pointer")) return s;
        }
        return ItemStack.EMPTY;
    }

    static final class Client {
        private Client() {}

        private static BlockPos grave;
        private static long mineFrom;
        private static double fallFrom;

        static void client(Minecraft mc, int t, Map<String, Object> out) {
            var p = mc.player;
            if (p == null || mc.level == null) return;
            if (t < SETTLE) return;
            if (t < XP) window(mc, (t - SETTLE) / EACH, (t - SETTLE) % EACH, out);
            else if (t < HEAL) {
                if (t == XP) p.getInventory().setSelectedSlot(0);
                if (t - XP == 60) check(out, "xpDrain", p.experienceLevel < 10 && fluid(tile(mc.level, AT)) > 0, "level " + p.experienceLevel + ", tank " + fluid(tile(mc.level, AT)));
                if (t - XP == 62) shot(mc, out, "xpDrain");
            } else if (t < LIFT) {
                if (t - HEAL == 75) check(out, "healer", p.getHealth() >= 9F && p.getFoodData().getFoodLevel() > 10, "health " + p.getHealth() + ", food " + p.getFoodData().getFoodLevel());
            } else if (t < GRAVE) {
                int s = t - LIFT;
                if (s == 20) key(mc, mc.options.keyJump, true);
                if (s == 24) key(mc, mc.options.keyJump, false);
                if (s == 35) check(out, "elevatorUp", Math.abs(p.getY() - (AT.getY() + 5)) < 0.2, "y " + p.getY());
                if (s == 60) key(mc, mc.options.keyShift, true);
                if (s == 64) key(mc, mc.options.keyShift, false);
                if (s == 80) check(out, "elevatorDown", Math.abs(p.getY() - AT.getY()) < 0.2, "y " + p.getY());
            } else if (t < BAG) grave(mc, t - GRAVE, out);
            else if (t < GLIDER) {
                int s = t - BAG;
                if (s == 30) mc.gameMode.useItem(p, InteractionHand.MAIN_HAND);
                if (s == 55) shot(mc, out, "bag");
                if (s == 60) check(out, "bagSleeps", p.isSleeping(), "not asleep, screen " + mc.gui.screen() + ", told " + out.get("lastChat"));
                if (s == 200) check(out, "bagWakes", !p.isSleeping() && mc.gui.screen() == null, "sleeping " + p.isSleeping() + ", screen " + mc.gui.screen());
            } else if (t < CRANE) {
                int s = t - GLIDER;
                if (s == 10) mc.gameMode.useItem(p, InteractionHand.MAIN_HAND);
                if (s == 14) fallFrom = p.getY();
                if (s == 54) check(out, "gliderFlies", fallFrom - p.getY() > 0.5 && fallFrom - p.getY() < 14, "fell " + (fallFrom - p.getY()));
                if (s == 40) { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); }
                if (s == 52) shot(mc, out, "glider");
                if (s == 56) { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.gameMode.useItem(p, InteractionHand.MAIN_HAND); }
            } else if (t < CANNON) {
                int s = t - CRANE;
                if (s >= 20 && s <= 90) log(out, "craneLog", s, String.format("magnet %.2f, using %s, sneaking %s", magnet(mc.level, p), p.isUsingItem(), p.isShiftKeyDown()));
                if (s == 26) key(mc, mc.options.keyShift, true);
                if (s == 30) { fallFrom = magnet(mc.level, p); mc.gameMode.useItem(p, InteractionHand.MAIN_HAND); key(mc, mc.options.keyUse, true); }
                if (s == 80) { key(mc, mc.options.keyUse, false); key(mc, mc.options.keyShift, false); }
                if (s == 94) KeyMapping.click(mc.options.keyAttack.getKey());
                if (s == 114) check(out, "craneGrabs", held(mc.level, p), "no pig hangs on the magnet: " + mc.level.getEntitiesOfClass(Pig.class, new AABB(p.blockPosition()).inflate(24)).stream().map(pig -> pig.position() + " vehicle " + pig.getVehicle()).toList());
                if (s == 70) mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                if (s == 88) shot(mc, out, "crane");
                if (s == 90) {
                    double now = magnet(mc.level, p);
                    check(out, "craneMagnet", !Double.isNaN(fallFrom) && fallFrom - now > 0.5, "magnet height " + fallFrom + " -> " + now);
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                }
            } else if (t >= SHOWER) {
                int s = t - SHOWER;
                if (s == 14) click(mc, BACK, Direction.SOUTH, true); // hung on the tank's side
                if (s == 75) shot(mc, out, "xpShower");
                if (s == 100) check(out, "xpShower", mc.level.getBlockState(SPOUT).is(block("xp_shower")) && p.totalExperience > 0 && fluid(tile(mc.level, BACK)) < 8000,
                        "shower " + mc.level.getBlockState(SPOUT) + ", player xp " + p.totalExperience + ", tank " + fluid(tile(mc.level, BACK)));
                if (t == SKY + 60) shot(mc, out, "sky");
            } else {
                int s = t - CANNON;
                if (s == 8) key(mc, mc.options.keyShift, true);
                if (s == 16) p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(CANNON_AT).add(0, -0.4, 0));
                if (s == 20) mc.gameMode.useItem(p, InteractionHand.MAIN_HAND); // the pointer takes the cannon
                if (s == 30) { p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(TARGET).add(0, 0.15, 0)); }
                if (s == 34) mc.gameMode.useItem(p, InteractionHand.MAIN_HAND); // and points at where it should shoot
                if (s == 40) key(mc, mc.options.keyShift, false);
                if (s == 120) shot(mc, out, "cannon");
                if (s == 140) {
                    boolean near = !mc.level.getEntities((Entity) null, new AABB(TARGET.above()).inflate(2.5), e -> !(e instanceof Player)).isEmpty();
                    check(out, "cannonShoots", near, "nothing near the target");
                }
            }
        }

        private static void grave(Minecraft mc, int s, Map<String, Object> out) {
            var p = mc.player;
            if (s == 60) grave = null;
            // after a respawn far away the grave's chunk is only here again once the server has put the player beside it (its step 80)
            if (s >= 60 && s <= 200 && grave == null) {
                for (var q : BlockPos.betweenClosed(FLOOR.offset(-6, -1, -6), FLOOR.offset(6, 6, 6))) if (mc.level.getBlockState(q).is(block("grave"))) grave = q.immutable();
                if (grave != null || s == 200) check(out, "graveMade", grave != null, "no grave on the client, the player at " + p.position());
                if (grave != null) out.put("graveSeenAt", s + ", the player at " + p.position());
            }
            // aimed well before the picture: a screenshot shows the frame drawn before this tick
            if (s == 220 && grave != null) p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atBottomCenterOf(grave).add(0, 0.2, 0));
            if (s == 240 && grave != null) { out.put("graveLook", mc.level.getBlockState(grave) + " " + mc.level.getBlockState(grave).getRenderShape() + " eyes " + p.getEyePosition() + " grave " + grave); p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atBottomCenterOf(grave).add(0, 0.2, 0)); shot(mc, out, "grave"); }
            if (s >= 242 && s < 340 && grave != null && !mc.level.getBlockState(grave).isAir()) {
                if (mineFrom == 0) mineFrom = System.nanoTime();
                mc.mouseHandler.grabMouse();
                p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atBottomCenterOf(grave).add(0, 0.2, 0));
                key(mc, mc.options.keyAttack, true);
            }
            if (s == 340 || grave != null && s > 242 && mc.level.getBlockState(grave).isAir()) key(mc, mc.options.keyAttack, false);
            if (s == 345 && grave != null) { p.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atBottomCenterOf(grave)); key(mc, mc.options.keyUp, true); } // over the dropped items
            if (s == 375 || grave != null && s > 345 && p.getZ() <= grave.getZ() + 0.5) key(mc, mc.options.keyUp, false);
            if (s == 379) out.put("graveMined", "attack from the first step to here: " + (System.nanoTime() - mineFrom) / 1_000_000 + " ms");
            if (s == 380) check(out, "graveItemsBack", count(p, Items.DIAMOND) == 7 && count(p, Items.IRON_SWORD) == 1 && count(p, Items.GOLDEN_HELMET) == 1,
                    count(p, Items.DIAMOND) + " diamonds, " + count(p, Items.IRON_SWORD) + " swords, grave " + (grave == null ? "none" : mc.level.getBlockState(grave).toString()));
        }

        private static void window(Minecraft mc, int k, int t, Map<String, Object> out) {
            var w = WINDOWS[k];
            var p = mc.player;
            if (t == 2) p.getInventory().setSelectedSlot(0);
            if (t == 10) click(mc, FLOOR, Direction.UP, false); // place it
            if (w.block().equals("big_button") && (t == 20 || t == 26)) key(mc, mc.options.keyShift, t == 20); // its window opens on a sneaking click
            if (t == 18) p.getInventory().setSelectedSlot(8);
            if (t == 22) click(mc, AT, Direction.SOUTH, false); // open it
            if (t == 32) { // the bottler then takes 40 ticks
                for (var put : w.put()) move(mc, put[0], Integer.parseInt(put[1]));
            }
            if (t == 86) {
                var screen = mc.gui.screen();
                var menu = p.containerMenu;
                var got = new ArrayList<String>();
                boolean ok = screen instanceof LegacyScreen;
                for (String e : w.expect()) {
                    var want = e.split(":");
                    int i = Integer.parseInt(want[0]);
                    String has = ok && i < menu.slots.size() ? name(menu.getSlot(i).getItem()) : "?";
                    got.add(i + ":" + has);
                    ok &= has.equals(want[1]);
                }
                check(out, "window_" + w.block(), ok, "screen " + screen + ", slots " + got);
                shot(mc, out, w.block());
            }
            if (t == 92) p.closeContainer();
        }

        private static void key(Minecraft mc, KeyMapping k, boolean down) { KeyMapping.set(k.getKey(), down); }

        private static void click(Minecraft mc, BlockPos at, Direction face, boolean look) {
            var on = Vec3.atCenterOf(at).add(face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);
            if (look) mc.player.lookAt(EntityAnchorArgument.Anchor.EYES, on);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(on, face, at, false));
        }

        /** Pick the stack up from the player's part of the window and put it in that machine slot; put back what was refused. */
        static void move(Minecraft mc, String item, int slot) {
            var menu = mc.player.containerMenu;
            for (int i = 0; i < menu.slots.size(); i++) {
                var s = menu.slots.get(i);
                if (s.container != mc.player.getInventory() || !BuiltInRegistries.ITEM.getKey(s.getItem().getItem()).equals(id(item))) continue;
                mc.gameMode.handleContainerInput(menu.containerId, i, 0, ContainerInput.PICKUP, mc.player);
                mc.gameMode.handleContainerInput(menu.containerId, slot, 0, ContainerInput.PICKUP, mc.player);
                if (!menu.getCarried().isEmpty()) mc.gameMode.handleContainerInput(menu.containerId, i, 0, ContainerInput.PICKUP, mc.player);
                return;
            }
        }

        private static void shot(Minecraft mc, Map<String, Object> out, String name) {
            mc.gui.hud.getChat().clearMessages(false);
            mc.gui.toastManager().clear();
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "openblocks-" + name + ".png", mc.gameRenderer.mainRenderTarget(), 1, m -> {});
        }
    }
}
