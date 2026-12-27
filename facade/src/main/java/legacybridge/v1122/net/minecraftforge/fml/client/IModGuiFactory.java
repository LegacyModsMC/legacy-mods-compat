// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.client;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IModGuiFactory {
    default void initialize(legacybridge.v1122.net.minecraft.client.Minecraft p0) {
        legacybridge.facade.Stub.hit("IModGuiFactory.initialize(Lnet/minecraft/client/Minecraft;)V");
    }
    default boolean hasConfigGui() {
        legacybridge.facade.Stub.hit("IModGuiFactory.hasConfigGui()Z");
        return false;
    }
    default legacybridge.v1122.net.minecraft.client.gui.GuiScreen createConfigGui(legacybridge.v1122.net.minecraft.client.gui.GuiScreen p0) {
        legacybridge.facade.Stub.hit("IModGuiFactory.createConfigGui(Lnet/minecraft/client/gui/GuiScreen;)Lnet/minecraft/client/gui/GuiScreen;");
        return null;
    }
    default java.util.Set runtimeGuiCategories() {
        legacybridge.facade.Stub.hit("IModGuiFactory.runtimeGuiCategories()Ljava/util/Set;");
        return null;
    }
}
