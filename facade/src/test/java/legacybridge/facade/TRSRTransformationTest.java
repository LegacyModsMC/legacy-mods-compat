package legacybridge.facade;

import legacybridge.v1122.net.minecraftforge.common.model.TRSRTransformation;
import org.junit.jupiter.api.Test;

import javax.vecmath.Point3f;
import javax.vecmath.Vector3f;

import static org.junit.jupiter.api.Assertions.*;

class TRSRTransformationTest {
    @Test
    void composesTranslationRotationScaleAsForge() {
        // Mantle's ground transform style: translate 3/16 up, no rotation, scale 0.25
        var t = new TRSRTransformation(new Vector3f(0, 3 / 16F, 0), TRSRTransformation.quatFromXYZDegrees(new Vector3f(0, 0, 0)), new Vector3f(.25F, .25F, .25F), null);
        Point3f p = new Point3f(1, 1, 1);
        t.getMatrix().transform(p);
        assertEquals(.25F, p.x, 1e-5); assertEquals(.25F + 3 / 16F, p.y, 1e-5); assertEquals(.25F, p.z, 1e-5);
        // 90 degrees about Y takes +X to -Z
        Point3f q = new Point3f(1, 0, 0);
        new TRSRTransformation(null, TRSRTransformation.quatFromXYZDegrees(new Vector3f(0, 90, 0)), null, null).getMatrix().transform(q);
        assertEquals(0F, q.x, 1e-5); assertEquals(-1F, q.z, 1e-5);
    }

    @Test
    void blockCenterToCornerKeepsTheCentreFixed() {
        var scaled = TRSRTransformation.blockCenterToCorner(new TRSRTransformation(null, null, new Vector3f(.5F, .5F, .5F), null));
        Point3f centre = new Point3f(.5F, .5F, .5F);
        scaled.getMatrix().transform(centre);
        assertEquals(.5F, centre.x, 1e-5); assertEquals(.5F, centre.y, 1e-5);
        assertSame(TRSRTransformation.identity(), TRSRTransformation.blockCenterToCorner(TRSRTransformation.identity()));
        assertNotNull(TRSRTransformation.blockCenterToCorner(new TRSRTransformation(new Vector3f(0, 1, 0), null, null, null)));
    }
}
