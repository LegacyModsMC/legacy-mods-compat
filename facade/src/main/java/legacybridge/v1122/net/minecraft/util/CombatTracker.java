// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CombatTracker {
    /** getDeathMessage. shortcut: always 1.12.2's message for "no known cause", the hits aren't recorded */
    public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_151521_b() { return new legacybridge.v1122.net.minecraft.util.text.TextComponentTranslation("death.attack.generic", new Object[] {fighter == null ? "" : fighter.func_145748_c_()}); }
    protected CombatTracker() {}
    private legacybridge.v1122.net.minecraft.entity.EntityLivingBase fighter;
    public CombatTracker(legacybridge.v1122.net.minecraft.entity.EntityLivingBase fighter) { this.fighter = fighter; }
}
