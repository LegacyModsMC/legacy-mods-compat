package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import legacybridge.facade.backend.Backend;
import legacybridge.facade.world.BridgedWorld;
import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.WorldProvider;
import org.junit.jupiter.api.Test;

class SpawnPointTest {
    @Test void theProviderIsAskedForTheSpawnPointAsForgeDid() {
        var access = (Backend.WorldAccess) java.lang.reflect.Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Backend.WorldAccess.class}, (o, m, a) ->
                m.getName().equals("worldSpawn") ? new int[] {1, 2, 3} : m.getReturnType() == boolean.class ? (Object) false : m.getReturnType().isPrimitive() ? (Object) 0 : null);
        var world = new BridgedWorld(access);
        assertEquals(new BlockPos(1, 2, 3), world.func_175694_M()); // no provider of its own: the game's spawn
        var own = new WorldProvider() {
            @Override public BlockPos getSpawnPoint() { return new BlockPos(7, 80, 9); }
        };
        world.field_73011_w = own;
        assertEquals(new BlockPos(7, 80, 9), world.func_175694_M());
    }

    /** A mod moving an arrival up "while colliding" (Mystcraft) must find air free, or it never stops. */
    @Test void airAndLiquidsHaveNoCollisionBox() {
        for (var material : new Material[] {Material.field_151579_a, Material.field_151586_h})
            assertNull(new Block(material) {}.func_180646_a(null, null, BlockPos.field_177992_a));
        assertNotNull(new Block(Material.field_151576_e) {}.func_180646_a(null, null, BlockPos.field_177992_a));
    }
}
