package legacybridge.facade;

import legacybridge.v1122.net.minecraft.util.DamageSource;
import legacybridge.v1122.net.minecraft.util.EntityDamageSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 1.12.2's sources for thrown things, indirect magic and thorns: a null one crashed the projectile that hit (Chickens' eggs). */
class DamageSourceTest {
    @Test
    void thrownIndirectMagicAndThorns() {
        var thrown = DamageSource.func_76356_a(null, null);
        assertEquals("thrown", thrown.func_76355_l());
        assertTrue(thrown.func_76352_a()); // projectile
        assertFalse(thrown.func_76363_c());

        var magic = DamageSource.func_76354_b(null, null);
        assertEquals("indirectMagic", magic.func_76355_l());
        assertTrue(magic.func_76363_c() && magic.func_82725_o()); // bypasses armour, magic

        var thorns = DamageSource.func_92087_a(null);
        assertEquals("thorns", thorns.func_76355_l());
        assertTrue(thorns.func_82725_o() && ((EntityDamageSource) thorns).func_180139_w());
    }
}
