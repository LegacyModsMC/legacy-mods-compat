package legacybridge.v1122.net.minecraftforge.client.event;

import java.util.List;
import legacybridge.v1122.net.minecraft.client.gui.GuiButton;
import legacybridge.v1122.net.minecraft.client.gui.GuiScreen;

public class GuiScreenEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private GuiScreen gui;
    public GuiScreen getGui() { return gui; }
    protected GuiScreenEvent() {}
    protected GuiScreenEvent(GuiScreen gui) { this.gui = gui; }

    public static class InitGuiEvent extends GuiScreenEvent {
        private List buttons;
        public List getButtonList() { return buttons; }
        protected InitGuiEvent() {}
        protected InitGuiEvent(GuiScreen gui, List buttons) { super(gui); this.buttons = buttons; }

        public static class Post extends GuiScreenEvent.InitGuiEvent {
            protected Post() {}
            public Post(GuiScreen gui, List buttons) { super(gui, buttons); }
        }
    }
    public static class ActionPerformedEvent extends GuiScreenEvent {
        private GuiButton button;
        private List buttons;
        public GuiButton getButton() { return button; }
        public List getButtonList() { return buttons; }
        protected ActionPerformedEvent() {}
        protected ActionPerformedEvent(GuiScreen gui, GuiButton button, List buttons) { super(gui); this.button = button; this.buttons = buttons; }

        public static class Pre extends GuiScreenEvent.ActionPerformedEvent {
            protected Pre() {}
            public Pre(GuiScreen gui, GuiButton button, List buttons) { super(gui, button, buttons); }
        }
        public static class Post extends GuiScreenEvent.ActionPerformedEvent {
            protected Post() {}
            public Post(GuiScreen gui, GuiButton button, List buttons) { super(gui, button, buttons); }
        }
    }
    public static class DrawScreenEvent extends GuiScreenEvent {
        protected DrawScreenEvent() {}

        public static class Post extends GuiScreenEvent.DrawScreenEvent {
            protected Post() {}
        }
        public static class Pre extends GuiScreenEvent.DrawScreenEvent {
            protected Pre() {}
        }
    }
    public static class KeyboardInputEvent extends GuiScreenEvent {
        protected KeyboardInputEvent() {}
        public KeyboardInputEvent(GuiScreen gui) { super(gui); }
    }
    public static class MouseInputEvent extends GuiScreenEvent {
        protected MouseInputEvent() {}

        public static class Post extends GuiScreenEvent.MouseInputEvent {
            protected Post() {}
        }
    }
}
