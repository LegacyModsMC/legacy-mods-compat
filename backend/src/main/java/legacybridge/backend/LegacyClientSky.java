package legacybridge.backend;

import java.util.function.BiFunction;
import java.util.function.Supplier;
import legacybridge.v1122.net.minecraft.util.math.Vec3d;
import legacybridge.v1122.net.minecraft.world.WorldProvider;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.neoforged.neoforge.common.world.NeoForgeEnvironmentAttributes;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;

/**
 * Client side of a mod dimension: its provider's own sky, fog and cloud colours (1.12.2 asked for them every frame), laid over
 * the level's environment attributes. Many dimensions can share one dimension type, so this is per level, not in the data pack.
 * The mod's own sky, cloud and weather renderers (1.12.2 IRenderHandler) are drawn by LegacySkyRender.
 */
final class LegacyClientSky {
    private LegacyClientSky() {}

    static void apply(ClientLevel level) {
        if (LegacyDimensions.idOf(level.dimension()) == null) return;
        try {
            var world = LegacyWorlds.get(level);
            var provider = world.field_73011_w;
            var add = ClientLevel.class.getDeclaredMethod("addEnvironmentAttributeLayers", EnvironmentAttributeSystem.Builder.class);
            add.setAccessible(true);
            var builder = EnvironmentAttributeSystem.builder();
            add.invoke(level, builder);
            // NeoForge's custom renderers: ours asks the provider each frame and leaves the game's own when it has none
            for (var custom : java.util.List.of(NeoForgeEnvironmentAttributes.CUSTOM_SKYBOX, NeoForgeEnvironmentAttributes.CUSTOM_CLOUDS, NeoForgeEnvironmentAttributes.CUSTOM_WEATHER_EFFECTS))
                builder.addTimeBasedLayer(custom, (base, ticks) -> LegacySkyRender.ID);
            if (overrides(provider, "getSkyColor")) layer(builder, EnvironmentAttributes.SKY_COLOR, LegacyClientSky::rgb, () -> {
                var player = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
                return player == null ? null : provider.getSkyColor(player, 0F);
            });
            if (overrides(provider, "func_76562_b")) layer(builder, EnvironmentAttributes.FOG_COLOR, LegacyClientSky::rgb, () -> provider.func_76562_b(world.func_72826_c(0F), 0F));
            if (overrides(provider, "getCloudColor")) layer(builder, EnvironmentAttributes.CLOUD_COLOR, LegacyClientSky::rgba, () -> provider.getCloudColor(0F));
            var field = ClientLevel.class.getDeclaredField("environmentAttributes");
            field.setAccessible(true);
            field.set(level, builder.build());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError x) {
            LegacyBridgeMod.LOG.error("legacy dimension {}: the mod's sky colours can't be shown", level.dimension().identifier(), x);
        }
    }

    private static boolean overrides(Object provider, String method) {
        return legacybridge.facade.Overrides.has(provider.getClass(), WorldProvider.class, method);
    }

    private static <T> void layer(EnvironmentAttributeSystem.Builder builder, EnvironmentAttribute<T> attribute, BiFunction<T, Vec3d, T> with, Supplier<Vec3d> colour) {
        boolean[] failed = {false};
        builder.addTimeBasedLayer(attribute, (base, ticks) -> {
            if (failed[0]) return base;
            try {
                var c = colour.get();
                return c == null ? base : with.apply(base, c);
            } catch (RuntimeException | LinkageError x) {
                failed[0] = true;
                LegacyBridgeMod.LOG.error("legacy sky colour {} failed (logged once)", attribute, x);
                return base;
            }
        });
    }

    static Vector3fc rgb(Vector3fc base, Vec3d c) { return new Vector3f(unit(c.field_72450_a), unit(c.field_72448_b), unit(c.field_72449_c)); }

    /** With the base's alpha (clouds are see-through). */
    static Vector4fc rgba(Vector4fc base, Vec3d c) { return new Vector4f(unit(c.field_72450_a), unit(c.field_72448_b), unit(c.field_72449_c), base.w()); }

    private static float unit(double v) { return (float) Math.clamp(v, 0, 1); }
}
