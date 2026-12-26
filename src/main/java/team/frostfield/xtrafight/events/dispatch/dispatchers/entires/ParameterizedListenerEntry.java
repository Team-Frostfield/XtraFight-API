package team.frostfield.xtrafight.events.dispatch.dispatchers.entires;

import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventPriority;

public record ParameterizedListenerEntry<T extends EventParameters>(T params, EventPriority priority, int sequence) {
    public int ordinal() {
        return this.priority.ordinal();
    }

    public boolean notOverwritePriority() {
        return this.priority.isNot(EventPriority.OVERWRITE);
    }
}
