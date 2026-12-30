// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world;

/** 1.12.2 game rules, read from the modern world's rules by their 1.12.2 names (values as 1.12.2's strings). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GameRules {
    private final legacybridge.facade.backend.Backend.WorldAccess access;

    public GameRules(legacybridge.facade.backend.Backend.WorldAccess access) { this.access = access; }

    /** getBoolean: false for a rule that doesn't exist, as in 1.12.2. */
    public boolean func_82766_b(java.lang.String p0) {
        var own = set.containsKey(p0) ? set.get(p0) : added.get(p0);
        return own != null ? Boolean.parseBoolean(own) : access != null && "true".equals(access.gameRule(p0));
    }
    /** getInt: 0 for a rule that doesn't exist or isn't a number, as in 1.12.2. */
    public int func_180263_c(java.lang.String p0) {
        try { return set.containsKey(p0) ? Integer.parseInt(set.get(p0)) : Integer.parseInt(access == null ? "" : String.valueOf(access.gameRule(p0))); } catch (NumberFormatException e) { return 0; }
    }
    public GameRules() { this(null); }
    // ---- added by tools/stubgen --merge
    /** setOrCreateGameRule. shortcut: only 1.12.2 code sees the change (the bridge's own spawner of mod mobs minds doMobSpawning); the modern world's rules stay the owner's. */
    public void func_82764_b(java.lang.String p0, java.lang.String p1) { (added.containsKey(p0) ? added : set).put(p0, p1); }
    private final java.util.Map<String, String> set = new java.util.concurrent.ConcurrentHashMap<>();
    /** Rules mods added (addGameRule): the world's, since each getGameRules makes a new object (OpenBlocks' spawn_graves). shortcut: not saved, a mod adds them at each world load */
    private java.util.Map<String, String> added = new java.util.concurrent.ConcurrentHashMap<>();
    public GameRules legacyBridgeAdded(java.util.Map<String, String> worlds) { added = worlds; return this; }
    /** False once a mod switched vanilla's spawner off to spawn everything itself. */
    public boolean legacyBridgeSpawns() { return !"false".equals(set.get("doMobSpawning")); }
    // ---- added by tools/stubgen --merge
    /** addGameRule: a mod's own rule with its default. shortcut: not saved and not in /gamerule */
    public void func_180262_a(java.lang.String p0, java.lang.String p1, legacybridge.v1122.net.minecraft.world.GameRules.ValueType p2) { added.putIfAbsent(p0, p1); }
    /** hasRule */
    public boolean func_82765_e(java.lang.String p0) { return set.containsKey(p0) || added.containsKey(p0) || access != null && access.gameRule(p0) != null; }
    public enum ValueType {
        ANY_VALUE, BOOLEAN_VALUE, NUMERICAL_VALUE, FUNCTION;
    }
}
