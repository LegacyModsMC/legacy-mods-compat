// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.client.event;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;

/** Client: the player's zoom factor before it is used; a mod sets its own (ProjectE's gem boots, Tinkers' drawn bows). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FOVUpdateEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final EntityPlayer entity;
    private final float fov;
    private float newfov;
    public FOVUpdateEvent(EntityPlayer entity, float fov) { this.entity = entity; this.fov = fov; this.newfov = fov; }
    protected FOVUpdateEvent() { this(null, 1F); }
    public EntityPlayer getEntity() { return entity; }
    public float getFov() { return fov; }
    public float getNewfov() { return newfov; }
    public void setNewfov(float newfov) { this.newfov = newfov; }
}
