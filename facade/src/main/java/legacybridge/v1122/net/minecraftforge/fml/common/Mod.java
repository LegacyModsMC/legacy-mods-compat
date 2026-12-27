// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
@java.lang.annotation.Target({java.lang.annotation.ElementType.TYPE})
public @interface Mod {
    java.lang.String modid();
    java.lang.String name() default "";
    java.lang.String version() default "";
    java.lang.String dependencies() default "";
    boolean useMetadata() default false;
    boolean clientSideOnly() default false;
    boolean serverSideOnly() default false;
    java.lang.String acceptedMinecraftVersions() default "";
    java.lang.String acceptableRemoteVersions() default "";
    java.lang.String acceptableSaveVersions() default "";
    java.lang.String certificateFingerprint() default "";
    java.lang.String modLanguage() default "java";
    java.lang.String modLanguageAdapter() default "";
    boolean canBeDeactivated() default false;
    java.lang.String guiFactory() default "";
    java.lang.String updateJSON() default "";
    legacybridge.v1122.net.minecraftforge.fml.common.Mod.CustomProperty[] customProperties() default {};

    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target({})
    public @interface CustomProperty {
        java.lang.String k();
        java.lang.String v();
    }

    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target({java.lang.annotation.ElementType.TYPE})
    public @interface EventBusSubscriber {
        legacybridge.v1122.net.minecraftforge.fml.relauncher.Side[] value() default {legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.CLIENT, legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.SERVER};
        java.lang.String modid() default "";
    }

    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target({java.lang.annotation.ElementType.METHOD})
    public @interface EventHandler {
    }

    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
    @java.lang.annotation.Target({java.lang.annotation.ElementType.FIELD})
    public @interface Instance {
        java.lang.String value() default "";
        java.lang.String owner() default "";
    }
}
