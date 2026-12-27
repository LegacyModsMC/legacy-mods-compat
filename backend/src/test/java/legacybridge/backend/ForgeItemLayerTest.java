package legacybridge.backend;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/** Forge blockstates naming "forge:item-layer" (Thaumcraft's thaumonomicon, saplings) must become vanilla's flat item model, not a missing forge:block/item-layer. */
class ForgeItemLayerTest {
    @Test void itemLayerVariantIsAFlatItem() {
        assertEquals("minecraft:item/generated", LegacyModelFixes.variantModel("{\"forge_marker\":1,\"variants\":{\"normal\":{\"model\":\"forge:item-layer\"}}}", "normal"));
    }
}
