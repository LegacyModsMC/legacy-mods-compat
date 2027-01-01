package legacybridge.v1122.net.minecraft.advancements;

public class PlayerAdvancements {
    protected PlayerAdvancements() {}
    /** One per legacy player: mods' triggers keep their listeners by it. */
    public static PlayerAdvancements legacyBridgeNew() { return new PlayerAdvancements(); }
}
