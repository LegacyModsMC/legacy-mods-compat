// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ILockableContainer extends legacybridge.v1122.net.minecraft.inventory.IInventory, legacybridge.v1122.net.minecraft.world.IInteractionObject {
    // ---- added by tools/stubgen --merge
    default boolean func_174893_q_() {
        return false; // isLocked: not unless the container says so
    }
    default void func_174892_a(legacybridge.v1122.net.minecraft.world.LockCode p0) {
    }
    default legacybridge.v1122.net.minecraft.world.LockCode func_174891_i() {
        return LockCode.field_180162_a; // getLockCode: none
    }
}
