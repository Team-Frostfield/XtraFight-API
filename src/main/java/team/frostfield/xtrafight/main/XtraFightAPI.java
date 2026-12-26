package team.frostfield.xtrafight.main;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModContainer;
import team.frostfield.xtrafight.cls.logging.Logger;
import team.frostfield.xtrafight.events.bus.ModBus;
import team.frostfield.xtrafight.events.dispatch.dispatchers.EventDispatch;

public sealed interface XtraFightAPI permits XtraFightAPIMod {
    String MOD_ID = "xtrafight";
    String MOD_NAME = "XtraFight-API";
    Logger LOGGER = Logger.getLogger(MOD_NAME);
    EventDispatch<?> EVENT_DISPATCHER = EventDispatch.createDispatchable();

    static XtraFightAPI getInstance() {
        return XtraFightAPIMod.instance;
    }

    ModContainer getModContainer();

    ModBus getModBus();

    boolean isDeveloperEnvironment();

    ResourceLocation identifier(String path);

}
