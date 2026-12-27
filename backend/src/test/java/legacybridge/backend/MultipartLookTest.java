package legacybridge.backend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MultipartLookTest {
    private static final String FENCE = """
            {"multipart": [
              {"apply": {"model": "minecraft:oak_fence_post"}},
              {"when": {"north": "true"}, "apply": {"model": "minecraft:oak_fence_side", "uvlock": true}},
              {"when": {"east": "true"}, "apply": {"model": "minecraft:oak_fence_side", "y": 90, "uvlock": true}},
              {"when": {"OR": [{"south": "true"}, {"west": "true"}]}, "apply": {"model": "minecraft:oak_fence_side", "y": 180}},
              {"when": {"kind": "a|b"}, "apply": [{"model": "minecraft:stone"}, {"model": "minecraft:dirt"}]}
            ]}""";

    @Test
    void drawsTheMatchingParts() {
        assertEquals("minecraft:block/oak_fence_post|0|0;minecraft:block/oak_fence_side|0|90",
                LegacyModelFixes.multipartLook(FENCE, "east=true,north=false,south=false,west=false"));
        assertEquals("minecraft:block/oak_fence_post|0|0;minecraft:block/oak_fence_side|0|0;minecraft:block/oak_fence_side|0|180;minecraft:block/stone|0|0",
                LegacyModelFixes.multipartLook(FENCE, "east=false,kind=b,north=true,south=false,west=true"));
        assertEquals("minecraft:block/oak_fence_post|0|0", LegacyModelFixes.multipartLook(FENCE, "east=false,kind=c,north=false,south=false,west=false"));
    }

    @Test
    void notMultipart() {
        assertEquals("", LegacyModelFixes.multipartLook("{\"variants\": {}}", "a=b"));
        assertEquals("", LegacyModelFixes.multipartLook("not json", "a=b"));
    }
}
