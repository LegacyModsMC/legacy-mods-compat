package legacybridge.v1122.net.minecraft.entity.ai;

/** 1.12.2's jump helper: AI asks for a jump, the entity's tick takes it. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityJumpHelper {
    private legacybridge.v1122.net.minecraft.entity.EntityLiving entity;
    protected boolean field_75662_b; // isJumping
    public EntityJumpHelper(legacybridge.v1122.net.minecraft.entity.EntityLiving entity) { this.entity = entity; }
    protected EntityJumpHelper() {}
    /** setJumping */
    public void func_75660_a() { field_75662_b = true; }
    /** doJump */
    public void func_75661_b() {
        entity.func_70637_d(field_75662_b);
        field_75662_b = false;
    }
}
