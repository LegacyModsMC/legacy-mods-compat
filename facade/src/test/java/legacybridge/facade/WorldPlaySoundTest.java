package legacybridge.facade;

import legacybridge.facade.backend.Backend;
import legacybridge.facade.world.BridgedWorld;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraft.util.SoundCategory;
import legacybridge.v1122.net.minecraft.util.SoundEvent;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.*;

class WorldPlaySoundTest {
    @Test
    void volumeAndPitchReachTheBackend() {
        var seen = new java.util.ArrayList<String>();
        Backend.WorldAccess access = (Backend.WorldAccess) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Backend.WorldAccess.class}, (p, m, a) -> {
            if (m.getName().equals("playSound")) seen.add(a[4] + " " + a[5] + " " + a[6] + " " + a[7]);
            return m.getReturnType() == boolean.class ? (Object) false : m.getReturnType().isPrimitive() ? (Object) 0 : null;
        });
        var w = new BridgedWorld(access);
        var ev = new SoundEvent(new ResourceLocation("minecraft", "block.lever.click"));
        w.func_184148_a(null, 1, 2, 3, ev, SoundCategory.BLOCKS, 0.5F, 1.5F);
        w.func_184133_a(null, new BlockPos(1, 2, 3), ev, SoundCategory.BLOCKS, 0.25F, 2F);
        w.field_72995_K = true;
        w.func_184134_a(1, 2, 3, ev, SoundCategory.NEUTRAL, 0.75F, 0.5F, false);
        assertEquals(java.util.List.of("minecraft:block.lever.click BLOCKS 0.5 1.5", "minecraft:block.lever.click BLOCKS 0.25 2.0", "minecraft:block.lever.click NEUTRAL 0.75 0.5"), seen);
    }
}
