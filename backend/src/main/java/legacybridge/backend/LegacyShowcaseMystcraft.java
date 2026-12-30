package legacybridge.backend;

import legacybridge.v1122.net.minecraft.item.ItemStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import static legacybridge.backend.LegacySmokeTools.call;
import static legacybridge.backend.LegacySmokeTools.field;

/**
 * Showcase -PshowcaseMystcraft=true (SHOTS=18 WAIT=200): the blocks, inventory and windows, a linking book, then the player links
 * into a new Age by clicking its book's link panel and links home. -PshowcaseMystcraft=again (SHOTS=2), after that run: the player
 * links to the same Age with the book still carried and looks for the block left there. =sky (SHOTS=16 WAIT=200): an Age written
 * with a sun, moon, stars and rainbow, looked at round the clock (the mod's own sky renderer).
 */
final class LegacyShowcaseMystcraft {
    private LegacyShowcaseMystcraft() {}

    private static final String[] WINDOWS = {"blockinkmixer", "writingdesk", "blockbookbinder", "blocklinkmodifier", "blockbookstand", "blocklectern"};
    private static BlockPos at;
    private static String[] pages = {"terrainvoid"}; // all void on purpose: only the link panel's "Generate Platform" holds the player

    static void tick(Minecraft mc, int t) {
        var server = mc.getSingleplayerServer();
        if (server == null) return;
        var id = mc.player.getUUID();
        java.util.function.BiConsumer<Integer, ServerStep> on = (when, step) -> {
            if (t == when) server.execute(() -> {
                try { step.run(server.getPlayerList().getPlayer(id)); }
                catch (Throwable e) { LegacyBridgeMod.LOG.error("showcase: mystcraft step at {} failed", when, e); }
            });
        };
        if (System.getProperty("legacybridge.showcaseMystcraft").equals("again")) {
            // 1.12.2 leaves a used book behind: the Age's lies where it was used, so right-click that one
            on.accept(300, sp -> {
                sp.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
                var left = books(sp);
                LegacyBridgeMod.LOG.info("showcase: {} book(s) lie here, {} in the bag", left.size(), sp.getInventory().countItem(item("agebook")));
                sp.getAbilities().flying = false; sp.onUpdateAbilities(); // standing: a fall shows
                if (!left.isEmpty()) sp.connection.teleport(left.get(0).getX(), left.get(0).getY(), left.get(0).getZ() + 1.5, 180F, 40F); // within reach
                if (!left.isEmpty()) LegacyBridgeMod.LOG.info("showcase: right-clicked the book: {}", sp.interactOn(left.get(0), InteractionHand.MAIN_HAND, left.get(0).position()));
            });
            if (t == 380) link(mc);
            on.accept(700, sp -> {
                var p = sp.blockPosition();
                boolean left = false;
                for (var b : BlockPos.betweenClosed(p.getX() - 8, 0, p.getZ() - 8, p.getX() + 8, 255, p.getZ() + 8)) // any height: it arrives where it likes
                    left |= sp.level().getBlockState(b).is(Blocks.DIAMOND_BLOCK);
                LegacyBridgeMod.LOG.info("showcase: after a restart the player is at {} alive {} on {}", p.toShortString(), sp.isAlive(), sp.level().getBlockState(p.below()).getBlock().getDescriptionId());
                LegacyBridgeMod.LOG.info("showcase: after a restart the player is in {} and the block left there is {}", sp.level().dimension().identifier(), left ? "still there" : "MISSING");
                sp.forceSetRotation(0F, false, 20F, false);
            });
            if (t == 760) shot(mc, "again");
            on.accept(780, sp -> sp.forceSetRotation(0F, false, -40F, false));
            if (t == 840) shot(mc, "again, up");
            return;
        }
        if (t == 120 && mc.player.isDeadOrDying()) { mc.player.respawn(); mc.gui.setScreen(null); } // a void Age in the last run
        if (System.getProperty("legacybridge.showcaseMystcraft").equals("sky")) { sky(mc, t, on); return; }
        on.accept(220, LegacyShowcaseMystcraft::scene);
        for (int side = 0; side < 4; side++) { // the writing desk from each side
            int from = 228 + side * 15, dx = new int[] {0, -1, 0, 1}[side], dz = new int[] {1, 0, -1, 0}[side];
            float yaw = new float[] {180F, -90F, 0F, 90F}[side];
            on.accept(from, sp -> sp.connection.teleport(block(1).getX() + 0.5 + dx * 2.5, block(1).getY() + 1, block(1).getZ() + 0.5 + dz * 2.5, yaw, 40F));
            if (t == from + 12) shot(mc, "desk side " + side);
        }
        for (int side = 0; side < 2; side++) { // close up: the left three windowed blocks, then the right three
            int k = 1 + side * 3, from = 290 + side * 40;
            on.accept(from, sp -> { var p = block(k); sp.connection.teleport(p.getX() + 0.5, p.getY() + 1, p.getZ() + 4.5, 180F, 30F); });
            if (t == from + 35) shot(mc, "blocks " + (side == 0 ? "left" : "right"));
        }
        on.accept(370, sp -> sp.setGameMode(GameType.SURVIVAL));
        if (t == 390) mc.gui.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
        if (t == 440) { shot(mc, "inventory"); mc.gui.setScreen(null); }
        on.accept(450, sp -> sp.setGameMode(GameType.CREATIVE));
        for (int w = 0; w < WINDOWS.length; w++) {
            final int k = w;
            on.accept(460 + w * 80, sp -> {
                close(sp);
                var p = block(k);
                sp.connection.teleport(p.getX() + 0.5, p.getY() + 1, p.getZ() + 2.2, 180F, 40F);
                sp.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
                LegacyBridgeMod.LOG.info("showcase: {} clicked: {}", WINDOWS[k], click(sp, p));
            });
            if (t == 520 + w * 80) shot(mc, WINDOWS[w]);
        }
        on.accept(920, sp -> { close(sp); hold(sp, "linkbook"); });
        on.accept(940, sp -> use(sp, "linkbook"));
        if (t == 1000) shot(mc, "linking book");
        on.accept(1005, sp -> { close(sp); hold(sp, "agebook"); sp.getAbilities().flying = false; sp.onUpdateAbilities(); }); // standing: a fall shows
        on.accept(1025, sp -> use(sp, "agebook"));
        if (t == 1090) shot(mc, "descriptive book");
        if (t == 1100) link(mc);
        on.accept(1450, sp -> {
            var level = (ServerLevel) sp.level();
            LegacyBridgeMod.LOG.info("showcase: the player is in {} at {}", level.dimension().identifier(), sp.blockPosition().toShortString());
            LegacyBridgeMod.LOG.info("showcase: alive {} at y {}; under the arrival spot: {} {}", sp.isAlive(), sp.blockPosition().getY(), level.getBlockState(sp.blockPosition().below()).getBlock().getDescriptionId(),
                    level.getBlockState(sp.blockPosition().below(2)).getBlock().getDescriptionId()); // the mod's "Generate Platform"
            level.setBlockAndUpdate(sp.blockPosition().offset(2, 0, 2), Blocks.DIAMOND_BLOCK.defaultBlockState());
            sp.getAbilities().flying = true;
            sp.onUpdateAbilities();
            sp.connection.teleport(sp.getX(), sp.getY() + 8, sp.getZ(), 0F, 15F);
        });
        if (t == 1560) {
            var sky = mc.level.environmentAttributes();
            LegacyBridgeMod.LOG.info("showcase: age sky {} fog {} clouds {}", sky.getValue(net.minecraft.world.attribute.EnvironmentAttributes.SKY_COLOR, mc.player.position(), null),
                    sky.getValue(net.minecraft.world.attribute.EnvironmentAttributes.FOG_COLOR, mc.player.position(), null), sky.getValue(net.minecraft.world.attribute.EnvironmentAttributes.CLOUD_COLOR, mc.player.position(), null));
        }
        if (t == 1560) shot(mc, "age");
        on.accept(1570, sp -> sp.forceSetRotation(0F, false, -50F, false));
        if (t == 1630) shot(mc, "age sky");
        on.accept(1640, sp -> hold(sp, "home"));
        on.accept(1660, sp -> use(sp, "home"));
        if (t == 1700) link(mc);
        if (t == 1900) shot(mc, "home again");
        on.accept(1900, sp -> LegacyBridgeMod.LOG.info("showcase: back in {} at {}", sp.level().dimension().identifier(), sp.blockPosition().toShortString()));
    }

