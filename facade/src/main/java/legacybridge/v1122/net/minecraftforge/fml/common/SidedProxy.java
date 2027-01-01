package legacybridge.v1122.net.minecraftforge.fml.common;

@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
@java.lang.annotation.Target({java.lang.annotation.ElementType.FIELD})
public @interface SidedProxy {
    String clientSide() default "";
    String serverSide() default "";
    String modId() default "";
}
