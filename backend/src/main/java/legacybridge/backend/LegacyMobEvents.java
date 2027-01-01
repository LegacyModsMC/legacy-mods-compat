package legacybridge.backend;

import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraftforge.common.ForgeHooks;
import legacybridge.v1122.net.minecraftforge.event.entity.EntityJoinWorldEvent;
import legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Map;
import java.util.Queue;

/**
 * What mods do to creatures as they come into the world and live there: EntityJoinWorldEvent, LivingUpdateEvent, and the attributes mods add to
 * them (Thaumcraft makes champions of some monsters: its mark on them is such an attribute, kept as an attachment so it is saved and synced).
 */
final class LegacyMobEvents {
    private LegacyMobEvents() {}

    static AttachmentType<CompoundTag> ATTRIBUTES;
    /** Creatures whose join the mods haven't heard of: a chunk that is still loading can't be looked at (a handler asking for its biome would wait for ever). */
    private static final Queue<Entity> JOINED = new java.util.concurrent.ConcurrentLinkedQueue<>();
    /** The marks each client creature's legacy side was last given. */
    private static final Map<Entity, CompoundTag> SHOWN = new com.google.common.collect.MapMaker().weakKeys().makeMap();

    static void register(IEventBus bus) {
        LegacyRevenge.register(bus);
        bus.addListener(EntityJoinLevelEvent.class, e -> {
            if (!(e.getLevel() instanceof ServerLevel level) || !creature(e.getEntity())) return;
            var m = e.getEntity();
            if (!loaded(level, m)) JOINED.add(m);
            else if (join(level, m)) e.setCanceled(true);
        });
        bus.addListener(net.neoforged.neoforge.event.level.LevelEvent.Unload.class, e -> JOINED.removeIf(m -> m.level() == e.getLevel())); // an unloaded Age never ticks again: one waiting mob kept all of it in memory
        bus.addListener(EntityTickEvent.Pre.class, e -> {
            var m = e.getEntity();
            if (!(m instanceof Mob) && !(m instanceof LegacyBridgeEntity)) return;
            boolean client = m.level().isClientSide();
            if (client && !m.hasData(ATTRIBUTES)) return; // shortcut: on the client only marked creatures tick for mods; add the rest when one needs it
            var l = client ? show(m) : m instanceof Mob ? LegacyMobView.of(m) : null;
            // a mod's own mob posts it from its onUpdate, on both sides
            if (l != null && m instanceof Mob && ForgeHooks.legacyBridgePost(new LivingEvent.LivingUpdateEvent(l))) e.setCanceled(true);
        });
    }

    /** Not a player, and alive in 1.12.2 terms. */
    private static boolean creature(Entity m) { return m instanceof LivingEntity && !(m instanceof Player) || m instanceof LegacyBridgeEntity b && b.legacy() instanceof EntityLivingBase; }

    private static boolean loaded(ServerLevel level, Entity m) { return level.getChunkSource().getChunkNow(m.getBlockX() >> 4, m.getBlockZ() >> 4) != null; }

    /** @return whether a mod keeps it out */
    private static boolean join(ServerLevel level, Entity m) {
        if (!(LegacyDamage.legacy(m) instanceof EntityLivingBase l)) return false;
        l.legacyBridgeKeepAttributes(); // a mod's mob may have been marked before it had a real side
        return ForgeHooks.legacyBridgePost(new EntityJoinWorldEvent(l, LegacyWorlds.get(level)));
    }

    /** Each tick: those whose chunk has come. */
    static void joined(ServerLevel level) {
        for (int n = JOINED.size(); n > 0; n--) {
            var m = JOINED.poll();
            if (m == null || m.isRemoved()) continue;
            if (m.level() != level || !loaded(level, m)) JOINED.add(m);
            else if (join(level, m)) m.discard();
        }
    }

    /** The client's side of a marked creature, its marks up to date. */
    private static EntityLivingBase show(Entity m) {
        if (!((m instanceof LegacyBridgeEntity b ? b.legacy() : LegacyMobView.clientView(m)) instanceof EntityLivingBase l)) return null;
        var tag = m.getData(ATTRIBUTES);
        if (SHOWN.put(m, tag) != tag) load(m, l);
        return l;
    }

    static void load(Entity m, EntityLivingBase l) { if (m.hasData(ATTRIBUTES)) l.legacyBridgeLoadAttributes((NBTTagCompound) LegacyNbt.toLegacy(m.getData(ATTRIBUTES))); }

    static void keep(Entity m, NBTTagCompound tag) { if (m != null && !(m instanceof Player)) m.setData(ATTRIBUTES, (CompoundTag) LegacyNbt.toModern(tag)); }
}
