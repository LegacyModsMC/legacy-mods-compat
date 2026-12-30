package legacybridge.facade;

import legacybridge.v1122.net.minecraft.enchantment.Enchantment;
import legacybridge.v1122.net.minecraft.enchantment.EnumEnchantmentType;
import legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** A mod's own enchantment: into Forge's registry, a number of its own, and the game's rules about which go together. */
class ModEnchantmentTest {
    private static final class Shy extends Enchantment {
        Shy() { super(Rarity.RARE, EnumEnchantmentType.ARMOR, new EntityEquipmentSlot[] {EntityEquipmentSlot.FEET}); }
        @Override protected boolean func_77326_a(Enchantment other) { return super.func_77326_a(other) && other != Enchantment.func_180305_b("protection"); }
    }

    @Test
    void joinsTheGames() {
        var registry = GameRegistry.findRegistry(Enchantment.class);
        var protection = Enchantment.func_180305_b("protection");
        assertSame(protection, registry.getValue(new ResourceLocation("minecraft:protection")), "vanilla's are listed");
        var shy = new Shy();
        shy.setRegistryName(new ResourceLocation("testmod:shy"));
        registry.register(shy);
        int id = Enchantment.func_185258_b(shy);
        assertTrue(id > 71, "past 1.12.2's own numbers: " + id);
        assertSame(shy, Enchantment.func_185262_c(id));
        assertSame(shy, Enchantment.func_180305_b("testmod:shy"));
        assertFalse(protection.func_191560_c(shy), "either side can refuse");
        assertTrue(shy.func_191560_c(Enchantment.func_180305_b("unbreaking")));
    }
}
