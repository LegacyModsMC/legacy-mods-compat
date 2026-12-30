package legacybridge.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;

import legacybridge.v1122.net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.junit.jupiter.api.Test;

class LegacyClientSkyTest {
    @Test void modColoursAreClampedAndKeepTheCloudAlpha() {
        assertEquals(new Vector3f(0, 0.5F, 1), LegacyClientSky.rgb(new Vector3f(), new Vec3d(-1, 0.5, 2)));
        assertEquals(new Vector4f(1, 0, 0, 0.8F), LegacyClientSky.rgba(new Vector4f(1, 1, 1, 0.8F), new Vec3d(1, 0, 0)));
    }
}
