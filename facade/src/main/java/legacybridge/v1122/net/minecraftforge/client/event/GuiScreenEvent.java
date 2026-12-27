// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiScreenEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui;
    public legacybridge.v1122.net.minecraft.client.gui.GuiScreen getGui() { return gui; }
    protected GuiScreenEvent() {}
    protected GuiScreenEvent(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui) { this.gui = gui; }

    public static class InitGuiEvent extends legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent {
        private java.util.List buttons;
        public java.util.List getButtonList() { return buttons; }
        protected InitGuiEvent() {}
        protected InitGuiEvent(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui, java.util.List buttons) { super(gui); this.buttons = buttons; }

        public static class Post extends legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent.InitGuiEvent {
            protected Post() {}
            public Post(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui, java.util.List buttons) { super(gui, buttons); }
        }
    }
    // ---- added by tools/stubgen --merge
    public static class ActionPerformedEvent extends legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent {
        private legacybridge.v1122.net.minecraft.client.gui.GuiButton button;
        private java.util.List buttons;
        public legacybridge.v1122.net.minecraft.client.gui.GuiButton getButton() { return button; }
        public java.util.List getButtonList() { return buttons; }
        protected ActionPerformedEvent() {}
        protected ActionPerformedEvent(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui, legacybridge.v1122.net.minecraft.client.gui.GuiButton button, java.util.List buttons) { super(gui); this.button = button; this.buttons = buttons; }

        public static class Pre extends legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent.ActionPerformedEvent {
            protected Pre() {}
            public Pre(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui, legacybridge.v1122.net.minecraft.client.gui.GuiButton button, java.util.List buttons) { super(gui, button, buttons); }
        }
        public static class Post extends legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent.ActionPerformedEvent {
            protected Post() {}
            public Post(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui, legacybridge.v1122.net.minecraft.client.gui.GuiButton button, java.util.List buttons) { super(gui, button, buttons); }
        }
    }
    public static class DrawScreenEvent extends legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent {
        protected DrawScreenEvent() {}

        public static class Post extends legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent.DrawScreenEvent {
            protected Post() {}
        }
        public static class Pre extends legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent.DrawScreenEvent {
            protected Pre() {}
        }
    }
    // ---- added by tools/stubgen --merge
    public static class KeyboardInputEvent extends legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent {
        protected KeyboardInputEvent() {}
        public KeyboardInputEvent(legacybridge.v1122.net.minecraft.client.gui.GuiScreen gui) { super(gui); }
    }
    public static class MouseInputEvent extends legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent {
        protected MouseInputEvent() {}

        public static class Post extends legacybridge.v1122.net.minecraftforge.client.event.GuiScreenEvent.MouseInputEvent {
            protected Post() {}
        }
    }
}
