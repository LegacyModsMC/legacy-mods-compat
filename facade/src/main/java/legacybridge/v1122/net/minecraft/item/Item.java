// Started as a GENERATED STUB (tools/stubgen). Hand-implemented so far: construction, the builder
// setters, simple getters and the block -> item table (1.12.2 semantics). The rest calls Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Item extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl {
    /** ATTACK_DAMAGE_MODIFIER / ATTACK_SPEED_MODIFIER: fixed UUIDs from 1.12.2 (saved attribute data uses them). */
    public static final java.util.UUID field_111210_e = java.util.UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");
    public static final java.util.UUID field_185050_h = java.util.UUID.fromString("FA233E1C-4180-4865-B01B-BCCE9785ACA3");
    /** itemRand */
    public static final java.util.Random field_77697_d = new java.util.Random();
    /** Forge BLOCK_TO_ITEM: filled when an ItemBlock is registered (ForgeRegistries.ITEMS). */
    private static final java.util.Map<legacybridge.v1122.net.minecraft.block.Block, Item> BLOCK_TO_ITEM = new java.util.concurrent.ConcurrentHashMap<>();

    /** maxStackSize */
    public int field_77777_bU = 64;
    public boolean canRepair = true;
    private int field_77699_b;            // maxDamage
    protected boolean field_77787_bX;     // hasSubtypes
    private String field_77774_bZ;        // translationKey
    private legacybridge.v1122.net.minecraft.creativetab.CreativeTabs field_77701_a; // tabToDisplayOn

    /** Legacy Mods Compat internal: Forge's ItemCallbacks.onAdd did this for every registered ItemBlock. */
    public static void legacyBridgeRegisterBlockItem(legacybridge.v1122.net.minecraft.block.Block block, Item item) {
        BLOCK_TO_ITEM.put(block, item);
    }
    /** REGISTRY: a view of ForgeRegistries.ITEMS (as 1.12.2 Forge). */
    public static final legacybridge.v1122.net.minecraft.util.registry.RegistryNamespaced field_150901_e =
            new legacybridge.facade.registry.NamespacedView(legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS, null);
    /** getItemFromBlock: Items.AIR for a block without an item, as 1.12.2. */
    public static legacybridge.v1122.net.minecraft.item.Item func_150898_a(legacybridge.v1122.net.minecraft.block.Block p0) {
        Item item = p0 == null ? null : BLOCK_TO_ITEM.get(p0);
        return item != null ? item : legacybridge.v1122.net.minecraft.init.Items.field_190931_a;
    }
    public Item() {}
    /** setMaxStackSize */
    public legacybridge.v1122.net.minecraft.item.Item func_77625_d(int p0) { field_77777_bU = p0; return this; }
    /** onItemUse: nothing by default, as 1.12.2 */
    public legacybridge.v1122.net.minecraft.util.EnumActionResult func_180614_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, legacybridge.v1122.net.minecraft.util.EnumHand p3, legacybridge.v1122.net.minecraft.util.EnumFacing p4, float p5, float p6, float p7) { return legacybridge.v1122.net.minecraft.util.EnumActionResult.PASS; }
    /** onItemRightClick: nothing by default, the held stack unchanged */
    public legacybridge.v1122.net.minecraft.util.ActionResult func_77659_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1, legacybridge.v1122.net.minecraft.util.EnumHand p2) {
        return new legacybridge.v1122.net.minecraft.util.ActionResult(legacybridge.v1122.net.minecraft.util.EnumActionResult.PASS, p1.func_184586_b(p2));
    }
    /** onItemUseFinish: the stack unchanged by default */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_77654_b(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) { return stack; }
    /** getMetadata(damage) */
    public int func_77647_b(int p0) { return 0; }
    /** getHasSubtypes */
    public boolean func_77614_k() { return field_77787_bX; }
    /** setHasSubtypes */
    public legacybridge.v1122.net.minecraft.item.Item func_77627_a(boolean p0) { field_77787_bX = p0; return this; }
    /** setMaxDamage (1.12.2 also added client model overrides here; not modelled) */
    public legacybridge.v1122.net.minecraft.item.Item func_77656_e(int p0) { field_77699_b = p0; return this; }

    /** getMaxDamage() */
    public int func_77612_l() { return field_77699_b; }
    /** isDamageable */
    public boolean func_77645_m() { return field_77699_b > 0 && (!field_77787_bX || field_77777_bU == 1); }
    /** setTranslationKey */
    public legacybridge.v1122.net.minecraft.item.Item func_77655_b(java.lang.String p0) { field_77774_bZ = p0; return this; }
    /** getUnlocalizedNameInefficiently: the translated key, as 1.12.2 */
    public java.lang.String func_77657_g(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a(func_77667_c(p0)); }
    /** getTranslationKey */
    public java.lang.String func_77658_a() { return "item." + field_77774_bZ; }
    /** getTranslationKey(stack) */
    public java.lang.String func_77667_c(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return "item." + field_77774_bZ; }
    /** onUpdate (every tick while in an inventory): nothing by default */
    public void func_77663_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.entity.Entity p2, int p3, boolean p4) {
        
    }
    /** getItemUseAction: none by default */
    public legacybridge.v1122.net.minecraft.item.EnumAction func_77661_b(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return legacybridge.v1122.net.minecraft.item.EnumAction.NONE; }
    /** getMaxItemUseDuration */
    public int func_77626_a(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return 0; }
    /** addInformation: 1.12.2's default adds no lines */
    public void func_77624_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.World p1, java.util.List p2, legacybridge.v1122.net.minecraft.client.util.ITooltipFlag p3) {}
    /** getItemStackDisplayName */
    public String func_77653_i(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        String key = func_77667_c(stack) + ".name", name = legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a(key).trim();
        String today = name.equals(key) ? legacybridge.facade.backend.Backend.Holder.get().vanillaName(stack) : null; // a vanilla item whose key the game renamed (item.swordDiamond.name)
        return today == null ? name : today;
    }
    /** getRarity: common unless the mod says otherwise (modern rarity isn't consulted) */
    public legacybridge.v1122.net.minecraft.item.EnumRarity func_77613_e(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return legacybridge.v1122.net.minecraft.item.EnumRarity.COMMON; }
    /** isEnchantable */
    public boolean func_77616_k(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return getItemStackLimit(p0) == 1 && func_77645_m(); }
    /** rayTrace: what the player looks at within reach, fluids included if asked (1.12.2; IC2's fluid cell) */
    protected legacybridge.v1122.net.minecraft.util.math.RayTraceResult func_77621_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, boolean useLiquids) {
        float pitch = player.field_70125_A, yaw = player.field_70177_z;
        var eye = new legacybridge.v1122.net.minecraft.util.math.Vec3d(player.field_70165_t, player.field_70163_u + player.func_70047_e(), player.field_70161_v);
        float cy = (float) Math.cos(-yaw * 0.017453292F - (float) Math.PI), sy = (float) Math.sin(-yaw * 0.017453292F - (float) Math.PI);
        float cp = (float) -Math.cos(-pitch * 0.017453292F), sp = (float) Math.sin(-pitch * 0.017453292F);
        double reach = 5.0; // shortcut: 1.12.2's default reach attribute; read the player's when a mod changes reach
        var end = eye.func_72441_c(sy * cp * reach, sp * reach, cy * cp * reach);
        return world.func_147447_a(eye, end, useLiquids, !useLiquids, false);
    }
    /** getSubItems: just itself by default (mods list their variants, IC2 its cable kinds) */
    public void func_150895_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs tab, legacybridge.v1122.net.minecraft.util.NonNullList items) { if (func_194125_a(tab)) items.add(new legacybridge.v1122.net.minecraft.item.ItemStack(this)); }
    /** isInCreativeTab: its own tab */
    protected boolean func_194125_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs tab) { return tab != null && (tab == func_77640_w() || tab == legacybridge.v1122.net.minecraft.creativetab.CreativeTabs.field_78027_g); }
    /** setCreativeTab */
    public legacybridge.v1122.net.minecraft.item.Item func_77637_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs p0) { field_77701_a = p0; return this; }

    /** getCreativeTab */
    public legacybridge.v1122.net.minecraft.creativetab.CreativeTabs func_77640_w() { return field_77701_a; }
    /** getIsRepairable */
    public boolean func_82789_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) { return false; }
    /** Forge's per-stack attribute modifiers: the item's own, as 1.12.2 */
    public com.google.common.collect.Multimap getAttributeModifiers(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot, legacybridge.v1122.net.minecraft.item.ItemStack stack) { return func_111205_h(slot); }
    /** Forge: may be dropped */
    public boolean onDroppedByPlayer(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1) { return true; }
    /** onItemUseFirst (Forge): nothing by default */
    public legacybridge.v1122.net.minecraft.util.EnumActionResult onItemUseFirst(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, legacybridge.v1122.net.minecraft.util.EnumFacing p3, float p4, float p5, float p6, legacybridge.v1122.net.minecraft.util.EnumHand p7) { return legacybridge.v1122.net.minecraft.util.EnumActionResult.PASS; }
    public boolean isRepairable() { return canRepair && func_77645_m(); }
    public legacybridge.v1122.net.minecraft.item.Item setNoRepair() { canRepair = false; return this; }
    /** onBlockStartBreak (Forge): false, the block breaks as usual */
    public boolean onBlockStartBreak(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p2) { return false; }
    /** getContainerItem (Forge): the container item, if any */
    public legacybridge.v1122.net.minecraft.item.ItemStack getContainerItem(legacybridge.v1122.net.minecraft.item.ItemStack s) { return hasContainerItem(s) && func_77668_q() != null ? new legacybridge.v1122.net.minecraft.item.ItemStack(func_77668_q()) : legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; }
    public boolean hasContainerItem(legacybridge.v1122.net.minecraft.item.ItemStack s) { return func_77634_r(); } // mods override either (ForgeMultipart's saws the no-argument one)
    public boolean hasCustomEntity(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        return false;
    }
    public legacybridge.v1122.net.minecraft.entity.Entity createEntity(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.entity.Entity p1, legacybridge.v1122.net.minecraft.item.ItemStack p2) {
        return null;
    }
    public boolean doesSneakBypassUse(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.IBlockAccess p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p3) {
        legacybridge.facade.Stub.hit("Item.doesSneakBypassUse(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/IBlockAccess;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/entity/player/EntityPlayer;)Z");
        return false;
    }
    /** onArmorTick (every tick while worn): nothing by default */
    public void onArmorTick(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1, legacybridge.v1122.net.minecraft.item.ItemStack p2) {
        
    }
    /** Forge: worn in the slot it belongs to */
    public boolean isValidArmor(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot p1, legacybridge.v1122.net.minecraft.entity.Entity p2) { return legacybridge.v1122.net.minecraft.entity.EntityLiving.func_184640_d(p0) == p1; }
    /** Forge */
    public boolean isBookEnchantable(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) { return true; }
    /** 1.12.2 default: no override, the material texture applies */
    public java.lang.String getArmorTexture(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.entity.Entity p1, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot p2, java.lang.String p3) {
        return null;
    }
    public boolean onEntitySwing(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {
        legacybridge.facade.Stub.hit("Item.onEntitySwing(Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/item/ItemStack;)Z");
        return false;
    }
    public int getDamage(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return stack.field_77991_e; }
    public int getMetadata(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return stack.field_77991_e; }
    /** showDurabilityBar (Forge): when damaged */
    public boolean showDurabilityBar(legacybridge.v1122.net.minecraft.item.ItemStack s) { return s.func_77951_h(); }
    /** getDurabilityForDisplay (Forge): the used fraction, 0 = new */
    public double getDurabilityForDisplay(legacybridge.v1122.net.minecraft.item.ItemStack s) { return getMaxDamage(s) <= 0 ? 0 : (double) getDamage(s) / getMaxDamage(s); }
    /** getRGBDurabilityForDisplay (Forge): green to red */
    public int getRGBDurabilityForDisplay(legacybridge.v1122.net.minecraft.item.ItemStack s) { return java.awt.Color.HSBtoRGB(Math.max(0.0F, (float) (1.0D - getDurabilityForDisplay(s))) / 3.0F, 1.0F, 1.0F) & 0xFFFFFF; }
    public int getMaxDamage(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return func_77612_l(); }
    public boolean isDamaged(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return stack.field_77991_e > 0; }
    public void setDamage(legacybridge.v1122.net.minecraft.item.ItemStack stack, int damage) { stack.field_77991_e = Math.max(damage, 0); }
    public boolean canDestroyBlockInCreative(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.item.ItemStack p2, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p3) {
        legacybridge.facade.Stub.hit("Item.canDestroyBlockInCreative(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;)Z");
        return false;
    }
    /** canHarvestBlock (Forge, with the stack): the plain 1.12.2 answer */
    public boolean canHarvestBlock(legacybridge.v1122.net.minecraft.block.state.IBlockState p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {
        return func_150897_b(p0);
    }
    /** Forge: per-stack limit, defaults to maxStackSize */
    public int getItemStackLimit(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return func_77639_j(); }
    /** getItemStackLimit, the old one */
    public int func_77639_j() { return field_77777_bU; }
    private final java.util.Map<String, Integer> legacyBridgeToolLevels = new java.util.HashMap<>();
    /** Forge setHarvestLevel: this item is that tool class at that level (below 0: not that tool) */
    public void setHarvestLevel(java.lang.String toolClass, int level) { if (level < 0) legacyBridgeToolLevels.remove(toolClass); else legacyBridgeToolLevels.put(toolClass, level); }
    /** Forge getHarvestLevel */
    public int getHarvestLevel(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.lang.String toolClass, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return legacyBridgeToolLevels.getOrDefault(toolClass, -1); }
    public boolean shouldCauseReequipAnimation(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, boolean p2) {
        legacybridge.facade.Stub.hit("Item.shouldCauseReequipAnimation(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;Z)Z");
        return false;
    }
    /** Forge: an item's capabilities for a new stack; none by default. */
    public legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider initCapabilities(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound p1) {
        return null;
    }
    /** Forge hook: an item's own burn time; -1 = ask vanilla's furnace table. */
    public int getItemBurnTime(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return -1; }

    /** 1.12.2 values. The constructor shape is what Forge's EnumHelper.addToolMaterial passes. */
    public enum ToolMaterial {
        WOOD(0, 59, 2.0F, 0.0F, 15), STONE(1, 131, 4.0F, 1.0F, 5), IRON(2, 250, 6.0F, 2.0F, 14),
        DIAMOND(3, 1561, 8.0F, 3.0F, 10), GOLD(0, 32, 12.0F, 0.0F, 22);

        private final int field_78001_f;   // harvestLevel
        private final int field_78002_g;   // maxUses
        private final float field_78010_h; // efficiency
        private final float field_78011_i; // attackDamage
        private final int field_78008_j;   // enchantability
        private legacybridge.v1122.net.minecraft.item.ItemStack repairMaterial;

        ToolMaterial(int harvestLevel, int maxUses, float efficiency, float attackDamage, int enchantability) {
            field_78001_f = harvestLevel; field_78002_g = maxUses; field_78010_h = efficiency; field_78011_i = attackDamage; field_78008_j = enchantability;
        }
        public int func_77997_a() { return field_78002_g; }
        public float func_77998_b() { return field_78010_h; }
        public float func_78000_c() { return field_78011_i; }
        public int func_77996_d() { return field_78001_f; }
        public int func_77995_e() { return field_78008_j; }
        /** The item that repairs this material: vanilla's own, a mod's, or none. */
        public legacybridge.v1122.net.minecraft.item.ItemStack getRepairItemStack() {
            if (repairMaterial != null) return repairMaterial;
            var item = switch (ordinal()) {
                case 0 -> func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150344_f);
                case 1 -> func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150347_e);
                case 2 -> legacybridge.v1122.net.minecraft.init.Items.field_151042_j;
                case 3 -> legacybridge.v1122.net.minecraft.init.Items.field_151045_i;
                case 4 -> legacybridge.v1122.net.minecraft.init.Items.field_151043_k;
                default -> null;
            };
            return item == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : new legacybridge.v1122.net.minecraft.item.ItemStack(item, 1, 32767);
        }
        /** Forge: set once, and never for the vanilla materials. */
        public ToolMaterial setRepairItem(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
            if (repairMaterial != null) throw new RuntimeException("Can not change already set repair material");
            if (ordinal() < 5) throw new RuntimeException("Can not change vanilla tool repair materials");
            repairMaterial = stack;
            return this;
        }
    }
    // ---- added by tools/stubgen --merge
    /** getIdFromItem (not through REGISTRY: the vanilla content's ore names ask while this class is still being set up, when Item is the first class used) */
    public static int func_150891_b(legacybridge.v1122.net.minecraft.item.Item item) { return ((legacybridge.facade.registry.LegacyRegistry) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS).idOf(item); }
    /** getItemById */
    public static legacybridge.v1122.net.minecraft.item.Item func_150899_d(int id) { return (legacybridge.v1122.net.minecraft.item.Item) field_150901_e.func_148754_a(id); }
    /** getByNameOrId: by registry name (a bare number, the old numeric id, isn't supported: returns null). */
    public static legacybridge.v1122.net.minecraft.item.Item func_111206_d(java.lang.String name) {
        return (legacybridge.v1122.net.minecraft.item.Item) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation(name));
    }
    private legacybridge.v1122.net.minecraft.item.Item legacyBridgeContainerItem;
    /** setContainerItem */
    public legacybridge.v1122.net.minecraft.item.Item func_77642_a(legacybridge.v1122.net.minecraft.item.Item c) { legacyBridgeContainerItem = c; return this; }
    /** getShareTag: the tag goes to clients */
    public boolean func_77651_p() { return true; }
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound getNBTShareTag(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return stack.func_77978_p(); }
    public legacybridge.v1122.net.minecraft.client.gui.FontRenderer getFontRenderer(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        legacybridge.facade.Stub.hit("Item.getFontRenderer(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/client/gui/FontRenderer;");
        return null;
    }
    /** Forge getToolClasses */
    public java.util.Set getToolClasses(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return java.util.Set.copyOf(legacyBridgeToolLevels.keySet()); }

    // ---- 1.12.2 defaults the generated API lacked (mods override them; the bridge calls them)
    /** getDestroySpeed: how fast this item digs that block; 1 by default */
    public float func_150893_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return 1.0F; }
    /** canHarvestBlock: does digging with this item make the block drop; no by default (the block's own rules then decide) */
    public boolean func_150897_b(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return false; }
    /** onBlockDestroyed: after a block was dug with this item (tools take damage here) */
    public boolean func_179218_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.entity.EntityLivingBase digger) { return false; }
    /** Forge getEquipmentSlot: the slot this stack is worn in, null for the default rules */
    public legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot getEquipmentSlot(legacybridge.v1122.net.minecraft.item.ItemStack stack) { return null; }
    /** onCreated: after crafting or smelting; nothing by default */
    public void func_77622_d(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {}
    /** onPlayerStoppedUsing: let go before the end (bows); nothing by default */
    public void func_77615_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, int timeLeft) {}
    /** Forge onUsingTick: each tick while in use; nothing by default */
    public void onUsingTick(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity, int count) {}
    // ---- added by tools/stubgen --merge
    private final java.util.Map<Object, Object> legacyBridgeProperties = new java.util.HashMap<>();
    /** addPropertyOverride */
    public void func_185043_a(legacybridge.v1122.net.minecraft.util.ResourceLocation key, legacybridge.v1122.net.minecraft.item.IItemPropertyGetter getter) { legacyBridgeProperties.put(key, getter); }
    /** getPropertyGetter */
    public legacybridge.v1122.net.minecraft.item.IItemPropertyGetter func_185045_a(legacybridge.v1122.net.minecraft.util.ResourceLocation key) { return (legacybridge.v1122.net.minecraft.item.IItemPropertyGetter) legacyBridgeProperties.get(key); }
    public boolean func_179215_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound p0) {
        legacybridge.facade.Stub.hit("Item.func_179215_a(Lnet/minecraft/nbt/NBTTagCompound;)Z");
        return false;
    }
    public boolean func_185040_i() {
        legacybridge.facade.Stub.hit("Item.func_185040_i()Z");
        return false;
    }
    public boolean func_77644_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p1, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p2) {
        legacybridge.facade.Stub.hit("Item.func_77644_a(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/EntityLivingBase;)Z");
        return false;
    }
    public boolean func_111207_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p2, legacybridge.v1122.net.minecraft.util.EnumHand p3) {
        legacybridge.facade.Stub.hit("Item.func_111207_a(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/util/EnumHand;)Z");
        return false;
    }
    protected boolean field_77789_bW; // bFull3D
    /** setFull3D: held like a tool */
    public Item func_77664_n() { field_77789_bW = true; return this; }
    /** isFull3D */
    public boolean func_77662_d() { return field_77789_bW; }
    /** hasEffect: enchanted items shine */
    public boolean func_77636_d(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return p0.func_77948_v(); }
    /** getItemAttributeModifiers: none for a plain item, as 1.12.2 */
    public com.google.common.collect.Multimap func_111205_h(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot) { return com.google.common.collect.HashMultimap.create(); }
    public boolean onLeftClickEntity(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1, legacybridge.v1122.net.minecraft.entity.Entity p2) {
        legacybridge.facade.Stub.hit("Item.onLeftClickEntity(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/entity/Entity;)Z");
        return false;
    }
    public boolean shouldCauseBlockBreakReset(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {
        legacybridge.facade.Stub.hit("Item.shouldCauseBlockBreakReset(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)Z");
        return false;
    }
    public boolean canDisableShield(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p2, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p3) {
        legacybridge.facade.Stub.hit("Item.canDisableShield(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/entity/EntityLivingBase;)Z");
        return false;
    }
    public boolean isShield(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p1) {
        legacybridge.facade.Stub.hit("Item.isShield(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;)Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    public void readNBTShareTag(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { stack.func_77982_d(nbt); }
    public legacybridge.v1122.net.minecraft.creativetab.CreativeTabs[] getCreativeTabs() { return new legacybridge.v1122.net.minecraft.creativetab.CreativeTabs[] { func_77640_w() }; }
    // ---- added by tools/stubgen --merge
    /** hasContainerItem() (vanilla) */
    public boolean func_77634_r() { return legacyBridgeContainerItem != null; }
    /** Forge */
    public int getItemEnchantability(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return func_77619_b(); }
    /** Forge: by the enchantment's item type */
    public boolean canApplyAtEnchantingTable(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.enchantment.Enchantment p1) { return p1.field_77351_y != null && p1.field_77351_y.func_77557_a(p0.func_77973_b()); }
    // ---- added by tools/stubgen --merge
    /** getItemEnchantability */
    public int func_77619_b() { return 0; }
    /** Forge: five minutes */
    public int getEntityLifespan(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.World p1) { return 6000; }
    public legacybridge.v1122.net.minecraft.client.model.ModelBiped getArmorModel(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, legacybridge.v1122.net.minecraft.item.ItemStack p1, legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot p2, legacybridge.v1122.net.minecraft.client.model.ModelBiped p3) {
        return null; // Forge: the usual armour shape
    }
    // ---- added by tools/stubgen --merge
    /** getContainerItem() (vanilla): the bucket a milk bucket leaves, or null */
    public legacybridge.v1122.net.minecraft.item.Item func_77668_q() { return legacyBridgeContainerItem; }
    public legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer legacyBridgeItemRenderer;
    public void setTileEntityItemStackRenderer(legacybridge.v1122.net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer p0) {
        legacyBridgeItemRenderer = p0;
    }
    // ---- added by tools/stubgen --merge
    public boolean onEntityItemUpdate(legacybridge.v1122.net.minecraft.entity.item.EntityItem p0) { return false; }
}
