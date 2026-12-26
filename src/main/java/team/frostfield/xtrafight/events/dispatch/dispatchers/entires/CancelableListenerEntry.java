package team.frostfield.xtrafight.events.dispatch.dispatchers.entires;

import team.frostfield.xtrafight.cls.functions.Action;
import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventPriority;

public record CancelableListenerEntry<T extends DispatchEvent>(Action<T> dispatcher, EventPriority priority, int sequence, boolean receiveCanceled) {
    public int ordinal() {
        return this.priority.ordinal();
    }
}