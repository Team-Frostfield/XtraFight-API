package team.frostfield.xtrafight.utils.managers;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.neoforgespi.language.IModFileInfo;
import net.neoforged.neoforgespi.language.ModFileScanData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.objectweb.asm.Type;
import sun.misc.Unsafe;
import team.frostfield.xtrafight.cls.loadable.ILoadableClass;
import team.frostfield.xtrafight.cls.loadable.enums.ILoadableEnum;
import team.frostfield.xtrafight.cls.loadable.marks.AutoLoad;
import team.frostfield.xtrafight.cls.loadable.marks.Compatibility;
import team.frostfield.xtrafight.cls.loadable.marks.Invoke;
import team.frostfield.xtrafight.cls.maps.BasicHashMap;
import team.frostfield.xtrafight.cls.maps.BasicMap;
import team.frostfield.xtrafight.events.bus.ModBus;
import team.frostfield.xtrafight.events.bus.NeoBus;
import team.frostfield.xtrafight.exception.ClassLoadingException;
import team.frostfield.xtrafight.exception.DeveloperException;
import team.frostfield.xtrafight.main.XtraFightAPI;
import team.frostfield.xtrafight.main.XtraFightAPIMod;
import team.frostfield.xtrafight.shared.XtraFightAPISharedConstants;
import team.frostfield.xtrafight.utils.EnvironmentHelper;
import team.frostfield.xtrafight.utils.EnvironmentHelper.Environments;

