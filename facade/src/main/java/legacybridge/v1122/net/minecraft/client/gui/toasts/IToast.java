package legacybridge.v1122.net.minecraft.client.gui.toasts;

public interface IToast {
    public static legacybridge.v1122.net.minecraft.util.ResourceLocation field_193654_a = null;
    public static Object field_193655_b = null;
    default IToast.Visibility func_193653_a(GuiToast p0, long p1) {
        legacybridge.facade.Stub.hit("IToast.func_193653_a(Lnet/minecraft/client/gui/toasts/GuiToast;J)Lnet/minecraft/client/gui/toasts/IToast$Visibility;");
        return null;
    }

    public enum Visibility {
        SHOW, HIDE;
    }
}
