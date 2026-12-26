package team.frostfield.xtrafight.compat.plugin;

import team.frostfield.xtrafight.events.bus.ModBus;
import team.frostfield.xtrafight.events.bus.NeoBus;
import team.frostfield.xtrafight.utils.managers.CompatibilityPluginsManager;

/**
 * A custom compatibility API provided for mods that require manual compatibility.
 * @see CompatibilityPluginsManager
 */
public interface CompatibilityPlugin {
    // The target for the compatibility, if not present, it will not initialize the plugin
    String getTargetModID();

    // ONLY runs on the client side if the compatibility is client-side
    boolean isClientOnly();

    void onInitialize(NeoBus neoBus, ModBus modBus);
}
