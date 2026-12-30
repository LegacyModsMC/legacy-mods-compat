package legacybridge.backend;

import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Multiplayer, The Aether's machines by a real client: it right-clicks the altar, the freezer and the incubator, clicks a real
 * recipe and fuel into each window, sees the progress there, and later takes the repaired pickaxe out. Then it puts on the
 * gravitite set (gloves by right-click) and jumps, and in the Aether turns the Sun Altar's slider. Steps run t ticks after the
 * other checks; skipped without The Aether.
 */
final class LegacyMpAetherMachines {
    private LegacyMpAetherMachines() {}

    static final BlockPos FLOOR = LegacyMultiplayerTest.BASE.offset(-40, 0, -20);
    static final int FIRST = 680;
    static final int LENGTH = FIRST + LegacyMpAetherSets.LENGTH;
    private static final BlockPos SUN = new BlockPos(8, 200, 40);
    private static final String[] NAMES = {"enchanter", "freezer", "incubator"};
    /** Item and the machine slot it is clicked into. */
    private static final String[][][] PUT = {
        {{"skyroot_pickaxe", "0"}, {"ambrosium_shard", "1"}},
        {{"aercloud", "0"}, {"icestone", "1"}},
        {{"moa_egg", "0"}, {"ambrosium_torch", "1"}}}; // the incubator's window lists its egg slot first

    static boolean loaded() { return LegacyMpAether.loaded(); }

