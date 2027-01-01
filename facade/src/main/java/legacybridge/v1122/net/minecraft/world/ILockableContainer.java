package legacybridge.v1122.net.minecraft.world;

public interface ILockableContainer extends legacybridge.v1122.net.minecraft.inventory.IInventory, IInteractionObject {
    default boolean func_174893_q_() {
        return false; // isLocked: not unless the container says so
    }
    default void func_174892_a(LockCode p0) {
    }
    default LockCode func_174891_i() {
        return LockCode.field_180162_a; // getLockCode: none
    }
}
