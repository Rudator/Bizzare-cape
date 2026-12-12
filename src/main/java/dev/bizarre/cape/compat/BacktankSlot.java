package dev.bizarre.cape.compat;

import net.neoforged.fml.ModList;

/**
 * The "backtank" Curios slot, which only exists when Create is installed (see
 * data/bizarre_cape/curios). It holds Create backtanks and, with Create: Octo Arms, Tentacle Rigs,
 * and is drawn on the belt instead of the back. Create already takes air from backtanks in any
 * Curios slot, so the slot needs no code of its own to work.
 */
public final class BacktankSlot {
    public static final String ID = "backtank";

    private BacktankSlot() {
    }

    /** Whether the slot exists: Create provides the backtanks, Curios (or Accessories' Curios layer) the slot. */
    public static boolean present() {
        ModList mods = ModList.get();
        return mods.isLoaded("create") && mods.isLoaded("curios");
    }
}
