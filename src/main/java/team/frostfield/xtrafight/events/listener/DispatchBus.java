package team.frostfield.xtrafight.events.listener;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import team.frostfield.xtrafight.cls.annotations.ai.AIAssisted;
import team.frostfield.xtrafight.cls.annotations.ai.AIType;
import team.frostfield.xtrafight.cls.functions.Action;
import team.frostfield.xtrafight.cls.maps.BasicHashMap;
import team.frostfield.xtrafight.cls.maps.BasicMap;
import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.EventDispatch;
import team.frostfield.xtrafight.events.dispatch.dispatchers.entires.ListenerEntry;
import team.frostfield.xtrafight.events.dispatch.dispatchers.entires.ParameterizedListenerEntry;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventPriority;
import team.frostfield.xtrafight.events.dispatch.dispatchers.impls.ParameterizedEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.parameterized.ParameterizedEventDispatch;
import team.frostfield.xtrafight.events.dispatch.side.EventSide;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@AIAssisted(AIType.GEMINI)
public class DispatchBus {

    private static final BasicMap<String, DispatchBus> BUSES_BY_MOD = new BasicHashMap<>();

    private final String modID;
    private final BasicMap<BusKey, EventDispatch<?>> dispatchers = new BasicHashMap<>();

    @ApiStatus.Internal
    public DispatchBus(String modID) {
        this.modID = Objects.requireNonNull(modID, "Mod-ID is null to create a DispatchBus!");
        BUSES_BY_MOD.put(this.modID, this);
    }

    public static DispatchBus getOrCreate(String modID) {
        return BUSES_BY_MOD.computeIfAbsent(
                Objects.requireNonNull(modID, "Mod-ID is null to create a DispatchBus!"),
                DispatchBus::new
        );
    }

    @Nullable
    public static DispatchBus get(String modID) {
        return BUSES_BY_MOD.get(modID);
    }

    public String getModID() {
        return this.modID;
    }

    @SuppressWarnings("unchecked")
    public <T extends DispatchEvent> EventDispatch<T> dispatcherFor(Class<T> eventCls, EventSide side) {
        Objects.requireNonNull(eventCls, "eventCls");
        EventSide effectiveSide = side != null ? side : EventSide.BOTH;
        return (EventDispatch<T>) this.dispatchers.computeIfAbsent(
                new BusKey(eventCls, effectiveSide),
                key -> EventDispatch.createDispatchable(effectiveSide)
        );
    }

