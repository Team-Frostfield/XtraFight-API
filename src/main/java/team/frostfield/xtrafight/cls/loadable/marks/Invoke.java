package team.frostfield.xtrafight.cls.loadable.marks;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.common.NeoForge;
import team.frostfield.xtrafight.cls.loadable.ILoadableClass;
import team.frostfield.xtrafight.events.bus.ModBus;
import team.frostfield.xtrafight.events.bus.NeoBus;
import team.frostfield.xtrafight.utils.EnvironmentHelper;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * An annotation used to mark class that implements {@link ILoadableClass} to load its constructor instead of the abstract methods.
 * Marked on a class's constructor, passing 4 arguments:
 * <P>
 * {@link ModBus} the mod's bus, passed from it's constructor.
 * </P>
 * {@link NeoBus} the game's bus, passed from {@link NeoForge#EVENT_BUS}.
 * <P>
 * {@link EnvironmentHelper.Environments} a custom enum to clarify the current environment.
 * </P>
 * {@link ModContainer} the mod's container, either the active one, or by the mod-id given in {@link ModBus} in your mod's constructor.
 *
 * <pre>
 * {@code
 * @Invoke
 * public YourConstructor(
 *         Environments environments,
 *         NeoBus neoBus,
 *         ModBus modBus,
 *         ModContainer container
 * ) {
 *      ...
 * }
 * }
 * </pre>
*/
@Target(ElementType.CONSTRUCTOR)
@Retention(RetentionPolicy.RUNTIME)
public @interface Invoke {}