    private static void sky(Minecraft mc, int t, java.util.function.BiConsumer<Integer, ServerStep> on) {
        pages = new String[] {"terrainflat", "sunnormal", "moonnormal", "starsnormal", "rainbow", "weatheroff"};
        on.accept(220, LegacyShowcaseMystcraft::scene);
        on.accept(260, sp -> { hold(sp, "agebook"); sp.getAbilities().flying = false; sp.onUpdateAbilities(); });
        on.accept(280, sp -> use(sp, "agebook"));
        if (t == 340) link(mc);
        on.accept(640, sp -> {
            sp.getAbilities().flying = true;
            sp.onUpdateAbilities();
            sp.connection.teleport(sp.getX(), sp.getY() + 6, sp.getZ(), 0F, -25F);
        });
        // {time of day, yaw, pitch}: all round at noon, the sun low on both sides, then the night
        int[][] views = {{6000, -90, -30}, {6000, 0, -30}, {6000, 90, -30}, {6000, 180, -30}, {6000, 0, -90},
                {500, -90, -10}, {11800, 90, -10}, {18000, -90, -45}, {18000, 90, -45}, {18000, 0, -90},
                {1500, 0, -90}, {3000, 0, -90}, {9000, 0, -90}, {13500, 0, -90}, {15000, 0, -90}, {21000, 0, -90}};
        for (int i = 0; i < views.length; i++) {
            var v = views[i];
            on.accept(700 + i * 60, sp -> {
                LegacyWorlds.get(sp.level()).func_72877_b(v[0]);
                sp.forceSetRotation(v[1], false, v[2], false);
            });
            if (t == 750 + i * 60) {
                LegacyBridgeMod.LOG.info("showcase: the mod's sky drew {} quads at time {}", LegacySkyRender.skyQuads, v[0]);
                shot(mc, "sky " + v[0] + " yaw " + v[1] + " pitch " + v[2]);
            }
        }
    }

