package team.frostfield.xtrafight.events.listener;

import org.jetbrains.annotations.ApiStatus;
import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.impls.ParameterizedEvent;

import java.util.Objects;

/**
 * Type-safe binding between a {@link ParameterizedEvent} and its {@link EventParameters} contract.
 * Prevents callers from pairing one event class with another event's parameter type.
 */
@ApiStatus.Experimental
public class EventKey<T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> {

    private final Class<T> eventclass;
    private final Class<P> paramsClass;

    public EventKey(
            Class<T> eventClass,
            Class<P> paramsClass
    ) {
        this.eventclass = eventClass;
        this.paramsClass = paramsClass;
        Objects.requireNonNull(eventClass, "eventClass cannot be null!");
        Objects.requireNonNull(paramsClass, "paramsClass cannot be null!");
    }

    public static <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> EventKey<T, P> of(
            Class<T> eventClass,
            Class<P> paramsClass
    ) {
        return new EventKey<>(eventClass, paramsClass);
    }

    public Class<P> getParamsClass() {
        return this.paramsClass;
    }

    public Class<T> getEventclass() {
        return this.eventclass;
    }
}