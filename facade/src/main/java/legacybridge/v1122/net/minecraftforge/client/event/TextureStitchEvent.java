package legacybridge.v1122.net.minecraftforge.client.event;

/** Forge 1.12.2's atlas events (D20): Pre lets mods register their sprites, Post hands them the finished atlas. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TextureStitchEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap map;

    public TextureStitchEvent(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap map) { this.map = map; }
    protected TextureStitchEvent() { this(null); }

    public legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap getMap() { return map; }

    public static class Post extends TextureStitchEvent {
        public Post(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap map) { super(map); }
        protected Post() {}
    }

    public static class Pre extends TextureStitchEvent {
        public Pre(legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap map) { super(map); }
        protected Pre() {}
    }
}
