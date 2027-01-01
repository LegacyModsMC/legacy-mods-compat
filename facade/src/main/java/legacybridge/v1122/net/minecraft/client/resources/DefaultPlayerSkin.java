package legacybridge.v1122.net.minecraft.client.resources;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;

public class DefaultPlayerSkin {
    /** getDefaultSkinLegacy */
    public static ResourceLocation func_177335_a() { return new ResourceLocation("textures/entity/player/wide/steve.png"); }
    protected DefaultPlayerSkin() {}
    /** getDefaultSkin: by the id, Steve or Alex (today's files) */
    public static ResourceLocation func_177334_a(java.util.UUID p0) { return (p0.hashCode() & 1) == 0 ? func_177335_a() : new ResourceLocation("textures/entity/player/slim/alex.png"); }
}
