// Started as a GENERATED STUB (tools/stubgen); hand-implemented.
package legacybridge.v1122.net.minecraftforge.fml.common.event;

/** 1.12.2 lifecycle-state event; the side is the physical side of this game. */
public abstract class FMLStateEvent extends FMLEvent {
    public legacybridge.v1122.net.minecraftforge.fml.relauncher.Side getSide() {
        return legacybridge.v1122.net.minecraftforge.fml.common.FMLCommonHandler.instance().getSide();
    }
    protected FMLStateEvent() {}
}
