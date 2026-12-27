// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.advancements;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CriteriaTriggers {
    /** 1.12.2 REGISTRY: mods reach it by field index 0 (IC2 Classic registers its triggers there). shortcut: not connected to modern advancements. */
    private static final java.util.Map REGISTRY = new java.util.HashMap();
    public static legacybridge.v1122.net.minecraft.advancements.critereon.EnchantedItemTrigger field_192129_i = new legacybridge.v1122.net.minecraft.advancements.critereon.EnchantedItemTrigger() {};
    public static legacybridge.v1122.net.minecraft.advancements.critereon.PlacedBlockTrigger field_193137_x = new legacybridge.v1122.net.minecraft.advancements.critereon.PlacedBlockTrigger() {};
    protected CriteriaTriggers() {}
    /** register: mods reach it by reflection (The Aether). Same duplicate rule as 1.12.2. */
    private static legacybridge.v1122.net.minecraft.advancements.ICriterionTrigger func_192118_a(legacybridge.v1122.net.minecraft.advancements.ICriterionTrigger t) {
        if (REGISTRY.containsKey(t.func_192163_a())) throw new IllegalArgumentException("Duplicate criterion id " + t.func_192163_a());
        REGISTRY.put(t.func_192163_a(), t);
        return t;
    }
    /** A player joined: a mod's trigger gets its listener for one criterion of its advancements; granting runs `grant`. */
    public static boolean legacyBridgeListen(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player, String trigger, com.google.gson.JsonObject conditions, Runnable grant) {
        var t = (ICriterionTrigger) REGISTRY.get(new legacybridge.v1122.net.minecraft.util.ResourceLocation(trigger));
        if (t == null) return false;
        t.func_192165_a(player.func_192039_O(), new ICriterionTrigger.Listener(t.func_192166_a(conditions, null), grant));
        return true;
    }
    private record Kill(legacybridge.v1122.net.minecraft.advancements.critereon.EntityPredicate what, Runnable grant) {}
    private static final java.util.Map<Object, java.util.List<Kill>> KILLS = new java.util.WeakHashMap<>();
    /** player_killed_entity of a mod's mob: the game's own trigger can't see bridged mobs, so their legacy death is watched. */
    public static void legacyBridgeListenKill(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player, com.google.gson.JsonObject conditions, Runnable grant) {
        KILLS.computeIfAbsent(player.func_192039_O(), k -> new java.util.ArrayList<>())
                .add(new Kill(legacybridge.v1122.net.minecraft.advancements.critereon.EntityPredicate.func_192481_a(conditions.get("entity")), grant));
    }
    public static void legacyBridgeKilled(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player, legacybridge.v1122.net.minecraft.entity.Entity victim) {
        var kills = KILLS.get(player.func_192039_O());
        if (kills != null) for (var k : kills) if (k.what().func_192482_a(player, victim)) k.grant().run();
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.advancements.critereon.UsedTotemTrigger field_193130_A = new legacybridge.v1122.net.minecraft.advancements.critereon.UsedTotemTrigger() {}; // Thaumcraft's undying charm calls it as it saves the player
}
