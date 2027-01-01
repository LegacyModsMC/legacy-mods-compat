package legacybridge.v1122.net.minecraftforge.fml.common;

public interface IFuelHandler {
    default int getBurnTime(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        legacybridge.facade.Stub.hit("IFuelHandler.getBurnTime(Lnet/minecraft/item/ItemStack;)I");
        return 0;
    }
}
