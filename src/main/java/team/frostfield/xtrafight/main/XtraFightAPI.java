package team.frostfield.xtrafight.main;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModContainer;
import org.jetbrains.annotations.ApiStatus;
import team.frostfield.xtrafight.cls.logging.Logger;
import team.frostfield.xtrafight.events.bus.ModBus;
import team.frostfield.xtrafight.events.listener.DispatchBus;

public sealed interface XtraFightAPI permits XtraFightAPIMod {
    String MOD_ID = "xtrafight";
    String MOD_NAME = "XtraFight";
    Logger LOGGER = Logger.getLogger(MOD_NAME);
    @ApiStatus.Experimental
    DispatchBus DISPATCH_BUS = new DispatchBus(MOD_ID);

    static XtraFightAPI getInstance() {
        return XtraFightAPIMod.instance;
    }

    ModContainer getModContainer();

    ModBus getModBus();

    boolean isDeveloperEnvironment();

    ResourceLocation identifier(String path);

}
