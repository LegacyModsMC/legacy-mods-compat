package legacybridge.v1122.mezz.jei.api.gui;

/**
 * JEI 4.x's 3x3 grid filler. A plugin asks for it in register(), so it must exist; only crafting-table category wrappers
 * call it, and those are not bridged (the legacy recipes show as modern crafting recipes).
 * shortcut: no methods; add setInputs when a mod's own category calls it.
 */
public interface ICraftingGridHelper {}
