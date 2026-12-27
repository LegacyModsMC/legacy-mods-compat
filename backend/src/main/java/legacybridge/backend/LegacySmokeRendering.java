package legacybridge.backend;

import legacybridge.facade.client.LegacyWorldRender;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Smoke test for the rendering foundation, through CodeChickenLib's and iChunUtil's own client code. The world drawing capture
 * (LegacyWorldRender) is plain Java, so a server can check what their renderers draw: CCModel -> CCRenderState -> BufferBuilder ->
 * quads, the OBJ parser (from memory and, with Thaumcraft present, its own .obj files through the resource manager), and an
 * iChunUtil ModelBase drawn through ModelRenderer. Skipped (status ok, "skipped") when CodeChickenLib isn't loaded.
 */
final class LegacySmokeRendering {
    private LegacySmokeRendering() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();

    static void run() {
        var ccl = legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().legacyContainer("codechickenlib");
        if (ccl == null || ccl.mod() == null) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: CodeChickenLib not loaded"); return; }
        ClassLoader cl = ccl.mod().getClass().getClassLoader();
        String failed = null;
        try {
            // 1. a cube from CCModel through CCRenderState into the capture: 6 quads inside the unit cube, in every vertex format CCRenderState walks
            Class<?> modelC = Class.forName("codechicken.lib.render.CCModel", true, cl);
            Class<?> stateC = Class.forName("codechicken.lib.render.CCRenderState", true, cl);
            Class<?> cuboid = Class.forName("codechicken.lib.vec.Cuboid6", true, cl);
            Object cube = call(callOn(modelC, null, "quadModel", 24), "generateBlock", 0, cuboid.getField("full").get(null));
            call(cube, "computeNormals");
            var dvf = legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.class;
            StringBuilder cubes = new StringBuilder();
            for (String f : new String[] {"field_176600_a", "field_176599_b", "field_181707_g", "field_181709_i", "field_181712_l"}) { // BLOCK, ITEM, POSITION_TEX, POSITION_TEX_COLOR, POSITION_TEX_COLOR_NORMAL
                List<LegacyWorldRender.Quad> quads = capture(() -> {
                    Object ccrs = callOn(stateC, null, "instance");
                    call(ccrs, "reset");
                    call(ccrs, "startDrawing", 7, dvf.getField(f).get(null));
                    render(cl, cube, ccrs);
                    call(ccrs, "draw");
                });
                cubes.append(f).append('=').append(quads.size()).append(inUnitCube(quads) ? "" : " OUTSIDE").append(' ');
                if (failed == null && (quads.size() != 6 || !inUnitCube(quads))) failed = "cube " + f;
            }
            RESULT.put("ccModelCube", cubes.toString().trim());

            // 2. the OBJ parser from memory: one quad and one triangle, two groups
            String obj = "g quad\nv 0 0 0\nv 1 0 0\nv 1 1 0\nv 0 1 0\nvt 0 0\nvt 1 0\nvt 1 1\nvt 0 1\nvn 0 0 1\nf 1/1/1 2/2/1 3/3/1 4/4/1\n"
                    + "g tri\nv 0 0 1\nv 1 0 1\nv 0 1 1\nvt 0 0\nvt 1 0\nvt 0 1\nvn 0 0 1\nf 5/5/2 6/6/2 7/7/2\n";
            Class<?> objC = Class.forName("codechicken.lib.render.OBJParser", true, cl);
            Class<?> transC = Class.forName("codechicken.lib.vec.Transformation", true, cl);
            Method parse = objC.getMethod("parseModels", java.io.InputStream.class, int.class, transC);
            Map<?, ?> models = (Map<?, ?>) parse.invoke(null, new java.io.ByteArrayInputStream(obj.getBytes(java.nio.charset.StandardCharsets.UTF_8)), 7, null);
            RESULT.put("objParser", models.size() + " groups " + models.keySet());
            if (failed == null && models.size() != 2) failed = "objParser";

            // 3. a real .obj of Thaumcraft through the game's resource manager (CCL's ResourceLocation overload), drawn
            if (legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().legacyContainer("thaumcraft") != null) {
                var rl = new legacybridge.v1122.net.minecraft.util.ResourceLocation("thaumcraft", "models/obj/orb.obj");
                Map<?, ?> orb = (Map<?, ?>) objC.getMethod("parseModels", rl.getClass(), int.class, transC).invoke(null, rl, 7, null);
                int[] drawn = {0};
                for (Object m : orb.values()) {
                    List<LegacyWorldRender.Quad> quads = capture(() -> {
                        Object ccrs = callOn(stateC, null, "instance");
                        call(ccrs, "reset");
                        call(ccrs, "startDrawing", 7, dvf.getField("field_176599_b").get(null));
                        render(cl, m, ccrs);
                        call(ccrs, "draw");
                    });
                    drawn[0] += quads.size();
                }
                RESULT.put("objResource", "thaumcraft orb.obj: " + orb.size() + " groups, " + drawn[0] + " quads drawn");
                if (failed == null && (orb.isEmpty() || drawn[0] == 0)) failed = "objResource";
            }

            // 3b. Thaumcraft's own OBJ stack (WavefrontObject through the Tessellator: GL_TRIANGLES / GL_QUADS), what its golems, pillars and tile renderers draw with
            var tc = legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().legacyContainer("thaumcraft");
            if (tc != null && tc.mod() != null) {
                ClassLoader tcl = tc.mod().getClass().getClassLoader();
                var rl = new legacybridge.v1122.net.minecraft.util.ResourceLocation("thaumcraft", "models/obj/golem_base.obj");
                Object custom = Class.forName("thaumcraft.client.lib.obj.AdvancedModelLoader", true, tcl).getMethod("loadModel", rl.getClass()).invoke(null, rl);
                List<LegacyWorldRender.Quad> quads = capture(() -> custom.getClass().getMethod("renderAll").invoke(custom));
                RESULT.put("thaumcraftObj", "golem_base.obj renderAll: " + quads.size() + " quads");
                if (failed == null && quads.isEmpty()) failed = "thaumcraftObj";
            }

            // 4. iChunUtil's ModelBase subclasses draw through ModelRenderer / ModelBox / TexturedQuad / Tessellator
            if (legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().legacyContainer("ichunutil") != null) {
                StringBuilder models4 = new StringBuilder();
                for (String name : new String[] {"ModelSnout", "ModelBee", "ModelAngelPeriphs"}) {
                    Class<?> mc = Class.forName("me.ichun.mods.ichunutil.client.model." + name, true, cl);
                    var model = (legacybridge.v1122.net.minecraft.client.model.ModelBase) mc.getConstructor().newInstance();
                    // these models skip ModelBase.render(Entity...) and draw through their own render(float) / renderHalo / renderWing
                    List<LegacyWorldRender.Quad> quads = capture(() -> {
                        for (var m : mc.getDeclaredMethods())
                            if (m.getName().startsWith("render") && m.getParameterTypes().length == 1 && m.getParameterTypes()[0] == float.class) m.invoke(model, 0.0625F);
                    });
                    models4.append(name).append('=').append(quads.size()).append(" quads (").append(model.field_78092_r.size()).append(" parts) ");
                    if (failed == null && quads.isEmpty()) failed = name;
                }
                RESULT.put("iChunModels", models4.toString().trim());
            }
        } catch (Throwable t) {
            Throwable r = t instanceof java.lang.reflect.InvocationTargetException && t.getCause() != null ? t.getCause() : t;
            var w = new java.io.StringWriter();
            r.printStackTrace(new java.io.PrintWriter(w));
            RESULT.put("error", r + " @ " + w.toString().lines().skip(1).limit(6).reduce("", (a, b) -> a + b.trim() + " | "));
            if (failed == null) failed = "exception";
        }
        RESULT.put("status", failed == null ? "ok" : "failed: " + failed);
    }

