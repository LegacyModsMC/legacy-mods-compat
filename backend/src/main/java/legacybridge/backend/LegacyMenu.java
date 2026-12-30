package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * The modern menu for a legacy (1.12.2) container (D17). Server side it wraps the legacy container's
 * machine slots (LegacySlot) and puts the real player inventory where the legacy container laid out
 * its player slots; the client gets that layout through the open packet. Machine slots come first.
 * Clicks and shift-clicks are done the modern way, asking the legacy slots what they accept, unless
 * the mod's container has click code of its own (slotClick): then that runs, as in 1.12.2.
 */
public final class LegacyMenu extends AbstractContainerMenu {
    static MenuType<LegacyMenu> TYPE;

    final BlockPos pos;
    final int machineSlots;
    /** Server only. */
    final legacybridge.v1122.net.minecraft.inventory.Container legacy;
    /** Client only: how the client makes the mod's window, as 1.12.2 did on its side: the tile entity's own (IC2's IHasGui, handler "") or an IGuiHandler's client element. */
    String guiHandler = "";
    int guiId;
    private final Runnable onClose;
    /** Server: the mob whose click opened it, or null. */
    private final net.minecraft.world.entity.Entity of;
    /** Server: the legacy slot number of each menu slot, and the legacy player. */
    private int[] legacySlots;

    /** One slot of the layout: a machine slot (index in the legacy container) or a player inventory slot. */
    record Place(boolean machine, int index, int x, int y, int legacySlot) {}

    LegacyMenu(int id, Inventory playerInv, legacybridge.v1122.net.minecraft.inventory.Container legacy, legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer legacyPlayerInv, BlockPos pos, Runnable onClose) {
        this(id, playerInv, legacy, legacyPlayerInv, pos, onClose, null);
    }

    /** Server side. */
    LegacyMenu(int id, Inventory playerInv, legacybridge.v1122.net.minecraft.inventory.Container legacy, legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer legacyPlayerInv, BlockPos pos, Runnable onClose, net.minecraft.world.entity.Entity of) {
        super(TYPE, id);
        this.pos = pos;
        this.legacy = legacy;
        this.onClose = onClose;
        this.of = of;
        java.util.List<Place> layout = layout(legacy, legacyPlayerInv);
        int machine = 0;
        for (Place p : layout) {
            if (p.machine()) { addSlot(new LegacySlot(legacy.func_75139_a(p.index()))); machine++; }
            else if (p.index() < 36) addSlot(new Slot(playerInv, p.index(), p.x(), p.y()));
            else { // armour or off hand: the legacy slot says what fits (IC2's storage blocks)
                var ls = legacy.func_75139_a(p.legacySlot());
                addSlot(new Slot(playerInv, p.index(), p.x(), p.y()) {
                    @Override public boolean mayPlace(ItemStack stack) {
                        var l = LegacyStacks.toLegacy(stack);
                        return l != null && ls.func_75214_a(l);
                    }
                    @Override public int getMaxStackSize() { return ls.func_75219_a(); }
                });
            }
        }
        this.machineSlots = machine;
        this.legacySlots = layout.stream().mapToInt(Place::legacySlot).toArray();
        this.ownClicks = ownClicks(legacy.getClass());
        this.askedBy = LegacyMenus.player(playerInv.player);
        askedBy.legacyBridgeCloseAsked = false; // meant for the window before this one
    }

    /** Server: whose window it is. */
    private legacybridge.facade.world.BridgedPlayer askedBy;
    /** Server: the mod's container overrides slotClick (ghost slots, "not the bag you have open"). */
    private boolean ownClicks;
    private static final java.util.Map<Class<?>, Boolean> OWN_CLICKS = new java.util.concurrent.ConcurrentHashMap<>();

    private static boolean ownClicks(Class<?> container) {
        return OWN_CLICKS.computeIfAbsent(container, c -> {
            try {
                var m = c.getMethod("func_184996_a", int.class, int.class, legacybridge.v1122.net.minecraft.inventory.ClickType.class, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer.class);
                return m.getDeclaringClass() != legacybridge.v1122.net.minecraft.inventory.Container.class
                        && !m.isAnnotationPresent(legacybridge.v1122.net.minecraftforge.fml.relauncher.SideOnly.class); // client only (Tinkers' part builder): 1.12.2's server never had it
            } catch (ReflectiveOperationException | LinkageError e) { return false; }
        });
    }

    /** It comes back from 1.12.2 as the very same stack (a modern copper ingot would come back as a mod's). */
    private static boolean faithful(ItemStack m) {
        if (m.isEmpty()) return true;
        var l = LegacyStacks.toLegacy(m);
        return l != null && ItemStack.matches(LegacyStacks.toModern(l), m);
    }

