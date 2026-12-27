// Hand-written: Forge 1.12.2 @Config; ConfigManager reads and writes the settings.
package legacybridge.v1122.net.minecraftforge.common.config;

@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME)
@java.lang.annotation.Target(java.lang.annotation.ElementType.TYPE)
public @interface Config {
    String modid();
    String name() default "";
    Type type() default Type.INSTANCE;
    String category() default "general";

    enum Type { INSTANCE }

    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) @interface Name { String value(); }
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) @interface Comment { String[] value(); }
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) @interface LangKey { String value(); }
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) @interface RequiresMcRestart {}
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) @interface RequiresWorldRestart {}
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) @interface Ignore {}
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) @interface RangeInt { int min() default Integer.MIN_VALUE; int max() default Integer.MAX_VALUE; }
    @java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.RUNTIME) @interface RangeDouble { double min() default Double.MIN_VALUE; double max() default Double.MAX_VALUE; }
}
