package dev.muon.dynamic_difficulty.item;

/**
 * Level-up items are intentionally not registered in the Fabric build.
 * The leveling system remains active; mobs gain levels through normal gameplay.
 */
public final class ModItemsFabric {
    private ModItemsFabric() {}

    public static void init() {
        // Intentionally empty: level-up items are disabled in this fork.
    }
}