    /** This menu's slot for one of the mod's container (outside the window stays as it is). */
    int modernSlot(int legacySlot) {
        for (int i = 0; i < legacySlots.length; i++) if (legacySlots[i] == legacySlot) return i;
        return legacySlot;
    }

    /**
     * The cursor's stack, on the 1.12.2 player while the mod's own code runs (a window's packet: Mystcraft puts the held page
     * into its binder); running the result takes back what that code did to it.
     */
    static Runnable holdCursor(Player player, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp) {
        var menu = player.containerMenu;
        var held = menu instanceof LegacyMenu ? LegacyStacks.toLegacy(menu.getCarried()) : null;
        if (held == null) return () -> {};
        var inv = lp.field_71071_by;
        var outer = inv.func_70445_o();
        var before = held.func_77946_l();
        inv.func_70437_b(held);
        return () -> {
            var now = inv.func_70445_o();
            inv.func_70437_b(outer);
            if (player.containerMenu != menu || legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(now, before)) return;
            if (now.func_190926_b()) menu.setCarried(ItemStack.EMPTY);
            else if (now.func_77969_a(before) && legacybridge.v1122.net.minecraft.item.ItemStack.func_77970_a(now, before)) menu.setCarried(menu.getCarried().copyWithCount(now.func_190916_E()));
            else menu.setCarried(LegacyStacks.toModern(now));
        };
    }

    /** shortcut: only the server runs the mod's click code; its client half (IC2 Classic's seed manager sends a packet from there) doesn't run. */
    @Override
    public void clicked(int slotId, int button, net.minecraft.world.inventory.ContainerInput input, Player player) {
        if (!ownClicks || player.level().isClientSide()) { super.clicked(slotId, button, input, player); return; }
        boolean drag = input == net.minecraft.world.inventory.ContainerInput.QUICK_CRAFT, swap = input == net.minecraft.world.inventory.ContainerInput.SWAP;
        if (swap && button >= 9) return; // the off-hand key: 1.12.2 had none, and it would get round the mod's checks
        boolean machine = slotId >= 0 && slotId < machineSlots;
        // stacks 1.12.2 can't hold are moved the modern way (a machine slot refuses them there too)
        if (LegacyStacks.toLegacy(getCarried()) == null || !machine && !faithful(getCarried())
                || !drag && slotId >= 0 && slotId < slots.size() && !machine && !faithful(slots.get(slotId).getItem())
                || swap && !faithful(player.getInventory().getItem(button))) { super.clicked(slotId, button, input, player); return; }
        var lp = LegacyMenus.player(player);
        var before = LegacyMenus.syncInventory(player, lp);
        var held = LegacyStacks.toLegacy(getCarried());
        var heldBefore = held.func_77946_l();
        lp.field_71071_by.func_70437_b(held);
        try {
            legacy.func_184996_a(slotId >= 0 && slotId < legacySlots.length ? legacySlots[slotId] : slotId, button, legacybridge.v1122.net.minecraft.inventory.ClickType.valueOf(input.name()), lp);
            var now = lp.field_71071_by.func_70445_o();
            LegacyMenus.applyInventory(player, lp, before, -1);
            if (now.func_190926_b()) setCarried(ItemStack.EMPTY);
            else if (now.func_77969_a(heldBefore) && legacybridge.v1122.net.minecraft.item.ItemStack.func_77970_a(now, heldBefore)) setCarried(getCarried().copyWithCount(now.func_190916_E()));
            else setCarried(LegacyStacks.toModern(now));
        } catch (LinkageError e) { // its click code can't run here at all
            OWN_CLICKS.put(legacy.getClass(), ownClicks = false);
            LegacyBridgeMod.LOG.error("legacy slotClick of {} can't run; its clicks are done the modern way", legacy.getClass().getName(), e);
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.error("legacy slotClick of {} failed; the click is ignored", legacy.getClass().getName(), e);
        } finally {
            LegacyMenus.close(lp, before);
            lp.field_71071_by.func_70437_b(legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
        }
    }

    /** A window button (1.12.2's enchant packet): the mod's container acts on it (enchantItem), and what that did to the inventory goes back. */
    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (legacy == null) return false;
        var lp = LegacyMenus.player(player);
        var before = LegacyMenus.syncInventory(player, lp);
        try {
            legacy.func_75140_a(lp, button);
            LegacyMenus.applyInventory(player, lp, before, -1);
            return true;
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy window button {} of {} failed", button, legacy.getClass().getName(), e);
            return false;
        } finally { LegacyMenus.close(lp, before); }
    }

