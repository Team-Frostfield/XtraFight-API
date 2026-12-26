package team.frostfield.xtrafight.events.dispatch.dispatchers;

import team.frostfield.xtrafight.cls.functions.Action;
import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.entires.CancelableListenerEntry;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventPriority;
import team.frostfield.xtrafight.events.dispatch.marks.HybridEvent;
import team.frostfield.xtrafight.events.dispatch.side.EventSide;
import team.frostfield.xtrafight.main.XtraFightAPI;
import team.frostfield.xtrafight.utils.code.CodeUtils;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

public class CancelableEventDispatch<T extends DispatchEvent> extends EventDispatch<T> {

    protected final EventSide side;
    protected T event;
    protected final List<CancelableListenerEntry<T>> cancelableEntries = new CopyOnWriteArrayList<>();
    protected final AtomicInteger sequenceGenerator = new AtomicInteger();

    protected CancelableEventDispatch(EventSide side) {
        this.side = side;
    }

    protected CancelableEventDispatch() {
        this(EventSide.BOTH);
    }

    public static <T extends DispatchEvent> CancelableEventDispatch<T> createDispatchable() {
        return new CancelableEventDispatch<>();
    }

    public static <T extends DispatchEvent> CancelableEventDispatch<T> createDispatchable(EventSide side) {
        return new CancelableEventDispatch<>(side);
    }

    @Override
    public CancelableEventDispatch<T> dispatchEvent(Action<T> dispatcher) {
        return this.dispatchEvent(dispatcher, EventPriority.MIDDLE, false);
    }

    @Override
    public CancelableEventDispatch<T> dispatchEvent(Action<T> dispatcher, EventPriority eventPriority) {
        return this.dispatchEvent(dispatcher, eventPriority, false);
    }

    public CancelableEventDispatch<T> dispatchEvent(Action<T> dispatcher, EventPriority priority, boolean receiveCanceled) {
        if (priority.is(EventPriority.OVERWRITE)) {
            if (!this.event.canBeOverwritten()) {
                XtraFightAPI.LOGGER.error("Cannot override event {}, not overridable!", this.event.getEventClsName());
            }
            this.cancelableEntries.removeIf(entry -> entry.priority().isNot(EventPriority.OVERWRITE) && this.event.canBeOverwritten());
        }

        int sequence = this.sequenceGenerator.incrementAndGet();
        CancelableListenerEntry<T> listenerEntry = new CancelableListenerEntry<>(dispatcher, priority,  sequence, receiveCanceled);
        this.cancelableEntries.add(listenerEntry);

        this.cancelableEntries.sort(
                Comparator.<CancelableListenerEntry<T>>comparingInt(CancelableListenerEntry::ordinal)
                        .reversed()
                        .thenComparingInt(CancelableListenerEntry::sequence)
        );

        return this;
    }


    @Override
    public T postEvent(T dispatchableEvent) {
        if (dispatchableEvent == null) return null;
        this.event = dispatchableEvent;

        Class<?> eventClass = dispatchableEvent.getClass();

        boolean hasHybrid = CodeUtils.hasAnnotationSuper(eventClass, HybridEvent.class);

        if (hasHybrid && eventClass.getSuperclass() != DispatchEvent.class) {
            super.postToAllBuses(dispatchableEvent);
        }

        if (!this.cancelableEntries.isEmpty() && this.side.shouldDispatch()) {
            for (CancelableListenerEntry<T> cancelableEntry : this.cancelableEntries) {
                dispatchableEvent.onDispatch();
                if (!dispatchableEvent.isCanceled() || cancelableEntry.receiveCanceled()) {
                    cancelableEntry.dispatcher().act(dispatchableEvent);
                    dispatchableEvent.onPost();
                }
            }
        }

        return dispatchableEvent;
    }

    @Override
    public EventSide getSide() {
        return this.side;
    }

    @Override
    public boolean hasListeners() {
        return !this.cancelableEntries.isEmpty();
    }
}