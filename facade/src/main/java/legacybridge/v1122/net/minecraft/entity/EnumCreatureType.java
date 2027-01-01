package legacybridge.v1122.net.minecraft.entity;

import legacybridge.v1122.net.minecraft.block.material.Material;

public enum EnumCreatureType {
    MONSTER(legacybridge.v1122.net.minecraft.entity.monster.IMob.class, 70, Material.field_151579_a, false, false),
    CREATURE(legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal.class, 10, Material.field_151579_a, true, true),
    AMBIENT(legacybridge.v1122.net.minecraft.entity.passive.EntityAmbientCreature.class, 15, Material.field_151579_a, true, false),
    WATER_CREATURE(legacybridge.v1122.net.minecraft.entity.passive.EntityWaterMob.class, 5, Material.field_151586_h, true, false);

    private final Class type;
    private final int most;
    private final Material in;
    private final boolean peaceful, animal;
    EnumCreatureType(Class type, int most, Material in, boolean peaceful, boolean animal) { this.type = type; this.most = most; this.in = in; this.peaceful = peaceful; this.animal = animal; }
    /** getCreatureClass */
    public Class func_75598_a() { return type; }
    /** getMaxNumberOfCreature */
    public int func_75601_b() { return most; }
    /** getPeacefulCreature */
    public boolean func_75599_d() { return peaceful; }
    /** getAnimal */
    public boolean func_82705_e() { return animal; }
}
