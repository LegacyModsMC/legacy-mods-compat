// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.event.entity.living;

/** Forge 1.12.2: two animals are about to have a baby; cancelled = none is born, setChild = another one is. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BabyEntitySpawnEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private legacybridge.v1122.net.minecraft.entity.EntityLiving parentA, parentB;
    private legacybridge.v1122.net.minecraft.entity.player.EntityPlayer causedByPlayer;
    private legacybridge.v1122.net.minecraft.entity.EntityAgeable child;
    public BabyEntitySpawnEvent(legacybridge.v1122.net.minecraft.entity.EntityLiving parentA, legacybridge.v1122.net.minecraft.entity.EntityLiving parentB, legacybridge.v1122.net.minecraft.entity.EntityAgeable child) {
        this.parentA = parentA; this.parentB = parentB; this.child = child;
        if (parentA instanceof legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal a) causedByPlayer = a.func_191993_do();
        if (causedByPlayer == null && parentB instanceof legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal b) causedByPlayer = b.func_191993_do();
    }
    protected BabyEntitySpawnEvent() {}
    public legacybridge.v1122.net.minecraft.entity.EntityLiving getParentA() { return parentA; }
    public legacybridge.v1122.net.minecraft.entity.EntityLiving getParentB() { return parentB; }
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getCausedByPlayer() { return causedByPlayer; }
    public legacybridge.v1122.net.minecraft.entity.EntityAgeable getChild() { return child; }
    public void setChild(legacybridge.v1122.net.minecraft.entity.EntityAgeable child) { this.child = child; }
}
