package team.frostfield.xtrafight.events.mc.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.impls.ParameterizedEvent;
import team.frostfield.xtrafight.events.dispatch.marks.HybridEvent;
import team.frostfield.xtrafight.events.listener.EventKey;

@HybridEvent
public class EntityPlaySoundDispatchEvent extends DispatchEvent implements ParameterizedEvent {
    public static final EventKey<EntityPlaySoundDispatchEvent, EntityPlaySoundParams> KEY = EventKey.of(EntityPlaySoundDispatchEvent.class, EntityPlaySoundParams.class);

    private final Entity entity;
    private final SoundEvent playedSound;
    private final DamageSource source;
    private final SoundType type;

    public EntityPlaySoundDispatchEvent(Entity entity, SoundEvent playedSound, SoundType type) {
        this(entity, playedSound, null, type);
    }

    public EntityPlaySoundDispatchEvent(Entity entity, SoundEvent playedSound, DamageSource source, SoundType type) {
        this.entity = entity;
        this.playedSound = playedSound;
        this.source = source;
        this.type = type;
    }

    public Entity getEntity() {
        return this.entity;
    }

    public SoundEvent getPlayedSound() {
        return this.playedSound;
    }

    public SoundType getSoundType() {
        return this.type;
    }

    @Nullable("Only call this if the sound type was HURT, otherwise, null!")
    public DamageSource getSource() {
        return this.source;
    }

    @FunctionalInterface
    public interface EntityPlaySoundParams extends EventParameters {
        void onEntitySound(Entity entity, SoundEvent playedSound, SoundType soundType, @Nullable DamageSource damageSource);
    }

    public enum SoundType {
        HURT,
        ATTACK,
        AMBIENT,
        STEP;
        SoundType() {}

        public boolean is(SoundType match) {
            return this == match;
        }
    }
}
