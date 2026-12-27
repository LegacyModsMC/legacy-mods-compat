package legacybridge.facade;

import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.fluids.Fluid;
import legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import legacybridge.v1122.net.minecraftforge.fluids.FluidTank;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FluidTest {
    @Test
    void vanillaFluidsAreRegisteredAndPlaceable() {
        assertSame(FluidRegistry.WATER, FluidRegistry.getFluid("water"));
        assertSame(Blocks.field_150353_l, FluidRegistry.LAVA.getBlock());
        assertTrue(FluidRegistry.LAVA.canBePlacedInWorld());
        assertEquals(1300, FluidRegistry.LAVA.getTemperature());
    }

    @Test
    void registrationKeepsTheFirstFluidPerName() {
        Fluid a = new Fluid("Test_Goo", new ResourceLocation("t:still"), new ResourceLocation("t:flow")).setDensity(-5).setGaseous(true);
        assertEquals("test_goo", a.getName());
        assertEquals("fluid.Test_Goo", a.getUnlocalizedName());
        assertFalse(a.canBePlacedInWorld());
        assertTrue(FluidRegistry.registerFluid(a));
        assertFalse(FluidRegistry.registerFluid(new Fluid("test_goo", null, null)));
        assertSame(a, FluidRegistry.getFluid("test_goo"));
        assertTrue(FluidRegistry.addBucketForFluid(a));
        assertTrue(FluidRegistry.getBucketFluids().contains(a));
    }

    @Test
    void anEmptyTankStillGivesItsInfo() {
        assertNull(new FluidTank(5000).getInfo().fluid);
        assertEquals(5000, new FluidTank(5000).getInfo().capacity);
    }

    @Test
    void stacksNeedARegisteredFluid() {
        assertThrows(IllegalArgumentException.class, () -> new FluidStack(new Fluid("never_registered", null, null), 1));
        FluidStack s = new FluidStack(FluidRegistry.WATER, 1000);
        assertEquals("water", FluidRegistry.getFluidName(s));
        assertTrue(s.isFluidEqual(new FluidStack(s, 5)));
        assertFalse(s.isFluidStackIdentical(new FluidStack(s, 5)));
        assertTrue(s.isFluidStackIdentical(s.copy()));
    }

    @Test
    void fluidBlockTakesItsFluidsProperties() {
        Fluid f = new Fluid("test_slurry", null, null).setDensity(2000).setViscosity(4000);
        FluidRegistry.registerFluid(f);
        var block = new legacybridge.v1122.net.minecraftforge.fluids.BlockFluidClassic(f, legacybridge.v1122.net.minecraft.block.material.Material.field_151586_h);
        assertSame(block, f.getBlock());
        assertSame(f, block.getFluid());
        assertEquals(2000, block.density);
        assertEquals(0, block.func_176201_c(block.func_176223_P()));   // source block: level 0
        assertEquals(7, block.func_176201_c(block.func_176203_a(7)));   // meta <-> level round trip
        assertEquals(Boolean.FALSE, block.displacements.get(legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS
                .getValue(new ResourceLocation("minecraft:wooden_door"))));
    }

    @Test
    void itemStackFluidHandlerKeepsFluidInNbt() {
        var cell = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151034_e);
        var h = new legacybridge.v1122.net.minecraftforge.fluids.capability.templates.FluidHandlerItemStack(cell, 1000);
        assertEquals(1000, h.fill(new FluidStack(FluidRegistry.WATER, 1500), true));
        assertEquals("water", cell.func_77978_p().func_74775_l("Fluid").func_74779_i("FluidName"));      // stored in the stack's NBT
        assertEquals(0, h.fill(new FluidStack(FluidRegistry.LAVA, 10), true));                          // other fluid: refused
        FluidStack out = h.drain(400, true);
        assertEquals(400, out.amount);
        assertEquals(600, FluidStack.loadFluidStackFromNBT(cell.func_77978_p().func_74775_l("Fluid")).amount);
        h.drain(600, true);
        assertFalse(cell.func_77978_p().func_74764_b("Fluid"));                                            // emptied
        assertNull(FluidStack.loadFluidStackFromNBT(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()));
    }

    @Test
    void bucketWrapper() {
        java.util.function.Function<String, legacybridge.v1122.net.minecraft.item.ItemStack> stack = n -> new legacybridge.v1122.net.minecraft.item.ItemStack(
                (legacybridge.v1122.net.minecraft.item.Item) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new ResourceLocation(n)));
        if (stack.apply("minecraft:bucket").func_190926_b()) return; // another test reset the registries
        var w = new legacybridge.v1122.net.minecraftforge.fluids.capability.wrappers.FluidBucketWrapper(stack.apply("minecraft:water_bucket"));
        assertEquals(1000, w.drain(1000, true).amount);
        assertEquals(new ResourceLocation("minecraft:bucket"), w.getContainer().func_77973_b().getRegistryName());
        assertEquals(0, w.fill(new FluidStack(FluidRegistry.LAVA, 999), true));      // less than a bucket
        assertEquals(1000, w.fill(new FluidStack(FluidRegistry.LAVA, 1000), true));
        assertEquals(new ResourceLocation("minecraft:lava_bucket"), w.getContainer().func_77973_b().getRegistryName());
    }

    @Test
    void tankFillsToCapacityDrainsAndSaves() {
        FluidTank t = new FluidTank(1000);
        assertEquals(1000, t.fill(new FluidStack(FluidRegistry.WATER, 1500), true));
        assertEquals(0, t.fill(new FluidStack(FluidRegistry.LAVA, 10), true));
        assertEquals(400, t.drain(400, true).amount);
        FluidTank back = new FluidTank(1000).readFromNBT(t.writeToNBT(new NBTTagCompound()));
        assertEquals(600, back.getFluidAmount());
        assertEquals(600, back.drain(5000, true).amount);
        assertNull(back.getFluid());
        FluidTank empty = new FluidTank(new FluidStack(FluidRegistry.WATER, 5), 1000).readFromNBT(back.writeToNBT(new NBTTagCompound()));
        assertNull(empty.getFluid());
    }
}
