package legacybridge.v1122.net.minecraftforge.client.event;

import legacybridge.v1122.net.minecraft.client.Minecraft;

public abstract class ColorHandlerEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected ColorHandlerEvent() {}

    public static class Block extends ColorHandlerEvent {
        public legacybridge.v1122.net.minecraft.client.renderer.color.BlockColors getBlockColors() { return Minecraft.func_71410_x().func_184125_al(); }
        public Block() {}
    }

    public static class Item extends ColorHandlerEvent {
        public legacybridge.v1122.net.minecraft.client.renderer.color.ItemColors getItemColors() { return Minecraft.func_71410_x().getItemColors(); }
        public legacybridge.v1122.net.minecraft.client.renderer.color.BlockColors getBlockColors() { return Minecraft.func_71410_x().func_184125_al(); }
        public Item() {}
    }
}
