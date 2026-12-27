package legacybridge.facade.world;

import legacybridge.v1122.net.minecraft.entity.EnumCreatureAttribute;

/** A mob 1.12.2 never had (a drowned, a fox, another mod's), as legacy code sees it: a monster, an animal or just a creature. */
public final class NewerMob {
    private NewerMob() {}

    public static legacybridge.v1122.net.minecraft.entity.EntityLiving of(boolean monster, boolean animal, EnumCreatureAttribute kind) {
        return monster ? new Monster(kind) : animal ? new Animal(kind) : new Creature(kind);
    }

    private static final class Monster extends legacybridge.v1122.net.minecraft.entity.monster.EntityMob {
        private final EnumCreatureAttribute kind;
        Monster(EnumCreatureAttribute kind) { this.kind = kind; }
        @Override public EnumCreatureAttribute func_70668_bt() { return kind; }
    }
    private static final class Animal extends legacybridge.v1122.net.minecraft.entity.passive.EntityAnimal {
        private final EnumCreatureAttribute kind;
        Animal(EnumCreatureAttribute kind) { this.kind = kind; }
        @Override public EnumCreatureAttribute func_70668_bt() { return kind; }
    }
    private static final class Creature extends legacybridge.v1122.net.minecraft.entity.EntityCreature {
        private final EnumCreatureAttribute kind;
        Creature(EnumCreatureAttribute kind) { this.kind = kind; }
        @Override public EnumCreatureAttribute func_70668_bt() { return kind; }
    }
}
