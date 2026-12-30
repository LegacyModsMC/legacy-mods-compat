package legacybridge.facade;

import legacybridge.facade.backend.Backend;
import legacybridge.v1122.net.minecraft.world.GameRules;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GameRulesTest {
    @Test void readsTheWorldsRulesAs1122Did() {
        var values = Map.of("mobGriefing", "true", "doTileDrops", "false", "randomTickSpeed", "3");
        var access = (Backend.WorldAccess) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{Backend.WorldAccess.class},
                (p, m, a) -> m.getName().equals("gameRule") ? values.get((String) a[0]) : null);
        var rules = new GameRules(access);
        assertTrue(rules.func_82766_b("mobGriefing"));
        assertFalse(rules.func_82766_b("doTileDrops"));
        assertFalse(rules.func_82766_b("noSuchRule"));
        assertEquals(3, rules.func_180263_c("randomTickSpeed"));
        assertEquals(0, rules.func_180263_c("noSuchRule"));
        assertEquals(0, rules.func_180263_c("mobGriefing"));
    }

    @Test void aModsRuleIsThereAtTheNextGetGameRules() {
        var worlds = new java.util.concurrent.ConcurrentHashMap<String, String>();
        new legacybridge.v1122.net.minecraft.world.GameRules().legacyBridgeAdded(worlds).func_180262_a("openblocks:spawn_graves", "true", legacybridge.v1122.net.minecraft.world.GameRules.ValueType.BOOLEAN_VALUE);
        var again = new legacybridge.v1122.net.minecraft.world.GameRules().legacyBridgeAdded(worlds);
        org.junit.jupiter.api.Assertions.assertTrue(again.func_82765_e("openblocks:spawn_graves") && again.func_82766_b("openblocks:spawn_graves"));
    }
}
