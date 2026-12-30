package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;

/**
 * Multiplayer, Logistics Pipes as a player uses it: by clicks and keys only they put down chests, pipes, a crafting table and a
 * power junction with an IC2 generator, put a module and an upgrade in, set the pipes up in their own windows, order from the
 * request pipe and the remote orderer, log out and in again, order once more and break a pipe. Each check is out "lp:name" = "ok"
 * or the reason; the server only watches (it moves the player once, onto the broken pipe's drops).
 */
final class LegacyMpLogistics {
    private LegacyMpLogistics() {}

    private static final BlockPos FLOOR = LegacyMultiplayerTest.BASE.offset(100, 0, -60);
    static final int LENGTH = 3000;

    // the pipes in a row, each with its inventory north of it. The junction gets a spare pipe (FEED) with no inventory: beside a
    // provider it can take the pipe's facing from its chest, and beside a pipe that receives items Logistics Pipes 0.10.4.49
    // (which mixes up directions when a pipe has several neighbours) can push a delivery into it
    private static final BlockPos PROVIDER = at(0, 1), BASIC = at(1, 1), SUPPLIER = at(2, 1), CHASSIS = at(3, 1), CRAFTER = at(4, 1), REQUEST = at(5, 1),
            STOCK = at(0, 0), SINK = at(1, 0), KEPT = at(2, 0), SOURCE = at(3, 0), TABLE = at(4, 0), DELIVERED = at(5, 0),
            FEED = at(-1, 1), JUNCTION = at(-1, 2), GENERATOR = at(-1, 3), REMOTE = at(5, 2), REMOTE_CHEST = at(5, 3);
    private static final double STAND_X = 3.0, STAND_Z = 3.3;

    private static final String[][] PLACED = {{"minecraft:chest", "STOCK"}, {"minecraft:chest", "SINK"}, {"minecraft:chest", "KEPT"}, {"minecraft:chest", "SOURCE"}, {"minecraft:chest", "DELIVERED"},
            {"logisticspipes:crafting_table", "TABLE"}, {"logisticspipes:pipe_provider", "PROVIDER"}, {"logisticspipes:pipe_basic", "BASIC"}, {"logisticspipes:pipe_supplier", "SUPPLIER"},
            {"logisticspipes:pipe_chassis_mk2", "CHASSIS"}, {"logisticspipes:pipe_crafting", "CRAFTER"}, {"logisticspipes:pipe_request", "REQUEST"}, {"logisticspipes:pipe_remote_orderer", "REMOTE"},
            {"logisticspipes:pipe_basic", "FEED"}, {"logisticspipes:power_junction", "JUNCTION"}, {"ic2:te", "GENERATOR"}, {"minecraft:chest", "REMOTE_CHEST"}};

    private static BlockPos spot(String name) {
        return switch (name) {
            case "STOCK" -> STOCK; case "SINK" -> SINK; case "KEPT" -> KEPT; case "SOURCE" -> SOURCE; case "DELIVERED" -> DELIVERED; case "TABLE" -> TABLE;
            case "PROVIDER" -> PROVIDER; case "BASIC" -> BASIC; case "SUPPLIER" -> SUPPLIER; case "CHASSIS" -> CHASSIS; case "CRAFTER" -> CRAFTER;
            case "REQUEST" -> REQUEST; case "REMOTE" -> REMOTE; case "REMOTE_CHEST" -> REMOTE_CHEST; case "JUNCTION" -> JUNCTION; case "FEED" -> FEED; default -> GENERATOR;
        };
    }

    static boolean loaded() {
        return BuiltInRegistries.ITEM.containsKey(Identifier.parse("logisticspipes:pipe_basic")) && BuiltInRegistries.ITEM.containsKey(Identifier.parse("ic2:te"));
    }

    private static BlockPos at(int x, int z) { return FLOOR.offset(x, 1, z); }
    private static net.minecraft.world.item.Item item(String id) { return BuiltInRegistries.ITEM.getValue(Identifier.parse(id)); }
    private static void check(Map<String, Object> out, String name, boolean ok, String why) { out.put("lp:" + name, ok ? "ok" : why); }

    private static int in(Container c, net.minecraft.world.item.Item i) {
        int n = 0;
        for (int k = 0; k < c.getContainerSize(); k++) if (c.getItem(k).is(i)) n += c.getItem(k).getCount();
        return n;
    }
    private static int chest(Level l, BlockPos at, net.minecraft.world.item.Item i) { return l.getBlockEntity(at) instanceof Container c ? in(c, i) : -1; }
    /** What the block would save. */
    private static String saved(Level l, BlockPos at) {
        var te = l.getBlockEntity(at);
        return te == null ? "" : te.saveWithFullMetadata(l.registryAccess()).toString();
    }
    private static String power(Level l) {
        try { return l.getBlockEntity(JUNCTION) instanceof LegacyBridgeBlockEntity b ? String.valueOf(field(b.legacy(), "internalStorage")) : "no junction"; }
        catch (ReflectiveOperationException e) { return e.toString(); }
    }