    @SuppressWarnings("unchecked")
    public <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> ParameterizedEventDispatch<T, P> parameterizedDispatcherFor(
            EventKey<T, P> key,
            EventSide side
    ) {
        Objects.requireNonNull(key, "key");
        EventSide effectiveSide = side != null ? side : EventSide.BOTH;
        BusKey busKey = new BusKey(key.getEventclass(), effectiveSide);
        EventDispatch<?> existing = this.dispatchers.get(busKey);

        if (existing instanceof ParameterizedEventDispatch<?, ?> parameterized) {
            return (ParameterizedEventDispatch<T, P>) parameterized;
        }

        if (existing != null) {
            throw new IllegalStateException(
                    "Dispatcher for " + key.getEventclass().getName() + " (" + effectiveSide + ") is already registered as a non-parameterized EventDispatch!"
            );
        }

        ParameterizedEventDispatch<T, P> created = ParameterizedEventDispatch.createParameterized(effectiveSide);
        this.dispatchers.put(busKey, created);
        return created;
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public <T extends DispatchEvent> EventDispatch<T> getDispatcher(Class<T> eventCls, EventSide side) {
        Objects.requireNonNull(eventCls, "eventCls");
        EventSide effectiveSide = side != null ? side : EventSide.BOTH;
        return (EventDispatch<T>) this.dispatchers.get(new BusKey(eventCls, effectiveSide));
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> ParameterizedEventDispatch<T, P> getParameterizedDispatcher(
            EventKey<T, P> key,
            EventSide side
    ) {
        Objects.requireNonNull(key, "key");
        EventDispatch<?> dispatcher = this.getDispatcher(key.getEventclass(), side);
        return dispatcher instanceof ParameterizedEventDispatch<?, ?> parameterized
                ? (ParameterizedEventDispatch<T, P>) parameterized
                : null;
    }

    public <T extends DispatchEvent> EventDispatch<T> addListener(Class<T> eventCls, Action<T> action) {
        return this.addListener(eventCls, EventSide.BOTH, EventPriority.MIDDLE, action);
    }

    public <T extends DispatchEvent> EventDispatch<T> addListener(Class<T> eventCls, EventSide side, Action<T> action) {
        return this.addListener(eventCls, side, EventPriority.MIDDLE, action);
    }

    public <T extends DispatchEvent> EventDispatch<T> addListener(Class<T> eventCls, EventPriority priority, Action<T> action) {
        return this.addListener(eventCls, EventSide.BOTH, priority, action);
    }

    public <T extends DispatchEvent> EventDispatch<T> addListener(
            Class<T> eventCls,
            EventSide side,
            EventPriority priority,
            Action<T> action
    ) {
        Objects.requireNonNull(action, "How did we get to a null lambda expression?");
        EventPriority effectivePriority = priority != null ? priority : EventPriority.MIDDLE;
        return this.dispatcherFor(eventCls, side).dispatchEvent(action, effectivePriority);
    }

    public <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> ParameterizedEventDispatch<T, P> addParameters(
            EventKey<T, P> key,
            P params
    ) {
        return this.addParameters(key, EventSide.BOTH, EventPriority.MIDDLE, params);
    }

    public <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> ParameterizedEventDispatch<T, P> addParameters(
            EventKey<T, P> key,
            EventSide side,
            P params
    ) {
        return this.addParameters(key, side, EventPriority.MIDDLE, params);
    }

    public <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> ParameterizedEventDispatch<T, P> addParameters(
            EventKey<T, P> key,
            EventPriority priority,
            P params
    ) {
        return this.addParameters(key, EventSide.BOTH, priority, params);
    }

    public <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> ParameterizedEventDispatch<T, P> addParameters(
            EventKey<T, P> key,
            EventSide side,
            EventPriority priority,
            P params
    ) {
        Objects.requireNonNull(key, "EventKey cannot be null!");
        Objects.requireNonNull(params, "EventParameters cannot be null!");
        EventPriority effectivePriority = priority != null ? priority : EventPriority.MIDDLE;
        return this.parameterizedDispatcherFor(key, side).dispatchParameters(params, effectivePriority);
    }

    @SuppressWarnings("unchecked")
    public <T extends DispatchEvent> List<ListenerEntry<T>> getEntriesFor(Class<T> eventCls, EventSide side) {
        Objects.requireNonNull(eventCls, "Event class cannot be null!");
        EventSide effectiveSide = side != null ? side : EventSide.BOTH;
        List<ListenerEntry<T>> collected = new ArrayList<>();

        EventDispatch<T> bothDispatcher = (EventDispatch<T>) this.dispatchers.get(new BusKey(eventCls, EventSide.BOTH));
        if (bothDispatcher != null) {
            collected.addAll(bothDispatcher.getEntries());
        }

        if (effectiveSide != EventSide.BOTH) {
            EventDispatch<T> sideDispatcher = (EventDispatch<T>) this.dispatchers.get(new BusKey(eventCls, effectiveSide));
            if (sideDispatcher != null) {
                collected.addAll(sideDispatcher.getEntries());
            }
        }

        collected.sort(
                Comparator.<ListenerEntry<T>>comparingInt(ListenerEntry::ordinal)
                        .reversed()
                        .thenComparingInt(ListenerEntry::sequence)
        );
        return collected;
    }

    public static <T extends DispatchEvent> List<ListenerEntry<T>> getListenersFor(Class<T> eventCls, EventSide side) {
        Objects.requireNonNull(eventCls, "eventCls");
        List<ListenerEntry<T>> collected = new ArrayList<>();

        for (DispatchBus bus : BUSES_BY_MOD.values()) {
            collected.addAll(bus.getEntriesFor(eventCls, side));
        }

        collected.sort(
                Comparator.<ListenerEntry<T>>comparingInt(ListenerEntry::ordinal)
                        .reversed()
                        .thenComparingInt(ListenerEntry::sequence)
        );
        return collected;
    }

    public <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> List<ParameterizedListenerEntry<P>> getParameterEntriesFor(
            EventKey<T, P> key,
            EventSide side
    ) {
        Objects.requireNonNull(key, "EventKey cannot be null!");
        EventSide effectiveSide = side != null ? side : EventSide.BOTH;
        List<ParameterizedListenerEntry<P>> collected = new ArrayList<>();

        ParameterizedEventDispatch<T, P> bothDispatcher = this.getParameterizedDispatcher(key, EventSide.BOTH);
        if (bothDispatcher != null) {
            collected.addAll(bothDispatcher.getParameterizedEntries());
        }

        if (effectiveSide != EventSide.BOTH) {
            ParameterizedEventDispatch<T, P> sideDispatcher = this.getParameterizedDispatcher(key, effectiveSide);
            if (sideDispatcher != null) {
                collected.addAll(sideDispatcher.getParameterizedEntries());
            }
        }

        collected.sort(
                Comparator.<ParameterizedListenerEntry<P>>comparingInt(ParameterizedListenerEntry::ordinal)
                        .reversed()
                        .thenComparingInt(ParameterizedListenerEntry::sequence)
        );
        return collected;
    }

    public static <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> List<ParameterizedListenerEntry<P>> getParameterListenersFor(
            EventKey<T, P> key,
            EventSide side
    ) {
        Objects.requireNonNull(key, "EventKey cannot be null!");
        List<ParameterizedListenerEntry<P>> collected = new ArrayList<>();

        for (DispatchBus bus : BUSES_BY_MOD.values()) {
            collected.addAll(bus.getParameterEntriesFor(key, side));
        }

        collected.sort(
                Comparator.<ParameterizedListenerEntry<P>>comparingInt(ParameterizedListenerEntry::ordinal)
                        .reversed()
                        .thenComparingInt(ParameterizedListenerEntry::sequence)
        );
        return collected;
    }

    @SuppressWarnings("unchecked")
    public <T extends DispatchEvent> T post(T event, EventSide side) {
        Objects.requireNonNull(event, "event");
        EventSide effectiveSide = side != null ? side : EventSide.BOTH;
        Class<T> eventCls = (Class<T>) event.getClass();

        List<ListenerEntry<T>> listeners = this.getEntriesFor(eventCls, effectiveSide);
        for (ListenerEntry<T> entry : listeners) {
            event.onDispatch();
            event.setPriority(entry.priority());
            entry.dispatcher().act(event);
            event.onPost();
        }

        return event;
    }

    public <T extends DispatchEvent> T post(T event) {
        return this.post(event, EventSide.BOTH);
    }

    public <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> void postParameters(
            EventKey<T, P> key,
            EventSide side,
            Action<P> action
    ) {
        Objects.requireNonNull(key, "EventKey cannot be null!");
        Objects.requireNonNull(action, "Action cannot be null!");
        EventSide effectiveSide = side != null ? side : EventSide.BOTH;
        List<ParameterizedListenerEntry<P>> entries = this.getParameterEntriesFor(key, effectiveSide);
        for (ParameterizedListenerEntry<P> entry : entries) {
            action.act(entry.params());
        }
    }

    public <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> void postParameters(
            EventKey<T, P> key,
            Action<P> action
    ) {
        this.postParameters(key, EventSide.BOTH, action);
    }

    public <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> T postWithParams(
            EventKey<T, P> key,
            T event,
            EventSide side,
            Action<P> paramsAction
    ) {
        Objects.requireNonNull(event, "event");
        this.post(event, side);
        this.postParameters(key, side, paramsAction);
        return event;
    }

    public <T extends DispatchEvent & ParameterizedEvent, P extends EventParameters> T postWithParams(
            EventKey<T, P> key,
            T event,
            Action<P> paramsAction
    ) {
        return this.postWithParams(key, event, EventSide.BOTH, paramsAction);
    }

    public void clear() {
        this.dispatchers.clear();
    }

    private record BusKey(Class<? extends DispatchEvent> eventType, EventSide side) {}
}