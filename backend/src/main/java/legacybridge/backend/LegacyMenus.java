package legacybridge.backend;

import legacybridge.facade.world.BridgedPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Opens legacy tile entities' windows (D17): IC2's IHasGui (found by name) or FML's IGuiHandler.
 */
final class LegacyMenus {
    private LegacyMenus() {}

    private static final Map<Player, BridgedPlayer> PLAYERS = new WeakHashMap<>();

    private static legacybridge.v1122.net.minecraft.item.ItemStack legacyOrEmpty(net.minecraft.world.item.ItemStack m) {
        var l = m.isEmpty() ? null : LegacyStacks.toLegacy(m);
        return l == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : l;
    }

    /** The modern player a legacy player stands for (also fake players, which the server's list doesn't hold); null if unknown. */
    static synchronized Player modern(java.util.UUID id) {
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        var online = server == null ? null : server.getPlayerList().getPlayer(id);
        if (online != null) return online;
        Player gone = null; // after a death or rejoin the old player object stays in the map for a while: only if there is no live one
        for (var p : PLAYERS.keySet())
            if (p.getUUID().equals(id)) {
                if (!p.isRemoved()) return p;
                gone = p;
            }
        return gone;
    }

    /** The stand-in if one was made for this player already, else null. */
    static synchronized BridgedPlayer existing(Player p) { return PLAYERS.get(p); }

    /** The legacy player for a modern one (server side; on the client the integrated server's, see LegacyScreen). */
    static synchronized BridgedPlayer player(Player p) {
        boolean fresh = !PLAYERS.containsKey(p);
        BridgedPlayer lp = PLAYERS.computeIfAbsent(p, k -> new BridgedPlayer(null, k.getGameProfile().name(), k.getUUID()));
        // singleplayer's client player equals the server's (same id), so it is handed the server's stand-in: the client may read it,
        // never refresh it (its stacks would overwrite what a mod is doing on the server: a used book came back, without its new Age)
        if (p.level().isClientSide() && lp.legacyBridgeReal.get() instanceof ServerPlayer) return lp;
        if (p instanceof ServerPlayer && lp.legacyBridgeReal.get() != p) { // respawned: the new player has the old one's id, so to the map they are equal and it kept the old one as its key
            PLAYERS.remove(p);
            PLAYERS.put(p, lp);
            lp.legacyBridgeReal = new java.lang.ref.WeakReference<>(p);
        }
        lp.func_145769_d(p.getId()); // the same id on both sides: portal packets name the player by it
        if (fresh) LegacyPlayerCaps.load(p, lp);
        lp.field_71075_bZ.field_75098_d = p.getAbilities().instabuild; // capabilities.isCreativeMode
        lp.legacyBridgeSneaking = LegacyPlayerTick.sneaking(p);
        lp.legacyBridgeSprinting = p.isSprinting();
        lp.legacyBridgeEyeHeight = p.getEyeHeight(); // crouched and swimming eyes are lower than 1.12.2's
        lp.legacyBridgeSpectator = p.isSpectator();
        lp.field_71134_c.legacyBridgeGameType = p.isSpectator() ? legacybridge.v1122.net.minecraft.world.GameType.SPECTATOR
                : p.getAbilities().instabuild ? legacybridge.v1122.net.minecraft.world.GameType.CREATIVE
                : p.getAbilities().mayBuild ? legacybridge.v1122.net.minecraft.world.GameType.SURVIVAL : legacybridge.v1122.net.minecraft.world.GameType.ADVENTURE;
        if (p.level() instanceof ServerLevel sl) lp.moveTo(LegacyWorlds.get(sl), p.getX(), p.getY(), p.getZ(), p.getYRot(), p.getXRot());
        if (p instanceof ServerPlayer sp) experience(sp, lp);
        wearing(p, lp);
        return lp;
    }

    /** All points from level 0 up to there. */
    static int points(int level, float progress) {
        double sum = level <= 16 ? level * level + 6 * level : level <= 31 ? 2.5 * level * level - 40.5 * level + 360 : 4.5 * level * level - 162.5 * level + 2220;
        int next = level >= 30 ? 112 + (level - 30) * 9 : level >= 15 ? 37 + (level - 15) * 5 : 7 + level * 2;
        return (int) Math.round(sum + progress * next);
    }

