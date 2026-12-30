// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.server.management;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class UserListOps extends legacybridge.v1122.net.minecraft.server.management.UserList {
    public int func_187452_a(com.mojang.authlib.GameProfile p0) {
        legacybridge.facade.Stub.hit("UserListOps.func_187452_a(Lcom/mojang/authlib/GameProfile;)I");
        return 0;
    }
    protected UserListOps() {}
    static final UserListOps LEGACY_BRIDGE = new UserListOps();
    /** getKeys: the operators' names */
    public java.lang.String[] func_152685_a() { return legacybridge.facade.backend.Backend.Holder.get().operatorNames(); }
}
