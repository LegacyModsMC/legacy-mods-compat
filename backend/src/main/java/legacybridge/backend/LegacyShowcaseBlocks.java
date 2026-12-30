package legacybridge.backend;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/** -PshowcaseBlocks=<mod id>: every block of a mod, placed by the player with its item, ten to a picture (SHOTS = pages; the log names them). */
final class LegacyShowcaseBlocks {
    private LegacyShowcaseBlocks() {}
    private static final int PER_PAGE = 10, TICKS = 100;

    static void tick(Minecraft mc, int ticks, String mod) {
        var server = mc.getSingleplayerServer();
        var id = mc.player.getUUID();
        int page = Math.max(0, (ticks - 220) / TICKS - 1), step = (ticks - 220) % TICKS; // the first page is set twice: its chunks load meanwhile
        if (ticks < 220 || server == null) return;
        if (step == 0) server.execute(() -> page(server.getPlayerList().getPlayer(id), mod, page));
        if (step == 80 && ticks > 320) {
            mc.gui.setScreen(null);
            if (!mc.gui.hud.isHidden()) mc.gui.hud.toggle();
            mc.gui.hud.getChat().clearMessages(false);
            Screenshot.grab(mc, false);
        }
    }

    private static void page(ServerPlayer sp, String mod, int page) {
        if (sp == null) return;
        List<ItemStack> all = new ArrayList<>();
        for (var b : LegacyRegistration.bridgedItems())
            if (b.id().getNamespace().equals(mod) && b.modern() instanceof BlockItem)
                for (var v : LegacyContent.variants(b.legacy(), b.id().getNamespace(), b.id().getPath())) all.add(LegacyContent.stack(b.modern(), v.meta()));
        var level = sp.level();
        var at = (LegacyShowcase.center() != null ? LegacyShowcase.center() : sp.blockPosition()).above(80).offset(-40, 0, -20); // open sky, clear of the other builds
        for (var p : BlockPos.betweenClosed(at.offset(-7, -1, -6), at.offset(7, 6, 6))) level.setBlock(p, (p.getY() < at.getY() ? Blocks.SMOOTH_STONE : Blocks.AIR).defaultBlockState(), 2);
        for (var e : level.getEntities(sp, new net.minecraft.world.phys.AABB(at).inflate(12))) e.discard();
        sp.getAbilities().flying = true;
        sp.onUpdateAbilities();
        var names = new StringBuilder();
        for (int i = 0; i < PER_PAGE && page * PER_PAGE + i < all.size(); i++) {
            var stack = all.get(page * PER_PAGE + i);
            boolean back = i < PER_PAGE / 2; // the back row stands two blocks higher
            var spot = at.offset((i % (PER_PAGE / 2)) * 2 - 4, back ? 2 : 0, back ? -3 : 0);
            if (back) for (int y = 0; y < 2; y++) level.setBlock(spot.atY(at.getY() + y), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
            sp.snapTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 2.5, 180, 30); // in front of it, looking at it, as a player places one
            sp.setItemInHand(InteractionHand.MAIN_HAND, stack.copy());
            var used = sp.gameMode.useItemOn(sp, level, sp.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atBottomCenterOf(spot), Direction.UP, spot.below(), false));
            if (level.getBlockState(spot).isAir()) { // one that hangs (XP shower): against the underside of a block
                level.setBlock(spot.above(), Blocks.SMOOTH_STONE.defaultBlockState(), 2);
                used = sp.gameMode.useItemOn(sp, level, sp.getMainHandItem(), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atBottomCenterOf(spot.above()), Direction.DOWN, spot.above(), false));
            }
            names.append(i == 0 ? "" : ", ").append(stack.getHoverName().getString()).append(level.getBlockState(spot).isAir() ? " (NOT PLACED: " + used + ")" : "");
        }
        sp.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        sp.connection.teleport(at.getX() + 0.5, at.getY() + 1.5, at.getZ() + 4.5, 180F, 22F);
        LegacyBridgeMod.LOG.info("showcase: {} blocks, picture {} of {}: {}", mod, page + 1, (all.size() + PER_PAGE - 1) / PER_PAGE, names);
    }
}
