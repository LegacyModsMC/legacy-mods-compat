package legacybridge.v1122.org.lwjgl.opengl;

/** LWJGL 2's capability flags. This bridge draws fixed-function only (no shader programs), so mods see OpenGL 1.1 to 1.5 and take their no-shader paths. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ContextCapabilities {
    public boolean OpenGL11 = true;
    public boolean OpenGL12 = true;
    public boolean OpenGL13 = true;
    public boolean OpenGL14 = true;
    public boolean OpenGL15 = true;
    public boolean OpenGL20 = false;
    public boolean OpenGL21 = false;
    public boolean OpenGL30 = false;
    public boolean OpenGL31 = false;
    public boolean OpenGL32 = false;
    public boolean OpenGL33 = false;
    public boolean OpenGL40 = false;
    public boolean OpenGL41 = false;
    public boolean OpenGL42 = false;
    public boolean OpenGL43 = false;
    public boolean OpenGL44 = false;
    public boolean OpenGL45 = false;
    protected ContextCapabilities() {}
    static final ContextCapabilities INSTANCE = new ContextCapabilities();
    // ---- added by tools/stubgen --merge
    public boolean GL_ARB_texture_non_power_of_two;
    public boolean GL_ARB_texture_rectangle;
    public boolean GL_EXT_abgr;
    public boolean GL_EXT_texture_rectangle;
    // ---- added by tools/stubgen --merge
    public boolean GL_ARB_fragment_shader;
    public boolean GL_ARB_instanced_arrays;
    public boolean GL_ARB_shader_objects;
    public boolean GL_ARB_vertex_array_object;
    public boolean GL_ARB_vertex_shader;
    public boolean GL_EXT_framebuffer_blit;
}
