package team.frostfield.xtrafight.events.dispatch.dispatchers;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.common.NeoForge;
import team.frostfield.xtrafight.cls.annotations.util.Comment;
import team.frostfield.xtrafight.cls.functions.Action;
import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.entires.ListenerEntry;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventPriority;
import team.frostfield.xtrafight.events.dispatch.marks.HybridEvent;
import team.frostfield.xtrafight.events.dispatch.side.EventSide;
import team.frostfield.xtrafight.events.listener.DispatchBus;
import team.frostfield.xtrafight.main.XtraFightAPI;
import team.frostfield.xtrafight.utils.code.CodeUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A custom event API made for flexibility of events and more, by combining the system of {@link yesman.epicfight.api.event.Event}'s API and Fabric's API as well.
 * <P>
 * Thus, it can also provide for {@link net.neoforged.bus.api.Event}'s API, by automatically posting events via {@link net.neoforged.fml.ModLoader#postEvent(Event)} & {@link net.neoforged.bus.api.IEventBus#post(Event)}
 * </P>
 */
public class EventDispatch<T extends DispatchEvent> {

    protected final EventSide side;
    protected T event;
    @Comment("We don't cast the value T, it'd be only on a single event!")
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

        // addListener 1 to the sequence everytime this method is called
        int sequence = this.sequenceGenerator.incrementAndGet();
        ListenerEntry<T> entry = new ListenerEntry<>(listener, priority, sequence);
        this.entries.add(entry);

        this.entries.sort(
                Comparator.<ListenerEntry<?>>comparingInt(ListenerEntry::ordinal)
                        .reversed()
                        .thenComparingInt(ListenerEntry::sequence)
        );
        return this;
    }



    @SuppressWarnings("unchecked")
    public T postEvent(T dispatchableEvent) {
        if (dispatchableEvent == null) return null;
        this.event = dispatchableEvent;
        Class<T> eventClass = (Class<T>) dispatchableEvent.getClass();

        boolean hasHybrid = CodeUtils.hasAnnotationSuper(eventClass, HybridEvent.class);
        if (hasHybrid && eventClass.getSuperclass() != DispatchEvent.class) {
            this.postToAllBuses(dispatchableEvent);
        }

        if (this.side.shouldDispatch()) {
            List<ListenerEntry<T>> combined = new ArrayList<>(this.entries);
            for (ListenerEntry<T> busEntry : DispatchBus.getListenersFor(eventClass, this.side)) {
                if (!combined.contains(busEntry)) {
                    combined.add(busEntry);
                }
            }

            combined.sort(
                    Comparator.<ListenerEntry<T>>comparingInt(ListenerEntry::ordinal)
                            .reversed()
                            .thenComparingInt(ListenerEntry::sequence)
            );

            for (ListenerEntry<T> entry : combined) {
                dispatchableEvent.onDispatch();
                dispatchableEvent.setPriority(entry.priority());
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

    public List<ListenerEntry<T>> getEntries() {
        if (this.entries.isEmpty()) {
            return Collections.emptyList();
        }
        return List.copyOf(this.entries);
    }
}