// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.terraingen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class InitMapGenEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    public legacybridge.v1122.net.minecraftforge.event.terraingen.InitMapGenEvent.EventType getType() {
        legacybridge.facade.Stub.hit("InitMapGenEvent.getType()Lnet/minecraftforge/event/terraingen/InitMapGenEvent$EventType;");
        return null;
    }
    public legacybridge.v1122.net.minecraft.world.gen.MapGenBase getOriginalGen() {
        legacybridge.facade.Stub.hit("InitMapGenEvent.getOriginalGen()Lnet/minecraft/world/gen/MapGenBase;");
        return null;
    }
    protected InitMapGenEvent() {}

    public enum EventType {
        CAVE, MINESHAFT, NETHER_BRIDGE, NETHER_CAVE, RAVINE, SCATTERED_FEATURE, STRONGHOLD, VILLAGE, OCEAN_MONUMENT, WOODLAND_MANSION, END_CITY, CUSTOM;
    }
}
