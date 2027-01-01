package team.frostfield.xtrafight.events.mc.client;

import net.minecraft.server.WorldStem;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.impls.ParameterizedEvent;
import team.frostfield.xtrafight.events.dispatch.marks.HybridEvent;
import team.frostfield.xtrafight.events.listener.EventKey;

@HybridEvent
public abstract class WorldLoadDispatchEvent extends DispatchEvent implements ParameterizedEvent {
    public static final EventKey<WorldLoadDispatchEvent, WorldLoadParams> KEY = EventKey.of(WorldLoadDispatchEvent.class, WorldLoadParams.class);

    protected final LevelStorageSource.LevelStorageAccess levelStorageAccess;
    protected final PackRepository packRepository;
    protected final WorldStem stem;
    protected final boolean isNewWorld;

    public WorldLoadDispatchEvent(LevelStorageSource.LevelStorageAccess levelStorage, PackRepository packRepository, WorldStem worldStem, boolean newWorld) {
        this.levelStorageAccess = levelStorage;
        this.packRepository = packRepository;
        this.stem = worldStem;
        this.isNewWorld = newWorld;
    }

    public LevelStorageAccess getLevelStorageAccess() {
        return this.levelStorageAccess;
    }

    public PackRepository getPackRepository() {
        return this.packRepository;
    }

    public WorldStem getStem() {
        return this.stem;
    }

    public boolean isNewWorld() {
        return this.isNewWorld;
    }

    @FunctionalInterface
    public interface WorldLoadParams extends EventParameters {
        void onWorldLoading(LevelStorageAccess storageAccess, PackRepository repository, WorldStem stem, boolean isNewWorld);
    }

    // fires if the player is initializing a world
    public static class Initialize extends WorldLoadDispatchEvent {
        public Initialize(LevelStorageAccess levelStorage, PackRepository packRepository, WorldStem worldStem, boolean newWorld) {
            super(levelStorage, packRepository, worldStem, newWorld);
        }

    }

    // fires if the player joins an already existing world
    public static class Join extends WorldLoadDispatchEvent {
        public Join(LevelStorageAccess levelStorage, PackRepository packRepository, WorldStem worldStem) {
            super(levelStorage, packRepository, worldStem, false);
        }

    }

    // fires if the player creates a new world
    public static class Create extends WorldLoadDispatchEvent {
        public Create(LevelStorageAccess levelStorage, PackRepository packRepository, WorldStem worldStem) {
            super(levelStorage, packRepository, worldStem, true);
        }

    }
}
