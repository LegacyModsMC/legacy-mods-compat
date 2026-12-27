// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.client.config;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GuiSlider extends legacybridge.v1122.net.minecraftforge.fml.client.config.GuiButtonExt {
    public double sliderValue;
    public GuiSlider(int p0, int p1, int p2, int p3, int p4, java.lang.String p5, java.lang.String p6, double p7, double p8, double p9, boolean p10, boolean p11, legacybridge.v1122.net.minecraftforge.fml.client.config.GuiSlider.ISlider p12) {
        legacybridge.facade.Stub.hit("GuiSlider.<init>(IIIIILjava/lang/String;Ljava/lang/String;DDDZZLnet/minecraftforge/fml/client/config/GuiSlider$ISlider;)V");
    }
    public void updateSlider() {
        legacybridge.facade.Stub.hit("GuiSlider.updateSlider()V");
    }
    public double getValue() {
        legacybridge.facade.Stub.hit("GuiSlider.getValue()D");
        return 0D;
    }
    protected GuiSlider() {}

    public interface ISlider {
        default void onChangeSliderValue(legacybridge.v1122.net.minecraftforge.fml.client.config.GuiSlider p0) {
            legacybridge.facade.Stub.hit("GuiSlider$ISlider.onChangeSliderValue(Lnet/minecraftforge/fml/client/config/GuiSlider;)V");
        }
    }
}
