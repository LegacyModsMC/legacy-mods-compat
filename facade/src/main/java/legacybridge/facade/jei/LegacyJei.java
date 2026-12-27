package legacybridge.facade.jei;

import legacybridge.facade.client.LegacyRender;
import legacybridge.facade.lifecycle.LegacyLifecycle;
import legacybridge.v1122.mezz.jei.api.*;
import legacybridge.v1122.mezz.jei.api.gui.*;
import legacybridge.v1122.mezz.jei.api.ingredients.IIngredients;
import legacybridge.v1122.mezz.jei.api.ingredients.IModIngredientRegistration;
import legacybridge.v1122.mezz.jei.api.recipe.*;
import legacybridge.v1122.mezz.jei.api.recipe.transfer.*;
import legacybridge.v1122.net.minecraft.client.Minecraft;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;

import java.util.*;

/**
 * JEI 4.x (1.12.2) as the legacy plugins saw it, recorded for the backend to hand to modern JEI: every
 * mod's {@code @JEIPlugin} is constructed and registers into this object (JEI's IModRegistry and helpers);
 * {@link #recipes()} then places each recipe in its category the JEI 4 way (handler or factory).
 * Drawables, ingredients and recipe layouts are JEI 4's, drawn through the legacy 2D drawing (LegacyRender).
 */
