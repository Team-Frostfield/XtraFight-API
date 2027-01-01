package team.frostfield.xtrafight.events.xtrafight.dispatch;

import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.ApiStatus.Internal;
import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.impls.ParameterizedEvent;
import team.frostfield.xtrafight.events.listener.EventKey;
import team.frostfield.xtrafight.main.XtraFightAPI;

// Used on @SubscribeEvent to dispatch it anywhere, no specific methods needed
public class DispatchingEvent extends DispatchEvent implements ParameterizedEvent {
    private DispatchingEvent() {}
    public static final EventKey<DispatchingEvent, DispatchingParams> KEY = EventKey.of(DispatchingEvent.class, DispatchingParams.class);

    @Override
    public boolean canBeOverwritten() {
        return false;
    }

    @FunctionalInterface
    public interface DispatchingParams extends EventParameters {
        void onDispatch();
    }

    @Internal
    public static void postEvent() {
        DispatchingEvent instance = new DispatchingEvent();
        NeoForge.EVENT_BUS.post(instance);
        ModLoader.postEvent(instance);
        XtraFightAPI.DISPATCH_BUS.postParameters(KEY, DispatchingParams::onDispatch);
    }

}
