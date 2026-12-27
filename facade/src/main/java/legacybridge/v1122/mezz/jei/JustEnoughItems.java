package legacybridge.v1122.mezz.jei;

/** JEI 4.x's mod class, for its proxy (the client sends recipe transfers to the server through it). */
public class JustEnoughItems {
    private static final legacybridge.v1122.mezz.jei.startup.ProxyCommon PROXY = new legacybridge.v1122.mezz.jei.startup.ProxyCommon();
    public static legacybridge.v1122.mezz.jei.startup.ProxyCommon getProxy() { return PROXY; }
}