public final class LegacyJei implements legacybridge.v1122.mezz.jei.api.recipe.IRecipeCategoryRegistration, IModRegistry, IJeiHelpers, IGuiHelper, IRecipeTransferRegistry, IRecipeTransferHandlerHelper,
        ISubtypeRegistry, IModIngredientRegistration {
    public static final String PLUGIN = "Lmezz/jei/api/JEIPlugin;";
    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger("LegacyBridge");

    /** A recipe with its category's code and wrapper. */
    public record Recipe(IRecipeCategory<IRecipeWrapper> category, IRecipeWrapper wrapper) {}

    public final List<IModPlugin> plugins = new ArrayList<>();
    public final Map<String, IRecipeCategory<IRecipeWrapper>> categories = new LinkedHashMap<>();
    /** Category uid -> catalyst ingredients (legacy ItemStacks for the mods so far). */
    public final Map<String, List<Object>> catalysts = new LinkedHashMap<>();
    private final List<IRecipeHandler<Object>> handlers = new ArrayList<>();
    private final List<Object[]> factories = new ArrayList<>(); // {Class, IRecipeWrapperFactory, uid}
    private final List<Object> byHandler = new ArrayList<>();
    private final List<Object[]> byUid = new ArrayList<>(); // {recipe, uid}
    /** Recipes {@link #recipes()} could not place: no handler/factory, or a category no legacy plugin registered (e.g. vanilla crafting). */
    public int unplaced;

    /** Every constructed legacy mod's @JEIPlugin, run through JEI 4's start-up steps; what a failing plugin registered before failing is kept. */
    public static LegacyJei load() {
        LegacyJei jei = new LegacyJei();
        for (Class<?> c : LegacyLifecycle.annotatedClasses(PLUGIN)) {
            if (!IModPlugin.class.isAssignableFrom(c)) continue;
            try {
                jei.plugins.add((IModPlugin) c.getDeclaredConstructor().newInstance());
            } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
                LOG.warn("legacy JEI plugin {} could not be constructed", c.getName(), e);
            }
        }
        for (IModPlugin p : jei.plugins) {
            jei.step(p, "registerItemSubtypes", () -> p.registerItemSubtypes(jei));
            jei.step(p, "registerIngredients", () -> p.registerIngredients(jei));
            jei.step(p, "registerCategories", () -> p.registerCategories(jei));
            jei.step(p, "register", () -> p.register(jei));
        }
        return jei;
    }

    public void step(IModPlugin p, String what, Runnable r) {
        try {
            r.run();
        } catch (RuntimeException | LinkageError e) {
            // e.g. IC2's recipe-transfer handlers reach into JEI 4 internals (mezz.jei.startup), which nothing provides.
            LOG.warn("legacy JEI plugin {}: {} failed; keeping what it registered before", p.getClass().getName(), what, e);
        }
    }

    /** Every recorded recipe in its category, in registration order. */
    public List<Recipe> recipes() {
        List<Recipe> out = new ArrayList<>();
        unplaced = 0;
        for (Object r : byHandler) {
            IRecipeHandler<Object> h = handlers.stream().filter(x -> x.getRecipeClass().isInstance(r)).findFirst().orElse(null);
            try {
                if (h == null || !h.isRecipeValid(r)) { unplaced++; continue; }
                place(out, h.getRecipeWrapper(r), h.getRecipeCategoryUid(r));
            } catch (RuntimeException | LinkageError e) {
                unplaced++;
                LOG.debug("legacy JEI recipe {} not placed", r, e);
            }
        }
        for (Object[] e : byUid) {
            Object r = e[0];
            String uid = (String) e[1];
            @SuppressWarnings("unchecked")
            IRecipeWrapperFactory<Object> f = (IRecipeWrapperFactory<Object>) factories.stream()
                    .filter(x -> uid.equals(x[2]) && ((Class<?>) x[0]).isInstance(r)).map(x -> x[1]).findFirst().orElse(null);
            try {
                place(out, f != null ? f.getRecipeWrapper(r) : r instanceof IRecipeWrapper w ? w : null, uid);
            } catch (RuntimeException | LinkageError ex) {
                unplaced++;
                LOG.debug("legacy JEI recipe {} not placed", r, ex);
            }
        }
        return out;
    }

    private void place(List<Recipe> out, IRecipeWrapper w, String uid) {
        IRecipeCategory<IRecipeWrapper> c = categories.get(uid);
        if (w == null || c == null) unplaced++;
        else out.add(new Recipe(c, w));
    }

    // ---- IModRegistry
    @Override public IJeiHelpers getJeiHelpers() { return this; }
    @SuppressWarnings("unchecked")
    @Override public void addRecipeCategories(IRecipeCategory... cs) { for (IRecipeCategory c : cs) categories.putIfAbsent(c.getUid(), c); }
    @SuppressWarnings("unchecked")
    @Override public void addRecipeHandlers(IRecipeHandler... hs) { for (IRecipeHandler h : hs) handlers.add(h); }
    @Override public void addRecipes(Collection recipes) { byHandler.addAll(recipes); }
    @Override public void addRecipes(Collection<?> recipes, String uid) { for (Object r : recipes) byUid.add(new Object[]{r, uid}); }
    @Override public <T> void handleRecipes(Class<T> c, IRecipeWrapperFactory<T> f, String uid) { factories.add(new Object[]{c, f, uid}); }
    @Override public void addRecipeCategoryCraftingItem(ItemStack stack, String... uids) { addRecipeCatalyst(stack, uids); }
    @Override public void addRecipeCatalyst(Object ingredient, String... uids) {
        for (String uid : uids) catalysts.computeIfAbsent(uid, k -> new ArrayList<>()).add(ingredient);
    }
    @Override public IRecipeTransferRegistry getRecipeTransferRegistry() { return this; }
    // shortcut: extra window areas are unused (modern JEI asks the modern screen); wire them to IGuiContainerHandler if JEI's list covers a mod's side tabs
    @Override public void addAdvancedGuiHandlers(legacybridge.v1122.mezz.jei.api.gui.IAdvancedGuiHandler<?>... handlers) {}

    /** Ingredients the plugins hide from JEI's list (UniDict's duplicate metals); the backend removes them from modern JEI. */
    public final List<Object> hidden = new ArrayList<>();
    private final legacybridge.v1122.mezz.jei.api.ingredients.IIngredientBlacklist ingredientBlacklist = new legacybridge.v1122.mezz.jei.api.ingredients.IIngredientBlacklist() {
        @Override public <V> void addIngredientToBlacklist(V ingredient) { if (!isIngredientBlacklisted(ingredient)) hidden.add(ingredient); }
        @Override public <V> void removeIngredientFromBlacklist(V ingredient) { hidden.removeIf(h -> same(h, ingredient)); }
        @Override public <V> boolean isIngredientBlacklisted(V ingredient) { return hidden.stream().anyMatch(h -> same(h, ingredient)); }
        private static boolean same(Object a, Object b) { return a instanceof ItemStack x && b instanceof ItemStack y ? ItemStack.func_77989_b(x, y) : a.equals(b); }
    };
    private final IItemBlacklist itemBlacklist = new IItemBlacklist() {
        @Override public void addItemToBlacklist(ItemStack stack) { ingredientBlacklist.addIngredientToBlacklist(stack); }
        @Override public void removeItemFromBlacklist(ItemStack stack) { ingredientBlacklist.removeIngredientFromBlacklist(stack); }
        @Override public boolean isItemBlacklisted(ItemStack stack) { return ingredientBlacklist.isIngredientBlacklisted(stack); }
    };
    @Override public legacybridge.v1122.mezz.jei.api.ingredients.IIngredientBlacklist getIngredientBlacklist() { return ingredientBlacklist; }
    @Override public IItemBlacklist getItemBlacklist() { return itemBlacklist; }

    // ---- helpers. shortcut: recipe transfer (JEI's "+" button) is run by the backend (LegacyJeiTransfer).
    @Override public IGuiHelper getGuiHelper() { return this; }
    private final legacybridge.v1122.mezz.jei.startup.StackHelper stackHelper = new legacybridge.v1122.mezz.jei.startup.StackHelper();
    /** JEI 4's own class (IC2 casts to it) */
    @Override public IStackHelper getStackHelper() { return stackHelper; }
    @Override public IRecipeTransferHandlerHelper recipeTransferHandlerHelper() { return this; }
    /** Recipe transfer handlers, by category uid ("minecraft.crafting" or a legacy category); the backend registers them with modern JEI. */
    public final Map<String, List<IRecipeTransferHandler<?>>> transferHandlers = new LinkedHashMap<>();
    @Override public void addRecipeTransferHandler(IRecipeTransferHandler<?> handler, String uid) { if (handler != null && uid != null) transferHandlers.computeIfAbsent(uid, k -> new ArrayList<>()).add(handler); }
    @Override public <C extends legacybridge.v1122.net.minecraft.inventory.Container> void addRecipeTransferHandler(IRecipeTransferInfo<C> info) {
        addRecipeTransferHandler(new legacybridge.v1122.mezz.jei.transfer.BasicRecipeTransferHandler<>(stackHelper, this, info), info.getRecipeCategoryUid());
    }
    /** JEI 4's slot-range form (ProjectE's philosopher's stone, BuildCraft's assembly table): the recipe goes into slots [rs, rs+rc) from [is, is+ic). */
    @SuppressWarnings("unchecked")
    @Override public void addRecipeTransferHandler(Class<? extends legacybridge.v1122.net.minecraft.inventory.Container> c, String uid, int rs, int rc, int is, int ic) {
        addRecipeTransferHandler(new IRecipeTransferInfo<legacybridge.v1122.net.minecraft.inventory.Container>() {
            @Override public Class<legacybridge.v1122.net.minecraft.inventory.Container> getContainerClass() { return (Class<legacybridge.v1122.net.minecraft.inventory.Container>) c; }
            @Override public String getRecipeCategoryUid() { return uid; }
            @Override public boolean canHandle(legacybridge.v1122.net.minecraft.inventory.Container container) { return true; }
            @Override public List<legacybridge.v1122.net.minecraft.inventory.Slot> getRecipeSlots(legacybridge.v1122.net.minecraft.inventory.Container container) { return slots(container, rs, rc); }
            @Override public List<legacybridge.v1122.net.minecraft.inventory.Slot> getInventorySlots(legacybridge.v1122.net.minecraft.inventory.Container container) { return slots(container, is, ic); }
        });
    }
    private static List<legacybridge.v1122.net.minecraft.inventory.Slot> slots(legacybridge.v1122.net.minecraft.inventory.Container c, int start, int count) {
        List<legacybridge.v1122.net.minecraft.inventory.Slot> out = new ArrayList<>(count);
        for (int i = start; i < start + count; i++) out.add(c.func_75139_a(i));
        return out;
    }
    /** What tells an item's variants apart, by item; the backend registers them with modern JEI. */
    public final Map<legacybridge.v1122.net.minecraft.item.Item, ISubtypeInterpreter> subtypes = new LinkedHashMap<>();
    @Override public void registerSubtypeInterpreter(legacybridge.v1122.net.minecraft.item.Item item, ISubtypeInterpreter interpreter) { if (item != null && interpreter != null) subtypes.putIfAbsent(item, interpreter); }
    @Override public IRecipeTransferError createInternalError() { return () -> IRecipeTransferError.Type.INTERNAL; }
    @Override public IRecipeTransferError createUserErrorWithTooltip(String message) { return () -> IRecipeTransferError.Type.USER; }
    @Override public IRecipeTransferError createUserErrorForSlots(String message, Collection<Integer> slots) { return () -> IRecipeTransferError.Type.USER; }

    // ---- IGuiHelper: texture regions (JEI 4's DrawableResource) and their animation
    @Override public IDrawableStatic createDrawable(legacybridge.v1122.net.minecraft.util.ResourceLocation rl, int u, int v, int w, int h) {
        return createDrawable(rl, u, v, w, h, 0, 0, 0, 0);
    }
    @Override public IDrawableStatic createDrawable(legacybridge.v1122.net.minecraft.util.ResourceLocation rl, int u, int v, int w, int h, int texW, int texH) {
        return new Texture(texture(rl), u, v, w, h, texW, texH, 0, 0, 0, 0);
    }
    @Override public IDrawableStatic createDrawable(legacybridge.v1122.net.minecraft.util.ResourceLocation rl, int u, int v, int w, int h, int top, int bottom, int left, int right) {
        return new Texture(texture(rl), u, v, w, h, 256, 256, top, bottom, left, right);
    }
    @Override public legacybridge.v1122.mezz.jei.api.gui.IDrawableBuilder drawableBuilder(legacybridge.v1122.net.minecraft.util.ResourceLocation rl, int u, int v, int w, int h) {
        return new legacybridge.v1122.mezz.jei.api.gui.IDrawableBuilder() {
            int tw = 256, th = 256;
            @Override public legacybridge.v1122.mezz.jei.api.gui.IDrawableBuilder setTextureSize(int textureWidth, int textureHeight) { tw = textureWidth; th = textureHeight; return this; }
            @Override public IDrawableStatic build() { return createDrawable(rl, u, v, w, h, tw, th); }
        };
    }
    @Override public IDrawableStatic createBlankDrawable(int w, int h) {
        return new IDrawableStatic() {
            @Override public int getWidth() { return w; }
            @Override public int getHeight() { return h; }
            @Override public void draw(Minecraft mc, int x, int y) {}
            @Override public void draw(Minecraft mc, int x, int y, int mt, int mb, int ml, int mr) {}
        };
    }
    @Override public IDrawableAnimated createAnimatedDrawable(IDrawableStatic d, int ticksPerCycle, IDrawableAnimated.StartDirection dir, boolean inverted) {
        return new Animated(d, ticksPerCycle, dir, inverted);
    }

    @Override public ITickTimer createTickTimer(int ticksPerCycle, int maxValue, boolean countDown) {
        return new ITickTimer() {
            @Override public int getValue() { return animationMask(System.currentTimeMillis() / 50, ticksPerCycle, maxValue, !countDown); }
            @Override public int getMaxValue() { return maxValue; }
        };
    }

    private static String texture(legacybridge.v1122.net.minecraft.util.ResourceLocation rl) {
        return rl.func_110624_b() + ":" + rl.func_110623_a().toLowerCase(Locale.ROOT);
    }

    record Texture(String texture, int u, int v, int w, int h, int texW, int texH, int top, int bottom, int left, int right) implements IDrawableStatic {
        @Override public int getWidth() { return w + left + right; }
        @Override public int getHeight() { return h + top + bottom; }
        @Override public void draw(Minecraft mc, int x, int y) { draw(mc, x, y, 0, 0, 0, 0); }
        @Override public void draw(Minecraft mc, int x, int y, int mt, int mb, int ml, int mr) {
            var d = LegacyRender.draw();
            int dw = w - ml - mr, dh = h - mt - mb;
            if (d == null || dw <= 0 || dh <= 0) return;
            int x0 = x + left + ml, y0 = y + top + mt;
            d.blit(texture, x0, y0, x0 + dw, y0 + dh, (u + ml) / (double) texW, (v + mt) / (double) texH,
                    (u + ml + dw) / (double) texW, (v + mt + dh) / (double) texH, 0xFFFFFFFF);
        }
    }

    /** JEI 4's DrawableAnimated: the region uncovers over ticksPerCycle game ticks from startDirection (covers, when inverted). */
    record Animated(IDrawableStatic d, int ticksPerCycle, IDrawableAnimated.StartDirection dir, boolean inverted) implements IDrawableAnimated {
        @Override public int getWidth() { return d.getWidth(); }
        @Override public int getHeight() { return d.getHeight(); }
        @Override public void draw(Minecraft mc, int x, int y) {
            boolean vertical = dir == StartDirection.TOP || dir == StartDirection.BOTTOM;
            int max = vertical ? getHeight() : getWidth();
            int value = animationMask(System.currentTimeMillis() / 50, ticksPerCycle, max, inverted);
            d.draw(mc, x, y, dir == StartDirection.BOTTOM ? value : 0, dir == StartDirection.TOP ? value : 0,
                    dir == StartDirection.RIGHT ? value : 0, dir == StartDirection.LEFT ? value : 0);
        }
    }

    /** Pixels an animated drawable hides at this tick: from max down to 0 over a cycle (0 up to max when inverted). */
    public static int animationMask(long tick, int ticksPerCycle, int max, boolean inverted) {
        int cycle = Math.max(1, ticksPerCycle);
        int shown = (int) Math.min(max, (tick % cycle) * (max + 1) / cycle);
        return inverted ? shown : max - shown;
    }

    // ---- what a legacy category's setRecipe fills in
    public static class Ingredients implements IIngredients {
        public final Map<Class<?>, List<List<?>>> inputs = new LinkedHashMap<>(), outputs = new LinkedHashMap<>();
        @Override public <T> void setInput(Class<? extends T> c, T x) { inputs.put(c, List.of(Collections.singletonList(x))); }
        @Override public <T> void setInputs(Class<? extends T> c, List<T> xs) { inputs.put(c, eachAlone(xs)); }
        @Override public <T> void setInputLists(Class<? extends T> c, List<List<T>> xs) { inputs.put(c, new ArrayList<>(xs)); }
        @Override public <T> void setOutput(Class<? extends T> c, T x) { outputs.put(c, List.of(Collections.singletonList(x))); }
        @Override public <T> void setOutputs(Class<? extends T> c, List<T> xs) { outputs.put(c, eachAlone(xs)); }
        @Override public <T> void setOutputLists(Class<? extends T> c, List<List<T>> xs) { outputs.put(c, new ArrayList<>(xs)); }
        @SuppressWarnings("unchecked") @Override public <T> List<List<T>> getInputs(Class<? extends T> c) { return (List<List<T>>) (List<?>) inputs.getOrDefault(c, List.of()); }
        @SuppressWarnings("unchecked") @Override public <T> List<List<T>> getOutputs(Class<? extends T> c) { return (List<List<T>>) (List<?>) outputs.getOrDefault(c, List.of()); }
        private static List<List<?>> eachAlone(List<?> xs) {
            List<List<?>> out = new ArrayList<>();
            for (Object x : xs) out.add(Collections.singletonList(x));
            return out;
        }
    }

    /** One slot as the legacy layout placed it: x, y are the slot's top-left (an item draws at x+1, y+1). */
    public static final class Slot<T> implements IGuiIngredient<T> {
        public boolean input;
        public int x, y, width = 18, height = 18, capacity;
        public List<T> all = List.of();
        @Override public T getDisplayedIngredient() { return all.isEmpty() ? null : all.get(0); }
        @Override public List<T> getAllIngredients() { return all; }
        @Override public boolean isInput() { return input; }
        final List<ITooltipCallback<T>> callbacks; // the group's: a callback added after the slot counts too
        Slot(List<ITooltipCallback<T>> callbacks) { this.callbacks = callbacks; }
        /** The slot's tooltip lines after the mod's callbacks changed them; the same list when there are none. */
        public List<String> tooltip(int index, T ingredient, List<String> lines) {
            if (callbacks.isEmpty() || lines.isEmpty()) return lines;
            List<String> out = new ArrayList<>(lines);
            for (var c : callbacks) c.onTooltip(index, input, ingredient, out);
            return out;
        }
        void set(List<T> xs) { all = xs == null ? List.of() : xs.stream().filter(Objects::nonNull).toList(); }
    }

    public static final class Layout implements IRecipeLayout {
        public final Map<Integer, Slot<ItemStack>> items = new TreeMap<>();
        public final Map<Integer, Slot<FluidStack>> fluids = new TreeMap<>();
        private final List<ITooltipCallback<ItemStack>> itemCallbacks = new ArrayList<>();
        private final List<ITooltipCallback<FluidStack>> fluidCallbacks = new ArrayList<>();
        private final IGuiItemStackGroup itemGroup = new IGuiItemStackGroup() {
            @Override public void init(int i, boolean input, int x, int y) { Slot<ItemStack> s = items.computeIfAbsent(i, k -> new Slot<>(itemCallbacks)); s.input = input; s.x = x; s.y = y; }
            @Override public void set(int i, List<ItemStack> xs) { items.computeIfAbsent(i, k -> new Slot<>(itemCallbacks)).set(xs); }
            @Override public void set(int i, ItemStack x) { set(i, Collections.singletonList(x)); }
            @Override public void addTooltipCallback(ITooltipCallback<ItemStack> c) { itemCallbacks.add(c); }
            @Override public Map<Integer, ? extends IGuiIngredient<ItemStack>> getGuiIngredients() { return items; }
        };
        private final IGuiFluidStackGroup fluidGroup = new IGuiFluidStackGroup() {
            @Override public void init(int i, boolean input, int x, int y, int w, int h, int capacity, boolean showCapacity, IDrawable overlay) {
                Slot<FluidStack> s = fluids.computeIfAbsent(i, k -> new Slot<>(fluidCallbacks));
                s.input = input; s.x = x; s.y = y; s.width = w; s.height = h; s.capacity = capacity;
            }
            @Override public void set(int i, List<FluidStack> xs) { fluids.computeIfAbsent(i, k -> new Slot<>(fluidCallbacks)).set(xs); }
            @Override public void set(int i, FluidStack x) { set(i, Collections.singletonList(x)); }
            @Override public void addTooltipCallback(ITooltipCallback<FluidStack> c) { fluidCallbacks.add(c); }
            @Override public Map<Integer, ? extends IGuiIngredient<FluidStack>> getGuiIngredients() { return fluids; }
        };
        @Override public IGuiItemStackGroup getItemStacks() { return itemGroup; }
        @Override public IGuiFluidStackGroup getFluidStacks() { return fluidGroup; }
    }

    /** Runs the legacy category's setRecipe for a recipe, as JEI 4 did when showing it. */
    public static Layout layout(Recipe r) {
        Ingredients ingredients = new Ingredients();
        r.wrapper().getIngredients(ingredients);
        Layout layout = new Layout();
        r.category().setRecipe(layout, r.wrapper(), ingredients);
        return layout;
    }
}
