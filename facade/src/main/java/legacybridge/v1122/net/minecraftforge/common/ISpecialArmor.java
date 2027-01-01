package legacybridge.v1122.net.minecraftforge.common;

public interface ISpecialArmor {

    public static class ArmorProperties implements Comparable<ISpecialArmor.ArmorProperties> {
        public int Priority = 0;
        public int AbsorbMax = Integer.MAX_VALUE;
        public double AbsorbRatio = 0;
        public double Armor = 0;
        public double Toughness = 0;
        public int Slot = 0;
        public ArmorProperties(int priority, double ratio, int max) { Priority = priority; AbsorbRatio = ratio; AbsorbMax = max; }
        protected ArmorProperties() {}
        /** Higher priority first, as Forge sorted them. */
        public int compareTo(ISpecialArmor.ArmorProperties o) { return Integer.compare(o.Priority, Priority); }
        public String toString() { return String.format("%d, %d, %f, %d", Priority, AbsorbMax, AbsorbRatio, Slot); }
        public ISpecialArmor.ArmorProperties copy() {
            var c = new ArmorProperties(Priority, AbsorbRatio, AbsorbMax);
            c.Armor = Armor; c.Toughness = Toughness; c.Slot = Slot;
            return c;
        }
    }
}
