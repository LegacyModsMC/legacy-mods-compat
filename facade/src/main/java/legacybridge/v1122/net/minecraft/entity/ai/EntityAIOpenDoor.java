// 1.12.2 EntityAIOpenDoor.
package legacybridge.v1122.net.minecraft.entity.ai;

/** Opens the door in the way and, for those that close it, shuts it a second later. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAIOpenDoor extends legacybridge.v1122.net.minecraft.entity.ai.EntityAIDoorInteract {
    private boolean closes;
    private int wait;
    public EntityAIOpenDoor(legacybridge.v1122.net.minecraft.entity.EntityLiving entity, boolean closes) { super(entity); this.closes = closes; }
    protected EntityAIOpenDoor() {}
    @Override public boolean func_75253_b() { return closes && wait > 0 && super.func_75253_b(); }
    @Override public void func_75249_e() { super.func_75249_e(); wait = 20; legacyBridgeToggle(true); }
    /** resetTask */
    @Override public void func_75251_c() { if (closes) legacyBridgeToggle(false); }
    @Override public void func_75246_d() { --wait; super.func_75246_d(); }
}
