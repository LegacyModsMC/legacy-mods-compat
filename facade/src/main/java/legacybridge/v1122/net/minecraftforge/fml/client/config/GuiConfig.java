package legacybridge.v1122.net.minecraftforge.fml.client.config;

import java.util.List;
import legacybridge.facade.Stub;
import legacybridge.v1122.net.minecraft.client.gui.GuiScreen;

public class GuiConfig extends GuiScreen {
    public List configElements;
    public GuiConfig(GuiScreen p0, List p1, String p2, boolean p3, boolean p4, String p5) {
        Stub.hit("GuiConfig.<init>(Lnet/minecraft/client/gui/GuiScreen;Ljava/util/List;Ljava/lang/String;ZZLjava/lang/String;)V");
    }
    protected GuiConfig() {}
    public GuiConfig(GuiScreen p0, List p1, String p2, String p3, boolean p4, boolean p5, String p6) {
        Stub.hit("GuiConfig.<init>(Lnet/minecraft/client/gui/GuiScreen;Ljava/util/List;Ljava/lang/String;Ljava/lang/String;ZZLjava/lang/String;)V");
    }
    public String modID;
    public String title;
    public boolean allRequireWorldRestart;
    public boolean allRequireMcRestart;
    public GuiConfig(GuiScreen p0, List p1, String p2, boolean p3, boolean p4, String p5, String p6) {
        Stub.hit("GuiConfig.<init>(Lnet/minecraft/client/gui/GuiScreen;Ljava/util/List;Ljava/lang/String;ZZLjava/lang/String;Ljava/lang/String;)V");
    }
}
