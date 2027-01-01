package legacybridge.v1122.net.minecraftforge.client.event;

import legacybridge.v1122.net.minecraft.client.renderer.texture.TextureMap;

/** Forge 1.12.2's atlas events (D20): Pre lets mods register their sprites, Post hands them the finished atlas. */
public class TextureStitchEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final TextureMap map;

    public TextureStitchEvent(TextureMap map) { this.map = map; }
    protected TextureStitchEvent() { this(null); }

    public TextureMap getMap() { return map; }

    public static class Post extends TextureStitchEvent {
        public Post(TextureMap map) { super(map); }
        protected Post() {}
    }

    public static class Pre extends TextureStitchEvent {
        public Pre(TextureMap map) { super(map); }
        protected Pre() {}
    }
}