    /** Client side, from the open packet. */
    LegacyMenu(int id, Inventory playerInv, RegistryFriendlyByteBuf buf) {
        super(TYPE, id);
        this.pos = buf.readBlockPos();
        this.legacy = null;
        this.onClose = null;
        this.of = null;
        int n = buf.readVarInt(), machine = 0;
        java.util.List<Place> layout = new java.util.ArrayList<>();
        for (int i = 0; i < n; i++) layout.add(new Place(buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));
        for (Place p : layout) if (p.machine()) machine++;
        SimpleContainer machineInv = new SimpleContainer(Math.max(machine, 1));
        int k = 0;
        for (Place p : layout) addSlot(p.machine() ? new Slot(machineInv, k++, p.x(), p.y()) : new Slot(playerInv, p.index(), p.x(), p.y()));
        this.machineSlots = machine;
        this.clientLegacySlots = layout.stream().mapToInt(Place::legacySlot).toArray();
        this.guiHandler = buf.readUtf();
        this.guiId = buf.readVarInt();
    }

    int[] clientLegacySlots;

    /** Client: some mods (Tinkers) move their slots after the container is built, so the open packet's positions go stale: follow the client's legacy container. */
    void followLegacySlots(legacybridge.v1122.net.minecraft.inventory.Container c) {
        if (clientLegacySlots == null || c == null) return;
        for (int i = 0; i < slots.size() && i < clientLegacySlots.length; i++) {
            Slot s = slots.get(i);
            if (clientLegacySlots[i] < 0 || clientLegacySlots[i] >= c.field_75151_b.size()) continue;
            var ls = c.func_75139_a(clientLegacySlots[i]);
            if (ls.field_75223_e == s.x && ls.field_75221_f == s.y) continue;
            Slot moved = new Slot(s.container, s.getContainerSlot(), ls.field_75223_e, ls.field_75221_f); // Slot.x/y are final
            moved.index = s.index;
            slots.set(i, moved);
        }
    }

    /** Machine slots first, then the player's slots (legacy indices 0-40 match the modern inventory's: main, armour feet to head, off hand). */
    static java.util.List<Place> layout(legacybridge.v1122.net.minecraft.inventory.Container legacy, legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer legacyPlayerInv) {
        java.util.List<Place> machine = new java.util.ArrayList<>(), player = new java.util.ArrayList<>();
        for (int i = 0; i < legacy.field_75151_b.size(); i++) {
            var s = legacy.func_75139_a(i);
            if (s.field_75224_c != legacyPlayerInv) machine.add(new Place(true, i, s.field_75223_e, s.field_75221_f, i));
            else if (s.getSlotIndex() < 41) player.add(new Place(false, s.getSlotIndex(), s.field_75223_e, s.field_75221_f, i));
        }
        machine.addAll(player);
        return machine;
    }

    static void write(RegistryFriendlyByteBuf buf, BlockPos pos, java.util.List<Place> layout, String guiHandler, int guiId) {
        buf.writeBlockPos(pos);
        buf.writeVarInt(layout.size());
        for (Place p : layout) { buf.writeBoolean(p.machine()); buf.writeVarInt(p.index()); buf.writeVarInt(p.x()); buf.writeVarInt(p.y()); buf.writeVarInt(p.legacySlot()); }
        buf.writeUtf(guiHandler);
        buf.writeVarInt(guiId);
    }

    private boolean syncFailed;

