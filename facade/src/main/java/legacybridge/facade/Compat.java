package legacybridge.facade;

/** Stand-ins for library methods legacy code calls that no longer exist (the relocator redirects calls here, Java25Fixes). */
public final class Compat {
    private Compat() {}

    /** Stands in for {@code Field.modifiers}. Static, so {@code setInt(anyField, ...)} is accepted and changes nothing: the fields are writable already (Java25Fixes). */
    public static int modifiers;

    /** {@code (LaunchClassLoader) X.class.getClassLoader()}: the modern loader isn't one, so mods get the facade's. */
    public static legacybridge.v1122.net.minecraft.launchwrapper.LaunchClassLoader launchLoader(Object loader) {
        return legacybridge.v1122.net.minecraft.launchwrapper.Launch.classLoader;
    }

    /** Class.getDeclaredField, where a mod may ask for {@code Field}'s own "modifiers". */
    public static java.lang.reflect.Field getDeclaredField(Class<?> c, String name) throws NoSuchFieldException {
        return (c == java.lang.reflect.Field.class && name.equals("modifiers") ? Compat.class : c).getDeclaredField(name);
    }

    /** Class.getDeclaredMethod, where a mod may ask for {@code ClassLoader.defineClass} to make classes of its own (invoked on Launch.classLoader). */
    public static java.lang.reflect.Method getDeclaredMethod(Class<?> c, String name, Class<?>... parameters) throws NoSuchMethodException {
        if (c == ClassLoader.class && name.equals("defineClass") && (parameters.length == 3 || parameters.length == 4))
            return legacybridge.v1122.net.minecraft.launchwrapper.LaunchClassLoader.class.getMethod("legacyBridgeDefine", parameters);
        return c.getDeclaredMethod(name, parameters);
    }

    /** Type.getType as mods use ASM 5's, which checked nothing: a bare class name stands for that class. */
    public static org.objectweb.asm.Type asmType(String descriptor) {
        try { return org.objectweb.asm.Type.getType(descriptor); }
        catch (IllegalArgumentException | StringIndexOutOfBoundsException e) { return org.objectweb.asm.Type.getObjectType(descriptor); }
    }

    /** Class.forName as 1.12.2's loader answered it: a class that can't be loaded (its parent is absent) is not found. All mods share this loader. */
    public static Class<?> forName(String name) throws ClassNotFoundException { return forName(name, true, Compat.class.getClassLoader()); }
    public static Class<?> forName(String name, boolean initialize, ClassLoader loader) throws ClassNotFoundException {
        try { return Class.forName(name, initialize, loader); }
        catch (NoClassDefFoundError e) { throw new ClassNotFoundException(name, e); }
    }

    // ---- a mod's own files by name: the modern mod loader fails on names URLs don't allow (a space: IC2's
    // "sounds/Machines/Electro Furnace/..."), where 1.12.2's class loader just found them

