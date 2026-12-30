package legacybridge.v1122.net.minecraftforge.fml.relauncher;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** 1.12.2 FML: a jar's early-start class (manifest "FMLCorePlugin"), run by {@link legacybridge.facade.lifecycle.LegacyCoremods}. */
public interface IFMLLoadingPlugin {
    String[] getASMTransformerClass();
    String getModContainerClass();
    String getSetupClass();
    void injectData(java.util.Map<String, Object> data);
    String getAccessTransformerClass();

    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @interface TransformerExclusions { String[] value() default ""; }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @interface MCVersion { String value() default ""; }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @interface Name { String value() default ""; }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @interface DependsOn { String[] value() default {}; }
    @Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE) @interface SortingIndex { int value() default 0; }
}
