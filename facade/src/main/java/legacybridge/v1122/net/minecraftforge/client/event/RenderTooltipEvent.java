package legacybridge.v1122.net.minecraftforge.client.event;

/** Forge 1.12.2's tooltip events (CodeChickenLib's GuiDraw posts them around its own tooltip drawing). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class RenderTooltipEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final legacybridge.v1122.net.minecraft.item.ItemStack stack;
    private final java.util.List lines;
    private int x, y;
    private final legacybridge.v1122.net.minecraft.client.gui.FontRenderer font;

    public RenderTooltipEvent(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.util.List lines, int x, int y, legacybridge.v1122.net.minecraft.client.gui.FontRenderer font) {
        this.stack = stack; this.lines = lines; this.x = x; this.y = y; this.font = font;
    }
    public legacybridge.v1122.net.minecraft.item.ItemStack getStack() { return stack; }
    public java.util.List getLines() { return lines; }
    public int getX() { return x; }
    public int getY() { return y; }
    public legacybridge.v1122.net.minecraft.client.gui.FontRenderer getFontRenderer() { return font; }

    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class Pre extends RenderTooltipEvent {
        private final int screenWidth, screenHeight;
        private int maxWidth;
        public Pre(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.util.List lines, int x, int y, int screenWidth, int screenHeight, int maxWidth, legacybridge.v1122.net.minecraft.client.gui.FontRenderer font) {
            super(stack, lines, x, y, font);
            this.screenWidth = screenWidth; this.screenHeight = screenHeight; this.maxWidth = maxWidth;
        }
        public int getScreenWidth() { return screenWidth; }
        public int getScreenHeight() { return screenHeight; }
        public int getMaxWidth() { return maxWidth; }
        public void setMaxWidth(int maxWidth) { this.maxWidth = maxWidth; }
        public void setX(int x) { ((RenderTooltipEvent) this).x = x; }
        public void setY(int y) { ((RenderTooltipEvent) this).y = y; }
    }

    public static abstract class Post extends RenderTooltipEvent {
        private final int width, height;
        public Post(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.util.List lines, int x, int y, legacybridge.v1122.net.minecraft.client.gui.FontRenderer font, int width, int height) {
            super(stack, lines, x, y, font);
            this.width = width; this.height = height;
        }
        public int getWidth() { return width; }
        public int getHeight() { return height; }
    }

    public static class PostBackground extends Post {
        public PostBackground(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.util.List lines, int x, int y, legacybridge.v1122.net.minecraft.client.gui.FontRenderer font, int width, int height) { super(stack, lines, x, y, font, width, height); }
    }

    public static class PostText extends Post {
        public PostText(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.util.List lines, int x, int y, legacybridge.v1122.net.minecraft.client.gui.FontRenderer font, int width, int height) { super(stack, lines, x, y, font, width, height); }
    }
}
