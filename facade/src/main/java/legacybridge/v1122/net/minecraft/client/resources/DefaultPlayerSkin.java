// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.resources;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DefaultPlayerSkin {
    /** getDefaultSkinLegacy */
    public static legacybridge.v1122.net.minecraft.util.ResourceLocation func_177335_a() { return new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/entity/player/wide/steve.png"); }
    protected DefaultPlayerSkin() {}
    // ---- added by tools/stubgen --merge
    /** getDefaultSkin: by the id, Steve or Alex (today's files) */
    public static legacybridge.v1122.net.minecraft.util.ResourceLocation func_177334_a(java.util.UUID p0) { return (p0.hashCode() & 1) == 0 ? func_177335_a() : new legacybridge.v1122.net.minecraft.util.ResourceLocation("textures/entity/player/slim/alex.png"); }
}
