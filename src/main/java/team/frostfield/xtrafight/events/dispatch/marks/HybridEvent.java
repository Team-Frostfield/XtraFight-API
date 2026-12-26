package team.frostfield.xtrafight.events.dispatch.marks;

import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.EventDispatch;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * An annotation marked for dispatch events
 * <p>
 * Automatically Posts the event for both NeoForge's bus and the mod's event bus if present.
 * <p>
 *<p>
 *  The method {@link EventDispatch#postEvent(DispatchEvent)} automatically checks if the event class, or it's super for the annotation,
 *  so the class can be abstract and the annotaion will include the subclasses
 *</p>
 *
 *
 *
 * @see EventDispatch#postEvent(DispatchEvent)
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface HybridEvent {}
