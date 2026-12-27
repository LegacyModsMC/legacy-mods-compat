// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RenderGameOverlayEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private ElementType type; private float partialTicks; private legacybridge.v1122.net.minecraft.client.gui.ScaledResolution resolution;
    public legacybridge.v1122.net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType getType() { return type; }
    protected RenderGameOverlayEvent() {}
    public RenderGameOverlayEvent(float partialTicks, legacybridge.v1122.net.minecraft.client.gui.ScaledResolution resolution, ElementType type) { this.partialTicks = partialTicks; this.resolution = resolution; this.type = type; }

    public enum ElementType {
        ALL, HELMET, PORTAL, CROSSHAIRS, BOSSHEALTH, BOSSINFO, ARMOR, HEALTH, FOOD, AIR, HOTBAR, EXPERIENCE, TEXT, HEALTHMOUNT, JUMPBAR, CHAT, PLAYER_LIST, DEBUG, POTION_ICONS, SUBTITLES, FPS_GRAPH, VIGNETTE;
    }

    public static class Post extends legacybridge.v1122.net.minecraftforge.client.event.RenderGameOverlayEvent {
        protected Post() {}
        public Post(float pt, legacybridge.v1122.net.minecraft.client.gui.ScaledResolution res, ElementType type) { super(pt, res, type); }
    }
    // ---- added by tools/stubgen --merge
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class Pre extends legacybridge.v1122.net.minecraftforge.client.event.RenderGameOverlayEvent {
        protected Pre() {}
        public Pre(float pt, legacybridge.v1122.net.minecraft.client.gui.ScaledResolution res, ElementType type) { super(pt, res, type); }
    }
    public static class Text extends legacybridge.v1122.net.minecraftforge.client.event.RenderGameOverlayEvent.Pre {
        private java.util.ArrayList left, right;
        public java.util.ArrayList getLeft() { return left; }
        public java.util.ArrayList getRight() { return right; }
        protected Text() {}
        public Text(float pt, legacybridge.v1122.net.minecraft.client.gui.ScaledResolution res, java.util.ArrayList left, java.util.ArrayList right) { super(pt, res, ElementType.TEXT); this.left = left; this.right = right; }
    }
    // ---- added by tools/stubgen --merge
    public float getPartialTicks() { return partialTicks; }
    public legacybridge.v1122.net.minecraft.client.gui.ScaledResolution getResolution() { return resolution; }
}
