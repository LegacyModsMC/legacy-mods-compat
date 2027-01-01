package legacybridge.v1122.net.minecraftforge.event.entity.living;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;

/** Forge's experience drop event: how much a killed entity gives. */
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class LivingExperienceDropEvent extends LivingEvent {
    private EntityPlayer attackingPlayer;
    private int droppedExperience;
    public LivingExperienceDropEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, EntityPlayer attackingPlayer, int experience) { super(entity); this.attackingPlayer = attackingPlayer; this.droppedExperience = experience; }
    protected LivingExperienceDropEvent() {}
    public int getDroppedExperience() { return droppedExperience; }
    public void setDroppedExperience(int p0) { droppedExperience = p0; }
    public EntityPlayer getAttackingPlayer() { return attackingPlayer; }
}
