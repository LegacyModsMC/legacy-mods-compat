package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;

import legacybridge.facade.world.BridgedPlayer;
import org.junit.jupiter.api.Test;

class CrouchEyeTest {
    @Test void onlyACastFromTheOldSneakingEyesMovesDown() {
        assertEquals(0.35, BridgedPlayer.eyeDrop(5, 65.62, 7, 5, 64, 7, true, 1.27F), 1e-6);
        assertEquals(0, BridgedPlayer.eyeDrop(5, 65.62, 7, 5, 64, 7, false, 1.62F)); // standing
        assertEquals(0, BridgedPlayer.eyeDrop(5, 65.27, 7, 5, 64, 7, true, 1.27F)); // already today's eyes
        assertEquals(0, BridgedPlayer.eyeDrop(9, 65.62, 7, 5, 64, 7, true, 1.27F)); // somebody else's cast
    }
}
