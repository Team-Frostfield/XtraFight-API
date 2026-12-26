package team.frostfield.xtrafight.events.dispatch.dispatchers;

import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.common.NeoForge;
import team.frostfield.xtrafight.cls.functions.Action;
import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.entires.ListenerEntry;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventPriority;
import team.frostfield.xtrafight.events.dispatch.marks.HybridEvent;
import team.frostfield.xtrafight.events.dispatch.side.EventSide;
import team.frostfield.xtrafight.main.XtraFightAPI;
import team.frostfield.xtrafight.utils.code.CodeUtils;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 *
 */
public class EventDispatch<T extends DispatchEvent> {

    protected final EventSide side;
    protected T event;
    protected final List<ListenerEntry<T>> entries = new CopyOnWriteArrayList<>();
    protected final AtomicInteger sequenceGenerator = new AtomicInteger();

    protected EventDispatch(EventSide side) {
        this.side = side;
    }

    protected EventDispatch() {
        this(EventSide.BOTH);
    }

    public static <T extends DispatchEvent> EventDispatch<T> createDispatchable() {
        return new EventDispatch<>();
    }

    public static <T extends DispatchEvent> EventDispatch<T> createDispatchable(EventSide side) {
        return new EventDispatch<>(side);
    }

    public EventDispatch<T> dispatchEvent(Action<T> listener) {
        return this.dispatchEvent(listener, EventPriority.MIDDLE);
    }

    public EventDispatch<T> dispatchEvent(Action<T> listener, EventPriority priority) {
        if (priority.is(EventPriority.OVERWRITE) && this.event != null) {
            if (!this.event.canBeOverwritten()) {
                XtraFightAPI.LOGGER.error("Cannot override event {}, not overridable!", this.event.getEventClsName());
            }
            // Overwrite the event if it's the same listener
            this.entries.removeIf(entry -> entry.priority().isNot(EventPriority.OVERWRITE) && this.event.canBeOverwritten());
        }

        // +1 everytime this method is called
        int sequence = this.sequenceGenerator.incrementAndGet();
        ListenerEntry<T> entry = new ListenerEntry<>(listener, priority, sequence);
        this.entries.add(entry);

        this.entries.sort(
                Comparator.<ListenerEntry<T>>comparingInt(ListenerEntry::ordinal)
                        .reversed()
                        .thenComparingInt(ListenerEntry::sequence)
        );
        return this;
    }



    public T postEvent(T dispatchableEvent) {
        if (dispatchableEvent == null) return null;
        this.event = dispatchableEvent;
        Class<?> eventClass = dispatchableEvent.getClass();

        // If the annotation was found, it'd be posted to both the mod's and neoforge's event bus
        // We check the abstract class for the annotation, if present, it'd automatically post for the subclasses
        boolean hasHybrid = CodeUtils.hasAnnotationSuper(eventClass, HybridEvent.class);
        if (hasHybrid && eventClass.getSuperclass() != DispatchEvent.class) {
            this.postToAllBuses(dispatchableEvent);
        }

        if (!this.entries.isEmpty() && this.side.shouldDispatch()) {
            for (ListenerEntry<T> entry : this.entries) {
                // BEFORE POSTING (DISPATCHING PHASE)
                dispatchableEvent.onDispatch();
                dispatchableEvent.setPriority(entry.priority());
                // AFTER POSTING (POST PHASE)
                entry.dispatcher().act(dispatchableEvent);
                dispatchableEvent.onPost();
            }
        }
        return dispatchableEvent;
    }

    public void postToAllBuses(T dispatchableEvent) {
        ModLoader.postEvent(dispatchableEvent);
        NeoForge.EVENT_BUS.post(dispatchableEvent);
    }

    public boolean postAndCheckCanceled(T dispatchableEvent) {
        return this.postEvent(dispatchableEvent).isCanceled();
    }

    public void postNoReturn(T dispatchableEvent) {
        this.postEvent(dispatchableEvent);
    }

    public EventSide getSide() {
        return this.side;
    }

    public boolean hasListeners() {
        return !this.entries.isEmpty();
    }
}