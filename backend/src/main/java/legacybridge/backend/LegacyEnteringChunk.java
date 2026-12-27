package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.common.ForgeHooks;
import legacybridge.v1122.net.minecraftforge.event.entity.EntityEvent;

/** NeoForge's EnteringSection told to legacy mods as Forge 1.12.2's EntityEvent.EnteringChunk, when the chunk (not just the section) changes. */
final class LegacyEnteringChunk {
    private LegacyEnteringChunk() {}

    static void onEnter(net.neoforged.neoforge.event.entity.EntityEvent.EnteringSection e) {
        // shortcut: only legacy mod entities on the server are told (Portal Gun's shot); add vanilla entities when a mod needs them
        if (!e.didChunkChange() || e.getEntity().level().isClientSide() || !(e.getEntity() instanceof LegacyBridgeEntity b) || b.legacy() == null) return;
        var legacy = new EntityEvent.EnteringChunk(b.legacy(), e.getNewPos().x(), e.getNewPos().z(), e.getOldPos().x(), e.getOldPos().z());
        ForgeHooks.legacyBridgePost(legacy);
    }
}
