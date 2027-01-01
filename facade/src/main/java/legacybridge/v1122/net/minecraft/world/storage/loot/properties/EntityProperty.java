package legacybridge.v1122.net.minecraft.world.storage.loot.properties;

public interface EntityProperty {

    public static abstract class Serializer<T> {
        String legacyBridgeName; // the key in a loot table's "properties"
        protected Serializer(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, Class p1) {
            legacyBridgeName = p0.func_110623_a();
        }
        protected Serializer() {}
    }
}
