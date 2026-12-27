// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.potion;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Potion extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl {
    // a 1.12.2 status effect; the game's effect of the same registry name does the work (D20 effects)
    // Potion.REGISTRY: the vanilla effects by name (Thaumcraft makes each one scannable). shortcut: no numeric ids, no mod potions; add when a mod reads them
    public static legacybridge.v1122.net.minecraft.util.registry.RegistryNamespaced field_188414_b = new legacybridge.v1122.net.minecraft.util.registry.RegistryNamespaced();
    static { new legacybridge.v1122.net.minecraft.init.MobEffects() {}; } // fills it, whoever comes first
    private final boolean field_76418_K;  // isBadEffect
    private final int field_76414_N;      // liquidColor
    private String field_76416_I = "";    // name
    private int field_76417_J = -1;       // statusIconIndex
    private double field_76412_L;         // effectiveness
    protected Potion(boolean bad, int color) { field_76418_K = bad; field_76414_N = color; field_76412_L = bad ? 0.5D : 1.0D; }
    protected Potion() { this(false, 0); }
    /** A vanilla effect by its 1.12.2 id (MobEffects). */
    public static Potion legacyBridgeVanilla(String id, boolean bad, int color) {
        var p = new Potion(bad, color);
        p.field_76416_I = "effect." + id;
        var speed = legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111263_d;
        var damage = legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111264_e;
        switch (id) { // 1.12.2's numbers, for the mods' mobs
            case "speed" -> p.func_111184_a(speed, "91AEAA56-376B-4498-935B-2F7F68070635", 0.2D, 2);
            case "slowness" -> p.func_111184_a(speed, "7107DE5E-7CE8-4030-940E-514C1F160890", -0.15D, 2);
            case "strength" -> p.func_111184_a(damage, "648D7064-6A60-4F59-8ABE-C2C23A6DD7A9", 3.0D, 0);
            case "weakness" -> p.func_111184_a(damage, "22653B89-116E-49DC-9B6B-9971489B5BE5", -4.0D, 0);
            case "health_boost" -> p.func_111184_a(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111267_a, "5D6F0BA2-1186-46AC-B896-C61C5CEE99CC", 4.0D, 0);
        }
        p.setRegistryName(new legacybridge.v1122.net.minecraft.util.ResourceLocation(id));
        field_188414_b.func_82595_a(p.getRegistryName(), p);
        return p;
    }
    /** setIconIndex */
    protected legacybridge.v1122.net.minecraft.potion.Potion func_76399_b(int x, int y) { field_76417_J = x + y * 8; return this; }
    private String legacyBridgeId() { return getRegistryName() != null && getRegistryName().func_110624_b().equals("minecraft") ? getRegistryName().func_110623_a() : ""; }
    /** performEffect: what the vanilla ones do to a mod's mob (mods override; the game's own effects act on players and vanilla mobs) */
    public void func_76394_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, int amplifier) {
        switch (legacyBridgeId()) {
            case "regeneration" -> { if (entity.func_110143_aJ() < entity.func_110138_aP()) entity.func_70691_i(1.0F); }
            case "poison" -> { if (entity.func_110143_aJ() > 1.0F) entity.func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.field_76376_m, 1.0F); }
            case "wither" -> entity.func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.field_82727_n, 1.0F);
            case "instant_health", "instant_damage" -> legacyBridgeInstant(entity, amplifier, 1.0D);
            default -> {}
        }
    }
    /** affectEntity's part for the two instant ones: healing hurts the undead, harming heals them. */
    public void legacyBridgeInstant(legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, int amplifier, double strength) {
        if (legacyBridgeId().equals("instant_health") != entity.func_70662_br()) entity.func_70691_i((int) (strength * (4 << amplifier) + 0.5D));
        else entity.func_70097_a(legacybridge.v1122.net.minecraft.util.DamageSource.field_76376_m, (int) (strength * (6 << amplifier) + 0.5D));
    }
    /** isReady: whether performEffect runs this tick; for others than these never by default */
    public boolean func_76397_a(int duration, int amplifier) {
        int every = switch (legacyBridgeId()) { case "regeneration" -> 50; case "poison" -> 25; case "wither" -> 40; case "instant_health", "instant_damage" -> 1; default -> -1; };
        return every > 0 && (every >> amplifier == 0 || duration % (every >> amplifier) == 0);
    }
    /** setPotionName */
    public legacybridge.v1122.net.minecraft.potion.Potion func_76390_b(java.lang.String name) { field_76416_I = name; return this; }
    /** getName */
    public java.lang.String func_76393_a() { return field_76416_I; }
    /** setEffectiveness */
    protected legacybridge.v1122.net.minecraft.potion.Potion func_76404_a(double e) { field_76412_L = e; return this; }
    /** isBadEffect */
    public boolean func_76398_f() { return field_76418_K; }
    /** getLiquidColor */
    public int func_76401_j() { return field_76414_N; }
    /** hasStatusIcon */
    public boolean func_76400_d() { return field_76417_J >= 0; }
    /** getStatusIconIndex */
    public int func_76392_e() { return field_76417_J; }
    // ---- added by tools/stubgen --merge
    public final java.util.Map<legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttribute, legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier> field_111188_I = new java.util.LinkedHashMap<>(); // attributeModifierMap
    /** registerPotionAttributeModifier */
    public Potion func_111184_a(legacybridge.v1122.net.minecraft.entity.ai.attributes.IAttribute attribute, java.lang.String uuid, double amount, int operation) {
        field_111188_I.put(attribute, new legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier(java.util.UUID.fromString(uuid), func_76393_a(), amount, operation));
        return this;
    }
    public boolean shouldRender(legacybridge.v1122.net.minecraft.potion.PotionEffect p0) {
        legacybridge.facade.Stub.hit("Potion.shouldRender(Lnet/minecraft/potion/PotionEffect;)Z");
        return false;
    }
    public boolean shouldRenderInvText(legacybridge.v1122.net.minecraft.potion.PotionEffect p0) {
        legacybridge.facade.Stub.hit("Potion.shouldRenderInvText(Lnet/minecraft/potion/PotionEffect;)Z");
        return false;
    }
    public void renderInventoryEffect(int p0, int p1, legacybridge.v1122.net.minecraft.potion.PotionEffect p2, legacybridge.v1122.net.minecraft.client.Minecraft p3) {
        legacybridge.facade.Stub.hit("Potion.renderInventoryEffect(IILnet/minecraft/potion/PotionEffect;Lnet/minecraft/client/Minecraft;)V");
    }
    public void renderHUDEffect(int p0, int p1, legacybridge.v1122.net.minecraft.potion.PotionEffect p2, legacybridge.v1122.net.minecraft.client.Minecraft p3, float p4) {
        legacybridge.facade.Stub.hit("Potion.renderHUDEffect(IILnet/minecraft/potion/PotionEffect;Lnet/minecraft/client/Minecraft;F)V");
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.potion.Potion func_188412_a(int p0) {
        legacybridge.facade.Stub.hit("Potion.func_188412_a(I)Lnet/minecraft/potion/Potion;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    public void func_180793_a(legacybridge.v1122.net.minecraft.entity.Entity p0, legacybridge.v1122.net.minecraft.entity.Entity p1, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p2, int p3, double p4) {
        // affectEntity: an instant effect of that strength (Thaumcraft's potion sprayer). shortcut: at full strength on players and vanilla mobs
        if (!func_76403_b()) func_76394_a(p2, p3);
        else if (p2.legacyBridgeVanilla) p2.func_70690_d(new PotionEffect(this, 1, p3));
        else legacyBridgeInstant(p2, p3, p4);
    }
    /** isInstant */
    public boolean func_76403_b() { return legacyBridgeId().startsWith("instant_"); }
    // ---- added by tools/stubgen --merge
    public java.util.List getCurativeItems() {
        // Forge's default: milk
        return new java.util.ArrayList(java.util.List.of(new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151117_aB)));
    }
}
