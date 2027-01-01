package legacybridge.v1122.net.minecraft.world.gen.structure;

// shortcut: 1.12.2's structure generator is not rebuilt, so it places nothing; a mod world that asks for it goes without.
public class MapGenStronghold extends MapGenStructure {
    public MapGenStronghold() {
        legacybridge.facade.Stub.hit("MapGenStronghold.<init>()V");
    }
}
