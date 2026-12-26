package team.frostfield.xtrafight.events.dispatch.dispatchers.entires;

import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventPriority;

public record CancelableParameterizedListenerEntry<T extends EventParameters>(
        T params,
        EventPriority priority,
        int sequence,
        boolean receiveCancelled
) {
    public int ordinal() {
        return this.priority.ordinal();
    }
}
