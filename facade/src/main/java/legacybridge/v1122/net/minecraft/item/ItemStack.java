// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemStack implements legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilitySerializable {
    private final legacybridge.v1122.net.minecraft.item.Item field_151002_e; // item
    int field_77994_a;                 // stackSize
    public int field_77991_e;                 // itemDamage (Item.getDamage/setDamage read it, as Forge)
    private int field_77992_b;         // animationsToGo
    private legacybridge.v1122.net.minecraft.nbt.NBTTagCompound field_77990_d;       // stackTagCompound
    private boolean field_190928_g;    // isEmpty
    private legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider capabilities;

    public static final legacybridge.v1122.net.minecraft.item.ItemStack field_190927_a = new ItemStack((legacybridge.v1122.net.minecraft.item.Item) null); // EMPTY
    public ItemStack(legacybridge.v1122.net.minecraft.block.Block block) { this(block, 1, 0); }
    public ItemStack(legacybridge.v1122.net.minecraft.block.Block block, int amount) { this(block, amount, 0); }
    public ItemStack(legacybridge.v1122.net.minecraft.block.Block block, int amount, int meta) { this(legacybridge.v1122.net.minecraft.item.Item.func_150898_a(block), amount, meta); }
    public ItemStack(legacybridge.v1122.net.minecraft.item.Item item) { this(item, 1, 0); }
    public ItemStack(legacybridge.v1122.net.minecraft.item.Item item, int amount) { this(item, amount, 0); }
    public ItemStack(legacybridge.v1122.net.minecraft.item.Item item, int amount, int meta) {
        this.field_151002_e = item;
        this.field_77994_a = amount;
        this.field_77991_e = Math.max(meta, 0);
        func_190923_F();
        // shortcut: capabilities aren't saved to NBT; add if a mod keeps state in item capabilities. Other mods' AttachCapabilitiesEvent<ItemStack> are gathered on the first query (below).
        if (item != null) capabilities = item.initCapabilities(this, null);
    }
    /** Load from NBT as 1.12.2: id, Count, Damage, tag (an unknown id gives an empty stack). */
    public ItemStack(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        this(legacybridge.v1122.net.minecraft.item.Item.func_111206_d(nbt.func_74779_i("id")), nbt.func_74771_c("Count"), Math.max(0, nbt.func_74765_d("Damage")));
        if (nbt.func_150297_b("tag", 10)) field_77990_d = nbt.func_74775_l("tag");
    }
    /** isEmpty */
    public boolean func_190926_b() {
        if (this == field_190927_a) return true;
        if (field_151002_e == null || field_151002_e == legacybridge.v1122.net.minecraft.init.Items.field_190931_a) return true;
        return field_77994_a <= 0 || field_77991_e < -32768 || field_77991_e > 65535;
    }
    private void func_190923_F() { field_190928_g = func_190926_b(); }
    /** splitStack */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_77979_a(int amount) {
        int i = Math.min(amount, field_77994_a);
        legacybridge.v1122.net.minecraft.item.ItemStack s = func_77946_l();
        s.func_190920_e(i);
        func_190918_g(i);
        return s;
    }
    /** getItem */
    public legacybridge.v1122.net.minecraft.item.Item func_77973_b() { return field_190928_g ? legacybridge.v1122.net.minecraft.init.Items.field_190931_a : field_151002_e; }
    /** onItemUse: the item\'s own (Forge\'s onPlaceItemIntoWorld without block snapshots); BuildCraft\'s filler places this way */
    public legacybridge.v1122.net.minecraft.util.EnumActionResult func_179546_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, legacybridge.v1122.net.minecraft.util.EnumHand p3, legacybridge.v1122.net.minecraft.util.EnumFacing p4, float p5, float p6, float p7) {
        return func_190926_b() ? legacybridge.v1122.net.minecraft.util.EnumActionResult.PASS : func_77973_b().func_180614_a(p0, p1, p2, p3, p4, p5, p6, p7);
    }
    /** writeToNBT, as 1.12.2. shortcut: Forge's capability data ("ForgeCaps") isn't saved; add if a mod keeps state in item capabilities. */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_77955_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        Object key = field_151002_e == null ? null : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS.getKey(field_151002_e);
        nbt.func_74778_a("id", key == null ? "minecraft:air" : key.toString());
        nbt.func_74774_a("Count", (byte) field_77994_a);
        nbt.func_74777_a("Damage", (short) field_77991_e);
        if (field_77990_d != null) nbt.func_74782_a("tag", field_77990_d);
        return nbt;
    }
    public int func_77976_d() { return func_77973_b().getItemStackLimit(this); }
    /** isStackable */
    public boolean func_77985_e() { return func_77976_d() > 1 && (!func_77984_f() || !func_77951_h()); }
    /** isItemStackDamageable */
    public boolean func_77984_f() {
        if (field_190928_g || field_151002_e.getMaxDamage(this) <= 0) return false;
        return !func_77942_o() || !func_77978_p().func_74767_n("Unbreakable");
    }
    /** isItemDamaged */
    public boolean func_77951_h() { return func_77984_f() && field_151002_e.isDamaged(this); }
    public boolean func_77981_g() { return func_77973_b().func_77614_k(); }
    /** getItemDamage */
    public int func_77952_i() { return func_77973_b().getDamage(this); }
    /** getMetadata */
    public int func_77960_j() { return func_77973_b().getMetadata(this); }
    /** setItemDamage */
    public void func_77964_b(int meta) { func_77973_b().setDamage(this, meta); }
    public int func_77958_k() { return func_77973_b().getMaxDamage(this); }
    /** attemptDamageItem: adds damage (unbreaking ignored); true once it's past its max damage, as 1.12.2 */
    public boolean func_96631_a(int amount, java.util.Random rand, legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP player) {
        if (!func_77984_f() || amount <= 0) return false;
        func_77964_b(func_77952_i() + amount);
        return func_77952_i() > func_77958_k();
    }
    /** damageItem: creative players don't wear tools; a broken stack shrinks by one, as 1.12.2 */
    public void func_77972_a(int amount, legacybridge.v1122.net.minecraft.entity.EntityLivingBase entity) {
        if (entity instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p && p.field_71075_bZ != null && p.field_71075_bZ.field_75098_d) return;
        if (!func_77984_f()) return;
        if (func_96631_a(amount, null, entity instanceof legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP mp ? mp : null)) { func_190918_g(1); func_77964_b(0); }
    }
    /** onBlockDestroyed: the item's own (tools wear or use charge), as 1.12.2. shortcut: the use statistic isn't counted */
    public void func_179548_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.block.state.IBlockState p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p3) {
        if (!func_190926_b()) func_77973_b().func_179218_a(this, p0, p1, p2, p3);
    }
    /** canHarvestBlock: the item's own (Forge's per-stack form) */
    public boolean func_150998_b(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return !func_190926_b() && func_77973_b().canHarvestBlock(state, this); }
    /** copy (deep-copies the tag) */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_77946_l() {
        legacybridge.v1122.net.minecraft.item.ItemStack s = new legacybridge.v1122.net.minecraft.item.ItemStack(field_151002_e, field_77994_a, field_77991_e);
        s.field_77992_b = field_77992_b;
        if (field_77990_d != null) s.field_77990_d = field_77990_d.func_74737_b();
        return s;
    }
    /** areItemStackTagsEqual */
    public static boolean func_77970_a(legacybridge.v1122.net.minecraft.item.ItemStack a, legacybridge.v1122.net.minecraft.item.ItemStack b) {
        if (a.func_190926_b() && b.func_190926_b()) return true;
        if (a.func_190926_b() || b.func_190926_b()) return false;
        if (a.field_77990_d == null && b.field_77990_d != null) return false;
        return a.field_77990_d == null || a.field_77990_d.equals(b.field_77990_d);
    }
    /** areItemStacksEqual */
    public static boolean func_77989_b(legacybridge.v1122.net.minecraft.item.ItemStack a, legacybridge.v1122.net.minecraft.item.ItemStack b) {
        if (a.func_190926_b() && b.func_190926_b()) return true;
        return !a.func_190926_b() && !b.func_190926_b() && a.func_77959_d(b);
    }
    private boolean func_77959_d(legacybridge.v1122.net.minecraft.item.ItemStack o) {
        return field_77994_a == o.field_77994_a && func_77973_b() == o.func_77973_b() && field_77991_e == o.field_77991_e
                && (field_77990_d == null ? o.field_77990_d == null : field_77990_d.equals(o.field_77990_d));
    }
    /** isItemEqual */
    public boolean func_77969_a(legacybridge.v1122.net.minecraft.item.ItemStack o) { return !o.func_190926_b() && field_151002_e == o.field_151002_e && field_77991_e == o.field_77991_e; }
    public String func_77977_a() { return func_77973_b().func_77667_c(this); }
    public String toString() { return field_77994_a + "x" + func_77973_b().func_77658_a() + "@" + field_77991_e; }
    public boolean func_77942_o() { return !field_190928_g && field_77990_d != null; }
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_77978_p() { return field_77990_d; }
    public void func_77982_d(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { field_77990_d = nbt; }
    /** getDisplayName: the name it was given, a name to translate, else its item's */
    public String func_82833_r() {
        var d = func_179543_a("display");
        if (d != null && d.func_150297_b("Name", 8)) return d.func_74779_i("Name");
        if (d != null && d.func_150297_b("LocName", 8)) return legacybridge.v1122.net.minecraft.util.text.translation.I18n.func_74838_a(d.func_74779_i("LocName"));
        return func_77973_b().func_77653_i(this);
    }
    public java.util.List func_82840_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.client.util.ITooltipFlag p1) {
        // shortcut: name + the item's own addInformation only (no enchantments, attribute modifiers or advanced-tooltip lines), upgrade when a mod's tooltip needs them
        java.util.List<String> list = new java.util.ArrayList<>();
        list.add(func_82833_r());
        func_77973_b().func_77624_a(this, null, list, p1);
        return list;
    }
    /** getEnchantmentTagList: the "ench" list (id, lvl), as 1.12.2; empty when there is none */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagList func_77986_q() {
        return field_77990_d != null && field_77990_d.func_150297_b("ench", 9) ? field_77990_d.func_150295_c("ench", 10) : new legacybridge.v1122.net.minecraft.nbt.NBTTagList();
    }
    /** addEnchantment, as 1.12.2 */
    public void func_77966_a(legacybridge.v1122.net.minecraft.enchantment.Enchantment ench, int level) {
        if (field_77990_d == null) field_77990_d = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        if (!field_77990_d.func_150297_b("ench", 9)) field_77990_d.func_74782_a("ench", new legacybridge.v1122.net.minecraft.nbt.NBTTagList());
        legacybridge.v1122.net.minecraft.nbt.NBTTagCompound e = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        e.func_74777_a("id", (short) legacybridge.v1122.net.minecraft.enchantment.Enchantment.func_185258_b(ench));
        e.func_74777_a("lvl", (short) (byte) level);
        field_77990_d.func_150295_c("ench", 10).func_74742_a(e);
    }
    /** isItemEnchanted */
    public boolean func_77948_v() { return field_77990_d != null && field_77990_d.func_150297_b("ench", 9) && !field_77990_d.func_150295_c("ench", 10).func_82582_d(); }
    public int func_190916_E() { return field_190928_g ? 0 : field_77994_a; }
    public void func_190920_e(int size) { field_77994_a = size; func_190923_F(); }
    public void func_190917_f(int q) { func_190920_e(field_77994_a + q); }
    public void func_190918_g(int q) { func_190917_f(-q); }
    private legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityDispatcher attached;
    private boolean attachedGathered;
    /** What mods attach through AttachCapabilitiesEvent<ItemStack> (Baubles' IBauble view of every bauble item), asked once per stack, on the first query. */
    private synchronized legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityDispatcher attached() {
        if (!attachedGathered) {
            attachedGathered = true;
            var event = new legacybridge.v1122.net.minecraftforge.event.AttachCapabilitiesEvent<ItemStack>(ItemStack.class, this);
            legacybridge.v1122.net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);
            if (!event.getCapabilities().isEmpty()) attached = new legacybridge.v1122.net.minecraftforge.common.capabilities.CapabilityDispatcher(event.getCapabilities());
        }
        return attached;
    }
    public boolean hasCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
        return getCapability(cap, side) != null;
    }
    public java.lang.Object getCapability(legacybridge.v1122.net.minecraftforge.common.capabilities.Capability cap, legacybridge.v1122.net.minecraft.util.EnumFacing side) {
        if (field_190928_g || field_151002_e == null) return null;
        Object own = capabilities == null ? null : capabilities.getCapability(cap, side);
        if (own != null) return own;
        var d = attached();
        return d == null ? null : d.getCapability(cap, side);
    }
    protected ItemStack() { this((legacybridge.v1122.net.minecraft.item.Item) null); }
    // ---- added by tools/stubgen --merge
    /** areItemsEqual, as 1.12.2: the same stack, or both non-empty with the same item and damage (count and NBT ignored) */
    public static boolean func_179545_c(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) {
        if (p0 == p1) return true;
        return !p0.func_190926_b() && !p1.func_190926_b() && p0.func_77969_a(p1);
    }
    /** getSubCompound: that compound in the stack's tag, null if absent */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_179543_a(String key) { return field_77990_d != null && field_77990_d.func_150297_b(key, 10) ? field_77990_d.func_74775_l(key) : null; }
    /** hasEffect */
    public boolean func_77962_s() { return func_77973_b().func_77636_d(this); }
    /** getRarity */
    public legacybridge.v1122.net.minecraft.item.EnumRarity func_77953_t() { return func_77973_b().func_77613_e(this); }
    /** getTextComponent. shortcut: the bracketed name without the item's hover text */
    public legacybridge.v1122.net.minecraft.util.text.ITextComponent func_151000_E() { return new legacybridge.v1122.net.minecraft.util.text.TextComponentString("[" + func_82833_r() + "]"); }
    /** Forge: the stack as NBT, as writeToNBT */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound serializeNBT() { return func_77955_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()); }
    /** onCrafting: the item's onCreated */
    public void func_77980_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, int amount) { if (func_77973_b() != null) func_77973_b().func_77622_d(this, world, player); }
    /** hitEntity: the item's own (wear, special effects). shortcut: the use statistic isn't counted */
    public void func_77961_a(legacybridge.v1122.net.minecraft.entity.EntityLivingBase p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1) { func_77973_b().func_77644_a(this, p0, p1); }
    /** getMaxItemUseDuration */
    public int func_77988_m() { return func_77973_b().func_77626_a(this); }
    /** getItemUseAction */
    public legacybridge.v1122.net.minecraft.item.EnumAction func_77975_n() { return func_77973_b().func_77661_b(this); }
    /** getOrCreateSubCompound */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_190925_c(java.lang.String key) {
        if (field_77990_d != null && field_77990_d.func_150297_b(key, 10)) return field_77990_d.func_74775_l(key);
        if (field_77990_d == null) field_77990_d = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        legacybridge.v1122.net.minecraft.nbt.NBTTagCompound c = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        field_77990_d.func_74782_a(key, c);
        return c;
    }
    /** setStackDisplayName */
    public ItemStack func_151001_c(java.lang.String name) { func_190925_c("display").func_74778_a("Name", name); return this; }
    /** clearCustomName: drops display.Name, then display and the tag if left empty */
    public void func_135074_t() {
        legacybridge.v1122.net.minecraft.nbt.NBTTagCompound d = func_179543_a("display");
        if (d == null) return;
        d.func_82580_o("Name");
        if (d.func_82582_d()) field_77990_d.func_82580_o("display");
        if (field_77990_d.func_82582_d()) field_77990_d = null;
    }
    /** hasDisplayName */
    public boolean func_82837_s() { legacybridge.v1122.net.minecraft.nbt.NBTTagCompound d = func_179543_a("display"); return d != null && d.func_150297_b("Name", 8); }
    /** setRepairCost */
    public void func_82841_c(int p0) {
        if (field_77990_d == null) field_77990_d = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        field_77990_d.func_74768_a("RepairCost", p0);
    }
    /** getAttributeModifiers: the stack's own "AttributeModifiers" list if it has one, else the item's */
    public com.google.common.collect.Multimap func_111283_C(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot p0) {
        if (field_77990_d == null || !field_77990_d.func_150297_b("AttributeModifiers", 9)) return func_77973_b().getAttributeModifiers(p0, this);
        var map = com.google.common.collect.HashMultimap.<String, legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier>create();
        var list = field_77990_d.func_150295_c("AttributeModifiers", 10);
        for (int i = 0; i < list.func_74745_c(); i++) {
            var e = list.func_150305_b(i);
            long most = e.func_74763_f("UUIDMost"), least = e.func_74763_f("UUIDLeast");
            int op = e.func_74762_e("Operation");
            if (most == 0 || least == 0 || op < 0 || op > 2 || e.func_74779_i("Name").isEmpty()) continue; // 1.12.2 skips broken ones too
            if (e.func_150297_b("Slot", 8) && !e.func_74779_i("Slot").equals(p0.func_188450_d())) continue;
            map.put(e.func_74779_i("AttributeName"), new legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier(new java.util.UUID(most, least), e.func_74779_i("Name"), e.func_74769_h("Amount"), op));
        }
        return map;
    }
    // ---- added by tools/stubgen --merge
    /** setTagInfo */
    public void func_77983_a(java.lang.String key, legacybridge.v1122.net.minecraft.nbt.NBTBase value) {
        if (field_77990_d == null) func_77982_d(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
        field_77990_d.func_74782_a(key, value);
    }
    /** Forge's equality for syncing: same item, count, damage and share tag. */
    public static boolean areItemStacksEqualUsingNBTShareTag(legacybridge.v1122.net.minecraft.item.ItemStack a, legacybridge.v1122.net.minecraft.item.ItemStack b) {
        if (a.func_190926_b() || b.func_190926_b()) return a.func_190926_b() && b.func_190926_b();
        if (a.func_77973_b() != b.func_77973_b() || a.func_190916_E() != b.func_190916_E() || a.func_77960_j() != b.func_77960_j()) return false;
        var ta = a.func_77973_b().getNBTShareTag(a);
        var tb = b.func_77973_b().getNBTShareTag(b);
        return ta == null ? tb == null : ta.equals(tb);
    }
    // ---- added by tools/stubgen --merge
    public static java.text.DecimalFormat field_111284_a = new java.text.DecimalFormat("#.##");
    /** areItemsEqualIgnoreDurability */
    public static boolean func_185132_d(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.item.ItemStack p1) { return p0 == p1 || !p0.func_190926_b() && !p1.func_190926_b() && p0.func_185136_b(p1); }
    /** isItemEnchantable */
    public boolean func_77956_u() { return func_77973_b().func_77616_k(this) && !func_77948_v(); }
    /** getRepairCost */
    public int func_82838_A() { return field_77990_d != null && field_77990_d.func_150297_b("RepairCost", 3) ? field_77990_d.func_74762_e("RepairCost") : 0; }
    /** isItemEqualIgnoreDurability */
    public boolean func_185136_b(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return !func_77984_f() ? func_77969_a(p0) : !p0.func_190926_b() && field_151002_e == p0.field_151002_e; }
    /** updateAnimation: the item's onUpdate, every tick in an inventory */
    public void func_77945_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.entity.Entity p1, int p2, boolean p3) {
        if (field_77992_b > 0) field_77992_b--;
        if (!func_190926_b()) func_77973_b().func_77663_a(this, p0, p1, p2, p3);
    }
    /** Forge's onItemUseFirst: the item's */
    public legacybridge.v1122.net.minecraft.util.EnumActionResult onItemUseFirst(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p0, legacybridge.v1122.net.minecraft.world.World p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, legacybridge.v1122.net.minecraft.util.EnumHand p3, legacybridge.v1122.net.minecraft.util.EnumFacing p4, float p5, float p6, float p7) {
        return func_190926_b() ? legacybridge.v1122.net.minecraft.util.EnumActionResult.PASS : func_77973_b().onItemUseFirst(p0, p1, p2, p4, p5, p6, p7, p3);
    }
}