    private static List<LegacyWorldRender.Quad> capture(ThrowingRunnable draw) throws Exception {
        LegacyWorldRender.begin();
        try { draw.run(); } finally { /* end() below */ }
        return LegacyWorldRender.end();
    }

    private static boolean inUnitCube(List<LegacyWorldRender.Quad> quads) {
        for (var q : quads) for (float c : q.xyz()) if (c < -0.001f || c > 1.001f) return false;
        return true;
    }

    /** CCModel.render(CCRenderState, IVertexOperation...) with no operations. */
    private static void render(ClassLoader cl, Object model, Object ccrs) throws ReflectiveOperationException {
        Class<?> op = Class.forName("codechicken.lib.render.pipeline.IVertexOperation", true, cl);
        model.getClass().getMethod("render", ccrs.getClass(), java.lang.reflect.Array.newInstance(op, 0).getClass()).invoke(model, ccrs, java.lang.reflect.Array.newInstance(op, 0));
    }

    private interface ThrowingRunnable { void run() throws Exception; }

    /** The public method of that name and argument count on the target's class (or the static class given as target). */
    private static Object call(Object target, String name, Object... args) throws ReflectiveOperationException {
        Class<?> owner = target instanceof Class<?> c ? c : target.getClass();
        return callOn(owner, target instanceof Class<?> ? null : target, name, args);
    }

    private static Object callOn(Class<?> owner, Object target, String name, Object... args) throws ReflectiveOperationException {
        for (Method m : owner.getMethods())
            if (m.getName().equals(name) && m.getParameterCount() == args.length && (args.length == 0 || compatible(m, args))) return m.invoke(target, args);
        throw new NoSuchMethodException(owner.getName() + "." + name + "/" + args.length);
    }

    private static boolean compatible(Method m, Object[] args) {
        Class<?>[] p = m.getParameterTypes();
        for (int i = 0; i < p.length; i++) {
            if (args[i] == null) { if (p[i].isPrimitive()) return false; continue; }
            Class<?> a = args[i].getClass();
            if (p[i].isPrimitive()) { if (!(a == Integer.class && (p[i] == int.class || p[i] == double.class)) && !(a == Double.class && p[i] == double.class)) return false; }
            else if (!p[i].isInstance(args[i])) return false;
        }
        return true;
    }
}
