// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.pathfinding;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public enum PathNodeType {
    BLOCKED(-1F), OPEN(0F), WALKABLE(0F), TRAPDOOR(0F), FENCE(-1F), LAVA(-1F), WATER(8F), RAIL(0F), DANGER_FIRE(8F), DAMAGE_FIRE(16F), DANGER_CACTUS(8F),
    DAMAGE_CACTUS(-1F), DANGER_OTHER(8F), DAMAGE_OTHER(-1F), DOOR_OPEN(0F), DOOR_WOOD_CLOSED(-1F), DOOR_IRON_CLOSED(-1F);
    private final float priority; // 1.12.2 values: below 0 = never walked through
    PathNodeType(float priority) { this.priority = priority; }
    /** getPriority */
    public float func_186289_a() { return priority; }
}
