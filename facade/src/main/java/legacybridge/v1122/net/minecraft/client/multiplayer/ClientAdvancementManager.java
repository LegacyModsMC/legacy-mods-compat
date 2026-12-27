// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.multiplayer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ClientAdvancementManager {
    public void func_192798_a(legacybridge.v1122.net.minecraft.client.multiplayer.ClientAdvancementManager.IListener p0) {
        legacybridge.facade.Stub.hit("ClientAdvancementManager.func_192798_a(Lnet/minecraft/client/multiplayer/ClientAdvancementManager$IListener;)V");
    }
    protected ClientAdvancementManager() {}

    public interface IListener extends legacybridge.v1122.net.minecraft.advancements.AdvancementList.Listener {
        default void func_191933_a(legacybridge.v1122.net.minecraft.advancements.Advancement p0, legacybridge.v1122.net.minecraft.advancements.AdvancementProgress p1) {
            legacybridge.facade.Stub.hit("ClientAdvancementManager$IListener.func_191933_a(Lnet/minecraft/advancements/Advancement;Lnet/minecraft/advancements/AdvancementProgress;)V");
        }
        default void func_193982_e(legacybridge.v1122.net.minecraft.advancements.Advancement p0) {
            legacybridge.facade.Stub.hit("ClientAdvancementManager$IListener.func_193982_e(Lnet/minecraft/advancements/Advancement;)V");
        }
    }
}
