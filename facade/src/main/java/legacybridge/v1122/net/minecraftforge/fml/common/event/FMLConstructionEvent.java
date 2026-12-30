package legacybridge.v1122.net.minecraftforge.fml.common.event;

/** 1.12.2: before any mod is constructed; the containers made by loading plugins get it. */
public class FMLConstructionEvent extends FMLStateEvent {
    public legacybridge.v1122.net.minecraftforge.fml.common.discovery.ASMDataTable getASMHarvestedData() {
        return new legacybridge.v1122.net.minecraftforge.fml.common.discovery.ASMDataTable();
    }
}
