package legacybridge.facade;

import legacybridge.facade.backend.Backend;
import legacybridge.facade.world.BridgedWorld;
import legacybridge.v1122.net.minecraft.enchantment.Enchantment;
import legacybridge.v1122.net.minecraft.enchantment.EnchantmentData;
import legacybridge.v1122.net.minecraft.enchantment.EnchantmentHelper;
import legacybridge.v1122.net.minecraft.enchantment.EnumEnchantmentType;
import legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.init.Items;
import legacybridge.v1122.net.minecraft.init.PotionTypes;
import legacybridge.v1122.net.minecraft.inventory.Container;
import legacybridge.v1122.net.minecraft.inventory.InventoryBasic;
import legacybridge.v1122.net.minecraft.item.EnumDyeColor;
import legacybridge.v1122.net.minecraft.item.ItemEnchantedBook;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.nbt.NBTUtil;
import legacybridge.v1122.net.minecraft.potion.PotionUtils;
import legacybridge.v1122.net.minecraft.tileentity.TileEntity;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.Mirror;
import legacybridge.v1122.net.minecraft.util.Rotation;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.util.math.Vec3d;
import legacybridge.v1122.net.minecraftforge.common.MinecraftForge;
import legacybridge.v1122.net.minecraftforge.event.ForgeEventFactory;
import legacybridge.v1122.net.minecraftforge.event.world.BlockEvent;
import legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import legacybridge.v1122.net.minecraftforge.fluids.FluidTank;
import legacybridge.v1122.net.minecraftforge.fluids.FluidUtil;
import legacybridge.v1122.net.minecraftforge.fluids.capability.templates.FluidHandlerItemStackSimple;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import legacybridge.v1122.net.minecraftforge.oredict.DyeUtils;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Server methods mods call that used to answer null, 0 or false. */
class ServerApiTest {
    private final List<String> calls = new ArrayList<>();

