package legacybridge.backend;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;
import net.minecraft.client.Minecraft;

/**
 * Mystcraft by a real client: it opens the book binder, clicks leather, a link panel and a void-terrain page into it, types a title,
 * takes the descriptive book, uses it and clicks its link panel, arrives alive in the new void Age on the cobblestone platform the mod's world generator lays at its spawn, and
 * stays until the Age has been measured and its instability (raised to what a careless book has) works on it, then links home with a linking book written where it stood. The client acts when what it waits for is there, not at fixed ticks.
 */
final class LegacyMpMystcraft {
    private LegacyMpMystcraft() {}

    static final BlockPos FLOOR = LegacyMultiplayerTest.BASE.offset(-60, 0, -40), BINDER = FLOOR.offset(0, 1, -2);
    static final int LENGTH = 2400;

    static boolean loaded() { return legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("mystcraft"); }

    private static GameType mode;

    private static net.minecraft.world.item.Item item(String path) { return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("mystcraft", path)); }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) throws Throwable {
        double x = FLOOR.getX() + 0.5, y = FLOOR.getY() + 1, z = FLOOR.getZ() + 0.5;
        if (t == 0) {
            mode = sp.gameMode.getGameModeForPlayer();
            var over = sp.level().getServer().overworld();
            for (var p : BlockPos.betweenClosed(FLOOR.offset(-3, 0, -3), FLOOR.offset(3, 3, 3)))
                over.setBlock(p, (p.getY() == FLOOR.getY() ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 2);
            sp.closeContainer();
            sp.teleportTo(over, x, y, z, java.util.Set.of(), 180F, 30F, true);
            sp.setGameMode(GameType.SURVIVAL);
            sp.setHealth(sp.getMaxHealth());
            sp.removeAllEffects();
            for (var e : over.getEntities(sp, new net.minecraft.world.phys.AABB(FLOOR).inflate(24))) e.discard(); // earlier runs' books, and monsters
            var binder = (LegacyBridgeBlock) BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("mystcraft", "blockbookbinder"));
            LegacyWorlds.get(over).func_175656_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(BINDER.getX(), BINDER.getY(), BINDER.getZ()), binder.legacy().func_176223_P());
        }
        if (t == 10) {
            var lp = LegacyMenus.player(sp);
            var home = new ItemStack(((LegacyBridgeItem) item("linkbook")).legacy());
            call(home.func_77973_b(), "initialize", LegacyWorlds.get(sp.level()), home, lp);
            var page = Class.forName("com.xcompwiz.mystcraft.page.Page", true, home.func_77973_b().getClass().getClassLoader());
            var inv = sp.getInventory();
            inv.clearContent();
            inv.setSelectedSlot(8);
            inv.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.LEATHER));
            inv.setItem(1, LegacyStacks.toModern((ItemStack) call(page, "createLinkPage", "Generate Platform")));
            inv.setItem(2, LegacyStacks.toModern((ItemStack) call(page, "createSymbolPage", new legacybridge.v1122.net.minecraft.util.ResourceLocation("mystcraft", "terrainvoid"))));
            inv.setItem(3, LegacyStacks.toModern(home));
            out.put("mystStarted", true);
        }
        if (t > 10 && t < 400) watch(sp); // what the server has, whenever it changes: enough to see which click did nothing
        if (t <= 10 || t >= LENGTH - 10) {
            if (t == LENGTH - 10) { // left for the next run as found: not stranded in an Age
                LegacyBridgeMod.LOG.info("MP mystcraft: server at the end: {} at {}, health {}, {}", sp.level().dimension().identifier(), sp.blockPosition().toShortString(), sp.getHealth(), out);
                sp.closeContainer();
                sp.teleportTo(sp.level().getServer().overworld(), x, y, z, java.util.Set.of(), 180F, 30F, true);
                sp.setGameMode(mode);
            }
            return;
        }
        if (sp.isDeadOrDying()) out.put("mystDied", "tick " + t + " in " + sp.level().dimension().identifier() + " at " + sp.blockPosition().toShortString());
        var book = sp.getInventory().getItem(4);
        if (!out.containsKey("mystBook") && book.is(item("agebook"))) {
            var legacy = LegacyStacks.toLegacy(book);
            out.put("mystBook", book.getHoverName().getString() + " " + legacy.func_77978_p());
        }
        boolean inAge = sp.level().dimension().identifier().getPath().startsWith("mystcraft");
        var at = sp.blockPosition();
        if (inAge && sp.onGround() && !out.containsKey("mystArrived")) {
            var l = sp.level();
            int ground = 0; // a void Age has the platform and at most some decoration; terrain would be thousands of blocks here
            for (var p : BlockPos.betweenClosed(at.offset(-16, -16, -16), at.offset(16, -1, 16))) if (!l.getBlockState(p).isAir()) ground++;
            out.put("mystArrived", "on " + BuiltInRegistries.BLOCK.getKey(l.getBlockState(at.below()).getBlock()) + ", void " + (ground < 1000) + ", health " + (sp.getHealth() >= sp.getMaxHealth() ? "full" : sp.getHealth()));
            var reader = LegacyMenus.player(sp);
            var cl = ((LegacyBridgeItem) item("agebook")).legacy().getClass().getClassLoader();
            var data = Class.forName("com.xcompwiz.mystcraft.world.agedata.AgeData", true, cl).getMethod("getAge", int.class, boolean.class).invoke(null, reader.field_71093_bK, false);
            out.put("mystTerrain", ((List<?>) field(data, "symbols")).stream().map(String::valueOf).filter(n -> n.startsWith("mystcraft:terrain")).toList().toString());
        }
        if (inAge && out.containsKey("mystArrived") && !out.containsKey("mystUnstable")) {
            var provider = LegacyWorlds.get(sp.level()).field_73011_w;
            if (t % 20 == 0 && LegacyChunkEffects.counted(provider) > 400) { // again and again: the mod counts the blocks anew as more chunks come, and the score moves
                // most mild effects only reach who stands under the open sky: this Age may have grown a huge tree over the platform
                for (var p : BlockPos.betweenClosed(at.above(2), at.atY(sp.level().getMaxY()))) if (!sp.level().getBlockState(p).isAir()) sp.level().setBlock(p, Blocks.AIR.defaultBlockState(), 2);
                var controller = call(provider, "getAgeController");
                var debug = controller.getClass().getDeclaredField("debuginstability"); // the mod's own knob for testing
                debug.setAccessible(true);
                debug.setInt(controller, 0);
                int own = (Integer) call(controller, "getInstabilityScore");
                // each Age deals its effects from its own shuffled decks: about one in 40 gets only the two that help monsters at this score (1000 each; the player's cost 500)
                for (var deck : (java.util.Collection<?>) field(call(controller, "getInstabilityController"), "decks")) ((List<String>) field(deck, "cards")).sort(java.util.Comparator.comparing(c -> c.startsWith("enemy")));
                debug.setInt(controller, 2400 - own); // the mildest effects only: the next kind starts at 2500
                out.put("mystScore", "own " + own + ", held at " + call(controller, "getInstabilityScore") + " at tick " + t);
            }
            if (out.containsKey("mystScore") && !sp.getActiveEffects().isEmpty()) out.put("mystUnstable", sp.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()).toList() + " at tick " + t);
        }
        if (!inAge && out.containsKey("mystArrived") && sp.onGround() && !out.containsKey("mystBack"))
            out.put("mystBack", sp.level().dimension().identifier() + (at.closerThan(FLOOR.above(), 3) ? " home" : " at " + at.toShortString()));
    }

    private static String seen = "";

    private static void watch(ServerPlayer sp) throws Throwable {
        var tile = LegacyWorlds.get(sp.level().getServer().overworld()).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(BINDER.getX(), BINDER.getY(), BINDER.getZ()));
        var now = "binder title '" + (tile == null ? null : field(tile, "pendingtitle")) + "' pages "
                + (tile == null ? null : ((List<?>) field(tile, "pages")).stream().map(p -> String.valueOf(((ItemStack) p).func_77978_p())).toList())
                + ", window " + sp.containerMenu.getClass().getSimpleName() + ", carried " + sp.containerMenu.getCarried() + ", slot " + sp.getInventory().getSelectedSlot() + " holds " + sp.getMainHandItem();
        if (!now.equals(seen)) LegacyBridgeMod.LOG.info("MP mystcraft: server: {}", seen = now);
    }

    static final class Client {
        private static final List<Step> STEPS = new ArrayList<>();
        private static int step, next;

        private record Step(BooleanSupplier when, Runnable act) {}

        static void client(Minecraft mc, int t, Map<String, Object> out) {
            if (t == 0) { build(mc, out); step = 0; next = 40; }
            if (step < STEPS.size() && t >= next && STEPS.get(step).when().getAsBoolean()) {
                LegacyBridgeMod.LOG.info("MP mystcraft: step {}: {}", step, state(mc));
                STEPS.get(step).act().run();
                step++;
                next = t + 8; // the server answers each click before the next
            }
            if (t == LENGTH - 20) {
                out.put("mystSteps", step + "/" + STEPS.size() + (mc.gui.screen() == null ? "" : ", screen " + mc.gui.screen().getClass().getSimpleName()));
                LegacyBridgeMod.LOG.info("MP mystcraft: at the end, in {} at {}: {}", mc.level.dimension().identifier(), mc.player.blockPosition().toShortString(), state(mc));
            }
        }

        /** What is open, carried and in which slot: enough to see which click did nothing. */
        private static String state(Minecraft mc) {
            var m = mc.player.containerMenu;
            var b = new StringBuilder("screen " + (mc.gui.screen() instanceof LegacyScreen l ? l.legacyGuiName() + " " + l.width + "x" + l.height + " win " + l.getImageWidth() + "x" + l.getImageHeight() : String.valueOf(mc.gui.screen())) + " carried " + m.getCarried());
            for (var sl : m.slots) if (!sl.getItem().isEmpty()) b.append(" [").append(sl.index).append('@').append(sl.x).append(',').append(sl.y).append(' ').append(sl.getItem().getItem()).append(']');
            return b.toString();
        }

        private static void add(BooleanSupplier when, Runnable act) { STEPS.add(new Step(when, act)); }

        private static void build(Minecraft mc, Map<String, Object> out) {
            STEPS.clear();
            BooleanSupplier any = () -> true, noScreen = () -> mc.gui.screen() == null;
            add(noScreen, () -> {
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(BINDER), net.minecraft.core.Direction.UP, BINDER, false);
                out.put("mystBinderClick", String.valueOf(mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit)));
            });
            // window positions: the player's row is at y 165, leather slot (16,35), the page strip at y 65, the title box top left, the result (160,35)
            add(() -> window(mc, "GuiBookBinder"), () -> click(mc, 16, 165));
            add(any, () -> click(mc, 16, 35));
            add(any, () -> click(mc, 34, 165));
            add(any, () -> click(mc, 88, 65));
            add(any, () -> click(mc, 52, 165));
            add(any, () -> click(mc, 88, 65));
            add(any, () -> click(mc, 30, 16));
            add(any, () -> { for (char c : "Trip".toCharArray()) { // a key press, then its character, as a keyboard gives them (SDL: a is 4)
                mc.gui.screen().keyPressed(new net.minecraft.client.input.KeyEvent(4 + Character.toLowerCase(c) - 'a', 0, 0));
                mc.gui.screen().charTyped(new net.minecraft.client.input.CharacterEvent(c));
            } });
            add(any, () -> LegacyMultiplayerTest.Client.shot(mc)); // the filled binder, with its title
            add(any, () -> { // the finished book comes out by shift-click, then goes to hotbar slot 4
                var m = mc.player.containerMenu;
                for (var sl : m.slots) if (sl.x <= 160 && 160 < sl.x + 16 && sl.y <= 35 && 35 < sl.y + 16) {
                    mc.gameMode.handleContainerInput(m.containerId, sl.index, 0, net.minecraft.world.inventory.ContainerInput.QUICK_MOVE, mc.player);
                    break;
                }
            });
            add(any, () -> {
                var m = mc.player.containerMenu;
                var agebook = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("mystcraft", "agebook"));
                for (var sl : m.slots) if (sl.container == mc.player.getInventory() && sl.getItem().is(agebook)) {
                    out.put("mystShift", "in inventory slot " + sl.getContainerSlot());
                    if (sl.getContainerSlot() != 4) mc.gameMode.handleContainerInput(m.containerId, sl.index, 4, net.minecraft.world.inventory.ContainerInput.SWAP, mc.player);
                    break;
                }
            });
            add(any, () -> mc.gui.screen().onClose());
            add(noScreen, () -> use(mc, 4));
            add(() -> window(mc, "GuiBook"), () -> linkPanel(mc));
            add(() -> inAge(mc) && mc.gui.screen() == null && mc.player.onGround(), () -> out.put("mystClientArrived",
                    "on " + BuiltInRegistries.BLOCK.getKey(mc.level.getBlockState(mc.player.blockPosition().below()).getBlock()) + ", alive " + mc.player.isAlive()));
            add(any, () -> LegacyMultiplayerTest.Client.shot(mc));
            add(() -> !mc.player.getActiveEffects().isEmpty(), () -> out.put("mystClientUnstable", mc.player.getActiveEffects().stream().map(e -> e.getEffect().getRegisteredName()).toList().toString()));
            add(noScreen, () -> use(mc, 3));
            add(() -> window(mc, "GuiBook"), () -> linkPanel(mc));
            add(() -> !inAge(mc) && mc.gui.screen() == null && mc.player.onGround(), () -> out.put("mystClientBack", String.valueOf(mc.level.dimension().identifier())));
        }

        private static boolean inAge(Minecraft mc) { return mc.level.dimension().identifier().getPath().startsWith("mystcraft"); }

        private static boolean window(Minecraft mc, String gui) {
            return mc.gui.screen() instanceof LegacyScreen s && s.legacyGuiName() != null && s.legacyGuiName().endsWith("." + gui);
        }

        private static void use(Minecraft mc, int slot) {
            mc.player.getInventory().setSelectedSlot(slot);
            var r = mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            LegacyBridgeMod.LOG.info("MP mystcraft: used slot {} ({}): {}", slot, mc.player.getMainHandItem(), r);
        }

        /** A left click at this place in the open window. */
        private static void click(Minecraft mc, double gx, double gy) {
            var s = (LegacyScreen) mc.gui.screen();
            var e = new net.minecraft.client.input.MouseButtonEvent((s.width - s.getImageWidth()) / 2 + gx, (s.height - s.getImageHeight()) / 2 + gy,
                    new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0));
            s.mouseClicked(e, false);
            s.mouseReleased(e);
        }

        /** The open book's link panel, on the right-hand page. */
        private static void linkPanel(Minecraft mc) {
            var s = (LegacyScreen) mc.gui.screen();
            click(mc, s.getImageWidth() * 239 / 327.0, 61);
        }
    }
}
