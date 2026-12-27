package legacybridge.backend;

import legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot;
import legacybridge.v1122.net.minecraft.item.ItemArmor;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * 1.12.2 armour drawn on the body (D20 armour looks, client only): every bridged armour piece shares one equipment
 * asset ({@link #ASSET}, generated), and its texture comes from 1.12.2's rule each frame: the item's own
 * getArmorTexture, else {@code <domain>:textures/models/armor/<material>_layer_<1|2>.png}.
 * A piece with its own shape or colour (Forge's getArmorModel: Thaumcraft's fortress plates and robes, the Aether's zanite) is that model, drawn
 * by the mod's code in the wearer's pose ({@link Own}).
 */
final class LegacyArmorLooks {
    private LegacyArmorLooks() {}

    static final Identifier ASSET = Identifier.fromNamespaceAndPath("legacybridge", "legacy_armor");

    static void register(RegisterClientExtensionsEvent e) {
        for (var b : LegacyRegistration.bridgedItems()) {
            if (!(b.legacy() instanceof ItemArmor armor) || armor.field_77881_a == null) continue;
            e.registerItem(new IClientItemExtensions() {
                @Override public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier fallback) {
                    return texture(armor, stack, layer.textureId().getPath().endsWith("_overlay") ? "overlay" : null);
                }
                /** Dyed armour (Thaumcraft's robes): the first layer in its colour, the second plain over it; other armour has no second. */
                @Override public int getArmorLayerTintColor(ItemStack stack, EquipmentClientInfo.Layer layer, int index, int fallback) {
                    var l = LegacyStacks.toLegacy(stack);
                    try { if (armor.hasOverlay(l)) return index == 0 ? 0xFF000000 | armor.func_82814_b(l) : -1; }
                    catch (RuntimeException | LinkageError ignored) {} // plain
                    return index == 0 ? -1 : 0;
                }
                @Override public net.minecraft.client.model.Model getHumanoidArmorModel(ItemStack stack, EquipmentClientInfo.LayerType type, net.minecraft.client.model.Model original) {
                    return hasOwn(armor, stack) ? new Own(armor, LegacyStacks.toLegacy(stack)) : original;
                }
            }, b.modern());
        }
    }

    private static final java.util.Map<String, Identifier> PARSED = new java.util.concurrent.ConcurrentHashMap<>();

    static Identifier texture(ItemArmor armor, ItemStack stack, String type) {
        EntityEquipmentSlot slot = armor.field_77881_a;
        String path = null;
        try { path = armor.getArmorTexture(LegacyStacks.toLegacy(stack), null, slot, type); }
        catch (RuntimeException | LinkageError ignored) {} // a mod that needs the wearer: the default texture
        if (path == null) path = defaultTexture(armor.func_82812_d().func_179242_c(), slot == EntityEquipmentSlot.LEGS, type);
        return PARSED.computeIfAbsent(path, p -> {
            String s = p.contains(":") ? p : "minecraft:" + p;
            Identifier id = Identifier.tryParse(s);
            return id != null ? id : Identifier.tryParse(s.toLowerCase(java.util.Locale.ROOT)); // 1.12.2 allowed upper case
        });
    }

    /** As 1.12.2's LayerArmorBase.getArmorResource. */
    static String defaultTexture(String material, boolean legs, String type) {
        int colon = material.indexOf(':');
        String domain = colon < 0 ? "minecraft" : material.substring(0, colon), name = colon < 0 ? material : material.substring(colon + 1);
        return domain + ":textures/models/armor/" + name + "_layer_" + (legs ? 2 : 1) + (type == null ? "" : "_" + type) + ".png";
    }

    private static final java.util.Map<ItemArmor, Boolean> OWN = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.Set<String> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();
    /** Pieces drawn with the mod's own model (the multiplayer test reads it): the item's name and its quads. */
    static final java.util.Map<String, Integer> DRAWN = new java.util.concurrent.ConcurrentHashMap<>();
    private static final legacybridge.v1122.net.minecraft.client.model.ModelBiped USUAL = new legacybridge.v1122.net.minecraft.client.model.ModelBiped(1F), USUAL_LEGS = new legacybridge.v1122.net.minecraft.client.model.ModelBiped(0.5F);
    private static legacybridge.v1122.net.minecraft.client.entity.EntityOtherPlayerMP dummy;

    private static legacybridge.v1122.net.minecraft.client.model.ModelBiped usual(ItemArmor armor) { return armor.field_77881_a == EntityEquipmentSlot.LEGS ? USUAL_LEGS : USUAL; }

    /** Who wears it, to a mod's model, when it isn't a player: someone standing still. shortcut: a zombie's raised arms or an armour stand's pose aren't followed */
    private static legacybridge.v1122.net.minecraft.client.entity.EntityOtherPlayerMP dummy() {
        var world = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71441_e;
        if (dummy == null) dummy = legacybridge.v1122.net.minecraft.client.entity.EntityOtherPlayerMP.legacyBridgeCreate(new com.mojang.authlib.GameProfile(new java.util.UUID(0, 0x1122), "wearer"), -1122);
        dummy.field_70170_p = world;
        return dummy;
    }

    private static boolean hasOwn(ItemArmor armor, ItemStack stack) {
        return OWN.computeIfAbsent(armor, a -> {
            try {
                var model = a.getArmorModel(dummy(), LegacyStacks.toLegacy(stack), a.field_77881_a, usual(a));
                return model != null && model != usual(a);
            } catch (RuntimeException | LinkageError e) {
                LegacyBridgeMod.LOG.error("legacy armour model of {} failed: drawn in the usual shape", a, e);
                return false;
            }
        });
    }

    /** One piece in the mod's own model. The game poses a model right before it draws it: the mod's code runs then, and its quads go out through the one part of this model. */
    private static final class Own extends net.minecraft.client.model.Model<Object> {
        private final ItemArmor armor;
        private final legacybridge.v1122.net.minecraft.item.ItemStack stack;
        private final Quads quads;

        private static final class Quads extends net.minecraft.client.model.geom.ModelPart.Cube {
            java.util.List<legacybridge.facade.client.LegacyWorldRender.Quad> list = java.util.List.of();
            Quads() { super(0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, 64, 32, java.util.Set.of()); }
            @Override public void compile(com.mojang.blaze3d.vertex.PoseStack.Pose pose, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, int overlay, int color) {
                for (var q : list)
                    for (int v = 0; v < 4; v++)
                        buffer.addVertex(pose, q.xyz()[v * 3], q.xyz()[v * 3 + 1], q.xyz()[v * 3 + 2]).setColor(net.minecraft.util.ARGB.multiply(q.argb(), color))
                                .setUv(q.uv()[v * 2], q.uv()[v * 2 + 1]).setOverlay(overlay).setLight(light).setNormal(pose, q.nx(), q.ny(), q.nz());
            }
        }

        Own(ItemArmor armor, legacybridge.v1122.net.minecraft.item.ItemStack stack) { this(armor, stack, new Quads()); }
        private Own(ItemArmor armor, legacybridge.v1122.net.minecraft.item.ItemStack stack, Quads quads) {
            super(new net.minecraft.client.model.geom.ModelPart(java.util.List.of(quads), java.util.Map.of()), net.minecraft.client.renderer.rendertype.RenderTypes::armorCutoutNoCull);
            this.armor = armor;
            this.stack = stack;
            this.quads = quads;
        }

        @Override public void setupAnim(Object o) {
            if (!(o instanceof net.minecraft.client.renderer.entity.state.HumanoidRenderState state)) return;
            var player = state instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState a ? LegacyPlayerLooks.wearer(a) : null;
            legacybridge.v1122.net.minecraft.client.entity.AbstractClientPlayer wearer = player != null ? player : dummy();
            if (player == null) wearer.legacyBridgeSneaking = state.isCrouching;
            var slot = armor.field_77881_a;
            var kept = wearer.func_184582_a(slot);
            boolean dressed = legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(kept, stack); // the local player's own copy has it on
            if (!dressed) wearer.func_184201_a(slot, stack); // others' haven't: a mod reads the piece off the wearer (the fortress helmet's mask)
            float age = player == null ? 0F : state.ageInTicks;
            legacybridge.facade.client.LegacyWorldRender.begin();
            try {
                var model = armor.getArmorModel(wearer, stack, slot, usual(armor));
                if (model == null) return;
                model.field_78117_n = state.isCrouching;
                model.field_78093_q = state.isPassenger;
                model.field_78091_s = state.isBaby;
                model.field_78095_p = state.swingAnimation;
                model.field_187076_m = pose(state.rightArmPose);
                model.field_187075_l = pose(state.leftArmPose);
                legacybridge.v1122.net.minecraft.client.renderer.entity.layers.LayerBipedArmor.legacyBridgeShow(model, slot);
                model.func_78086_a(wearer, state.walkAnimationPos, state.walkAnimationSpeed, 0F);
                model.func_78088_a(wearer, state.walkAnimationPos, state.walkAnimationSpeed, age, state.yRot, state.xRot, 0.0625F);
            } catch (RuntimeException | LinkageError e) {
                if (FAILED.add(armor.getClass().getName())) LegacyBridgeMod.LOG.error("legacy armour model of {} failed to draw (logged once)", armor, e);
            } finally {
                quads.list = legacybridge.facade.client.LegacyWorldRender.end();
                if (!dressed) wearer.func_184201_a(slot, kept);
                DRAWN.put(armor.func_77658_a(), quads.list.size());
            }
        }

        private static legacybridge.v1122.net.minecraft.client.model.ModelBiped.ArmPose pose(net.minecraft.client.model.HumanoidModel.ArmPose p) {
            return switch (p) {
                case EMPTY -> legacybridge.v1122.net.minecraft.client.model.ModelBiped.ArmPose.EMPTY;
                case BLOCK -> legacybridge.v1122.net.minecraft.client.model.ModelBiped.ArmPose.BLOCK;
                case BOW_AND_ARROW -> legacybridge.v1122.net.minecraft.client.model.ModelBiped.ArmPose.BOW_AND_ARROW;
                default -> legacybridge.v1122.net.minecraft.client.model.ModelBiped.ArmPose.ITEM;
            };
        }
    }
}
