// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class EntityAIBase {
    private int mutexBits;
    public EntityAIBase() {}
    /** shouldExecute (abstract in 1.12.2; the goals this bridge hasn't written yet never start) */
    public boolean func_75250_a() { return false; }
    /** shouldContinueExecuting */
    public boolean func_75253_b() { return func_75250_a(); }
    /** isInterruptible */
    public boolean func_75252_g() { return true; }
    /** startExecuting */
    public void func_75249_e() {}
    /** resetTask */
    public void func_75251_c() {}
    /** updateTask */
    public void func_75246_d() {}
    /** setMutexBits */
    public void func_75248_a(int bits) { mutexBits = bits; }
    /** getMutexBits */
    public int func_75247_h() { return mutexBits; }
}
