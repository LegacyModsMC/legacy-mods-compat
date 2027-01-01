package legacybridge.v1122.net.minecraftforge.fluids.capability;

public interface IFluidHandlerItem extends IFluidHandler {
    default legacybridge.v1122.net.minecraft.item.ItemStack getContainer() {
        legacybridge.facade.Stub.hit("IFluidHandlerItem.getContainer()Lnet/minecraft/item/ItemStack;");
        return null;
    }
}
