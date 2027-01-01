// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.event.entity.living;

import legacybridge.v1122.net.minecraft.entity.EntityAgeable;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;

/** Forge 1.12.2: two animals are about to have a baby; cancelled = none is born, setChild = another one is. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class BabyEntitySpawnEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private EntityLiving parentA, parentB;
    private legacybridge.v1122.net.minecraft.entity.player.EntityPlayer causedByPlayer;
    private EntityAgeable child;
    public BabyEntitySpawnEvent(EntityLiving parentA, EntityLiving parentB, EntityAgeable child) {
        this.parentA = parentA; this.parentB = parentB; this.child = child;
        if (parentA instanceof legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal a) causedByPlayer = a.func_191993_do();
        if (causedByPlayer == null && parentB instanceof legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal b) causedByPlayer = b.func_191993_do();
    }
    protected BabyEntitySpawnEvent() {}
    public EntityLiving getParentA() { return parentA; }
    public EntityLiving getParentB() { return parentB; }
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getCausedByPlayer() { return causedByPlayer; }
    public EntityAgeable getChild() { return child; }
    public void setChild(EntityAgeable child) { this.child = child; }
}
