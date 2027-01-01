package legacybridge.v1122.net.minecraftforge.client.event;

import java.util.ArrayList;
import legacybridge.v1122.net.minecraft.client.gui.ScaledResolution;

public class RenderGameOverlayEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private ElementType type; private float partialTicks; private ScaledResolution resolution;
    public RenderGameOverlayEvent.ElementType getType() { return type; }
    protected RenderGameOverlayEvent() {}
    public RenderGameOverlayEvent(float partialTicks, ScaledResolution resolution, ElementType type) { this.partialTicks = partialTicks; this.resolution = resolution; this.type = type; }

    public enum ElementType {
        ALL, HELMET, PORTAL, CROSSHAIRS, BOSSHEALTH, BOSSINFO, ARMOR, HEALTH, FOOD, AIR, HOTBAR, EXPERIENCE, TEXT, HEALTHMOUNT, JUMPBAR, CHAT, PLAYER_LIST, DEBUG, POTION_ICONS, SUBTITLES, FPS_GRAPH, VIGNETTE;
    }

    public static class Post extends RenderGameOverlayEvent {
        protected Post() {}
        public Post(float pt, ScaledResolution res, ElementType type) { super(pt, res, type); }
    }
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class Pre extends RenderGameOverlayEvent {
        protected Pre() {}
        public Pre(float pt, ScaledResolution res, ElementType type) { super(pt, res, type); }
    }
    public static class Text extends RenderGameOverlayEvent.Pre {
        private ArrayList left, right;
        public ArrayList getLeft() { return left; }
        public ArrayList getRight() { return right; }
        protected Text() {}
        public Text(float pt, ScaledResolution res, ArrayList left, ArrayList right) { super(pt, res, ElementType.TEXT); this.left = left; this.right = right; }
    }
    public float getPartialTicks() { return partialTicks; }
    public ScaledResolution getResolution() { return resolution; }
}
