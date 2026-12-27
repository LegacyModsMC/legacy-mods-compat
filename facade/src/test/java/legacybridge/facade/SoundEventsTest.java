package legacybridge.facade;

import legacybridge.v1122.net.minecraft.init.SoundEvents;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class SoundEventsTest {
    @Test
    void vanillaSoundConstantsHaveTheir1122Names() throws Exception {
        assertEquals("minecraft:ui.button.click", SoundEvents.field_187909_gi.func_187503_a().toString());
        assertEquals("minecraft:entity.item.pickup", SoundEvents.field_187638_cR.getRegistryName().toString());
        for (var f : SoundEvents.class.getDeclaredFields())
            if (f.getName().startsWith("field_")) assertNotNull(f.get(null), f.getName());
    }
}
