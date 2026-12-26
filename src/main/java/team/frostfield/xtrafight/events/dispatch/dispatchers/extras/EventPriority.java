package team.frostfield.xtrafight.events.dispatch.dispatchers.extras;

import team.frostfield.xtrafight.cls.functions.Action;
import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.EventDispatch;

/**
 * Different priorities for {@link DispatchEvent} listeners.
 * <p>
 * Fired in descending order: {@link EventPriority#HIGHEST} > {@link EventPriority#LOWEST}.
 * <p>
 *<p>
 *  The {@link EventPriority#OVERWRITE} priority overwrites ANY listener in the event, if the check {@link DispatchEvent#canBeOverwritten()} is true (which's default).
 *</p>
 * {@link #MIDDLE} is the default priority for a listener.
 *
 *
 * @see EventDispatch#dispatchEvent(Action, EventPriority) 
 */
public enum EventPriority {
    OVERWRITE(6), // Overwrites the event, even if it had the HIGHEST priority
    HIGHEST(5),
    HIGH(4),
    MIDDLE(3),
    LOW(2),
    LOWEST(1);

    private final int ordinal;
    EventPriority(int ordinal) {
        this.ordinal = ordinal;
    }

    public boolean is(EventPriority otherPriority) {
        return this == otherPriority;
    }

    public boolean isNot(EventPriority otherPriority) {
        return !this.is(otherPriority);
    }

    public boolean isHigherOrSame(EventPriority otherPriority) {
        return this.ordinal >= otherPriority.ordinal;
    }

    public boolean isLowerOrSame(EventPriority otherPriority) {
        return this.ordinal <= otherPriority.ordinal;
    }

    public String toString() {
        return this.name();
    }

}