    /** Experience: what a mod wrote into the legacy player's fields goes to the real player, then the fields are the real player's again. */
    static void experience(ServerPlayer p, BridgedPlayer lp) {
        if (lp.field_71068_ca != lp.legacyBridgeLevel || lp.field_71067_cb != lp.legacyBridgeTotal || lp.field_71106_cc != lp.legacyBridgeProgress) {
            if (p.experienceLevel == lp.legacyBridgeLevel && p.totalExperience == lp.legacyBridgeTotal && p.experienceProgress == lp.legacyBridgeProgress) {
                p.setExperienceLevels(lp.field_71068_ca); // also sends them to the client
                p.totalExperience = lp.field_71067_cb;
                p.experienceProgress = lp.field_71106_cc;
            } else p.giveExperiencePoints(points(lp.field_71068_ca, lp.field_71106_cc) - points(lp.legacyBridgeLevel, lp.legacyBridgeProgress)); // an orb came in meanwhile: keep it too
        }
        lp.field_71068_ca = lp.legacyBridgeLevel = p.experienceLevel;
        lp.field_71067_cb = lp.legacyBridgeTotal = p.totalExperience;
        lp.field_71106_cc = lp.legacyBridgeProgress = p.experienceProgress;
    }

    /** What legacy code finds in the inventory when it starts; outer: the snapshot of the legacy code that this code runs inside of, if any. */
    record Snapshot(legacybridge.v1122.net.minecraft.item.ItemStack[] stacks, legacybridge.v1122.net.minecraft.item.ItemStack[] live, boolean dead, Snapshot outer) {}

    /**
     * Every slot of the modern inventory into the legacy player's (main 36, armour, off hand), before legacy code that may
     * change any of them (IC2's cells swap the held empty cell for a filled one, or add it to the inventory). Returns
     * copies to compare with afterwards ({@link #applyInventory}). Always {@link #close} it in a finally: left open, the next click works on old stacks.
     */
    static Snapshot syncInventory(Player p, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp) {
        var inv = lp.field_71071_by;
        var main = p.getInventory().getNonEquipmentItems();
        // inside other legacy code (a weapon's hit told to mods as an event): the same stacks, only what changes from here
        boolean nested = isOpen(p, lp);
        var outer = nested ? (Snapshot) ((BridgedPlayer) lp).legacyBridgeSnapshot : null;
        if (!nested) {
            inv.field_70461_c = p.getInventory().getSelectedSlot();
            inv.field_184439_c.set(0, kept(inv.field_184439_c.get(0), p.getOffhandItem()));
            for (int i = 0; i < 4; i++) inv.field_70460_b.set(i, kept(inv.field_70460_b.get(i), p.getItemBySlot(ARMOR[i])));
        }
        if (outer == null) // a tick handler or packet has only what is worn and held up to date
            for (int i = 0; i < main.size() && i < inv.field_70462_a.size(); i++) if (!nested || i != inv.field_70461_c) inv.field_70462_a.set(i, kept(inv.field_70462_a.get(i), main.get(i)));
        var stacks = new legacybridge.v1122.net.minecraft.item.ItemStack[main.size() + 5];
        var live = new legacybridge.v1122.net.minecraft.item.ItemStack[stacks.length];
        for (int i = 0; i < stacks.length; i++) stacks[i] = (live[i] = slot(inv, i, main.size())).func_77946_l();
        var before = new Snapshot(stacks, live, dropped(p), outer);
        open(p, lp, before);
        if (lp instanceof BridgedPlayer bp && isOpen(p, lp)) bp.legacyBridgeSnapshot = before;
        return before;
    }

    /** The legacy copy of a stack: the object already in that slot if it is equal, as mods remember "the bag that is open" by its object. */
    private static legacybridge.v1122.net.minecraft.item.ItemStack kept(Object inSlot, net.minecraft.world.item.ItemStack m) {
        var l = legacyOrEmpty(m);
        return inSlot instanceof legacybridge.v1122.net.minecraft.item.ItemStack in && legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(in, l) ? in : l;
    }

