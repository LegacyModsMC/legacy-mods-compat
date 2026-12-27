package legacybridge.facade;

import legacybridge.v1122.net.minecraft.client.gui.GuiButton;
import legacybridge.v1122.net.minecraft.client.gui.GuiScreen;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GuiButtonClickTest {
    @Test
    void clickReachesActionPerformed() throws Exception {
        int[] hit = {-1};
        GuiButton b = new GuiButton(7, 10, 10, 50, 20, "x") { public void func_146113_a(legacybridge.v1122.net.minecraft.client.audio.SoundHandler s) {} };
        GuiScreen s = new GuiScreen() {
            { func_189646_b(b); }
            protected void func_146284_a(GuiButton g) { hit[0] = g.field_146127_k; }
            void click(int x, int y) throws Exception { func_73864_a(x, y, 0); }
            { try { click(5, 5); } catch (Exception e) { throw new RuntimeException(e); } assertEquals(-1, hit[0], "miss"); try { click(20, 20); } catch (Exception e) { throw new RuntimeException(e); } }
        };
        assertEquals(7, hit[0]);
    }
}
