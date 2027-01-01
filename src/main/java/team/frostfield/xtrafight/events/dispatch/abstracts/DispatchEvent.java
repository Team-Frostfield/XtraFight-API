package team.frostfield.xtrafight.events.dispatch.abstracts;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import org.jetbrains.annotations.ApiStatus.OverrideOnly;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventPriority;

import java.lang.reflect.Modifier;


/**
 * The base class of the dispatchable events, directly extending {@link Event} and {@link IModBusEvent} for ease of usage.
 * This event merges the style of {@link yesman.epicfight.api.event.Event} and fabric's as well, making it more API friendly?
 *
 * @see team.frostfield.xtrafight.events.dispatch.dispatchers.EventDispatch
 */
public abstract class DispatchEvent extends Event implements IModBusEvent {

    protected boolean canceled;
    protected EventPriority currentPriority;
    private final Object synchronizer;

    protected DispatchEvent() {
        super();
        this.synchronizer = new Object();
    }

    @OverrideOnly
    public void onDispatch() {}

    @OverrideOnly
    public void onPost() {}

    @OverrideOnly
    public void onCancel() {}


    public boolean isCanceled() {
        return this.canceled;
    }

    public boolean canBeOverwritten() {
        return true;
    }

    public void cancel() {
        this.setCanceled(true);
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
        if (canceled) {
            this.onCancel();
        }
    }

    public EventPriority getPriority() {
        return this.currentPriority;
    }

    public void run(Runnable task) {
        synchronized (this.synchronizer) {
            task.run();
        }
    }

    public void setPriority(EventPriority currentPriority) {
        this.currentPriority = currentPriority;
    }

    public String getEventClsName() {
        Class<?> cls = this.getClass();
        Class<?> superclass = cls.getSuperclass();

        if (superclass != null && superclass != Object.class && superclass != DispatchEvent.class && Modifier.isAbstract(superclass.getModifiers())) {
            return superclass.getSimpleName() + "#" + cls.getSimpleName();
        }

        return cls.getSimpleName();
    }
}
