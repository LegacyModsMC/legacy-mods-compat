package legacybridge.v1122.net.minecraft.server.management;

public class UserListOps extends UserList {
    protected UserListOps() {}
    static final UserListOps LEGACY_BRIDGE = new UserListOps();
    /** getKeys: the operators' names */
    public String[] func_152685_a() { return legacybridge.facade.backend.Backend.Holder.get().operatorNames(); }
}
