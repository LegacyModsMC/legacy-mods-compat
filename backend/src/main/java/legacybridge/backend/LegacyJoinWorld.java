package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.common.ForgeHooks;
import legacybridge.v1122.net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraft.server.level.ServerLevel;

/** NeoForge's join-level event told to legacy mods as Forge 1.12.2's EntityJoinWorldEvent: BuildCraft sends a joining player its saved Land Mark lasers. */
final class LegacyJoinWorld {
    private LegacyJoinWorld() {}

    static void onJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
        // shortcut: only players are told (what BuildCraft/Baubles/Thaumcraft sync on); other entities' joins are not posted
        if (!(e.getLevel() instanceof ServerLevel sl) || !(e.getEntity() instanceof net.minecraft.world.entity.player.Player p)) return;
        var legacy = new EntityJoinWorldEvent(LegacyMenus.player(p), LegacyWorlds.get(sl));
        // one mod's failing handler must not stop the others (BuildCraft's marker sync)
        ForgeHooks.legacyBridgePost(legacy);
    }
}