    // ---- server ----
    private static ServerPlayer first;
    /** How far the server has seen things go; each is latched the first time it holds. */
    private static final java.util.Set<String> seen = new java.util.HashSet<>();
    private static int broke = -1;

    /** Latch "ok" the first time it holds. */
    private static void see(Map<String, Object> out, String name, boolean ok) {
        if (ok && seen.add(name)) { out.put("lp:" + name, "ok"); LegacyBridgeMod.LOG.info("MP logistics: server sees {}", name); }
    }

    private static void stand(ServerPlayer sp, double x, double z) {
        sp.connection.teleport(FLOOR.getX() + x, FLOOR.getY() + 1, FLOOR.getZ() + z, 180F, 40F);
    }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        var l = sp.level();
        if (t == 0) {
            seen.clear();
            broke = -1;
            first = sp;
            sp.closeContainer();
            sp.setGameMode(GameType.SURVIVAL);
            sp.removeAllEffects();
            sp.setHealth(20F);
            sp.getFoodData().setFoodLevel(20);
            for (var p : BlockPos.betweenClosed(FLOOR.offset(-4, 0, -4), FLOOR.offset(10, 4, 7)))
                l.setBlock(p, p.getY() == FLOOR.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            sp.resetFallDistance();
            stand(sp, STAND_X, STAND_Z);
        }
        if (t == 20) {
            for (var e : l.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(FLOOR).inflate(24), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
            var inv = sp.getInventory();
            inv.clearContent();
            var stacks = new ArrayList<ItemStack>(List.of(new ItemStack(Items.CHEST, 6), new ItemStack(Items.COBBLESTONE, 64), new ItemStack(Items.DIRT, 32),
                    new ItemStack(Items.OAK_LOG, 8), new ItemStack(Items.GOLD_INGOT, 4), new ItemStack(Items.COAL, 16), new ItemStack(Items.NETHERITE_PICKAXE)));
            for (String id : new String[] {"pipe_basic", "pipe_basic", "pipe_provider", "pipe_supplier", "pipe_chassis_mk2", "pipe_crafting", "pipe_request", "pipe_remote_orderer", "power_junction",
                    "crafting_table", "module_extractor", "module_item_sink", "upgrade_speed", "upgrade_sneaky", "pipe_controller", "pipe_manager", "remote_orderer"})
                stacks.add(new ItemStack(item("logisticspipes:" + id)));
            stacks.add(LegacyContent.stack(item("ic2:te"), 3)); // the generator
            for (int i = 0; i < stacks.size(); i++) inv.setItem(9 + i, stacks.get(i));
            // never pick the slot here: the client isn't told, and then never re-sends the one it already has (the server's hand stays elsewhere)
            out.put("lpStarted", true);
        }
        if (t <= 30) return;
        // what the server sees, whenever it first holds
        var missing = new ArrayList<String>();
        for (var p : PLACED) if (!BuiltInRegistries.BLOCK.getKey(l.getBlockState(spot(p[1])).getBlock()).toString().equals(p[0])
                && !(p[0].startsWith("logisticspipes:pipe") && l.getBlockEntity(spot(p[1])) != null)) missing.add(p[1]); // every pipe is the same block
        if (t % 200 == 0) LegacyBridgeMod.LOG.info("MP logistics: at {}: player at {} in {}, {}, {}", t, sp.position().subtract(Vec3.atLowerCornerOf(FLOOR)), sp.level().dimension().identifier(), sp.gameMode.getGameModeForPlayer(), where(sp.level()));
        see(out, "placed", missing.isEmpty());
        see(out, "powered", !power(l).equals("0") && !power(l).equals("no junction"));
        see(out, "moduleIn", saved(l, CHASSIS).contains("logisticspipes:module_extractor") && saved(l, CHASSIS).contains("logisticspipes:module_item_sink"));
        see(out, "upgradeIn", saved(l, CHASSIS).contains("logisticspipes:upgrade_speed"));
        see(out, "filterSet", saved(l, BASIC).contains("minecraft:gold_ingot"));
        see(out, "supplierSet", saved(l, SUPPLIER).contains("minecraft:cobblestone"));
        see(out, "sideTaken", saved(l, SUPPLIER).contains("LPSNEAKY-SIDE")); // the sneaky upgrade's side, picked in the 3D view
        see(out, "extracted", chest(l, SINK, Items.GOLD_INGOT) > 0);
        see(out, "supplied", chest(l, KEPT, Items.COBBLESTONE) == 16);
        see(out, "ordered", chest(l, DELIVERED, Items.DIRT) >= 5);
        see(out, "crafted", chest(l, DELIVERED, Items.OAK_PLANKS) >= 4);
        see(out, "remoteOrdered", chest(l, REMOTE_CHEST, Items.DIRT) == 2);
        see(out, "received", sp.getInventory().countItem(Items.OAK_PLANKS) >= 4 && seen.contains("ordered"));
        see(out, "supplierTaken", seen.contains("supplied") && sp != first && chest(l, KEPT, Items.COBBLESTONE) < 16);
        see(out, "rejoinSupplied", seen.contains("supplierTaken") && chest(l, KEPT, Items.COBBLESTONE) == 16);
        see(out, "rejoinOrdered", sp != first && chest(l, DELIVERED, Items.DIRT) >= 5);
        see(out, "rejoinSettings", sp != first && saved(l, BASIC).contains("minecraft:gold_ingot") && saved(l, SUPPLIER).contains("minecraft:cobblestone")
                && saved(l, CHASSIS).contains("logisticspipes:module_extractor") && saved(l, CHASSIS).contains("logisticspipes:upgrade_speed"));
        if (broke < 0 && seen.contains("moduleIn") && l.getBlockState(CHASSIS).isAir()) { broke = t; stand(sp, CHASSIS.getX() - FLOOR.getX() + 0.5, CHASSIS.getZ() - FLOOR.getZ() + 0.5); } // onto the drops
        if (broke >= 0 && t == broke + 40) stand(sp, STAND_X, STAND_Z);
        see(out, "brokeBack", broke >= 0 && sp.getInventory().countItem(item("logisticspipes:pipe_chassis_mk2")) == 1 && sp.getInventory().countItem(item("logisticspipes:module_extractor")) == 1
                && sp.getInventory().countItem(item("logisticspipes:module_item_sink")) == 1 && sp.getInventory().countItem(item("logisticspipes:upgrade_speed")) == 1);
        if (t == LENGTH - 10) {
            for (String n : SERVER_CHECKS) if (!seen.contains(n)) out.put("lp:" + n, "never seen; missing " + missing + ", junction " + power(l) + ", kept " + chest(l, KEPT, Items.COBBLESTONE)
                    + " cobblestone, delivered " + chest(l, DELIVERED, Items.DIRT) + " dirt " + chest(l, DELIVERED, Items.OAK_PLANKS) + " planks, sink " + chest(l, SINK, Items.GOLD_INGOT)
                    + " gold, chassis " + cut(saved(l, CHASSIS)));
            sp.closeContainer();
        }
    }

    /** Every item about: the chests, what is in the pipes and what lies on the ground. */
    private static String where(Level l) {
        var b = new StringBuilder();
        for (var p : PLACED) {
            var at = spot(p[1]);
            if (l.getBlockEntity(at) instanceof Container c) { b.append(p[1]).append('['); for (int i = 0; i < c.getContainerSize(); i++) if (!c.getItem(i).isEmpty()) b.append(c.getItem(i)).append(' '); b.append("] "); }
            else if (p[0].startsWith("logisticspipes:pipe")) {
                var s = saved(l, at);
                for (String key : new String[] {"travelingEntities", "sendqueue", "buffercontents"}) { int i = s.indexOf(key + ":[{"); if (i >= 0) b.append(p[1]).append(' ').append(s, i, Math.min(s.length(), i + 200)).append(' '); }
            }
        }
        for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(FLOOR).inflate(24)))
            b.append("on the ground ").append(e.getItem()).append(" at ").append(e.blockPosition().subtract(FLOOR).toShortString()).append(' ');
        return b.toString();
    }

    private static final String[] SERVER_CHECKS = {"placed", "powered", "moduleIn", "upgradeIn", "filterSet", "sideTaken", "supplierSet", "extracted", "supplied", "ordered", "received", "crafted",
            "remoteOrdered", "rejoinSettings", "supplierTaken", "rejoinSupplied", "rejoinOrdered", "brokeBack"};

    private static String cut(String s) { return s.length() > 300 ? s.substring(0, 300) : s; }

    // ---- client: only what a player can do ----
    static final class Client {
        private Client() {}

        private record Step(String name, BooleanSupplier when, Runnable act) {}
        private static final List<Step> STEPS = new ArrayList<>();
        private static final List<String> skipped = new ArrayList<>();
        private static int step, next, waiting;

        static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) {
            if (t == 0) { STEPS.clear(); skipped.clear(); build(mc, out); step = 0; next = 40; waiting = -1; }
            if (mc.player == null || mc.level == null) return;
            if (step < STEPS.size() && t >= next) {
                var s = STEPS.get(step);
                if (waiting < 0) waiting = t;
                boolean ready = s.when().getAsBoolean();
                if (!ready && t < waiting + 240) return;
                LegacyBridgeMod.LOG.info("MP logistics: step {} {}{}: at {} {}", step, s.name(), ready ? "" : " SKIPPED", mc.player.position().subtract(Vec3.atLowerCornerOf(FLOOR)), state(mc));
                if (!ready) skipped.add(step + " " + s.name());
                else try { s.act().run(); }
                catch (RuntimeException e) { LegacyBridgeMod.LOG.error("MP logistics: step {} failed", step, e); skipped.add(step + " " + s.name() + ": " + e); } // the rest still runs
                step++;
                waiting = -1;
                next = t + 8; // the server answers each click before the next
            }
            if (t == LENGTH - 20) {
                out.put("lpSteps", step + "/" + STEPS.size() + " skipped " + skipped);
                if (step < STEPS.size() || !skipped.isEmpty()) LegacyBridgeMod.LOG.error("MP logistics: {}", out.get("lpSteps"));
            }
        }

        private static String state(net.minecraft.client.Minecraft mc) {
            var m = mc.player.containerMenu;
            var b = new StringBuilder("screen " + window(mc) + " carried " + m.getCarried() + " hand " + mc.player.getMainHandItem());
            if (mc.gui.screen() != null) for (var sl : m.slots) if (!sl.getItem().isEmpty()) b.append(" [").append(sl.index).append(' ').append(sl.getItem()).append(']');
            return b.toString();
        }

        private static void add(String name, BooleanSupplier when, Runnable act) { STEPS.add(new Step(name, when, act)); }
        private static void then(String name, Runnable act) { add(name, () -> true, act); }
        private static void pause(int steps) { for (int i = 0; i < steps; i++) then("wait", () -> {}); }

        private static void build(net.minecraft.client.Minecraft mc, Map<String, Object> out) {
            BooleanSupplier closed = () -> mc.gui.screen() == null;
            add("arrived", () -> mc.player.getInventory().countItem(item("logisticspipes:pipe_basic")) == 2 && mc.player.onGround()
                    && mc.player.position().distanceTo(Vec3.atLowerCornerOf(FLOOR).add(STAND_X, 1, STAND_Z)) < 0.5, () -> sneak(mc, true)); // sneaking: chests stay single
            place(mc, STOCK, "minecraft:chest"); place(mc, SINK, "minecraft:chest"); place(mc, KEPT, "minecraft:chest"); place(mc, SOURCE, "minecraft:chest"); place(mc, DELIVERED, "minecraft:chest");
            place(mc, TABLE, "logisticspipes:crafting_table");
            then("stand up", () -> sneak(mc, false));
            place(mc, PROVIDER, "logisticspipes:pipe_provider"); place(mc, BASIC, "logisticspipes:pipe_basic"); place(mc, SUPPLIER, "logisticspipes:pipe_supplier");
            place(mc, CHASSIS, "logisticspipes:pipe_chassis_mk2"); place(mc, CRAFTER, "logisticspipes:pipe_crafting"); place(mc, REQUEST, "logisticspipes:pipe_request");
            place(mc, FEED, "logisticspipes:pipe_basic"); place(mc, JUNCTION, "logisticspipes:power_junction"); place(mc, GENERATOR, "ic2:te"); place(mc, REMOTE, "logisticspipes:pipe_remote_orderer");
            then("sneak", () -> sneak(mc, true));
            place(mc, REMOTE_CHEST, "minecraft:chest"); // what the remote orderer's pipe delivers into
            then("stand up", () -> sneak(mc, false));
            // coal in the generator
            open(mc, GENERATOR, null, "");
            then("coal", () -> quickMove(mc, "minecraft:coal"));
            then("close", () -> mc.player.closeContainer());
            // the chests
            open(mc, STOCK, null, "");
            then("fill stock", () -> { quickMove(mc, "minecraft:cobblestone"); quickMove(mc, "minecraft:dirt"); quickMove(mc, "minecraft:oak_log"); });
            then("close", () -> mc.player.closeContainer());
            // one module and the upgrade by hand
            hold(mc, "logisticspipes:module_extractor");
            add("put the module in", closed, () -> click(mc, CHASSIS));
            hold(mc, "logisticspipes:upgrade_speed");
            add("put the upgrade in", closed, () -> click(mc, CHASSIS));
            // the other module by the chassis window
            open(mc, CHASSIS, "logisticspipes:pipe_manager", "GuiChassisPipe");
            then("second module", () -> move(mc, "logisticspipes:module_item_sink", 1));
            then("chassis shot", () -> shot(mc, "chassis-window"));
            then("close", () -> mc.player.closeContainer());
            // the basic pipe takes gold
            open(mc, BASIC, "logisticspipes:pipe_manager", "");
            then("filter", () -> move(mc, "minecraft:gold_ingot", 0));
            then("filter shot", () -> { check(out, "filterShown", shows(mc, Items.GOLD_INGOT), state(mc)); shot(mc, "basic-window"); });
            then("close", () -> mc.player.closeContainer());
            // the supplier keeps 16 cobblestone: take that many back out to show it
            open(mc, STOCK, null, "");
            then("take 16 back", () -> { takeOne(mc, Items.COBBLESTONE, 16); takeOne(mc, Items.OAK_LOG, 1); }); // a log for the crafting table's recipe
            then("close", () -> mc.player.closeContainer());
            open(mc, SUPPLIER, "logisticspipes:pipe_manager", "GuiSupplierPipe");
            then("supplier pattern", () -> move(mc, "minecraft:cobblestone", 0));
            then("supplier shot", () -> { check(out, "supplierShown", shows(mc, Items.COBBLESTONE), state(mc)); shot(mc, "supplier-window"); });
            then("close", () -> mc.player.closeContainer());
            // a sneaky upgrade, and its 3D side view by the pipe controller: a drag turns it
            hold(mc, "logisticspipes:upgrade_sneaky");
            add("put the sneaky upgrade in", closed, () -> click(mc, SUPPLIER));
            open(mc, SUPPLIER, "logisticspipes:pipe_controller", "GuiPipeController");
            then("controller shot", () -> shot(mc, "pipe-controller"));
            then("upgrades tab", () -> mouse(mc.gui.screen(), (mc.gui.screen().width - ((LegacyScreen) mc.gui.screen()).getImageWidth()) / 2 + 40, (mc.gui.screen().height - ((LegacyScreen) mc.gui.screen()).getImageHeight()) / 2 + 10));
            then("tab shot", () -> shot(mc, "pipe-controller-upgrades"));
            then("configure", () -> button(mc, "!"));
            add("3D view", () -> yaw(mc) != null, () -> {});
            pause(2);
            then("drag", () -> {
                var screen = mc.gui.screen();
                Float before = yaw(mc);
                double x = screen.width / 2.0, y = screen.height / 2.0;
                var down = new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0);
                screen.mouseClicked(new net.minecraft.client.input.MouseButtonEvent(x, y, down), false);
                for (int i = 1; i <= 5; i++) screen.mouseDragged(new net.minecraft.client.input.MouseButtonEvent(x + i * 12, y, down), 12, 0);
                Float after = yaw(mc);
                screen.mouseReleased(new net.minecraft.client.input.MouseButtonEvent(x + 60, y, down));
                check(out, "turned", before != null && after != null && !before.equals(after), "yaw " + before + " -> " + after);
            });
            pause(1);
            then("3D shot", () -> shot(mc, "side-view"));
            pause(3); // the view takes a choice only half a second after opening
            then("pick a side", () -> { var at = chestTop(mc); if (at != null) mc.gui.screen().mouseClicked(new net.minecraft.client.input.MouseButtonEvent(at[0], at[1], RIGHT), false); });
            then("picked shot", () -> {
                String face = null;
                try { var sel = field(field(field(gui(mc), "subGui"), "configDisplay"), "selection"); if (sel != null) face = String.valueOf(field(sel, "face")); }
                catch (ReflectiveOperationException | RuntimeException e) { face = null; }
                check(out, "sidePicked", "up".equals(face), "picked " + face + " " + state(mc));
                shot(mc, "side-picked"); });
            then("let go", () -> { var at = chestTop(mc); if (at != null) mc.gui.screen().mouseReleased(new net.minecraft.client.input.MouseButtonEvent(at[0], at[1], RIGHT)); });
            then("close", () -> mc.player.closeContainer());
            // gold for the extractor
            open(mc, SOURCE, null, "");
            then("fill source", () -> quickMove(mc, "minecraft:gold_ingot"));
            then("close", () -> mc.player.closeContainer());
            // the crafting table's recipe, then the crafting pipe reads it
            open(mc, TABLE, null, "GuiLogisticsCraftingTable");
            then("recipe", () -> move(mc, "minecraft:oak_log", 0));
            then("table shot", () -> shot(mc, "crafting-table-window"));
            then("close", () -> mc.player.closeContainer());
            open(mc, CRAFTER, "logisticspipes:pipe_manager", "GuiCraftingPipe");
            then("import", () -> button(mc, "Import"));
            pause(2);
            then("crafter shot", () -> { check(out, "recipeImported", shows(mc, Items.OAK_PLANKS), state(mc)); shot(mc, "crafting-pipe-window"); });
            then("close", () -> mc.player.closeContainer());
            pause(20);
            // order dirt and planks at the request pipe
            order(mc, "ordered", Items.DIRT, 5);
            pause(10);
            order(mc, "crafted", Items.OAK_PLANKS, 4);
            pause(30);
            open(mc, DELIVERED, null, "");
            then("delivered shot", () -> shot(mc, "delivered"));
            then("take it all", () -> { check(out, "arrived", inMenu(mc, Items.DIRT) == 5 && inMenu(mc, Items.OAK_PLANKS) >= 4, state(mc)); quickMoveOut(mc, Items.DIRT); quickMoveOut(mc, Items.OAK_PLANKS); });
            then("close", () -> mc.player.closeContainer());
            // the remote orderer: link it to its pipe, then use it anywhere
            hold(mc, "logisticspipes:remote_orderer");
            add("link remote", closed, () -> click(mc, REMOTE));
            add("use remote", closed, () -> { aim(mc, Vec3.atCenterOf(FLOOR.offset(3, 8, -3))); mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND); });
            add("remote window", () -> window(mc).contains("Orderer") && cell(mc, Items.DIRT) != null, () -> pick(mc, Items.DIRT));
            then("remote more", () -> button(mc, "+"));
            then("remote request", () -> button(mc, "Request"));
            then("remote shot", () -> shot(mc, "remote-orderer"));
            then("close", () -> mc.player.closeContainer());
            pause(30);
            // log out and in again
            then("rejoin", () -> {
                var server = mc.getCurrentServer();
                LegacyMultiplayerTest.Client.leaving();
                mc.disconnectFromWorld(net.minecraft.client.multiplayer.ClientLevel.DEFAULT_QUIT_MESSAGE);
                net.minecraft.client.gui.screens.ConnectScreen.startConnecting(new net.minecraft.client.gui.screens.TitleScreen(), mc,
                        net.minecraft.client.multiplayer.resolver.ServerAddress.parseString(server.ip), server, false, null);
            });
            pause(12);
            add("back", () -> mc.player != null && mc.gui.screen() == null && mc.player.onGround(), () -> {});
            open(mc, BASIC, "logisticspipes:pipe_manager", "");
            then("filter again", () -> { check(out, "rejoinFilter", shows(mc, Items.GOLD_INGOT), state(mc)); shot(mc, "rejoin-basic-window"); });
            then("close", () -> mc.player.closeContainer());
            open(mc, SUPPLIER, "logisticspipes:pipe_manager", "GuiSupplierPipe");
            then("supplier again", () -> { check(out, "rejoinSupplier", shows(mc, Items.COBBLESTONE), state(mc)); shot(mc, "rejoin-supplier-window"); });
            then("close", () -> mc.player.closeContainer());
            open(mc, KEPT, null, "");
            then("take the cobblestone", () -> quickMoveOut(mc, Items.COBBLESTONE));
            then("close", () -> mc.player.closeContainer());
            pause(5);
            order(mc, "rejoinOrder", Items.DIRT, 5);
            pause(30);
            // break the chassis pipe and get everything back
            hold(mc, "minecraft:netherite_pickaxe");
            add("break", closed, () -> {});
            for (int i = 0; i < 12; i++) then("dig", () -> dig(mc, CHASSIS));
            then("let go", () -> release(mc));
            pause(8);
            then("broken", () -> { check(out, "brokeGot", mc.level.getBlockState(CHASSIS).isAir() && mc.player.getInventory().countItem(item("logisticspipes:module_extractor")) == 1, state(mc)); shot(mc, "after-breaking"); });
        }

        private static void place(net.minecraft.client.Minecraft mc, BlockPos at, String what) {
            hold(mc, what);
            add("place " + what, () -> mc.gui.screen() == null, () -> {
                var on = Vec3.atCenterOf(at.below()).add(0, 0.5, 0);
                aim(mc, on);
                var r = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(on, Direction.UP, at.below(), false));
            });
        }

        /** The item into the hand: from the hotbar, or swapped into its last slot. */
        private static void hold(net.minecraft.client.Minecraft mc, String what) {
            add("hold " + what, () -> mc.gui.screen() == null, () -> {
                var inv = mc.player.getInventory();
                for (int i = 0; i < 36; i++) if (inv.getItem(i).is(item(what))) {
                    if (i < 9) inv.setSelectedSlot(i);
                    else { mc.gameMode.handleContainerInput(mc.player.inventoryMenu.containerId, i, 8, ContainerInput.SWAP, mc.player); inv.setSelectedSlot(8); }
                    return;
                }
                LegacyBridgeMod.LOG.error("MP logistics: no {} to hold", what);
            });
        }

        private static void emptyHand(net.minecraft.client.Minecraft mc) {
            var inv = mc.player.getInventory();
            for (int i = 0; i < 9; i++) if (inv.getItem(i).isEmpty()) { inv.setSelectedSlot(i); return; }
            LegacyBridgeMod.LOG.error("MP logistics: no empty hotbar slot");
        }

        /** Right-click the block with that in hand (null: an empty hand) and wait for its window. */
        private static void open(net.minecraft.client.Minecraft mc, BlockPos at, String with, String window) {
            if (with == null) add("empty hand", () -> mc.gui.screen() == null, () -> emptyHand(mc)); else hold(mc, with);
            add("open " + at.subtract(FLOOR).toShortString(), () -> mc.gui.screen() == null, () -> click(mc, at));
            add("window " + window, () -> mc.gui.screen() != null && window(mc).contains(window), () -> {});
        }

        private static void order(net.minecraft.client.Minecraft mc, String name, net.minecraft.world.item.Item what, int count) {
            open(mc, REQUEST, null, "Orderer");
            add("pick " + what, () -> cell(mc, what) != null, () -> pick(mc, what));
            for (int i = 1; i < count; i++) then("more", () -> button(mc, "+"));
            then("request", () -> button(mc, "Request"));
            pause(2);
            then("request shot", () -> shot(mc, "request-" + name));
            then("close", () -> mc.player.closeContainer());
        }

        private static legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui(net.minecraft.client.Minecraft mc) {
            return mc.gui.screen() instanceof LegacyPlainScreen s ? s.gui() : mc.gui.screen() instanceof LegacyScreen l ? l.gui : null;
        }
        private static final net.minecraft.client.input.MouseButtonInfo RIGHT = new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT, 0);
        /** The top of the chest being configured (the view's middle is a corner between blocks, and the neighbours are never picked). */
        private static double[] chestTop(net.minecraft.client.Minecraft mc) {
            var at = viewMiddle(mc);
            return at == null ? null : new double[] {at[0] - 13, at[1] - 30};
        }
        /** The middle of the side view, in screen coordinates, or null when there is none. */
        private static double[] viewMiddle(net.minecraft.client.Minecraft mc) {
            try {
                var b = (java.awt.Rectangle) field(field(gui(mc), "subGui"), "bounds");
                // the mod gives glViewport a y counted from the top, so the view sits that far above the bottom
                return new double[] {b.x + b.width / 2.0, mc.gui.screen().height - (b.y + 10) - (b.height - 1) / 2.0};
            } catch (ReflectiveOperationException | RuntimeException e) { return null; }
        }

        /** The turn of the open window's 3D side view, or null when there is none. */
        private static Float yaw(net.minecraft.client.Minecraft mc) {
            try { return (Float) field(field(field(gui(mc), "subGui"), "configDisplay"), "yaw"); }
            catch (ReflectiveOperationException | RuntimeException e) { return null; }
        }

        private static String window(net.minecraft.client.Minecraft mc) {
            var g = gui(mc);
            return g != null ? g.getClass().getSimpleName() : String.valueOf(mc.gui.screen());
        }

        /** Where the request window draws that item (screen coordinates of its cell's middle), or null. */
        private static int[] cell(net.minecraft.client.Minecraft mc, net.minecraft.world.item.Item what) {
            try {
                var shown = field(gui(mc), "itemDisplay");
                for (var e : ((Map<?, ?>) field(shown, "map")).entrySet()) {
                    var made = (legacybridge.v1122.net.minecraft.item.ItemStack) call(call(e.getValue(), "getItem"), "makeNormalStack", 1);
                    if (!LegacyStacks.toModern(made).is(what)) continue;
                    return new int[] {(int) field(shown, "left") + (int) call(e.getKey(), "getValue1") + 9, (int) field(shown, "top") + (int) call(e.getKey(), "getValue2") + 9};
                }
                return null;
            } catch (ReflectiveOperationException | RuntimeException e) { return null; }
        }
        private static void pick(net.minecraft.client.Minecraft mc, net.minecraft.world.item.Item what) {
            var at = cell(mc, what);
            if (at != null) mouse(mc.gui.screen(), at[0], at[1]);
        }

        private static void mouse(net.minecraft.client.gui.screens.Screen screen, double x, double y) {
            var e = new net.minecraft.client.input.MouseButtonEvent(x, y, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0));
            screen.mouseClicked(e, false);
            screen.mouseReleased(e);
        }

        /** A 1.12.2 button of the open window, by what it says. */
        private static void button(net.minecraft.client.Minecraft mc, String label) {
            var g = gui(mc);
            if (g == null) return;
            var said = new ArrayList<String>();
            for (Object o : (List<?>) g.field_146292_n) {
                var b = (legacybridge.v1122.net.minecraft.client.gui.GuiButton) o;
                said.add(b.field_146126_j);
                if (label.equals(b.field_146126_j) && b.field_146125_m && b.field_146124_l) { mouse(mc.gui.screen(), b.field_146128_h + b.field_146120_f / 2.0, b.field_146129_i + b.field_146121_g / 2.0); return; }
            }
            LegacyBridgeMod.LOG.error("MP logistics: no button {} among {}", label, said);
        }

        private static void slot(net.minecraft.client.Minecraft mc, int slot, int button, ContainerInput how) {
            mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, slot, button, how, mc.player);
        }
        private static boolean own(net.minecraft.client.Minecraft mc, net.minecraft.world.inventory.Slot s) { return s.container == mc.player.getInventory(); }
        /** Shift-click every stack of that item in the player's part of the window. */
        private static void quickMove(net.minecraft.client.Minecraft mc, String what) {
            var menu = mc.player.containerMenu;
            for (int i = 0; i < menu.slots.size(); i++) if (own(mc, menu.getSlot(i)) && menu.getSlot(i).getItem().is(item(what))) slot(mc, i, 0, ContainerInput.QUICK_MOVE);
        }
        private static void quickMoveOut(net.minecraft.client.Minecraft mc, net.minecraft.world.item.Item what) {
            var menu = mc.player.containerMenu;
            for (int i = 0; i < menu.slots.size(); i++) if (!own(mc, menu.getSlot(i)) && menu.getSlot(i).getItem().is(what)) slot(mc, i, 0, ContainerInput.QUICK_MOVE);
        }
        private static int inMenu(net.minecraft.client.Minecraft mc, net.minecraft.world.item.Item what) {
            int n = 0;
            for (var s : mc.player.containerMenu.slots) if (!own(mc, s) && s.getItem().is(what)) n += s.getItem().getCount();
            return n;
        }
        /** Take exactly that many from the window's stack of it into an empty slot of the player's. */
        private static void takeOne(net.minecraft.client.Minecraft mc, net.minecraft.world.item.Item what, int n) {
            var menu = mc.player.containerMenu;
            for (int i = 0; i < menu.slots.size(); i++) {
                if (own(mc, menu.getSlot(i)) || !menu.getSlot(i).getItem().is(what)) continue;
                for (int to = menu.slots.size() - 1; to >= 0; to--) {
                    if (!own(mc, menu.getSlot(to)) || menu.getSlot(to).hasItem() || menu.getSlot(to).getContainerSlot() < 9) continue; // not the hotbar
                    slot(mc, i, 0, ContainerInput.PICKUP);
                    for (int k = 0; k < n; k++) slot(mc, to, 1, ContainerInput.PICKUP);
                    slot(mc, i, 0, ContainerInput.PICKUP);
                    return;
                }
            }
        }
        /** The window's nth slot that isn't the player's gets a click with that item on the cursor; the rest goes back. */
        private static void move(net.minecraft.client.Minecraft mc, String what, int nth) {
            var menu = mc.player.containerMenu;
            for (int i = 0, n = 0; i < menu.slots.size(); i++) if (!own(mc, menu.getSlot(i)) && n++ == nth) { LegacyMpOpenBlocks.Client.move(mc, what, i); return; }
            LegacyBridgeMod.LOG.error("MP logistics: the window has no slot {}", nth);
        }
        private static boolean shows(net.minecraft.client.Minecraft mc, net.minecraft.world.item.Item what) { return inMenu(mc, what) > 0; }

        private static void sneak(net.minecraft.client.Minecraft mc, boolean down) { net.minecraft.client.KeyMapping.set(mc.options.keyShift.getKey(), down); }

        /** Look at that point and tell the server so at once: the mods trace the ray themselves. */
        private static void aim(net.minecraft.client.Minecraft mc, Vec3 on) {
            var p = mc.player;
            p.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, on);
            mc.getConnection().send(new net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot(p.getYRot(), p.getXRot(), p.onGround(), p.horizontalCollision));
        }
        /** Right-click the middle of that block, from above. */
        private static void click(net.minecraft.client.Minecraft mc, BlockPos at) {
            var on = new Vec3(at.getX() + 0.5, at.getY() + 0.7, at.getZ() + 0.5);
            aim(mc, on);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(on, Direction.UP, at, false));
        }
        private static void dig(net.minecraft.client.Minecraft mc, BlockPos at) {
            if (mc.level.getBlockState(at).isAir()) { release(mc); return; }
            mc.mouseHandler.grabMouse();
            aim(mc, Vec3.atCenterOf(at));
            net.minecraft.client.KeyMapping.set(mc.options.keyAttack.getKey(), true);
        }
        private static void release(net.minecraft.client.Minecraft mc) { net.minecraft.client.KeyMapping.set(mc.options.keyAttack.getKey(), false); }

        private static void shot(net.minecraft.client.Minecraft mc, String name) {
            mc.gui.hud.getChat().clearMessages(false);
            mc.gui.toastManager().clear();
            net.minecraft.client.Screenshot.grab(mc.gameDirectory, "logistics-" + name + ".png", mc.gameRenderer.mainRenderTarget(), 1, m -> {});
        }
    }
}
