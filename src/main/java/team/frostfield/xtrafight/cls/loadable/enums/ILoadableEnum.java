package team.frostfield.xtrafight.cls.loadable.enums;

import team.frostfield.xtrafight.cls.loadable.ILoadableClass;

public interface ILoadableEnum extends ILoadableClass {
    Class<? extends ILoadableClass> getLoadableClass();

    boolean isClientOnly();

}
