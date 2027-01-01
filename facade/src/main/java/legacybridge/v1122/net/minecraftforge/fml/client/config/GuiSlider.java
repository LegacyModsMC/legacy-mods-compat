package legacybridge.v1122.net.minecraftforge.fml.client.config;

public class GuiSlider extends GuiButtonExt {
    public double sliderValue;
    public GuiSlider(int p0, int p1, int p2, int p3, int p4, String p5, String p6, double p7, double p8, double p9, boolean p10, boolean p11, GuiSlider.ISlider p12) {
        legacybridge.facade.Stub.hit("GuiSlider.<init>(IIIIILjava/lang/String;Ljava/lang/String;DDDZZLnet/minecraftforge/fml/client/config/GuiSlider$ISlider;)V");
    }
    public double getValue() {
        legacybridge.facade.Stub.hit("GuiSlider.getValue()D");
        return 0D;
    }
    protected GuiSlider() {}

    public interface ISlider {
    }
}