    public static java.net.URL getResource(ClassLoader loader, String name) {
        try { return loader.getResource(name); }
        catch (IllegalArgumentException e) { return fromJarOf(StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).getCallerClass(), name); }
    }
    public static java.io.InputStream getResourceAsStream(ClassLoader loader, String name) {
        try { return loader.getResourceAsStream(name); }
        catch (IllegalArgumentException e) { return open(fromJarOf(StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE).getCallerClass(), name)); }
    }
    public static java.net.URL getResource(Class<?> c, String name) {
        try { return c.getResource(name); }
        catch (IllegalArgumentException e) { return fromJarOf(c, absolute(c, name)); }
    }
    public static java.io.InputStream getResourceAsStream(Class<?> c, String name) {
        try { return c.getResourceAsStream(name); }
        catch (IllegalArgumentException e) { return open(fromJarOf(c, absolute(c, name))); }
    }

    /** Class.getResource's rule: "/x" is from the root, anything else from the class's package. */
    private static String absolute(Class<?> c, String name) {
        if (name.startsWith("/")) return name.substring(1);
        String cn = c.getName();
        int dot = cn.lastIndexOf('.');
        return dot < 0 ? name : cn.substring(0, dot).replace('.', '/') + "/" + name;
    }

    /** The entry of that name in the jar the class came from, as a URL with the name encoded; null if it has none. */
    static java.net.URL fromJarOf(Class<?> c, String name) {
        try {
            var source = c.getProtectionDomain().getCodeSource();
            if (source == null || source.getLocation() == null) return null;
            String jar = source.getLocation().toString();
            if (jar.startsWith("jar:")) jar = jar.substring(4);
            int bang = jar.indexOf("!/");
            if (bang >= 0) jar = jar.substring(0, bang);
            java.net.URL url = java.net.URI.create("jar:" + jar + "!/" + new java.net.URI(null, null, name, null).getRawPath()).toURL();
            try (var in = url.openStream()) { return url; }
        } catch (java.io.IOException | java.net.URISyntaxException | IllegalArgumentException | SecurityException e) {
            return null;
        }
    }

    private static java.io.InputStream open(java.net.URL url) {
        try { return url == null ? null : url.openStream(); }
        catch (java.io.IOException e) { return null; }
    }

    /** authlib's old GameProfile.isComplete(): an id and a non-blank name. */
    public static boolean gameProfileComplete(com.mojang.authlib.GameProfile p) {
        return gameProfileId(p) != null && !p.name().isBlank();
    }
    // Old profiles could lack a name or an id (OpenBlocks' eggs, a player looked up by name); a modern one can't: "" and the zero id stand for none.
    private static final java.util.UUID NO_ID = new java.util.UUID(0, 0);
    public static String someName(String name) { return name == null ? "" : name; }
    public static java.util.UUID someId(java.util.UUID id) { return id == null ? NO_ID : id; }
    public static String gameProfileName(com.mojang.authlib.GameProfile p) { return p.name().isEmpty() ? null : p.name(); }
    public static java.util.UUID gameProfileId(com.mojang.authlib.GameProfile p) { return p.id().equals(NO_ID) ? null : p.id(); }

    /** Thread.stop(Throwable) no longer exists. shortcut: interrupts the thread (the timeout still fires, the thread isn't killed mid-call); upgrade if a mod needs a hard stop. */
    public static void threadStop(Thread t, Throwable cause) { t.interrupt(); }

    /** Thaumcraft's thaumometer (Java25Fixes) looking for what it points at: its own query, plus stand-ins for the vanilla mobs there (server only). */
    public static java.util.List<?> scanTargets(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.Entity except, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB box) {
        @SuppressWarnings("unchecked")
        java.util.List<Object> found = world.func_72839_b(except, box);
        if (world instanceof legacybridge.facade.world.BridgedWorld bw) found.addAll(bw.legacyBridgeScanTargets(box));
        return found;
    }

    // ---- iChunUtil world portals (Java25Fixes): vanilla mobs and dropped items go through too

    /** The portal's own entity scan, plus stand-ins for the modern entities in front of it. */
    public static java.util.List<?> portalEntities(legacybridge.v1122.net.minecraft.world.World world, Class<?> type, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB box, Object portal) {
        @SuppressWarnings("unchecked")
        java.util.List<Object> found = world.func_72872_a(type, box);
        if (!(world instanceof legacybridge.facade.world.BridgedWorld bw)) return found;
        var face = face(portal);
        if (world.field_72995_K) { // a player moves themself (1.12.2: the client's portal does it and tells the server)
            var player = bw.legacyBridgePortalPlayer(box, face.func_82601_c(), face.func_96559_d(), face.func_82599_e(), plane(portal, face));
            if (player != null) found.add(player);
            return found;
        }
        var travellers = bw.legacyBridgePortalTravellers(box, face.func_82601_c(), face.func_96559_d(), face.func_82599_e(), plane(portal, face));
        // the plain views of mobs and dropped items aren't for portals: their travellers stand for them
        found.removeIf(e -> e instanceof legacybridge.v1122.net.minecraft.entity.Entity v && v.legacyBridgeVanilla && !(v instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) || e instanceof legacybridge.v1122.net.minecraft.entity.item.EntityItem item && item.legacyBridgeModern == null);
        found.addAll(travellers);
        return found;
    }

    /** The portal has just moved this entity to its pair. */
    public static void portalTeleported(Object portal, Object entity) {
        boolean player = entity instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && p.field_70170_p != null && p.field_70170_p.field_72995_K;
        if (!player && !(entity instanceof legacybridge.facade.world.PortalTraveller)) return;
        Object pair = call(portal, "getPair");
        var face = face(pair);
        if (entity instanceof legacybridge.facade.world.PortalTraveller traveller)
            traveller.legacyBridgeExit(face.func_82601_c(), face.func_96559_d(), face.func_82599_e(), plane(pair, face));
        else legacybridge.facade.backend.Backend.Holder.get().portalPlayerExit((legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) entity, face.func_82601_c(), face.func_96559_d(), face.func_82599_e(), plane(pair, face));
    }

    private static legacybridge.v1122.net.minecraft.util.EnumFacing face(Object portal) { return (legacybridge.v1122.net.minecraft.util.EnumFacing) call(portal, "getFaceOn"); }

    /** Where the portal's surface lies along its face: getPosition + getPlaneOffset x face. */
    private static double plane(Object portal, legacybridge.v1122.net.minecraft.util.EnumFacing face) {
        var p = (legacybridge.v1122.net.minecraft.util.math.Vec3d) call(portal, "getPosition");
        double along = face.func_82601_c() != 0 ? p.field_72450_a : face.func_96559_d() != 0 ? p.field_72448_b : p.field_72449_c;
        int sign = face.func_82601_c() + face.func_96559_d() + face.func_82599_e();
        return along + sign * (Float) call(portal, "getPlaneOffset");
    }

    private static Object call(Object o, String method) {
        try { return o.getClass().getMethod(method).invoke(o); }
        catch (ReflectiveOperationException e) { throw new IllegalStateException("iChunUtil portal without " + method, e); }
    }
}
