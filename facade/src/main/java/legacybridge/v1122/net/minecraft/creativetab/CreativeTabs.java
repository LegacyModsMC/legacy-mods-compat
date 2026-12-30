// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.creativetab;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class CreativeTabs {
    /** CREATIVE_TAB_ARRAY: vanilla's twelve by number, then the mods'. Declared first: the tabs below put themselves in it. */
    public static CreativeTabs[] field_78032_a = new CreativeTabs[12];
    private void addToArray() {
        if (index >= field_78032_a.length) field_78032_a = java.util.Arrays.copyOf(field_78032_a, index + 1);
        field_78032_a[index] = this;
    }
    // vanilla's tabs. shortcut: they have no icon of their own; the modern game draws its tabs itself
    public static CreativeTabs field_78030_b = new CreativeTabs(0, "buildingBlocks") {};
    public static CreativeTabs field_78031_c = new CreativeTabs(1, "decorations") {};
    public static CreativeTabs field_78028_d = new CreativeTabs(2, "redstone") {};
    public static CreativeTabs field_78029_e = new CreativeTabs(3, "transportation") {};
    public static CreativeTabs field_192395_m = new CreativeTabs(4, "hotbar") {};
    /** SEARCH: asked by mods that list every variant of an item (ore dictionary expansion); every item is in it */
    public static CreativeTabs field_78027_g = new CreativeTabs(5, "search") {};
    public static CreativeTabs field_78026_f = new CreativeTabs(6, "misc") {};
    public static CreativeTabs field_78035_l = field_78026_f; // MATERIALS, the same tab in 1.12.2
    public static CreativeTabs field_78039_h = new CreativeTabs(7, "food") {};
    public static CreativeTabs field_78040_i = new CreativeTabs(8, "tools") {};
    public static CreativeTabs field_78037_j = new CreativeTabs(9, "combat") {};
    public static CreativeTabs field_78038_k = new CreativeTabs(10, "brewing") {};
    public static CreativeTabs field_78036_m = new CreativeTabs(11, "inventory") {};
    public java.lang.String field_78034_o; // tabLabel
    private legacybridge.v1122.net.minecraft.item.ItemStack icon;
    /** A mod's creative tab; each legacy mod's items show in one modern tab, with this tab's icon (D15) */
    public CreativeTabs(java.lang.String label) { this.field_78034_o = label; index = field_78032_a.length; addToArray(); }
    /** getIconItemStack: the tab's icon, asked once (1.12.2) */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_151244_d() {
        if (icon == null) icon = func_78016_d();
        return icon;
    }
    /** getTabIconItem: the mod's subclass says */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_78016_d() { return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; }
    protected CreativeTabs() {}
    public CreativeTabs(int p0, java.lang.String p1) {
        this.index = p0;
        this.field_78034_o = p1;
        addToArray();
    }
    public static int getNextID() { return field_78032_a.length; }
    // ---- added by tools/stubgen --merge
    protected int index;
    /** getTabIndex */
    public int func_78021_a() { return index; }
    public java.lang.String func_78013_b() {
        return field_78034_o; // getTabLabel
    }
    public java.lang.String func_78024_c() {
        return "itemGroup." + func_78013_b(); // getTranslationKey
    }
    // ---- added by tools/stubgen --merge
    public void func_78018_a(legacybridge.v1122.net.minecraft.util.NonNullList p0) {
        for (Object o : legacybridge.v1122.net.minecraft.item.Item.field_150901_e) ((legacybridge.v1122.net.minecraft.item.Item) o).func_150895_a(this, p0); // displayAllRelevantItems
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.creativetab.CreativeTabs func_78025_a(java.lang.String p0) {
        legacybridge.facade.Stub.hit("CreativeTabs.func_78025_a(Ljava/lang/String;)Lnet/minecraft/creativetab/CreativeTabs;");
        return this;
    }
    public boolean hasSearchBar() {
        legacybridge.facade.Stub.hit("CreativeTabs.hasSearchBar()Z");
        return false;
    }
}
