// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.event;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class ColorHandlerEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    protected ColorHandlerEvent() {}

    public static class Block extends legacybridge.v1122.net.minecraftforge.client.event.ColorHandlerEvent {
        public legacybridge.v1122.net.minecraft.client.renderer.color.BlockColors getBlockColors() { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_184125_al(); }
        public Block() {}
    }

    public static class Item extends legacybridge.v1122.net.minecraftforge.client.event.ColorHandlerEvent {
        public legacybridge.v1122.net.minecraft.client.renderer.color.ItemColors getItemColors() { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().getItemColors(); }
        public legacybridge.v1122.net.minecraft.client.renderer.color.BlockColors getBlockColors() { return legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().func_184125_al(); }
        public Item() {}
    }
}
