package team.frostfield.xtrafight.utils.managers;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.NotNull;
import team.frostfield.xtrafight.cls.logging.Logger;
import team.frostfield.xtrafight.cls.maps.BasicHashMap;
import team.frostfield.xtrafight.cls.maps.BasicMap;
import team.frostfield.xtrafight.compat.plugin.CompatibilityPlugin;
import team.frostfield.xtrafight.events.bus.ModBus;
import team.frostfield.xtrafight.events.bus.NeoBus;
import team.frostfield.xtrafight.shared.XtraFightAPISharedConstants;
import team.frostfield.xtrafight.utils.StringUtils;
import team.frostfield.xtrafight.utils.code.AccessType;
import team.frostfield.xtrafight.utils.code.CodeUtils;

public final class CompatibilityPluginsManager {
    static final Logger LOGGER = Logger.getLogger(CompatibilityPluginsManager.class.getSimpleName());
    /**
     * Stores the plugin instance by the mod-id, similar to {@link ModList#getModContainerById(String)}.
    */
    private static final BasicMap<String, CompatibilityPlugin> PLUGIN_BY_MOD_ID = new BasicHashMap<>();

    /**
     * Register a new plugin from this method, called in the mod's constructor preferably.
     * To make a new instance of a {@link ModBus}, use {@link ModBus#from(IEventBus)} in your mod's constructor.
     * @param modBus The mod bus instance in your mod's constructor.
     * @param pluginClasses The array of the plugins needed to load.
     */
    @SafeVarargs
    public static void registerPlugins(@NotNull ModBus modBus, Class<? extends CompatibilityPlugin>... pluginClasses) {
        for (Class<? extends CompatibilityPlugin> pluginClass : pluginClasses) {
            String simpleName = pluginClass.getSimpleName();
            CompatibilityPlugin plugin = null;
            try {
                plugin = CodeUtils.newEmptyInstance(pluginClass, AccessType.DECLARED);
                if (StringUtils.isInvalid(plugin.getTargetModID())) {
                    LOGGER.error("Mod-ID for plugin {} is invalid!", simpleName);
                    // We skip the current one, and continue the loop for the rest
                    continue;
                }
                if (ModList.get().isLoaded(plugin.getTargetModID())) {
                    if (plugin.isClientOnly()) {
                        if (!XtraFightAPISharedConstants.isLogicalClient()) {
                            LOGGER.info("Skipped plugin: [{}], not a client environment!", pluginClass);
                            PLUGIN_BY_MOD_ID.removeIfPresent(plugin.getTargetModID(), plugin);
                            continue;
                        }
                    }
                    plugin.onInitialize(NeoBus.EVENT_BUS, modBus);
                }

                PLUGIN_BY_MOD_ID.put(plugin.getTargetModID(), plugin);
                LOGGER.info("Initialized Compatibility Plugin for mod-id: [{}]", plugin.getTargetModID());
            } catch (Exception e) {
                // Remove, an exception was caught while loading the plugins
                if (plugin != null) {
                    PLUGIN_BY_MOD_ID.removeIfPresent(plugin.getTargetModID(), plugin);
                }
                LOGGER.error("Failed to initialize plugin [{}], {}", pluginClass.getName(), e);
                e.printStackTrace();
            }
        }
    }

    /**
     *
     * @param modID The targeted plugin mod-ID.
     * @return {@code true} if the plugin was loaded for that mod, along with the mod being loaded itself.
     */
    public static boolean isPluginLoadedFor(String modID) {
        return PLUGIN_BY_MOD_ID.containsKey(modID);
    }

    /**
     *
     * @param modID The targeted plugin mod-ID.
     * @return The instance of the plugin provided by its ID.
     */
    public static CompatibilityPlugin getPluginByID(String modID) {
        return PLUGIN_BY_MOD_ID.get(modID);
    }
}