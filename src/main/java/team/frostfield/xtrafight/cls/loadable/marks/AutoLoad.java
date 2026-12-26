package team.frostfield.xtrafight.cls.loadable.marks;

import team.frostfield.xtrafight.cls.loadable.ILoadableClass;
import team.frostfield.xtrafight.events.bus.ModBus;
import team.frostfield.xtrafight.utils.managers.LoadableClassManager;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * An autoloader annotation for classes that extend {@link ILoadableClass}.
 * <P>
 * <b>DO NOT</b> call {@link LoadableClassManager#loadClass(ModBus, Class[])} while the class has this annotation!
 * </P>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface AutoLoad {
}
