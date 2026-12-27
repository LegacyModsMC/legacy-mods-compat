package legacybridge.facade;

import legacybridge.v1122.net.minecraft.entity.EntityList;
import legacybridge.v1122.net.minecraft.entity.monster.EntityIronGolem;
import legacybridge.v1122.net.minecraft.entity.monster.EntitySlime;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityListTest {
    @Test
    void vanillaEntitiesHaveTheir1122Keys() {
        assertEquals(new ResourceLocation("minecraft:villager_golem"), EntityList.func_191306_a(EntityIronGolem.class));
        assertEquals(new ResourceLocation("minecraft:slime"), EntityList.func_191306_a(EntitySlime.class));
        assertSame(EntitySlime.class, EntityList.func_192839_a("slime"));
        assertSame(EntityIronGolem.class, EntityList.func_192839_a("minecraft:villager_golem"));
        assertNull(EntityList.func_191306_a(String.class), "unknown class");
        assertNull(EntityList.func_192839_a("nosuchmod:thing"));
    }

    @Test
    void everyVanillaMobHasAStandInOfItsOwnClass() {
        for (Object id : EntityList.func_180124_b()) {
            if (!((ResourceLocation) id).func_110624_b().equals("minecraft")) continue;
            var e = EntityList.legacyBridgeStandIn(id.toString(), null);
            assertNotNull(e, id.toString());
            assertEquals(id, EntityList.func_191301_a(e));
            if (e instanceof legacybridge.v1122.net.minecraft.entity.monster.EntitySpider spider) assertFalse(spider.func_70617_f_(), "a mob bumping into it asks whether it climbs");
        }
        assertEquals("Cow", EntityList.func_75621_b(EntityList.legacyBridgeStandIn("cow", null)));
        assertEquals("VillagerGolem", EntityList.func_75621_b(EntityList.legacyBridgeStandIn("villager_golem", null)));
        assertNull(EntityList.legacyBridgeStandIn("fox", null));
        var creeper = (legacybridge.v1122.net.minecraft.entity.monster.EntityCreeper) EntityList.legacyBridgeStandIn("creeper", null);
        creeper.legacyBridgePowered = true;
        assertTrue(creeper.func_189511_e(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()).func_74767_n("powered"));
    }

    @Test
    void aMovedPlayersBoxGoesWithThem() {
        var p = new legacybridge.facade.world.BridgedPlayer(null, "p", new java.util.UUID(1, 2));
        p.moveTo(null, 100, 64, -20, 0F, 0F);
        assertEquals(64, p.func_174813_aQ().field_72338_b);
        assertTrue(p.func_174813_aQ().func_72318_a(new legacybridge.v1122.net.minecraft.util.math.Vec3d(100, 65, -20)));
    }
}
