// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.terraingen;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldTypeEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected WorldTypeEvent() {}

    public static class InitBiomeGens extends legacybridge.v1122.net.minecraftforge.event.terraingen.WorldTypeEvent {
        public long getSeed() {
            legacybridge.facade.Stub.hit("WorldTypeEvent$InitBiomeGens.getSeed()J");
            return 0L;
        }
        public legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer[] getNewBiomeGens() {
            legacybridge.facade.Stub.hit("WorldTypeEvent$InitBiomeGens.getNewBiomeGens()[Lnet/minecraft/world/gen/layer/GenLayer;");
            return null;
        }
        public void setNewBiomeGens(legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer[] p0) {
            legacybridge.facade.Stub.hit("WorldTypeEvent$InitBiomeGens.setNewBiomeGens([Lnet/minecraft/world/gen/layer/GenLayer;)V");
        }
        protected InitBiomeGens() {}
    }
}
