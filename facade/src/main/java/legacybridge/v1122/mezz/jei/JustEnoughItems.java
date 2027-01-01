package legacybridge.v1122.mezz.jei;

import legacybridge.v1122.mezz.jei.startup.ProxyCommon;

/** JEI 4.x's mod class, for its proxy (the client sends recipe transfers to the server through it). */
public class JustEnoughItems {
    private static final ProxyCommon PROXY = new ProxyCommon();
    public static ProxyCommon getProxy() { return PROXY; }
}