    /** Server: the legacy container's own detectAndSendChanges each tick, as 1.12.2 ran it (IC2 sends its window's fields, vanilla-style containers their progress bars, to the listening player's client). */
    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (legacy == null) return;
        if (askedBy != null && askedBy.legacyBridgeCloseAsked) { // the mod's closeScreen (its open bag was thrown away)
            askedBy.legacyBridgeCloseAsked = false;
            if (askedBy.legacyBridgeReal.get() instanceof net.minecraft.server.level.ServerPlayer sp && sp.containerMenu == this) { sp.closeContainer(); return; }
        }
        if (syncFailed) return;
        try { legacy.func_75142_b(); refreshClientComputedSlots(); }
        catch (RuntimeException | LinkageError e) {
            syncFailed = true;
            LegacyBridgeMod.LOG.error("legacy container {} failed to send its changes; not asked again", legacy.getClass().getName(), e);
        }
    }

    private Object tableInv;
    private long tableKey = Long.MIN_VALUE;

    private static java.lang.reflect.Method access(java.lang.reflect.Method m) { m.setAccessible(true); return m; } // public methods of a mod's non-exported package

    /**
     * 1.12.2 filled ProjectE's table output slots on the CLIENT only (updateClientTargets returns on a server world) and sent the server the
     * clicked stack. Here the server container is the one that hands items out, so it runs that update itself, as a client world, when the
     * player's EMC or knowledge changes. shortcut: ProjectE's TransmutationContainer by name; upgrade if another mod computes slots client-side.
     */
    private void refreshClientComputedSlots() {
        if (!legacy.getClass().getName().equals("moze_intel.projecte.gameObjs.container.TransmutationContainer")) return;
        try {
            if (tableInv == null) tableInv = legacy.getClass().getField("transmutationInventory").get(legacy);
            var cls = tableInv.getClass();
            var provider = cls.getField("provider").get(tableInv);
            long key = (long) access(cls.getMethod("getAvailableEMC")).invoke(tableInv) * 31 + ((java.util.List<?>) access(provider.getClass().getMethod("getKnowledge")).invoke(provider)).size();
            if (key == tableKey) return;
            tableKey = key;
            var world = ((legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) cls.getField("player").get(tableInv)).func_130014_f_();
            world.field_72995_K = true;
            try { access(cls.getMethod("updateClientTargets")).invoke(tableInv); } finally { world.field_72995_K = false; }
        } catch (ReflectiveOperationException e) {
            syncFailed = true;
            LegacyBridgeMod.LOG.error("ProjectE table output slots could not be filled; not asked again", e);
        }
    }

    /** How many of this stack the slots from..to-1 could take (what moveItemStackTo would manage). */
    private int room(ItemStack stack, int from, int to) {
        int room = 0;
        for (int i = from; i < to; i++) {
            Slot s = slots.get(i);
            if (!s.mayPlace(stack)) continue;
            ItemStack in = s.getItem();
            int max = Math.min(s.getMaxStackSize(stack), stack.getMaxStackSize());
            if (in.isEmpty()) room += max;
            else if (ItemStack.isSameItemSameComponents(in, stack)) room += Math.max(0, max - in.getCount());
        }
        return room;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        // a window built on the player's own inventory says itself where a shift-clicked stack goes (armour, accessory slots)
        if (legacy instanceof legacybridge.v1122.net.minecraft.inventory.ContainerPlayer && player instanceof net.minecraft.server.level.ServerPlayer) {
            var lp = LegacyMenus.player(player);
            var before = LegacyMenus.syncInventory(player, lp);
            try {
                var moved = legacy.func_82846_b(lp, legacySlots[index]);
                LegacyMenus.applyInventory(player, lp, before, -1);
                return moved == null || moved.func_190926_b() ? ItemStack.EMPTY : LegacyStacks.toModern(moved);
            } finally { LegacyMenus.close(lp, before); }
        }
        ItemStack stack = slot.getItem();
        if (index < machineSlots) {
            // Take out of a machine slot FIRST, through its own decrStackSize, and only as much as fits: a slot that charges for what it hands out
            // (ProjectE's transmutation outputs are ghost stacks that cost EMC) returns nothing if it can't be paid, so moving first duplicated items.
            int n = Math.min(Math.min(stack.getCount(), stack.getMaxStackSize()), room(stack, machineSlots, slots.size()));
            ItemStack taken = n > 0 ? slot.remove(n) : ItemStack.EMPTY;
            while (taken.isEmpty() && --n > 0) taken = slot.remove(n); // can't pay for all of it: as many as can be paid
            if (taken.isEmpty()) return ItemStack.EMPTY;
            ItemStack copy = taken.copy();
            slot.onTake(player, taken); // before it moves: a builder writes into the very stack taken
            moveItemStackTo(taken, machineSlots, slots.size(), true);
            if (!taken.isEmpty()) player.getInventory().placeItemBackInInventory(taken, net.minecraft.util.Prediction.SERVER_ONLY); // already paid for: never lose it (drops if full)
            return copy;
        }
        ItemStack copy = stack.copy();
        if (!moveItemStackTo(stack, 0, machineSlots, false)) return ItemStack.EMPTY;
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, copy.copyWithCount(copy.getCount() - stack.getCount())); // as vanilla: a crafting result uses up its grid
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        // 1.12.2 left a dead or distant mob's chest open
        if (of != null && (of.isRemoved() || LegacyBridgeEntity.legacyOf(of) instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase l && !l.func_70089_S() || !player.isWithinEntityInteractionRange(of, 4.0))) return false;
        if (player.level().getBlockEntity(pos) instanceof LegacyBridgeBlockEntity) return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
        // no tile entity (a block without one, or an item's window): the container itself says whether the player may still use it (client side: the server decides)
        return legacy == null || legacy.func_75145_c(LegacyMenus.player(player));
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (onClose != null) onClose.run();
    }
}
