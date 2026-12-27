package legacybridge.facade;

import legacybridge.v1122.net.minecraftforge.common.EnumPlantType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class EnumPlantTypeTest {
    @Test
    void knownNamesAndNewOnesMadeOnce() {
        assertSame(EnumPlantType.Crop, EnumPlantType.getPlantType("Crop"));
        EnumPlantType mine = EnumPlantType.getPlantType("IC2Crop");
        assertEquals("IC2Crop", mine.name());
        assertSame(mine, EnumPlantType.getPlantType("IC2Crop"));
    }
}
