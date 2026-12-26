package team.frostfield.xtrafight.events.dispatch.dispatchers.impls;

// Used to mark an event that can pass arguments in the dispatch, instead of the event instance.
// Events that don't implement this interface cannot be created as a parameterized dispatch event.
public interface ParameterizedEvent {}