    private static BlockPos machine(int k) { return FLOOR.offset(2, 1, 2 * k - 2); }
    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath("aether_legacy", path); }
    private static ItemStack item(String path, int count) { return new ItemStack(BuiltInRegistries.ITEM.getValue(id(path)), count); }
    private static String name(ItemStack s) { return s.isEmpty() ? "empty" : BuiltInRegistries.ITEM.getKey(s.getItem()).getPath() + "x" + s.getCount() + (LegacyStacks.toLegacy(s).func_77984_f() && LegacyStacks.toLegacy(s).func_77952_i() > 0 ? " damaged" : ""); }

    private static String tile(net.minecraft.world.level.Level l, BlockPos at) {
        if (!(l.getBlockEntity(at) instanceof LegacyBridgeBlockEntity be) || !(be.legacy() instanceof legacybridge.v1122.net.minecraft.inventory.IInventory inv)) return "no tile";
        var out = new StringBuilder();
        for (int i = 0; i < inv.func_174890_g(); i++) out.append(inv.func_174887_a_(i)).append(' ');
        return out.toString().trim();
    }

    private static String slots(net.minecraft.world.level.Level l, BlockPos at) {
        if (!(l.getBlockEntity(at) instanceof LegacyBridgeBlockEntity be) || !(be.legacy() instanceof legacybridge.v1122.net.minecraft.inventory.IInventory inv)) return "no tile";
        var out = new java.util.ArrayList<String>();
        for (int i = 0; i < inv.func_70302_i_(); i++) out.add(name(LegacyStacks.toModern(inv.func_70301_a(i))));
        return out.toString();
    }

    static void server(ServerPlayer sp, int t, Map<String, Object> out) {
        if (t >= FIRST) { LegacyMpAetherSets.server(sp, t - FIRST, out); return; }
        var l = sp.level();
        if (t == 0) {
            for (var p : BlockPos.betweenClosed(FLOOR.offset(-4, 0, -4), FLOOR.offset(4, 8, 4))) l.setBlock(p, p.getY() == FLOOR.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
            for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new net.minecraft.world.phys.AABB(FLOOR).inflate(8), e -> !(e instanceof net.minecraft.world.entity.player.Player))) e.discard();
            for (int k = 0; k < 3; k++) l.setBlock(machine(k), BuiltInRegistries.BLOCK.getValue(id(NAMES[k])).defaultBlockState(), 3);
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            sp.removeAllEffects();
            sp.setHealth(20F);
            var inv = sp.getInventory();
            inv.clearContent();
            var legacyWorn = LegacyStacks.toLegacy(item("skyroot_pickaxe", 1));
            legacyWorn.func_77964_b(30);
            var worn = LegacyStacks.toModern(legacyWorn);
            var items = new ItemStack[] {worn, item("ambrosium_shard", 1), item("aercloud", 1), item("icestone", 1), item("ambrosium_torch", 2), item("moa_egg", 1)};
            for (int i = 0; i < items.length; i++) inv.setItem(i + 1, items[i]);
            sp.connection.teleport(FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, -90F, 20F);
        }
        for (int k = 0; k < 3; k++) {
            int s = 60 + 80 * k; // the first window waits for the client to be there
            if (t == s + 55) {
                out.put("machineServer" + NAMES[k], slots(l, machine(k)) + " fields " + tile(l, machine(k)));
            }
            // 5700 ticks is five minutes: leave the last 100, early enough for the client's screenshot to draw the bar
            if (k == 2 && t == s + 42 && l.getBlockEntity(machine(k)) instanceof LegacyBridgeBlockEntity be && be.legacy() instanceof legacybridge.v1122.net.minecraft.inventory.ISidedInventory inv)
                inv.func_174885_b(0, 5600);
        }
        if (t == 380) {
            var moas = l.getEntities((net.minecraft.world.entity.Entity) null, new net.minecraft.world.phys.AABB(machine(2)).inflate(4, 8, 4), e -> e instanceof LegacyBridgeEntity b && b.legacy().getClass().getSimpleName().equals("EntityMoa"));
            out.put("machineEnd", "altar " + slots(l, machine(0)) + " freezer " + slots(l, machine(1)) + " incubator " + slots(l, machine(2)) + " moas " + moas.size()
                    + " pickaxe taken " + sp.getInventory().getNonEquipmentItems().stream().anyMatch(s -> name(s).equals("skyroot_pickaxex1")));
            moas.forEach(net.minecraft.world.entity.Entity::discard);
            for (int k = 0; k < 3; k++) l.setBlock(machine(k), Blocks.AIR.defaultBlockState(), 3);
            sp.getInventory().clearContent();
            sp.setItemInHand(InteractionHand.MAIN_HAND, item("gravitite_gloves", 1));
        }
        if (t == 440) { // the gloves are on (the client right-clicked them); the plain jump is measured: now the armour
            out.put("machineGloves", name(sp.getMainHandItem()));
            var slots = new net.minecraft.world.entity.EquipmentSlot[] {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
            var pieces = new String[] {"helmet", "chestplate", "leggings", "boots"};
            for (int i = 0; i < 4; i++) sp.setItemSlot(slots[i], item("gravitite_" + pieces[i], 1));
        }
        if (t == 510) {
            out.put("machineFallHealth", sp.getHealth()); // the set takes no fall damage
            for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) if (slot.isArmor()) sp.setItemSlot(slot, ItemStack.EMPTY);
            var aether = LegacyDimensions.level(4);
            aether.getChunk(SUN);
            LegacySmokeAetherItems.eternalDay(aether, false); // the altar refuses until the Sun Spirit is beaten
            for (var p : BlockPos.betweenClosed(SUN.offset(-4, -1, -3), SUN.offset(2, 3, 3))) aether.setBlock(p, p.getY() < SUN.getY() ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
            aether.setBlock(SUN, BuiltInRegistries.BLOCK.getValue(id("sun_altar")).defaultBlockState(), 3);
            sp.level().getServer().getPlayerList().op(new net.minecraft.server.players.NameAndId(sp.getGameProfile()));
            sp.teleportTo(aether, SUN.getX() - 1.5, SUN.getY(), SUN.getZ() + 0.5, java.util.Set.of(), -90F, 30F, false);
        }
        if (t == 580) out.put("machineSunBefore", LegacyWorlds.get(LegacyDimensions.level(4)).func_72912_H().func_76073_f() % 24000L);
        if (t == 620) {
            out.put("machineSunAfter", LegacyWorlds.get(LegacyDimensions.level(4)).func_72912_H().func_76073_f() % 24000L);
            LegacySmokeAetherItems.eternalDay(LegacyDimensions.level(4), true);
            sp.level().getServer().getPlayerList().deop(new net.minecraft.server.players.NameAndId(sp.getGameProfile()));
            var home = sp.level().getServer().overworld();
            sp.teleportTo(home, FLOOR.getX() + 0.5, FLOOR.getY() + 1, FLOOR.getZ() + 0.5, java.util.Set.of(), -90F, 20F, false);
        }
    }

    static final class Client {
        private Client() {}

        static void client(net.minecraft.client.Minecraft mc, int t, Map<String, Object> out) {
            var player = mc.player;
            if (player == null || mc.level == null) return;
            if (t >= FIRST) { LegacyMpAetherSets.Client.client(mc, t - FIRST, out); return; }
            if (t == 5) player.getInventory().setSelectedSlot(0);
            for (int k = 0; k < 3; k++) {
                int s = 60 + 80 * k; // the first window waits for the client to be there
                if (t == s) click(mc, machine(k), Direction.WEST);
                if (t == s) opened = false;
                if (!opened && (t >= s + 10 && t < s + 40 && mc.gui.screen() instanceof LegacyScreen || t == s + 40)) { // a stalled client gets its window late
                    opened = true;
                    var screen = mc.gui.screen();
                    out.put("machineWindow" + NAMES[k], screen instanceof LegacyScreen ls ? String.valueOf(ls.legacyGuiName()) : String.valueOf(screen));
                    for (var put : PUT[k]) move(mc, put[0], Integer.parseInt(put[1]));
                }
                if (t == s + 55) {
                    out.put("machineSeen" + NAMES[k], tile(mc.level, machine(k))); // the client's own tile: only the window's property packets set it
                    shot(mc, out, t);
                }
                if (t == s + 62) player.closeContainer();
            }
            if (t == 340) click(mc, machine(0), Direction.WEST);
            if (t == 355 && player.containerMenu != player.inventoryMenu) {
                mc.gameMode.handleContainerInput(player.containerMenu.containerId, 2, 0, net.minecraft.world.inventory.ContainerInput.QUICK_MOVE, player);
                shot(mc, out, t);
            }
            if (t == 365) player.closeContainer();
            if (t == 390) mc.gameMode.useItem(player, InteractionHand.MAIN_HAND); // the gravitite gloves go on as an accessory
            // a jump without the set, then with it
            if (t == 410 || t == 460) { jumpFrom = player.getY(); jumpTop = 0; net.minecraft.client.KeyMapping.set(mc.options.keyJump.getKey(), true); }
            if (t == 416 || t == 466) net.minecraft.client.KeyMapping.set(mc.options.keyJump.getKey(), false);
            if ((t > 410 && t < 440) || (t > 460 && t < 508)) jumpTop = Math.max(jumpTop, player.getY() - jumpFrom);
            if (t == 439) out.put("machinePlainJump", jumpTop);
            if (t == 508) out.put("machineSetJump", jumpTop);
            if (t == 580) click(mc, SUN, Direction.WEST);
            if (t == 595) {
                var screen = mc.gui.screen();
                out.put("machineSunScreen", screen == null ? "none" : screen.getClass().getSimpleName());
                if (screen != null) {
                    shot(mc, out, t);
                    var e = new net.minecraft.client.input.MouseButtonEvent(screen.width / 2.0 + 37, screen.height / 2.0 + 10, new net.minecraft.client.input.MouseButtonInfo(com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_LEFT, 0));
                    screen.mouseClicked(e, false);
                    screen.mouseReleased(e);
                }
            }
            if (t == 605 && mc.gui.screen() != null) mc.gui.screen().onClose();
        }

        private static boolean opened;
        private static double jumpFrom, jumpTop;

        private static void click(net.minecraft.client.Minecraft mc, BlockPos at, Direction face) {
            var hit = new BlockHitResult(Vec3.atCenterOf(at).add(face.getStepX() * 0.5, 0, face.getStepZ() * 0.5), face, at, false);
            mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
        }

        /** Pick the stack up from the player's part of the window and put it in that machine slot. */
        private static void move(net.minecraft.client.Minecraft mc, String path, int slot) {
            var menu = mc.player.containerMenu;
            for (int i = 0; i < menu.slots.size(); i++) {
                var s = menu.slots.get(i);
                if (s.container != mc.player.getInventory() || !BuiltInRegistries.ITEM.getKey(s.getItem().getItem()).equals(id(path))) continue;
                mc.gameMode.handleContainerInput(menu.containerId, i, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, mc.player);
                mc.gameMode.handleContainerInput(menu.containerId, slot, 0, net.minecraft.world.inventory.ContainerInput.PICKUP, mc.player);
                return;
            }
        }

        private static void shot(net.minecraft.client.Minecraft mc, Map<String, Object> out, int t) {
            mc.gui.hud.getChat().clearMessages(false);
            net.minecraft.client.Screenshot.grab(mc, false);
            out.put("screenshot@aetherMachines" + t, true);
        }
    }
}
