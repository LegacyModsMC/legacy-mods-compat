package legacybridge.v1122.net.minecraftforge.event.entity.living;

/** Forge's experience drop event: how much a killed entity gives. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
@legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
public class LivingExperienceDropEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
    private legacybridge.v1122.net.minecraft.entity.player.EntityPlayer attackingPlayer;
    private int droppedExperience;
    public LivingExperienceDropEvent(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer attackingPlayer, int experience) { super(entity); this.attackingPlayer = attackingPlayer; this.droppedExperience = experience; }
    protected LivingExperienceDropEvent() {}
    public int getDroppedExperience() { return droppedExperience; }
    public void setDroppedExperience(int p0) { droppedExperience = p0; }
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getAttackingPlayer() { return attackingPlayer; }
}