    /** A world of wool (metadata 14, red; stone at x = 9) that notes what is asked of the modern game. */
    private BridgedWorld world() {
        var access = (Backend.WorldAccess) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Backend.WorldAccess.class}, (p, m, a) -> switch (m.getName()) {
            case "block" -> (int) a[0] == 9 ? Blocks.field_150348_b : Blocks.field_150325_L;
            case "meta" -> (int) a[0] == 9 ? 0 : 14;
            case "worldHeight" -> 256;
            case "blockState" -> java.lang.reflect.InvocationHandler.invokeDefault(p, m, a);
            case "spawnExperience" -> { calls.add("xp " + a[3]); yield null; }
            case "spawnItem" -> { calls.add("item " + a[3]); yield null; }
            case "setBlock" -> { calls.add("set " + a[4]); yield true; }
            case "setWeather" -> { calls.add(a[0] + "=" + a[1]); yield null; }
            default -> m.getReturnType() == boolean.class ? (Object) false : m.getReturnType() == long.class ? (Object) 0L : m.getReturnType() == float.class ? (Object) 0F
                    : m.getReturnType().isPrimitive() ? (Object) 0 : null;
        });
        return new BridgedWorld(access);
    }

    @Test
    void experienceSplitsIntoOrbsAndIsUsedUp() {
        assertEquals(2477, EntityXPOrb.func_70527_a(5000));
        assertEquals(1, EntityXPOrb.func_70527_a(1), "0 made mods loop for ever");
        Blocks.field_150348_b.func_180637_b(world(), new BlockPos(0, 64, 0), 12);
        assertEquals(List.of("xp 7", "xp 3", "xp 1", "xp 1"), calls);
    }

    private static final class Ticker extends legacybridge.v1122.net.minecraft.tileentity.TileEntity implements legacybridge.v1122.net.minecraft.util.ITickable {
        int ticks;
        Runnable then = () -> {};
        @Override public void func_73660_a() { ticks++; then.run(); }
    }

    @Test
    @SuppressWarnings("unchecked")
    void aMachineTakenOutDuringTheTickDoesNotTick() {
        var w = world();
        Ticker a = new Ticker(), b = new Ticker(), c = new Ticker(), late = new Ticker();
        w.field_175730_i.addAll(List.of(a, b, c));
        w.tick();
        assertEquals(List.of(1, 1, 1), List.of(a.ticks, b.ticks, c.ticks));
        a.then = () -> { w.field_175730_i.remove(b); w.field_175730_i.add(late); a.then = () -> {}; };
        w.tick();
        assertEquals(List.of(2, 1, 2, 0), List.of(a.ticks, b.ticks, c.ticks, late.ticks));
        w.tick();
        assertEquals(List.of(3, 1, 3, 1), List.of(a.ticks, b.ticks, c.ticks, late.ticks));
    }

    @Test
    void tileEntityReadsItsBlocksMetadata() {
        TileEntity te = new TileEntity() {};
        assertEquals(0, te.func_145832_p(), "no world yet");
        te.func_145834_a(world());
        te.func_174878_a(new BlockPos(1, 2, 3));
        assertEquals(14, te.func_145832_p());
        assertEquals(0, te.func_145835_a(1.5, 2.5, 3.5), "distance to the block's centre");
    }

    @Test
    void paintingTakesOnlyAnotherColour() {
        var w = world();
        var at = new BlockPos(0, 64, 0);
        assertFalse(Blocks.field_150325_L.recolorBlock(w, at, EnumFacing.UP, EnumDyeColor.RED), "red already");
        assertTrue(Blocks.field_150325_L.recolorBlock(w, at, EnumFacing.UP, EnumDyeColor.BLUE));
        assertEquals(List.of("set 11"), calls);
        assertFalse(Blocks.field_150348_b.recolorBlock(w, new BlockPos(9, 64, 0), EnumFacing.UP, EnumDyeColor.BLUE), "stone has no colour");
    }

    @Test
    void weatherSetThroughWorldInfoReachesTheGame() {
        var info = world().func_72912_H();
        info.func_76084_b(true);
        info.func_76080_g(200);
        assertEquals(List.of("raining=1", "rainTime=200"), calls);
    }

    public static class Handler {
        @SubscribeEvent public void drops(BlockEvent.HarvestDropsEvent e) { e.getDrops().clear(); e.getDrops().add(new ItemStack(Items.field_151045_i)); }
        @SubscribeEvent public void notify(BlockEvent.NeighborNotifyEvent e) { e.setCanceled(true); }
    }

    @Test
    void blockEventsReachHandlersAndComeBack() {
        var w = world();
        var at = new BlockPos(0, 64, 0);
        var stone = Blocks.field_150348_b.func_176223_P();
        assertFalse(ForgeEventFactory.onNeighborNotify(w, at, stone, EnumSet.allOf(EnumFacing.class), false).isCanceled(), "null here stopped machines for good");
        var h = new Handler();
        MinecraftForge.EVENT_BUS.register(h);
        try {
            assertTrue(ForgeEventFactory.onNeighborNotify(w, at, stone, EnumSet.allOf(EnumFacing.class), false).isCanceled());
            Blocks.field_150348_b.func_180653_a(w, at, stone, 1F, 0);
        } finally { MinecraftForge.EVENT_BUS.unregister(h); }
        assertEquals(1, calls.size(), calls.toString());
        assertTrue(calls.get(0).contains("diamond"), "the handler's drop, not cobblestone: " + calls);
    }

    @Test
    void comparatorReadsHowFullAnInventoryIs() {
        var inv = new InventoryBasic("", false, 2);
        assertEquals(0, Container.func_94526_b(inv));
        inv.func_70299_a(0, new ItemStack(Items.field_151045_i, 1));
        assertEquals(1, Container.func_94526_b(inv));
        inv.func_70299_a(0, new ItemStack(Items.field_151045_i, 64));
        assertEquals(8, Container.func_94526_b(inv));
        inv.func_70299_a(1, new ItemStack(Items.field_151045_i, 64));
        assertEquals(15, Container.func_94526_b(inv));
        int[] told = {0};
        inv.func_110134_a(new legacybridge.v1122.net.minecraft.inventory.IInventoryChangedListener() { @Override public void func_76316_a(legacybridge.v1122.net.minecraft.inventory.IInventory i) { told[0]++; } });
        inv.func_70298_a(0, 1);
        assertEquals(1, told[0], "listeners hear a change");
    }

    @Test
    void enchantmentRulesAndBooks() throws Exception {
        for (var f : legacybridge.v1122.net.minecraft.init.Enchantments.class.getFields()) assertNotNull(f.get(null), f.getName());
        Enchantment sharp = Enchantment.func_180305_b("sharpness"), smite = Enchantment.func_180305_b("smite"), mending = Enchantment.func_180305_b("mending"), silk = Enchantment.func_180305_b("silk_touch");
        assertEquals(Enchantment.Rarity.COMMON, sharp.func_77324_c());
        assertEquals(45, sharp.func_77321_a(5));
        assertEquals(65, sharp.func_77317_b(5));
        assertEquals(61, silk.func_77317_b(1), "1 + 10 x level + 50");
        assertFalse(sharp.func_191560_c(smite));
        assertTrue(sharp.func_191560_c(mending));
        assertFalse(silk.func_191560_c(Enchantment.func_180305_b("fortune")));
        assertTrue(mending.func_185261_e());
        assertTrue(EnumEnchantmentType.WEAPON.func_77557_a(Items.field_151048_u));
        assertTrue(sharp.canApplyAtEnchantingTable(new ItemStack(Items.field_151048_u)));
        assertFalse(sharp.canApplyAtEnchantingTable(new ItemStack(Items.field_151046_w)));
        var stored = ItemEnchantedBook.func_92110_g(ItemEnchantedBook.func_92111_a(new EnchantmentData(sharp, 4)));
        assertEquals(1, stored.func_74745_c());
        assertEquals(16, stored.func_150305_b(0).func_74765_d("id"));
        assertEquals(4, stored.func_150305_b(0).func_74765_d("lvl"));
        assertEquals(1, EnchantmentHelper.func_77504_a(new java.util.Random(), new ItemStack(Items.field_151048_u), 5, false).func_190916_E());
    }

    @Test
    void fluidContainersEmptyOnlyWhole() {
        var stack = new ItemStack(Items.field_151133_ar);
        var h = new FluidHandlerItemStackSimple(stack, 1000);
        assertNull(h.drain(1000, true));
        assertEquals(0, h.fill(new FluidStack(FluidRegistry.WATER, 500), true));
        assertEquals(1000, h.fill(new FluidStack(FluidRegistry.WATER, 3000), true));
        assertEquals(1000, new FluidHandlerItemStackSimple(stack, 1000).getFluid().amount, "kept on the item");
        assertNull(h.drain(500, true));
        assertEquals(1000, h.drain(1000, true).amount);
        assertNull(h.getFluid());
        assertFalse(FluidUtil.tryEmptyContainer(new ItemStack(Items.field_151045_i), new FluidTank(1000), 1000, null, true).isSuccess(), "a diamond holds nothing; null crashed the caller");
    }

    @Test
    void smallHelpers() {
        assertEquals(Rotation.NONE, Rotation.CLOCKWISE_90.func_185830_a(Rotation.COUNTERCLOCKWISE_90));
        assertEquals(EnumFacing.EAST, Rotation.CLOCKWISE_90.func_185831_a(EnumFacing.NORTH));
        assertEquals(EnumFacing.UP, Rotation.CLOCKWISE_90.func_185831_a(EnumFacing.UP));
        assertEquals(EnumFacing.SOUTH, Mirror.LEFT_RIGHT.func_185803_b(EnumFacing.NORTH));
        assertEquals(EnumFacing.EAST, Mirror.LEFT_RIGHT.func_185803_b(EnumFacing.EAST));
        var id = new java.util.UUID(3, 4);
        assertEquals(id, NBTUtil.func_186860_b(NBTUtil.func_186862_a(id)));
        assertEquals(EnumDyeColor.WHITE, DyeUtils.colorFromStack(new ItemStack(Items.field_151100_aR, 1, 15)).get());
        assertFalse(DyeUtils.isDye(new ItemStack(Items.field_151045_i)));
        assertSame(PotionTypes.field_185229_a, PotionUtils.func_185191_c(new ItemStack(Items.field_151068_bn)));
        assertSame(PotionTypes.field_185230_b, PotionUtils.func_185191_c(PotionUtils.func_185188_a(new ItemStack(Items.field_151068_bn), PotionTypes.field_185230_b)));
        assertEquals(0.5, new Vec3d(0, 0, 0).func_72429_b(new Vec3d(2, 1, 0), 1).field_72448_b, 1e-9);
        assertNull(new Vec3d(0, 0, 0).func_72429_b(new Vec3d(2, 1, 0), 3));
        assertEquals(1, new AxisAlignedBB(0, 0, 0, 1, 1, 1).func_72320_b(), 1e-9);
    }
}
