// Hand-written: Forge 1.12.2 @Config; ConfigManager reads and writes the settings.
package legacybridge.v1122.net.minecraftforge.common.config;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
@java.lang.annotation.Target(java.lang.annotation.ElementType.TYPE)
public @interface Config {
    String modid();
    String name() default "";
    Type type() default Type.INSTANCE;
    String category() default "general";

    enum Type { INSTANCE }

    @Retention(RetentionPolicy.RUNTIME) @interface Name { String value(); }
    @Retention(RetentionPolicy.RUNTIME) @interface Comment { String[] value(); }
    @Retention(RetentionPolicy.RUNTIME) @interface LangKey { String value(); }
    @Retention(RetentionPolicy.RUNTIME) @interface RequiresMcRestart {}
    @Retention(RetentionPolicy.RUNTIME) @interface RequiresWorldRestart {}
    @Retention(RetentionPolicy.RUNTIME) @interface Ignore {}
    @Retention(RetentionPolicy.RUNTIME) @interface RangeInt { int min() default Integer.MIN_VALUE; int max() default Integer.MAX_VALUE; }
    @Retention(RetentionPolicy.RUNTIME) @interface RangeDouble { double min() default Double.MIN_VALUE; double max() default Double.MAX_VALUE; }
}