    /** From here to {@link #close} with the same key legacy code works on the legacy inventory. */
    static void open(Player p, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp, Object key) {
        if (!(lp instanceof BridgedPlayer bp) || p.level().isClientSide() || isOpen(p, lp)) return;
        bp.legacyBridgeOpen = key;
        bp.legacyBridgeOpenTick = p.level().getGameTime();
        bp.legacyBridgeOpenDead = dropped(p);
        bp.legacyBridgeSnapshot = null;
    }
    static void close(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp, Object key) {
        if (!(lp instanceof BridgedPlayer bp)) return;
        if (bp.legacyBridgeSnapshot == key) bp.legacyBridgeSnapshot = key instanceof Snapshot s ? s.outer() : null;
        if (bp.legacyBridgeOpen == key) bp.legacyBridgeOpen = bp.legacyBridgeSnapshot = null;
    }
    /** Not once the player died inside that code: the real inventory has been dropped since. */
    private static boolean isOpen(Player p, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp) {
        return lp instanceof BridgedPlayer bp && bp.legacyBridgeOpen != null && bp.legacyBridgeOpenTick == p.level().getGameTime() && (bp.legacyBridgeOpenDead || !dropped(p));
    }
    /** Dead, and its inventory with it. */
    private static boolean dropped(Player p) { return p.isDeadOrDying() && !(p.level() instanceof ServerLevel l && l.getGameRules().get(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY)); }

    private static final net.minecraft.world.entity.EquipmentSlot[] ARMOR = {net.minecraft.world.entity.EquipmentSlot.FEET, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.HEAD};

    private static legacybridge.v1122.net.minecraft.item.ItemStack slot(legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer inv, int i, int mainSize) {
        Object o = i < mainSize ? inv.field_70462_a.get(i) : i == mainSize ? inv.field_184439_c.get(0) : inv.field_70460_b.get(i - mainSize - 1);
        return o == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : (legacybridge.v1122.net.minecraft.item.ItemStack) o;
    }