import java.lang.annotation.ElementType;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class LoadableClassManager {
    private static final Logger LOGGER = LogManager.getLogger("LoadableClassManager");
    private static final BasicMap<String, Class<? extends ILoadableClass>> LOADED_CLASSES = new BasicHashMap<>();
    private static final BasicMap<String, Class<? extends ILoadableClass>> PENDING_CLASSES = new BasicHashMap<>();
    private static final BasicMap<String, Class<? extends ILoadableClass>> ERRORED_CLASSES = new BasicHashMap<>();

    /**
     * Load your {@link ILoadableClass} classes using this method, preferably in the mod's constructor.
     * To make a new instance of a {@link ModBus}, use {@link ModBus#from(IEventBus)} in your mod's constructor.
     *
     * @param bus             The instance of {@link ModBus} you made in the mod's constructor.
     * @param loadableClasses The array of your loadable classes.
     */
    @SafeVarargs
    public static void loadClass(ModBus bus, Class<? extends ILoadableClass>... loadableClasses) {
        loadClasses(bus, Arrays.asList(loadableClasses));
    }

    public static void loadClasses(ModBus bus, Iterable<Class<? extends ILoadableClass>> loadableClasses) {
        for (Class<? extends ILoadableClass> loadableClass : loadableClasses) {
            loadSingleClass(bus, loadableClass);
        }
    }

    private static void loadSingleClass(ModBus bus, Class<? extends ILoadableClass> loadableClass) {
        String className = loadableClass.getName();
        String simpleClassName = loadableClass.getSimpleName();

        // Can't load abstract classes/interfaces!
        if (!LoadableClassManager.acceptsImplementation(loadableClass)) {
            LOGGER.error("Cannot load [{}]: doesn't accept implementations!", className);
            return;
        }

        if (loadableClass.isEnum()) {
            LOGGER.warn("Class [{}] is an enum class!, use LoadableClassManager#loadEnum instead!", simpleClassName);
            return;
        }

        if (LOADED_CLASSES.containsKey(className)) {
            throw new ClassLoadingException("Class [" + className + "] is already loaded!");
        }

        // The optional constructor arguments, can be empty
        Map<Class<?>, Object> allowedConstructorArgs = Map.of(
                Environments.class, EnvironmentHelper.getEnvironment(),
                ModBus.class, bus,
                NeoBus.class, NeoBus.EVENT_BUS,
                ModContainer.class, bus.getModID() != null
                        ? ModList.get().getModContainerById(bus.getModID())
                        : ModLoadingContext.get().getActiveContainer()
        );

        try {
            Compatibility compatibilityAnn = loadableClass.getAnnotation(Compatibility.class);
            StringBuilder modIDs = new StringBuilder();

            if (compatibilityAnn != null) {
                if (compatibilityAnn.clientSide() && !EnvironmentHelper.getEnvironment().is(Environments.CLIENT)) {
                    if (compatibilityAnn.debug()) {
                        LOGGER.debug("Skipping Client-Only Compatibility Class [{}]: On Dedicated Server.", simpleClassName);
                    }
                    PENDING_CLASSES.put(className, loadableClass);
                    return;
                }

                String[] requiredMods = compatibilityAnn.modid();
                boolean allModsLoaded = true;

                for (String modid : requiredMods) {
                    if (!ModList.get().isLoaded(modid)) {
                        allModsLoaded = false;
                        if (compatibilityAnn.debug()) {
                            LOGGER.info("Compatibility class [{}] skipped: Missing mod '{}'.", className, modid);
                        }
                        break;
                    }

                    modIDs.append(modIDs.isEmpty() ? "" : ", ")
                            .append(ModList.get().getModContainerById(modid)
                                    .map(ModContainer::getModId));
                }

                if (!allModsLoaded) {
                    if (compatibilityAnn.debug()) {
                        LOGGER.info("Skipping compatibility class [{}], not all of the required mods were loaded!, detected: {}", simpleClassName, modIDs);
                    }
                    PENDING_CLASSES.put(className, loadableClass);
                    return;
                }
            }

            List<ResolvedConstructor> invokeConstructors = new ArrayList<>();
            List<ResolvedConstructor> fallbackConstructors = new ArrayList<>();

            for (Constructor<?> constructor : loadableClass.getDeclaredConstructors()) {
                Class<?>[] parameterTypes = constructor.getParameterTypes();
                Object[] args = new Object[parameterTypes.length];
                boolean canResolve = true;

                for (int i = 0; i < parameterTypes.length; i++) {
                    if (allowedConstructorArgs.containsKey(parameterTypes[i])) {
                        args[i] = allowedConstructorArgs.get(parameterTypes[i]);
                    } else {
                        canResolve = false;
                        break;
                    }
                }

                if (canResolve) {
                    ResolvedConstructor resolved = new ResolvedConstructor(constructor, args);
                    if (constructor.isAnnotationPresent(Invoke.class)) {
                        invokeConstructors.add(resolved);
                    } else {
                        fallbackConstructors.add(resolved);
                    }
                }
            }

            List<ResolvedConstructor> candidates = !invokeConstructors.isEmpty()
                    ? invokeConstructors
                    : fallbackConstructors;

            if (candidates.size() != 1) {
                String availableTypes = allowedConstructorArgs.keySet().stream()
                        .map(Class::getSimpleName)
                        .collect(Collectors.joining(", "));
                ERRORED_CLASSES.put(className, loadableClass);
                PENDING_CLASSES.removeIfPresent(className, loadableClass);
                IllegalArgumentException ex = new IllegalArgumentException(
                        "Failed to load Class [%s]: Must have exactly one valid constructor. Constructors can accept any combination of these injectable types: [%s]"
                                .formatted(simpleClassName, availableTypes)
                );
                DeveloperException.throwExBoth(ex);
                return;
            }

            ResolvedConstructor selected = candidates.getFirst();
            selected.constructor().setAccessible(true);
            ILoadableClass instance = (ILoadableClass) selected.constructor().newInstance(selected.args());

            instance.onModConstruct(bus);
            instance.onGameConstruct(NeoBus.EVENT_BUS);

            if (EnvironmentHelper.getEnvironment().is(Environments.CLIENT)) {
                instance.onModClientConstruct(bus);
                instance.onGameClientConstruct(NeoBus.EVENT_BUS);
            }

            if (selected.constructor().isAnnotationPresent(Invoke.class)) {
                LOGGER.info("Constructed class [{}]", simpleClassName);
            } else if (compatibilityAnn != null) {
                LOGGER.info("Loaded compatibility class [{}] for ({})", simpleClassName, modIDs);
            } else {
                LOGGER.info("Loaded class: [{}]", simpleClassName);
            }

            ERRORED_CLASSES.removeIfPresent(className, loadableClass);
            LOADED_CLASSES.put(className, loadableClass);
        } catch (Exception e) {
            XtraFightAPI.LOGGER.error("Failed to load class [{}], {}", simpleClassName, e);
            ERRORED_CLASSES.put(className, loadableClass);
            PENDING_CLASSES.removeIfPresent(className, loadableClass);
            LOADED_CLASSES.removeIfPresent(className, loadableClass);
            e.printStackTrace();
        }
    }

    public static void runUnloadedCheck() {
        ModContainer container = ModLoadingContext.get().getActiveContainer();
        if (container != null) {
            checkUnloaded(container.getModId());
        }
    }

    public static Class<? extends ILoadableClass> getLoadedClassByName(String clsName) {
        return LOADED_CLASSES.get(clsName);
    }

    public static boolean isLoaded(Class<? extends ILoadableClass> loadableCls) {
        return LOADED_CLASSES.containsValue(loadableCls);
    }

    public static boolean isPendingToLoad(Class<? extends ILoadableClass> loadableCls) {
        return PENDING_CLASSES.containsValue(loadableCls);
    }

    public static boolean hadErrorsLoading(Class<? extends ILoadableClass> loadableCls) {
        return ERRORED_CLASSES.containsValue(loadableCls);
    }

    private static void checkUnloaded(String modId) {
        IModFileInfo modFile = ModList.get().getModFileById(modId);
        if (modFile == null) {
            return;
        }

        ModFileScanData scanData = modFile.getFile().getScanResult();
        Type loadableClsType = Type.getType(ILoadableClass.class);

        Set<String> loadedNames = LOADED_CLASSES.keySet();
        Set<String> errorClassNames = ERRORED_CLASSES.keySet();
        Set<String> pendingClassnames = PENDING_CLASSES.keySet();

        scanData.getClasses().stream()
                .filter(classData -> classData.interfaces().contains(loadableClsType))
                .map(classData -> classData.clazz().getClassName())
                .filter(className -> !loadedNames.contains(className) && !errorClassNames.contains(className) && pendingClassnames.contains(className))
                .filter(className -> {
                    try {
                        Class<?> clazz = Class.forName(className, false, Thread.currentThread().getContextClassLoader());

                        Compatibility compatibilityAnn = clazz.getAnnotation(Compatibility.class);
                        if (compatibilityAnn != null) {
                            if (compatibilityAnn.clientSide() && !EnvironmentHelper.getEnvironment().is(Environments.CLIENT)) {
                                return false;
                            }
                            for (String modid : compatibilityAnn.modid()) {
                                if (!ModList.get().isLoaded(modid)) {
                                    return false;
                                }
                            }
                        }

                        if (ILoadableClass.class.isAssignableFrom(clazz)) {
                            try {
                                Constructor<?> constructor = clazz.getDeclaredConstructor();
                                constructor.setAccessible(true);
                                ILoadableClass instance = (ILoadableClass) constructor.newInstance();
                                return !instance.ignoreNotLoadedWarning();
                            } catch (NoSuchMethodException e) {
                                try {
                                    var unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
                                    unsafeField.setAccessible(true);
                                    Unsafe unsafe = (Unsafe) unsafeField.get(null);
                                    ILoadableClass instance = (ILoadableClass) unsafe.allocateInstance(clazz);
                                    return !instance.ignoreNotLoadedWarning();
                                } catch (Throwable ignored) {
                                }
                            }
                        }
                    } catch (Throwable t) {
                        return false;
                    }
                    return true;
                })
                .forEach(className -> {
                    if (!loadedNames.contains(className) && !errorClassNames.contains(className) && pendingClassnames.contains(className)) {
                        if (EnvironmentHelper.getEnvironment().isDevEnv()) {
                            throw new ClassLoadingException("Class [" + className + "] is never loaded!");
                        } else {
                            XtraFightAPI.LOGGER.error("Class [{}] was never loaded!", className);
                        }
                    }
                });
    }

    /**
     * Checks the mod file for any class that extends {@link ILoadableClass} for the annotation {@link AutoLoad}.
     * The benefit of this annotation is to completely skip the method {@link LoadableClassManager#loadClass(ModBus, Class[])} in the mod's constructor.
     * <P>
     *  It's already called in {@link XtraFightAPIMod#doEpicAPIStuff()} and scanning every container via {@link ModList#getModContainerById(String)}.
     * </P>
     * @param modID The targeted mod, so it could be scanned for the annotation and autoload.
     */
    public static void scanFromModID(String modID) {
        IModFileInfo fileInfo = ModList.get().getModFileById(modID);
        IEventBus modBus = ModList.get().getModContainerById(modID).isPresent() ? ModList.get().getModContainerById(modID).get().getEventBus() : null;
        if (fileInfo == null) {
            return;
        }

        ModBus bus = modBus == null ? ModBus.active() : ModBus.from(modBus);
        ModFileScanData scanData = fileInfo.getFile().getScanResult();
        ClassLoader classLoader = LoadableClassManager.class.getClassLoader();

        // Stores the found classes that has the annotation
        List<Class<? extends ILoadableClass>> discovered = new ArrayList<>();
        for (ModFileScanData.AnnotationData data : scanData.getAnnotatedBy(AutoLoad.class, ElementType.TYPE).toList()) {
            try {
                Class<?> rawClass = Class.forName(data.clazz().getClassName(), false, classLoader);
                if (!ILoadableClass.class.isAssignableFrom(rawClass) || !acceptsImplementation(rawClass)) {
                    continue;
                }
                @SuppressWarnings("unchecked")
                Class<? extends ILoadableClass> loadableClass = (Class<? extends ILoadableClass>) rawClass;
                discovered.add(loadableClass);
            } catch (Exception | LinkageError e) {
                LOGGER.error("Failed to resolve @AutoLoad class {}", data.clazz().getClassName(), e);
            }
        }
        loadClasses(bus, discovered);
    }

    public static boolean acceptsImplementation(Class<?> clazz) {
        return !clazz.isInterface() && !Modifier.isAbstract(clazz.getModifiers());
    }

    public static void loadEnum(ModBus bus, ILoadableEnum[] loadableEnumValues) {
        Class<? extends ILoadableClass>[] commonClasses = Arrays.stream(loadableEnumValues)
                .filter(loadableEnum -> !loadableEnum.isClientOnly())
                .map(ILoadableEnum::getLoadableClass)
                .<Class<? extends ILoadableClass>>toArray(Class[]::new);

        loadClass(bus, commonClasses);

        if (XtraFightAPISharedConstants.isLogicalClient()) {
            Class<? extends ILoadableClass>[] clientClasses = Arrays.stream(loadableEnumValues)
                    .filter(ILoadableEnum::isClientOnly)
                    .map(ILoadableEnum::getLoadableClass)
                    .<Class<? extends ILoadableClass>>toArray(Class[]::new);

            loadClass(bus, clientClasses);
        }

        runUnloadedCheck();
    }

    private record ResolvedConstructor(Constructor<?> constructor, Object[] args) {}
}