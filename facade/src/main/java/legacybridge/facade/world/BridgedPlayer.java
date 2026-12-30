package legacybridge.facade.world;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP;
import legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer;

/**
 * The legacy player standing in for one modern player (D17), handed to legacy code that wants an
 * EntityPlayer (opening a machine's container, its window). Tier 3 keeps one per modern player and
 * keeps its world and position current.
 */
public final class BridgedPlayer extends EntityPlayerMP {
    private final String name;
    private final java.util.UUID id;

    public BridgedPlayer(legacybridge.v1122.net.minecraft.world.World world, String name, java.util.UUID id) {
        this.name = name;
        this.id = id;
        this.legacyBridgeVanilla = true;
        this.field_70170_p = world;
        this.field_71071_by = new InventoryPlayer(this);
        this.field_71135_a = legacybridge.v1122.net.minecraft.network.NetHandlerPlayServer.legacyBridgeFor(this); // connection: mods send packets through it
        this.legacyBridgeEyeHeight = 1.62F;
        // inventoryContainer: the player's own inventory screen, which mods tell to sync after changing worn items. shortcut: no slots; the modern inventory syncs itself
        this.field_71069_bz = new legacybridge.v1122.net.minecraft.inventory.Container() {
            @Override public boolean func_75145_c(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { return true; }
        };
        this.field_71070_bA = this.field_71069_bz;
        this.field_71075_bZ = new legacybridge.v1122.net.minecraft.entity.player.PlayerCapabilities();
        this.field_71134_c = new legacybridge.v1122.net.minecraft.server.management.PlayerInteractionManager(); // interactionManager
    }

    public java.util.UUID legacyBridgeId() { return id; }

    /**
     * 1.12.2 code often casts from posY + 1.62 even while sneaking (OpenBlocks' pointer); today's crouched eyes are well below that.
     * How far such a cast has to move down: a start anywhere else is left alone.
     */
    public static double eyeDrop(double x, double y, double z, double px, double py, double pz, boolean sneaking, float eyes) {
        boolean oldEyes = Math.abs(x - px) < 1e-4 && Math.abs(z - pz) < 1e-4 && Math.abs(y - py - 1.62) < 1e-4;
        return sneaking && oldEyes && eyes < 1.62F ? 1.62F - eyes : 0;
    }
    /** setPositionAndRotation: the real player too (iChunUtil's portal packet). */
    @Override public void func_70080_a(double x, double y, double z, float yaw, float pitch) {
        super.func_70080_a(x, y, z, yaw, pitch);
        legacybridge.facade.backend.Backend.Holder.get().snapPlayer(this);
    }
    @Override public java.util.UUID func_110124_au() { return id; } // getUniqueID

    @Override public void func_71020_j(float exhaustion) { legacybridge.facade.backend.Backend.Holder.get().exhaust(id, exhaustion); }
    @Override public void func_71023_q(int points) { legacybridge.facade.backend.Backend.Holder.get().giveExperience(this, points, 0); }
    @Override public void func_82242_a(int levels) { legacybridge.facade.backend.Backend.Holder.get().giveExperience(this, 0, levels); }
    @Override public float func_110139_bj() { return legacybridge.facade.backend.Backend.Holder.get().absorption(id); }
    @Override public void func_110149_m(float amount) { legacybridge.facade.backend.Backend.Holder.get().setAbsorption(id, amount); }
    @Override public float func_184825_o(float partialTicks) { return legacybridge.facade.backend.Backend.Holder.get().attackStrength(id, partialTicks); }
    @Override public void func_184821_cY() { legacybridge.facade.backend.Backend.Holder.get().resetAttackStrength(id); }
    /** The experience last copied from the real player: a mod that wrote the fields itself (ProjectE's Mind Stone) shows as a difference. */
    public int legacyBridgeLevel, legacyBridgeTotal;
    public float legacyBridgeProgress;
    /** The real player this stands for right now (a respawn makes a new one), and when its whole inventory was last copied. */
    public java.lang.ref.WeakReference<Object> legacyBridgeReal = new java.lang.ref.WeakReference<>(null);
    public long legacyBridgeSynced = -1;
    /** Legacy code is at work on this inventory (LegacyMenus.open): what it did so far isn't in the real one yet, so nothing may copy that in again. */
    public Object legacyBridgeOpen;
    public long legacyBridgeOpenTick;
    public boolean legacyBridgeOpenDead;
    /** The innermost whole-inventory snapshot since then (LegacyMenus.Snapshot); null while only what is worn and held is up to date. */
    public Object legacyBridgeSnapshot;

    /** The modern entity being right-clicked: a window opened now belongs to it (it closes when that dies or is far). */
    public Object legacyBridgeClicked;

    /** canUseCommand: operators (level 0 commands: everyone) */
    @Override public boolean func_70003_b(int level, java.lang.String command) { return level <= 0 || legacybridge.v1122.net.minecraft.server.management.PlayerList.LEGACY_BRIDGE.func_152596_g(func_146103_bH()); }
    /** sendMessage */
    @Override public void func_145747_a(legacybridge.v1122.net.minecraft.util.text.ITextComponent text) { legacybridge.facade.backend.Backend.Holder.get().chat(id, text.func_150254_d(), false); }
    /** sendStatusMessage */
    @Override public void func_146105_b(legacybridge.v1122.net.minecraft.util.text.ITextComponent text, boolean actionBar) { legacybridge.facade.backend.Backend.Holder.get().chat(id, text.func_150254_d(), actionBar); }

    /** The bridge's own channel for window properties (legacy channel names can't contain '|'). */
    public static final String WINDOW_PROPERTY = "legacybridge|window_property";

    /** sendWindowProperty (a container's progress bars, e.g. CompactSolars'): to this player's client, whose open legacy window gets updateProgressBar. */
    @Override public void func_71112_a(legacybridge.v1122.net.minecraft.inventory.Container container, int property, int value) {
        legacybridge.facade.backend.Backend.Holder.get().sendToClients(WINDOW_PROPERTY, java.nio.ByteBuffer.allocate(8).putInt(property).putInt(value).array(), id);
    }

    /** The inventory the last window asked to have all its fields sent for: sent again once the client's window is open (LegacyMenus.show). */
    public legacybridge.v1122.net.minecraft.inventory.IInventory legacyBridgeWindowInventory;

    /** sendAllWindowProperties: 1.12.2 sent every field of the window's inventory when it opened (the Aether's machines). */
    @Override public void func_175173_a(legacybridge.v1122.net.minecraft.inventory.Container container, legacybridge.v1122.net.minecraft.inventory.IInventory inventory) {
        legacyBridgeWindowInventory = inventory;
        for (int i = 0; i < inventory.func_174890_g(); i++) func_71112_a(container, i, inventory.func_174887_a_(i));
    }

    /** Also keeps the player in its world's player list (World.playerEntities), which mods search (IC2 sends machine data to players in range). */
    public void moveTo(legacybridge.v1122.net.minecraft.world.World world, double x, double y, double z, float yaw, float pitch) {
        this.field_70177_z = yaw;   // rotationYaw
        this.field_70125_A = pitch; // rotationPitch
        if (field_70170_p != world) leave();
        if (world != null && world.field_73010_i != null && !world.field_73010_i.contains(this)) world.field_73010_i.add(this);
        this.field_70170_p = world;
        if (world != null && world.field_73011_w != null) this.field_71093_bK = world.field_73011_w.getDimension();
        func_70107_b(x, y, z); // with the box: mods search around it (Thaumcraft's thaumometer)
    }

    /** The player left its world (logged out, changed dimension). */
    public void leave() { if (field_70170_p != null && field_70170_p.field_73010_i != null) field_70170_p.field_73010_i.remove(this); }

    @Override public String func_70005_c_() { return name; }
    @Override public com.mojang.authlib.GameProfile func_146103_bH() { return new com.mojang.authlib.GameProfile(id, name); }
    /** closeScreen: the modern menu closes itself at its next tick (it may be in the middle of a click). */
    public boolean legacyBridgeCloseAsked;
    @Override public void func_71053_j() { legacyBridgeCloseAsked = true; }
    @Override public void func_71128_l() {}
}
