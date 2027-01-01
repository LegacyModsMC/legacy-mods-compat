package legacybridge.v1122.net.minecraftforge.fml.common;

@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
@java.lang.annotation.Target({java.lang.annotation.ElementType.PACKAGE})
public @interface API {
    String owner();
    String provides();
    String apiVersion();
}