    private interface ServerStep { void run(ServerPlayer sp) throws Throwable; }

    private static void shot(Minecraft mc, String what) {
        mc.gui.hud.getChat().clearMessages(false);
        LegacyBridgeMod.LOG.info("showcase: picture of {}: dimension {}, screen {}", what, mc.level.dimension().identifier(),
                mc.gui.screen() == null ? "none" : mc.gui.screen().getClass().getSimpleName());
        Screenshot.grab(mc, false);
    }

    /** A click on the open book's link panel (the right-hand page of its first leaf). */
    private static void link(Minecraft mc) {
        if (!(mc.gui.screen() instanceof LegacyScreen s)) { LegacyBridgeMod.LOG.warn("showcase: no book open to click"); return; }
        int w = s.getImageWidth(), h = s.getImageHeight();
        double x = (s.width - w) / 2 + w * 239 / 327.0, y = (s.height - h) / 2 + 61;
        var e = new net.minecraft.client.input.MouseButtonEvent(x, y, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0));
        LegacyBridgeMod.LOG.info("showcase: link panel clicked at {},{} of a {}x{} window: {}", x, y, w, h, s.mouseClicked(e, false));
        s.mouseReleased(e);
    }

    private static void close(ServerPlayer sp) {
        LegacyMenus.closeLast(sp.getUUID());
        sp.closeContainer();
    }

    private static Object click(ServerPlayer sp, BlockPos p) {
        return sp.gameMode.useItemOn(sp, sp.level(), sp.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false));
    }

    private static BlockPos block(int window) { return at.offset(-7 + window * 3, 0, -2); }

    private static net.minecraft.world.item.Item item(String path) { return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("mystcraft", path)); }

    /** The book carried in the inventory goes into the hand. */
    private static void hold(ServerPlayer sp, String which) {
        var inv = sp.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            var st = inv.getItem(i);
            var name = which.equals("home") ? "Home" : which.equals("agebook") ? "Age" : "Link";
            if (!st.getHoverName().getString().equals(name)) continue;
            var held = st.copy();
            inv.setItem(i, inv.getItem(inv.getSelectedSlot()).copy());
            sp.setItemInHand(InteractionHand.MAIN_HAND, held);
            return;
        }
        LegacyBridgeMod.LOG.warn("showcase: the player carries no {}", which);
    }

    private static void use(ServerPlayer sp, String which) {
        LegacyBridgeMod.LOG.info("showcase: used the {}: {}", which, sp.gameMode.useItem(sp, sp.level(), sp.getMainHandItem(), InteractionHand.MAIN_HAND));
    }

    private static void scene(ServerPlayer sp) throws Throwable {
        var level = (ServerLevel) sp.level();
        at = (LegacyShowcase.center() != null ? LegacyShowcase.center() : sp.blockPosition()).offset(-30, 40, -30); // in the open: light
        for (int dx = -10; dx <= 10; dx++) for (int dz = -7; dz <= 7; dz++) for (int dy = -1; dy <= 4; dy++)
            level.setBlock(at.offset(dx, dy, dz), (dy < 0 ? Blocks.STONE : Blocks.AIR).defaultBlockState(), 3);
        books(sp).forEach(net.minecraft.world.entity.Entity::discard); // left by earlier runs
        for (int w = 0; w < WINDOWS.length; w++) place(level, sp, WINDOWS[w], block(w));
        int i = 0;
        for (String name : new String[] {"blockbookreceptacle", "blockcrystal", "blockdecay", "blockstarfissure", "linkportal", "fluidblockblackink"})
            place(level, sp, name, at.offset(-7 + 3 * i++, 0, -5));
        level.setBlock(block(1), Blocks.AIR.defaultBlockState(), 3);
        sp.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(item("writingdesk")));
        LegacyBridgeMod.LOG.info("showcase: placed the desk by hand: {}", click(sp, block(1).below()));
        var inv = sp.getInventory();
        inv.clearContent();
        for (var it : BuiltInRegistries.ITEM)
            if (BuiltInRegistries.ITEM.getKey(it).getNamespace().equals("mystcraft")) inv.add(new net.minecraft.world.item.ItemStack(it));
        // the two books of the journey: one home to this stage, one to a new Age (the link panel the binder is given)
        var world = LegacyWorlds.get(level);
        var lp = LegacyMenus.player(sp);
        sp.connection.teleport(at.getX() + 0.5, at.getY(), at.getZ() + 4.5, 180F, 20F);
        var home = new ItemStack(((LegacyBridgeItem) item("linkbook")).legacy());
        call(home.func_77973_b(), "initialize", world, home, lp);
        var page = Class.forName("com.xcompwiz.mystcraft.page.Page", true, home.func_77973_b().getClass().getClassLoader());
        var binder = world.func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(block(2).getX(), block(2).getY(), block(2).getZ()));
        call(field(binder, "inventory"), "setStackInSlot", 0, new ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151116_aA));
        // fixed symbols and seed
        call(binder, "insertPage", (ItemStack) call(page, "createLinkPage", "Generate Platform"), 0);
        for (int p = 0; p < pages.length; p++)
            call(binder, "insertPage", (ItemStack) call(page, "createSymbolPage", new legacybridge.v1122.net.minecraft.util.ResourceLocation("mystcraft", pages[p])), p + 1);
        call(binder, "setBookTitle", "Showcase Age");
        var agebook = (ItemStack) call(binder, "getCraftedItem");
        call(binder, "buildItem", agebook, lp);
        call(agebook.func_77973_b(), "setSeed", lp, agebook, 42L);
        // named, so hold() takes these and not the blank books among all the mod's items
        for (var st : new net.minecraft.world.item.ItemStack[] {named(home, "Home"), named(agebook, "Age"), named(home, "Link")}) {
            if (!inv.add(st)) LegacyBridgeMod.LOG.warn("showcase: no room for {}", st);
        }
        // a book on the stand and the lectern
        for (int w = 4; w <= 5; w++) {
            sp.setItemInHand(InteractionHand.MAIN_HAND, LegacyStacks.toModern(home.func_77946_l()));
            click(sp, block(w));
        }
        sp.setItemInHand(InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
    }

    private static net.minecraft.world.item.ItemStack named(ItemStack book, String name) {
        var st = LegacyStacks.toModern(book);
        st.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal(name));
        return st;
    }

    /** The mod's book entities lying near the player. */
    private static java.util.List<net.minecraft.world.entity.Entity> books(ServerPlayer sp) {
        return sp.level().getEntities(sp, sp.getBoundingBox().inflate(48),
                e -> e instanceof LegacyBridgeEntity b && b.legacy() != null && b.legacy().getClass().getSimpleName().equals("EntityLinkbook"));
    }

    private static void place(ServerLevel level, ServerPlayer sp, String name, BlockPos p) {
        var block = BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath("mystcraft", name));
        if (block instanceof LegacyBridgeBlock lb)
            LegacyWorlds.get(level).func_175656_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()), lb.legacy().func_176223_P());
        else LegacyBridgeMod.LOG.warn("showcase: no block {}", name);
    }
}
