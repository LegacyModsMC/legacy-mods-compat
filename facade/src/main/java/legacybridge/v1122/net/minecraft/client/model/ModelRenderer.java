package legacybridge.v1122.net.minecraft.client.model;

/** 1.12.2's model part: boxes around a rotation point, drawn into the world drawing (LegacyWorldRender) through the Tessellator, as the game did. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ModelRenderer {
    public float field_78801_a = 64;   // textureWidth
    public float field_78799_b = 32;   // textureHeight
    public int field_78803_o, field_78813_p; // textureOffsetX, Y
    public float field_78800_c, field_78797_d, field_78798_e; // rotationPointX, Y, Z
    public float field_78795_f, field_78796_g, field_78808_h;  // rotateAngleX, Y, Z (radians)
    public boolean field_78812_q;      // compiled
    public int field_78811_r;          // displayList
    public boolean field_78809_i;      // mirror
    public boolean field_78806_j = true; // showModel
    public boolean field_78807_k;      // isHidden
    public java.util.List field_78804_l = new java.util.ArrayList<ModelBox>(); // cubeList
    public java.util.List<legacybridge.v1122.net.minecraft.client.model.ModelRenderer> field_78805_m; // childModels
    public final java.lang.String field_78802_n;  // boxName
    public legacybridge.v1122.net.minecraft.client.model.ModelBase field_78810_s; // baseModel
    public float field_82906_o, field_82908_p, field_82907_q; // offsetX, Y, Z

    public ModelRenderer(legacybridge.v1122.net.minecraft.client.model.ModelBase model, java.lang.String name) {
        field_78802_n = name;
        field_78810_s = model;
        if (model != null) { model.field_78092_r.add(this); func_78787_b(model.field_78090_t, model.field_78089_u); }
    }
    public ModelRenderer(legacybridge.v1122.net.minecraft.client.model.ModelBase model) { this(model, (java.lang.String) null); }
    public ModelRenderer(legacybridge.v1122.net.minecraft.client.model.ModelBase model, int u, int v) { this(model); func_78784_a(u, v); }
    protected ModelRenderer() { this(null, (java.lang.String) null); }

    /** addChild */
    public void func_78792_a(legacybridge.v1122.net.minecraft.client.model.ModelRenderer child) { if (field_78805_m == null) field_78805_m = new java.util.ArrayList<>(); field_78805_m.add(child); }
    /** setTextureOffset */
    public legacybridge.v1122.net.minecraft.client.model.ModelRenderer func_78784_a(int u, int v) { field_78803_o = u; field_78813_p = v; return this; }
    /** setTextureSize */
    public legacybridge.v1122.net.minecraft.client.model.ModelRenderer func_78787_b(int w, int h) { field_78801_a = w; field_78799_b = h; return this; }
    /** setRotationPoint */
    public void func_78793_a(float x, float y, float z) { field_78800_c = x; field_78797_d = y; field_78798_e = z; }
    /** addBox with a part name: its texture offset comes from the model's named offsets */
    public legacybridge.v1122.net.minecraft.client.model.ModelRenderer func_78786_a(String name, float x, float y, float z, int w, int h, int d) {
        name = field_78802_n + "." + name;
        TextureOffset t = field_78810_s.func_78084_a(name);
        func_78784_a(t.field_78783_a, t.field_78782_b);
        field_78804_l.add(new ModelBox(this, field_78803_o, field_78813_p, x, y, z, w, h, d, 0).func_78244_a(name));
        return this;
    }
    /** addBox */
    public legacybridge.v1122.net.minecraft.client.model.ModelRenderer func_78789_a(float x, float y, float z, int w, int h, int d) { field_78804_l.add(new ModelBox(this, field_78803_o, field_78813_p, x, y, z, w, h, d, 0)); return this; }
    /** addBox with mirror */
    public legacybridge.v1122.net.minecraft.client.model.ModelRenderer func_178769_a(float x, float y, float z, int w, int h, int d, boolean mirror) { field_78804_l.add(new ModelBox(this, field_78803_o, field_78813_p, x, y, z, w, h, d, 0, mirror)); return this; }
    /** addBox with inflation */
    public void func_78790_a(float x, float y, float z, int w, int h, int d, float delta) { field_78804_l.add(new ModelBox(this, field_78803_o, field_78813_p, x, y, z, w, h, d, delta)); }

    /** 1.12.2's compileDisplayList. shortcut: no GL display lists; the boxes are drawn each time (the capture is cheap), so this only marks the part compiled. Upgrade if a mod's own drawing needs displayList to be a real list. */
    private void compile(float scale) { field_78812_q = true; }
    private void drawBoxes(float scale) {
        var buffer = legacybridge.v1122.net.minecraft.client.renderer.Tessellator.func_178181_a().func_178180_c();
        for (Object box : field_78804_l) ((ModelBox) box).func_178780_a(buffer, scale);
    }

    /** render: this part and its children at the scale (1/16 for block models), as 1.12.2: offset, rotation point, then rotations Z, Y, X */
    public void func_78785_a(float scale) {
        if (field_78807_k || !field_78806_j || !legacybridge.facade.client.LegacyWorldRender.active()) return;
        if (!field_78812_q) compile(scale);
        legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(field_82906_o, field_82908_p, field_82907_q);
        if (field_78795_f == 0 && field_78796_g == 0 && field_78808_h == 0) {
            if (field_78800_c == 0 && field_78797_d == 0 && field_78798_e == 0) {
                drawBoxes(scale);
                if (field_78805_m != null) for (var child : field_78805_m) child.func_78785_a(scale);
            } else {
                legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(field_78800_c * scale, field_78797_d * scale, field_78798_e * scale);
                drawBoxes(scale);
                if (field_78805_m != null) for (var child : field_78805_m) child.func_78785_a(scale);
                legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(-field_78800_c * scale, -field_78797_d * scale, -field_78798_e * scale);
            }
        } else {
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179094_E();
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(field_78800_c * scale, field_78797_d * scale, field_78798_e * scale);
            rotate();
            drawBoxes(scale);
            if (field_78805_m != null) for (var child : field_78805_m) child.func_78785_a(scale);
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179121_F();
        }
        legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(-field_82906_o, -field_82908_p, -field_82907_q);
    }
    private void rotate() {
        if (field_78808_h != 0) legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179114_b((float) Math.toDegrees(field_78808_h), 0, 0, 1);
        if (field_78796_g != 0) legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179114_b((float) Math.toDegrees(field_78796_g), 0, 1, 0);
        if (field_78795_f != 0) legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179114_b((float) Math.toDegrees(field_78795_f), 1, 0, 0);
    }
    /** renderWithRotation: only this part, at its rotation point and angles, no offset or children */
    public void func_78791_b(float scale) {
        if (field_78807_k || !field_78806_j || !legacybridge.facade.client.LegacyWorldRender.active()) return;
        if (!field_78812_q) compile(scale);
        legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179094_E();
        legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(field_78800_c * scale, field_78797_d * scale, field_78798_e * scale);
        rotate();
        drawBoxes(scale);
        legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179121_F();
    }
    /** postRender: apply this part's placement to the current matrix (to attach something to it) */
    public void func_78794_c(float scale) {
        if (field_78807_k || !field_78806_j) return;
        if (field_78795_f == 0 && field_78796_g == 0 && field_78808_h == 0) {
            if (field_78800_c != 0 || field_78797_d != 0 || field_78798_e != 0)
                legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(field_78800_c * scale, field_78797_d * scale, field_78798_e * scale);
        } else {
            legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(field_78800_c * scale, field_78797_d * scale, field_78798_e * scale);
            rotate();
        }
    }
}
