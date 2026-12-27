// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: mob AI).
package legacybridge.v1122.net.minecraft.entity.ai;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityAITasks {
    /** taskEntries */
    public java.util.Set field_75782_a = new java.util.LinkedHashSet();
    private final java.util.Set<EntityAITaskEntry> executing = new java.util.LinkedHashSet<>();
    private int tickCount;
    public EntityAITasks() {}

    /** addTask */
    public void func_75776_a(int priority, legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase task) { field_75782_a.add(new EntityAITaskEntry(priority, task)); }
    /** removeTask */
    public void func_85156_a(legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase task) {
        for (Object o : new java.util.ArrayList(field_75782_a)) {
            var e = (EntityAITaskEntry) o;
            if (e.field_75733_a != task) continue;
            if (executing.remove(e)) task.func_75251_c();
            field_75782_a.remove(e);
        }
    }

    /** onUpdateTasks, as 1.12.2: every third tick goals are (re)chosen by priority and mutex bits; running goals update every tick */
    public void func_75774_a() {
        if (tickCount++ % 3 == 0) {
            for (Object o : new java.util.ArrayList(field_75782_a)) {
                var e = (EntityAITaskEntry) o;
                if (executing.contains(e)) {
                    if (canUse(e) && e.field_75733_a.func_75253_b()) continue;
                    e.field_75733_a.func_75251_c();
                    executing.remove(e);
                }
                if (canUse(e) && e.field_75733_a.func_75250_a()) { e.field_75733_a.func_75249_e(); executing.add(e); }
            }
        } else {
            for (var it = executing.iterator(); it.hasNext(); ) {
                var e = it.next();
                if (!e.field_75733_a.func_75253_b()) { e.field_75733_a.func_75251_c(); it.remove(); }
            }
        }
        for (var e : executing) e.field_75733_a.func_75246_d();
    }

    private boolean canUse(EntityAITaskEntry entry) {
        for (Object o : field_75782_a) {
            var other = (EntityAITaskEntry) o;
            if (other == entry) continue;
            if (entry.field_75731_b >= other.field_75731_b) { if (executing.contains(other) && (entry.field_75733_a.func_75247_h() & other.field_75733_a.func_75247_h()) != 0) return false; }
            else if (executing.contains(other) && !other.field_75733_a.func_75252_g()) return false;
        }
        return true;
    }

    public class EntityAITaskEntry {
        public final legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase field_75733_a; // action
        public final int field_75731_b; // priority
        public EntityAITaskEntry(int priority, legacybridge.v1122.net.minecraft.entity.ai.EntityAIBase action) { field_75731_b = priority; field_75733_a = action; }
    }
}
