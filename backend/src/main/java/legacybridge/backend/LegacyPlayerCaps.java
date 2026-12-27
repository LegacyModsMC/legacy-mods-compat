package legacybridge.backend;

import legacybridge.facade.world.BridgedPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;

/**
 * What legacy mods attach to a player (AttachCapabilitiesEvent: ProjectE's knowledge and alchemical bags) is saved with the
 * modern player, as one compound under an attachment keyed like Forge's "ForgeCaps": loaded when the player's legacy stand-in
 * is first made, written when the player is saved, logs out or dies (the attachment copies on death).
 */
final class LegacyPlayerCaps {
    private LegacyPlayerCaps() {}

    static AttachmentType<CompoundTag> SAVED;

    /** The stand-in's attached capabilities, restored from the player's saved data. */
    static void load(Player p, BridgedPlayer lp) {
        if (SAVED == null || !p.hasData(SAVED)) return;
        lp.legacyBridgeLoadCaps((legacybridge.v1122.net.minecraft.nbt.NBTTagCompound) LegacyNbt.toLegacy(p.getData(SAVED)));
    }

    /** The stand-in's attached capabilities, onto the player's saved data (nothing if it never had any). */
    static void save(Player p) {
        if (SAVED == null) return;
        var tag = LegacyMenus.existing(p) instanceof BridgedPlayer lp ? lp.legacyBridgeSaveCaps() : null;
        if (tag == null || tag.func_82582_d()) return;
        p.setData(SAVED, (CompoundTag) LegacyNbt.toModern(tag));
        writeSidecar(p, tag);
    }

    /**
     * 1.12.2 kept the caps in playerdata/&lt;uuid&gt;.dat under "ForgeCaps", and mods read that file for players who are logged out
     * (ProjectE's offline knowledge, so ProjectEX's links of absent owners keep working). The modern game keeps its own players/ folder,
     * so the caps are also written there, in the old shape. shortcut: written, never read back by the bridge (the attachment is the source).
     */
    static void writeSidecar(Player p, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound caps) {
        var root = legacybridge.v1122.net.minecraftforge.common.DimensionManager.getCurrentSaveRootDirectory();
        if (root == null) return;
        var dir = new java.io.File(root, "playerdata");
        var file = new java.io.File(dir, p.getUUID() + ".dat");
        var wrap = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        wrap.func_74782_a("ForgeCaps", caps);
        try {
            dir.mkdirs();
            try (var out = new java.io.FileOutputStream(file)) { legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools.func_74799_a(wrap, out); }
        } catch (java.io.IOException e) { LegacyBridgeMod.LOG.warn("could not write {}", file, e); }
    }
}