    /**
     * The slots legacy code changed since {@link #syncInventory} go back to the modern inventory; keepSlot (creative's held slot) keeps the stack
     * it had, unless legacy code put another one there; or -1. shortcut: what creative's stack itself had written on it is dropped with its count.
     * A slot that only looked empty to it (a netherite pickaxe: 1.12.2 had none; an item given meanwhile) keeps its item, and what legacy code put there finds another place.
     */
    static void applyInventory(Player p, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp, Snapshot before, int keepSlot) {
        var inv = lp.field_71071_by;
        int mainSize = p.getInventory().getNonEquipmentItems().size();
        var elsewhere = new java.util.ArrayList<net.minecraft.world.item.ItemStack>();
        // died meanwhile (perhaps revived since: then a newer snapshot took over): everything has dropped already
        boolean stale = !before.dead() && dropped(p) || lp instanceof BridgedPlayer bp && !p.level().isClientSide() && bp.legacyBridgeSnapshot != before;
        try { if (!stale) for (int i = 0; i < before.stacks().length; i++) {
            var now = slot(inv, i, mainSize);
            if (i == keepSlot && (now.func_190926_b() || now == before.live()[i]) || legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(before.stacks()[i], now)) continue;
            var real = i < mainSize ? p.getInventory().getItem(i) : i == mainSize ? p.getOffhandItem() : p.getItemBySlot(ARMOR[i - mainSize - 1]);
            var modern = now.func_190926_b() ? net.minecraft.world.item.ItemStack.EMPTY : LegacyStacks.toModern(now);
            if (!real.isEmpty() && (before.stacks()[i].func_190926_b() || LegacyStacks.toLegacy(real) == null)) {
                if (before.outer() != null) continue; // the outer code's snapshot has the same difference
                if (!modern.isEmpty()) elsewhere.add(modern);
                continue;
            }
            if (i < mainSize) p.getInventory().setItem(i, modern);
            else if (i == mainSize) p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, modern);
            else p.setItemSlot(ARMOR[i - mainSize - 1], modern);
            for (var o = before.outer(); o != null; o = o.outer()) o.stacks()[i] = now.func_77946_l(); // done: not a change of the outer code's any more
        } } finally { close(lp, before); }
        for (var stack : elsewhere) p.getInventory().placeItemBackInInventory(stack, net.minecraft.util.Prediction.SERVER_ONLY);
    }

    /** What the player wears and holds, as legacy code reads it (IC2 suits check the other pieces; tools check the held item). */
    static void wearing(Player p, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp) {
        if (isOpen(p, lp)) return;
        var inv = lp.field_71071_by;
        inv.field_70461_c = p.getInventory().getSelectedSlot();
        inv.field_70462_a.set(inv.field_70461_c, worn(lp, 0, p.getInventory().getSelectedItem(), inv.field_70462_a.get(inv.field_70461_c)));
        inv.field_184439_c.set(0, worn(lp, 1, p.getOffhandItem(), inv.field_184439_c.get(0)));
        for (int i = 0; i < 4; i++) inv.field_70460_b.set(i, worn(lp, 2 + i, p.getItemBySlot(ARMOR[i]), inv.field_70460_b.get(i)));
    }

    /** The whole main inventory, copied for legacy code to look through. */
    static void carrying(Player p, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp) {
        if (isOpen(p, lp)) return;
        var main = p.getInventory().getNonEquipmentItems();
        for (int i = 0; i < main.size(); i++)
            if (i != p.getInventory().getSelectedSlot()) lp.field_71071_by.field_70462_a.set(i, legacyOrEmpty(main.get(i)));
    }

    /**
     * The whole main inventory, lent to legacy code that runs every tick (onArmorTick): run what's returned afterwards, and the slots
     * it changed go back (OpenBlocks' sleeping bag returns itself to the slot it came from).
     */
    static Runnable lend(Player p, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp) {
        if (isOpen(p, lp)) return () -> {}; // whoever opened it writes it back
        var inventory = p.getInventory();
        var main = lp.field_71071_by.field_70462_a;
        lp.field_71071_by.field_70461_c = inventory.getSelectedSlot();
        var before = new legacybridge.v1122.net.minecraft.item.ItemStack[inventory.getNonEquipmentItems().size()];
        for (int i = 0; i < before.length; i++) {
            var l = kept(main.get(i), inventory.getItem(i));
            main.set(i, l);
            before[i] = l.func_77946_l();
        }
        return () -> {
            for (int i = 0; i < before.length; i++) {
                var now = (legacybridge.v1122.net.minecraft.item.ItemStack) main.get(i);
                if (legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(before[i], now)) continue;
                var real = inventory.getItem(i);
                var modern = now.func_190926_b() ? net.minecraft.world.item.ItemStack.EMPTY : LegacyStacks.toModern(now);
                if (real.isEmpty() || LegacyStacks.toLegacy(real) != null) inventory.setItem(i, modern);
                else if (!modern.isEmpty()) inventory.placeItemBackInInventory(modern, net.minecraft.util.Prediction.SERVER_ONLY); // 1.12.2 had no such item: keep it
            }
        };
    }

    private record Worn(net.minecraft.world.item.ItemStack modern, legacybridge.v1122.net.minecraft.item.ItemStack legacy, legacybridge.v1122.net.minecraft.item.ItemStack untouched) {}

    /** The legacy copy of a held or worn stack: the one already in its slot while neither it nor the real stack changed (asked several times a tick), else a new one. */
    private static legacybridge.v1122.net.minecraft.item.ItemStack worn(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp, int at, net.minecraft.world.item.ItemStack m, Object inSlot) {
        if (m.isEmpty()) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        if (lp.legacyBridgeWorn[at] instanceof Worn w && w.legacy == inSlot && net.minecraft.world.item.ItemStack.matches(w.modern, m)
                && legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(w.untouched, w.legacy)) return w.legacy;
        var l = legacyOrEmpty(m);
        lp.legacyBridgeWorn[at] = new Worn(m.copy(), l, l.func_77946_l());
        return l;
    }

    static Method method(Object te, String name, Class<?>... args) {
        for (Class<?> c = te.getClass(); c != null; c = c.getSuperclass())
            for (Method m : c.getDeclaredMethods())
                if (m.getName().equals(name) && java.util.Arrays.equals(m.getParameterTypes(), args)) { m.setAccessible(true); return m; }
        return null;
    }

    /** The legacy container for this tile entity and player, or null if it has no window. */
    static legacybridge.v1122.net.minecraft.inventory.Container container(Object te, BridgedPlayer lp) {
        Method m = method(te, "getGuiContainer", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class);
        if (m == null) return null;
        try {
            return (legacybridge.v1122.net.minecraft.inventory.Container) m.invoke(te, lp);
        } catch (ReflectiveOperationException | RuntimeException e) {
            LegacyBridgeMod.LOG.error("legacy container for {} failed", te, e instanceof java.lang.reflect.InvocationTargetException i ? i.getCause() : e);
            return null;
        }
    }

    /**
     * A fluid container in hand (bucket, cell) on a block with a fluid handler: Forge 1.12.2's container interaction, as
     * mods ran it from onBlockActivated (IC2's tanks). shortcut: done here, before the window, because the bridge opens
     * windows itself rather than running onBlockActivated (which would also send the mod's own open-window packet);
     * run onBlockActivated first once legacy window launches are intercepted.
     */
    private static boolean fluidContainerUsed(ServerPlayer player, BridgedPlayer lp, Object te, net.minecraft.core.Direction face) {
        if (player.getMainHandItem().isEmpty() || !(te instanceof legacybridge.v1122.net.minecraft.tileentity.TileEntity t)) return false;
        var side = legacybridge.v1122.net.minecraft.util.EnumFacing.values()[face.ordinal()];
        try {
            var cap = legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY;
            if (!t.hasCapability(cap, side)) return false;
            var held = LegacyStacks.toLegacy(player.getMainHandItem());
            if (held == null || legacybridge.v1122.net.minecraftforge.fluids.FluidUtil.getFluidHandler(held) == null) return false;
            var handler = (legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler) t.getCapability(cap, side);
            var before = syncInventory(player, lp);
            try {
                boolean used = legacybridge.v1122.net.minecraftforge.fluids.FluidUtil.interactWithFluidHandler(lp, legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND, handler);
                if (used) { applyInventory(player, lp, before, -1); t.func_70296_d(); }
                return used;
            } finally { close(lp, before); }
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy fluid container use on {} failed", te, e);
            return false;
        }
    }

    /** Per player: how the client makes the last window opened ({handler class or "", gui id}); the smoke test draws it server side. */
    private static final Map<java.util.UUID, Object[]> LAST_WINDOW = new java.util.concurrent.ConcurrentHashMap<>();

    static Object[] lastWindow(java.util.UUID player) { return LAST_WINDOW.get(player); }

    /** Test aid: what closing the last window opened does (a FakePlayer makes no modern menu, so the smoke test can't close one). */
    private static final Map<java.util.UUID, Runnable> LAST_CLOSE = new java.util.concurrent.ConcurrentHashMap<>();

    static void closeLast(java.util.UUID player) { var r = LAST_CLOSE.remove(player); if (r != null) r.run(); }

    /**
     * The mod's own window (its client half) for a tile entity, made as 1.12.2 made it on the client: the tile entity's
     * getGui (IC2's IHasGui) when handler is "", else that IGuiHandler's getClientGuiElement. LegacyScreen passes the
     * client's tile entity, player and world; the smoke test the server's.
     */
    static Object clientGui(Object te, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp, legacybridge.v1122.net.minecraft.world.World w, BlockPos pos, String handler, int id) throws ReflectiveOperationException {
        if (handler.startsWith(CHEST)) return new legacybridge.v1122.net.minecraft.client.gui.inventory.GuiChest(lp.field_71071_by, new legacybridge.v1122.net.minecraft.inventory.InventoryBasic(handler.substring(CHEST.length()), true, id));
        if (handler.isEmpty()) {
            Method gui = te == null ? null : method(te, "getGui", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class, boolean.class);
            if (gui == null) return te instanceof legacybridge.v1122.net.minecraft.tileentity.TileEntityHopper h ? new legacybridge.v1122.net.minecraft.client.gui.GuiHopper(lp.field_71071_by, h) : classicGui(te, lp);
            try { return gui.invoke(te, lp, false); }
            catch (java.lang.reflect.InvocationTargetException e) { if (e.getCause() instanceof RuntimeException r) throw r; throw e; }
        }
        var h = legacybridge.v1122.net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.guiHandlerOfClass(handler);
        return h == null ? null : h.getClientGuiElement(id, lp, w, pos.getX(), pos.getY(), pos.getZ());
    }

    /** Instead of a gui handler's class: vanilla's chest window, with this title and the slot count as its id (the mod's class names can't hold '|'). */
    private static final String CHEST = "legacybridge|chest|";

    /** IC2 Classic's window: the tile entity names the screen class (getGuiClass) and the screen takes the tile's container, as its own GuiHandler did. shortcut: Classic by its method name; run the mod's own IGuiHandler if another mod opens windows this way. */
    private static Object classicGui(Object te, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp) throws ReflectiveOperationException {
        Method cls = te == null ? null : method(te, "getGuiClass", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class);
        Method make = te == null ? null : method(te, "getGuiContainer", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class);
        if (cls == null || make == null) return null;
        var guiClass = (Class<?>) cls.invoke(te, lp);
        var container = make.invoke(te, lp);
        if (guiClass == null || container == null) return null;
        for (var c : guiClass.getConstructors())
            if (c.getParameterCount() == 1 && c.getParameterTypes()[0].isInstance(container)) {
                try { return c.newInstance(container); }
                catch (java.lang.reflect.InvocationTargetException e) { if (e.getCause() instanceof RuntimeException r) throw r; throw e; }
            }
        return null;
    }

    /**
     * Right-click on a bridge block entity: open its legacy window if it has one. IC2's IHasGui first;
     * otherwise the legacy block's own onBlockActivated runs, and an openGui it asks for opens through the
     * mod's IGuiHandler (FML's way, e.g. CompactSolars). Returns whether the click was used.
     */
    static boolean open(ServerPlayer player, BlockPos pos, net.minecraft.core.Direction face, net.minecraft.world.phys.Vec3 hit) {
        // a block with a legacy tile entity may have the tile's own window; one without (ProjectE's transmutation table) only has onBlockActivated
        Object te = player.level().getBlockEntity(pos) instanceof LegacyBridgeBlockEntity be ? be.legacy() : null;
        if (te == null && !(player.level().getBlockState(pos).getBlock() instanceof LegacyBridgeBlock)) return false;
        BridgedPlayer lp = player(player);
        if (te != null) {
            if (fluidContainerUsed(player, lp, te, face)) return true;
            var legacy = container(te, lp);
            if (legacy != null) {
                show(player, lp, pos, legacy, te, "", 0);
                return true;
            }
        }
        var world = LegacyWorlds.get((ServerLevel) player.level());
        var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
        var state = world.func_180495_p(lpos);
        boolean used;
        lp.legacyBridgeGui = null;
        Object before = lp.field_71070_bA;
        var held = syncInventory(player, lp); // what the block does to the held stack (a dungeon key used up) goes back to the real inventory
        try {
            used = state.func_177230_c().func_180639_a(world, lpos, state, lp, legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND,
                    legacybridge.v1122.net.minecraft.util.EnumFacing.values()[face.ordinal()], (float) (hit.x - pos.getX()), (float) (hit.y - pos.getY()), (float) (hit.z - pos.getZ()));
            applyInventory(player, lp, held, -1);
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.error("legacy onBlockActivated at {} failed", pos, e);
            return false;
        } finally { close(lp, held); }
        return openRequested(player, lp, pos, te, used, before);
    }

    /** True when legacy code opened a window by setting openContainer directly (no openGui). */
    static boolean newWindow(BridgedPlayer lp, Object before) { return lp.field_71070_bA != null && lp.field_71070_bA != lp.field_71069_bz && lp.field_71070_bA != before; }

    /**
     * The window legacy code asked for with EntityPlayer.openGui (a block's onBlockActivated, an item's right-click: ProjectE's
     * transmutation tablet), opened through the mod's IGuiHandler. Returns {@code used} unless it opened one.
     */
    static boolean openRequested(ServerPlayer player, BridgedPlayer lp, BlockPos pos, Object te, boolean used) { return openRequested(player, lp, pos, te, used, lp.field_71069_bz); }

    /** {@code before}: the window open when the legacy call started (one it did not open itself is not a new request). */
    static boolean openRequested(ServerPlayer player, BridgedPlayer lp, BlockPos pos, Object te, boolean used, Object before) {
        Object[] req = lp.legacyBridgeGui;
        lp.legacyBridgeGui = null;
        if (req == null && lp.field_71070_bA == lp.legacyBridgeShown) return true; // already opened by openGui itself
        if (req == null) { // a mod that set openContainer itself and told its client by its own packet (EnderStorage's openSMPContainer)
            if (!newWindow(lp, before)) return used;
            LegacyBridgeMod.LOG.info("legacy window {} set by the mod itself at {}", lp.field_71070_bA.getClass().getName(), pos);
            show(player, lp, pos, lp.field_71070_bA, te, "", 0);
            return true;
        }
        var handler = legacybridge.v1122.net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.guiHandlerFor(req[0]);
        if (handler == null) { LegacyBridgeMod.LOG.warn("openGui from {} but it registered no gui handler", req[0]); return used; }
        int id = (Integer) req[1], x = (Integer) req[3], y = (Integer) req[4], z = (Integer) req[5]; // the client half gets openGui's own x/y/z (an item's: the tablet sends its hand); with a tile entity the block's position, as before
        var w = (legacybridge.v1122.net.minecraft.world.World) req[2];
        Object c;
        try { c = handler.getServerGuiElement(id, lp, w, x, y, z); }
        catch (RuntimeException e) { LegacyBridgeMod.LOG.error("gui handler {} failed", handler, e); return used; }
        if (!(c instanceof legacybridge.v1122.net.minecraft.inventory.Container container)) { LegacyBridgeMod.LOG.warn("gui handler {} gave no container for window {}: {}", handler, id, c); return used; }
        show(player, lp, te == null ? new BlockPos(x, y, z) : pos, container, te, legacybridge.v1122.net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.guiName(req[0]), id);
        return true;
    }

    /** openGui on the client's own player: 1.12.2 showed the handler's screen at once. Windows with slots are the server's to open; others (the Thaumonomicon) only exist here. */
    private static void openOnClient(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {
        Object[] r = p.legacyBridgeGui;
        p.legacyBridgeGui = null;
        if (r == null || !p.func_175144_cb()) return;
        var handler = legacybridge.v1122.net.minecraftforge.fml.common.network.NetworkRegistry.INSTANCE.guiHandlerFor(r[0]);
        if (handler == null) return;
        try {
            Object made = handler.getClientGuiElement((Integer) r[1], p, (legacybridge.v1122.net.minecraft.world.World) r[2], (Integer) r[3], (Integer) r[4], (Integer) r[5]);
            if (made instanceof legacybridge.v1122.net.minecraft.client.gui.GuiScreen s && !(made instanceof legacybridge.v1122.net.minecraft.client.gui.inventory.GuiContainer))
                legacybridge.facade.backend.Backend.Holder.get().showClientScreen(s);
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("client screen of gui handler {} failed", handler, e);
        }
    }

    /** openGui or displayGUIChest called: open the window now, as 1.12.2 did (the mod may use openContainer on the next line). */
    static void openNow(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) {
        if (!(p instanceof BridgedPlayer lp)) { openOnClient(p); return; }
        boolean set = lp.legacyBridgeGui == null; // displayGUIChest set the container itself
        if (set && !newWindow(lp, lp.legacyBridgeShown)) return;
        var server = net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer();
        ServerPlayer sp = server == null ? null : server.getPlayerList().getPlayer(lp.legacyBridgeId());
        if (sp == null) return;
        if (set) {
            var slots = lp.field_71070_bA.field_75151_b; // the block is what its first slot belongs to (a chest's, a hopper's)
            var te = !slots.isEmpty() && ((legacybridge.v1122.net.minecraft.inventory.Slot) slots.get(0)).field_75224_c instanceof legacybridge.v1122.net.minecraft.tileentity.TileEntity t && t.func_174877_v() != null ? t : null;
            // a mob's chest is nowhere: far below the world, where no block entity makes it a block's window (LegacyMenu.stillValid)
            var at = te == null ? sp.blockPosition().atY(-2048) : new BlockPos(te.func_174877_v().func_177958_n(), te.func_174877_v().func_177956_o(), te.func_174877_v().func_177952_p());
            show(sp, lp, at, lp.field_71070_bA, te, "", 0);
            return;
        }
        Object[] r = lp.legacyBridgeGui;
        BlockPos pos = new BlockPos((Integer) r[3], (Integer) r[4], (Integer) r[5]);
        Object te = sp.level().getBlockEntity(pos) instanceof LegacyBridgeBlockEntity be ? be.legacy() : null;
        openRequested(sp, lp, pos, te, true);
    }

    private static void show(ServerPlayer player, BridgedPlayer lp, BlockPos pos, legacybridge.v1122.net.minecraft.inventory.Container legacy, Object te, String guiHandler, int guiId) {
        if (guiHandler.isEmpty() && legacy instanceof legacybridge.v1122.net.minecraft.inventory.ContainerChest c && (te == null || method(te, "getGui", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class, boolean.class) == null)) {
            var title = c.func_85151_d().func_145748_c_();
            guiHandler = CHEST + (title == null ? "" : title.func_150260_c());
            guiId = c.func_85151_d().func_70302_i_();
        }
        var clicked = (net.minecraft.world.entity.Entity) lp.legacyBridgeClicked;
        String window = guiHandler;
        int windowId = guiId;
        lp.legacyBridgeShown = legacy;
        lp.field_71070_bA = legacy; // openContainer
        LAST_WINDOW.put(player.getUUID(), new Object[] {guiHandler, guiId});
        lp.legacyBridgeWindowInventory = null;
        legacy.func_75132_a(lp); // the player listens to it, as 1.12.2's openGui did (IC2 sends window fields to its listening players)
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerContainerEvent.Open(lp, legacy));
        classicTracking(lp, te);
        var layout = LegacyMenu.layout(legacy, lp.field_71071_by);
        Runnable onClose = () -> {
            var before = syncInventory(player, lp); // onContainerClosed puts stacks back into the inventory
            try {
                legacy.func_75134_a(lp);
                applyInventory(player, lp, before, -1);
                legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerContainerEvent.Close(lp, legacy));
                Method closed = te == null ? null : method(te, "onGuiClosed", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class);
                if (closed != null) closed.invoke(te, lp);
            } catch (ReflectiveOperationException | RuntimeException e) {
                LegacyBridgeMod.LOG.warn("closing legacy window of {} failed", te, e);
            } finally { close(lp, before); }
            if (lp.field_71070_bA == legacy) lp.field_71070_bA = lp.field_71069_bz; // back to the player's own inventory, as 1.12.2
        };
        LAST_CLOSE.put(player.getUUID(), onClose);
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new LegacyMenu(id, inv, legacy, lp.field_71071_by, pos, onClose, clicked),
                Component.literal(String.valueOf((te == null ? legacy : te).getClass().getSimpleName()))), buf -> LegacyMenu.write(buf, pos, layout, window, windowId));
        if (lp.legacyBridgeWindowInventory != null) lp.func_175173_a(legacy, lp.legacyBridgeWindowInventory); // the first send reached the client before its window did
    }

    /**
     * IC2 Classic sends a window's fields (progress, energy) only to players tracking its tile, which its own launchGui
     * set up; the bridge opens windows itself, so it starts the tracking through Classic's network API (INetworkManagerExt).
     * shortcut: Classic only; run the block's onBlockActivated (the mod's own launch) instead once window launches are intercepted.
     */
    private static void classicTracking(BridgedPlayer lp, Object te) {
        if (te == null) return;
        try {
            Class<?> helper = Class.forName("ic2.api.network.NetworkHelper", false, te.getClass().getClassLoader());
            Object manager = helper.getMethod("getNetworkManager", legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.class).invoke(null, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.SERVER);
            Class<?> ext = Class.forName("ic2.api.classic.network.INetworkManagerExt", false, te.getClass().getClassLoader());
            if (!ext.isInstance(manager)) return;
            ext.getMethod("sendInitialGuiData", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class, legacybridge.v1122.net.minecraft.tileentity.TileEntity.class).invoke(manager, lp, te);
            ext.getMethod("startTracking", legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class, legacybridge.v1122.net.minecraft.tileentity.TileEntity.class).invoke(manager, lp, te);
        } catch (ClassNotFoundException e) {
            // not the Classic set
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.warn("IC2 Classic window tracking for {} failed", te, e);
        }
    }
}
