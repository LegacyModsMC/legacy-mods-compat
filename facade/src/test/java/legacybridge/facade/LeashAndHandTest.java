package legacybridge.facade;

import legacybridge.facade.backend.Backend;
import legacybridge.facade.world.BridgedPlayer;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.EntityLiving;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.init.Items;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.EnumHand;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 1.12.2's rules for the hand after a right-click in the air, and for leads before a mob's own right-click. */
class LeashAndHandTest {
    private Entity holder;
    private boolean dropped;
    private BridgedPlayer player;

    @BeforeEach void setUp() {
        Backend.Holder.install(new Backend() {
            @Override public boolean isPhysicalClient() { return false; }
            @Override public boolean isServerThread() { return true; }
            @Override public java.nio.file.Path configDir() { return java.nio.file.Path.of("."); }
            @Override public void leash(Entity mob, Entity h, boolean drop) { holder = h; dropped = drop; }
            @Override public boolean leashed(Entity mob) { return holder != null; }
            @Override public Entity leashHolder(Entity mob) { return holder; }
        });
        player = new BridgedPlayer(null, "p", java.util.UUID.randomUUID());
    }
    @AfterEach void reset() { Backend.Holder.reset(); }

    private static final EnumHand HAND = EnumHand.MAIN_HAND;
    private ItemStack hold(ItemStack s) { player.func_184611_a(HAND, s); return s; }

    @Test void whatTheItemPutInTheHandStays() {
        for (boolean creative : new boolean[] {false, true}) {
            player.field_71075_bZ.field_75098_d = creative;
            var full = hold(new ItemStack(Items.field_151055_y));
            var empty = hold(new ItemStack(Items.field_151133_ar)); // the item swapped the hand itself, then returned its old stack
            player.legacyBridgeUsed(HAND, full, 1, 0, full, false);
            assertSame(empty, player.func_184586_b(HAND));
        }
    }

    @Test void theResultGoesInTheHand() {
        Item plain = Items.field_151055_y;
        var held = hold(new ItemStack(plain, 3));
        held.func_190918_g(1);
        player.legacyBridgeUsed(HAND, held, 3, 0, held, false);
        assertEquals(2, player.func_184586_b(HAND).func_190916_E());
        var other = new ItemStack(plain, 5);
        player.legacyBridgeUsed(HAND, held, 2, 0, other, false);
        assertSame(other, player.func_184586_b(HAND));
        other.func_190918_g(5);
        player.legacyBridgeUsed(HAND, other, 5, 0, other, false);
        assertSame(ItemStack.field_190927_a, player.func_184586_b(HAND));
    }

    @Test void creativeGetsTheCountBack() {
        player.field_71075_bZ.field_75098_d = true;
        var held = hold(new ItemStack(Items.field_151055_y, 1));
        held.func_190918_g(1);
        player.legacyBridgeUsed(HAND, held, 1, 0, held, false);
        assertEquals(1, player.func_184586_b(HAND).func_190916_E());
        player.legacyBridgeUsed(HAND, held, 1, 0, ItemStack.field_190927_a, false);
        assertTrue(player.func_184586_b(HAND).func_190926_b());
    }

    private static final class Mob extends EntityLiving {
        int clicks;
        @Override protected boolean func_184645_a(EntityPlayer p, EnumHand h) { clicks++; return true; }
    }

    @Test void leadsComeBeforeTheMobsOwnClick() {
        var mob = new Mob();
        hold(new ItemStack(Items.field_151058_ca, 2));
        assertTrue(mob.func_184230_a(player, HAND));
        assertSame(player, holder);
        assertEquals(1, player.func_184586_b(HAND).func_190916_E());
        assertTrue(mob.func_184230_a(player, HAND)); // the holder's next click takes it off
        assertNull(holder);
        assertTrue(dropped);
        assertEquals(0, mob.clicks);
        hold(ItemStack.field_190927_a);
        assertTrue(mob.func_184230_a(player, HAND));
        assertEquals(1, mob.clicks);
    }
}
