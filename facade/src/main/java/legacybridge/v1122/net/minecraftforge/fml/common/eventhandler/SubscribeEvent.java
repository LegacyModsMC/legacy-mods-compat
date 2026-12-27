// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common.eventhandler;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
@java.lang.annotation.Target({java.lang.annotation.ElementType.METHOD})
public @interface SubscribeEvent {
    legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.EventPriority priority() default legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.EventPriority.NORMAL;
    boolean receiveCanceled() default false;
}
