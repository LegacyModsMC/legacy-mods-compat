package legacybridge.v1122.net.minecraft.entity;

import legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttribute;
import legacybridge.v1122.net.minecraft.entity.ai.attributes.RangedAttribute;

public class SharedMonsterAttributes {
    public static final IAttribute field_111264_e = new RangedAttribute(null, "generic.attackDamage", 2.0D, 0.0D, 2048.0D); // vanilla 1.12.2
    public static final IAttribute field_188790_f = new RangedAttribute(null, "generic.attackSpeed", 4.0D, 0.0D, 1024.0D).func_111112_a(true); // vanilla 1.12.2
    public SharedMonsterAttributes() {}
    public static final IAttribute field_111267_a = new RangedAttribute(null, "generic.maxHealth", 20.0D, 0.0D, 1024.0D).func_111117_a("Max Health").func_111112_a(true); // vanilla 1.12.2
    public static final IAttribute field_111266_c = new RangedAttribute(null, "generic.knockbackResistance", 0.0D, 0.0D, 1.0D).func_111117_a("Knockback Resistance"); // vanilla 1.12.2
    public static final IAttribute field_111263_d = new RangedAttribute(null, "generic.movementSpeed", 0.699999988079071D, 0.0D, 1024.0D).func_111117_a("Movement Speed").func_111112_a(true); // vanilla 1.12.2
    public static final IAttribute field_111265_b = new RangedAttribute(null, "generic.followRange", 32.0D, 0.0D, 2048.0D).func_111117_a("Follow Range"); // vanilla 1.12.2
    public static IAttribute field_189429_h = new RangedAttribute(null, "generic.armorToughness", 0.0D, 0.0D, 20.0D).func_111112_a(true); // ARMOR_TOUGHNESS
    public static IAttribute field_188791_g = new RangedAttribute(null, "generic.armor", 0.0D, 0.0D, 30.0D).func_111112_a(true); // ARMOR, vanilla 1.12.2
}
