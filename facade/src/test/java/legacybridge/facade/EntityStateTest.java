package legacybridge.facade;

import legacybridge.v1122.net.minecraft.client.gui.FontRenderer;
import legacybridge.v1122.net.minecraft.client.gui.toasts.GuiToast;
import legacybridge.v1122.net.minecraft.client.gui.toasts.IToast;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityStateTest {
    static class Mob extends EntityLivingBase {}

    @Test
    void hurtAndDeathStatesShowOnTheClientCopy() {
        var mob = new Mob();
        mob.func_70103_a((byte) 99);
        assertEquals(0, mob.field_70737_aN, "an unknown state does nothing");
        mob.func_70103_a((byte) 2);
        assertEquals(10, mob.field_70737_aN);
        mob.func_70103_a((byte) 3);
        assertEquals(0.0F, mob.func_110143_aJ());
    }

    /** ProjectE's manual starts each wrapped line with this; it printed "null". */
    @Test
    void formatFromStringKeepsTheCodesInForce() {
        assertEquals("", FontRenderer.func_78282_e("plain"));
        assertEquals("\u00a74\u00a7l", FontRenderer.func_78282_e("\u00a7ored \u00a74dark\u00a7l bold\u00a7"));
    }

    @Test
    void toastsShowOneAfterAnotherAndAFailingOneIsDropped() {
        var gui = GuiToast.LEGACY_BRIDGE;
        var seen = new java.util.ArrayList<String>();
        gui.func_192988_a(new IToast() {
            @Override public Visibility func_193653_a(GuiToast g, long t) { seen.add("a" + t); return t >= 50 ? Visibility.HIDE : Visibility.SHOW; }
        });
        gui.func_192988_a(new IToast() {
            @Override public Visibility func_193653_a(GuiToast g, long t) { seen.add("b" + t); throw new IllegalStateException(); }
        });
        gui.legacyBridgeDraw(320, 1000);
        gui.legacyBridgeDraw(320, 1050);
        assertThrows(IllegalStateException.class, () -> gui.legacyBridgeDraw(320, 1060));
        gui.legacyBridgeDraw(320, 1070);
        assertEquals(java.util.List.of("a0", "a50", "b0"), seen);
    }
}
