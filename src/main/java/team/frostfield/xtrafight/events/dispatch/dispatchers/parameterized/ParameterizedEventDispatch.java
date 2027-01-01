package team.frostfield.xtrafight.events.dispatch.dispatchers.parameterized;

import org.jetbrains.annotations.ApiStatus.Experimental;
import team.frostfield.xtrafight.cls.functions.Action;
import team.frostfield.xtrafight.cls.lists.BasicArrayList;
import team.frostfield.xtrafight.cls.lists.BasicList;
import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.EventDispatch;
import team.frostfield.xtrafight.events.dispatch.dispatchers.entires.ParameterizedListenerEntry;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventPriority;
import team.frostfield.xtrafight.events.dispatch.dispatchers.impls.ParameterizedEvent;
import team.frostfield.xtrafight.events.dispatch.side.EventSide;
import team.frostfield.xtrafight.events.listener.DispatchBus;
import team.frostfield.xtrafight.events.listener.EventKey;
import team.frostfield.xtrafight.main.XtraFightAPI;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

@Experimental
public class ParameterizedEventDispatch<T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> extends EventDispatch<T> {
    protected final BasicList<ParameterizedListenerEntry<P>> parameterizedEntries = new BasicArrayList<>();
    protected P parameters;

    protected ParameterizedEventDispatch() {
        super(EventSide.BOTH);
    }

    protected ParameterizedEventDispatch(EventSide side) {
        super(side);
    }

    public static <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> ParameterizedEventDispatch<T, P> createParameterized() {
        return new ParameterizedEventDispatch<>();
    }

    public static <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> ParameterizedEventDispatch<T, P> createParameterized(EventSide side) {
        return new ParameterizedEventDispatch<>(side);
    }

    public ParameterizedEventDispatch<T, P> dispatchParameters(P listener) {
        return this.dispatchParameters(listener, EventPriority.MIDDLE);
    }

    public ParameterizedEventDispatch<T, P> dispatchParameters(P listener, EventPriority priority) {
        Objects.requireNonNull(listener, "Listener cannot be null");

        if (priority.is(EventPriority.OVERWRITE) && this.event != null) {
            if (!this.event.canBeOverwritten()) {
                XtraFightAPI.LOGGER.error("Cannot override event {}, not overridable!", this.event.getEventClsName());
                return this;
            }
            this.parameterizedEntries.removeIf(entry -> entry.notOverwritePriority() && this.event.canBeOverwritten());
        }

        int sequence = this.sequenceGenerator.incrementAndGet();
        this.parameterizedEntries.add(new ParameterizedListenerEntry<>(listener, priority, sequence));

        this.parameterizedEntries.sort(
                Comparator.<ParameterizedListenerEntry<P>>comparingInt(ParameterizedListenerEntry::ordinal)
                        .reversed()
                        .thenComparingInt(ParameterizedListenerEntry::sequence)
        );

        return this;
    }

    @SuppressWarnings("unchecked")
    public void postParameters(Action<P> action) {
        Objects.requireNonNull(action, "Action cannot be null");
        if (!this.side.shouldDispatch()) {
            return;
        }

        List<ParameterizedListenerEntry<P>> combined = new ArrayList<>(this.getParameterizedEntries());
        if (!combined.isEmpty() && this.parameters == null) {
            this.parameters = combined.getFirst().params();
        }

        if (this.event != null && this.parameters != null) {
            EventKey<T, P> key = EventKey.of((Class<T>) this.event.getClass(), (Class<P>) this.parameters.getClass());
            for (ParameterizedListenerEntry<P> busEntry : DispatchBus.getParameterListenersFor(key, this.side)) {
                if (!combined.contains(busEntry)) {
                    combined.add(busEntry);
                }
            }

            combined.sort(
                    Comparator.<ParameterizedListenerEntry<P>>comparingInt(ParameterizedListenerEntry::ordinal)
                            .reversed()
                            .thenComparingInt(ParameterizedListenerEntry::sequence)
            );
        }

        for (ParameterizedListenerEntry<P> entry : combined) {
            this.parameters = entry.params();
            action.act(this.parameters);
        }
    }

    public void postWithParams(T dispatchableEvent, Action<P> params) {
        super.postEvent(dispatchableEvent);
        this.postParameters(params);
    }

    public boolean postWithParamsAndCheckCanceled(T dispatchableEvent, Action<P> params) {
        return super.postAndCheckCanceled(dispatchableEvent) && this.postAndCheckCanceled(predict -> {
            this.postParameters(params);
            return dispatchableEvent.isCanceled();
        });
    }

    public boolean postAndCheckCanceled(Predicate<P> action) {
        Objects.requireNonNull(action, "Action cannot be null");

        if (!this.side.shouldDispatch() || this.parameterizedEntries.isEmpty()) {
            return false;
        }

        for (ParameterizedListenerEntry<P> entry : this.parameterizedEntries) {
            this.parameters = entry.params();
            if (action.test(this.parameters)) {
                return true;
            }
        }

        return false;
    }

    public BasicList<ParameterizedListenerEntry<P>> getParameterizedEntries() {
        return this.parameterizedEntries;
    }
}