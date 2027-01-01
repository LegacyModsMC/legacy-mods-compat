package legacybridge.v1122.net.minecraftforge.fml.client.config;

public interface IConfigElement {
    default Object get() {
        legacybridge.facade.Stub.hit("IConfigElement.get()Ljava/lang/Object;");
        return null;
    }
    default void set(Object[] p0) {
        legacybridge.facade.Stub.hit("IConfigElement.set([Ljava/lang/Object;)V");
    }
}
