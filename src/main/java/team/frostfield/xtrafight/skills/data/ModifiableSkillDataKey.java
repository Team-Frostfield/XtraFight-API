package team.frostfield.xtrafight.skills.data;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.ApiStatus.Experimental;
import team.frostfield.xtrafight.cls.annotations.util.Comment;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillDataKey;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;


@Experimental
public interface ModifiableSkillDataKey {
    Set<Class<? extends Skill>> getSkillClasses();

    void addSkillClasses(Class<? extends Skill>... skillClasses);

    static boolean isInstance(SkillDataKey<?> dataKey) {
        return ModifiableSkillDataKey.class.isInstance(dataKey);
    }

    @Comment("Not safe! Requires SkillDataKeyMixin to be applied.")
    static ModifiableSkillDataKey from(SkillDataKey<?> key) {
        Objects.requireNonNull(key, "SkillDataKey must not be null");
        if (ModifiableSkillDataKey.class.isInstance(key)) {
            return (ModifiableSkillDataKey) (Object) key;
        }
        throw new IllegalArgumentException(
                "Data key '" + key.getClass().getSimpleName() + "' isn't an instance of a modifiable key!"
        );
    }

    static Optional<ModifiableSkillDataKey> tryFrom(SkillDataKey<?> key) {
        return ModifiableSkillDataKey.class.isInstance(key)
                ? Optional.of((ModifiableSkillDataKey) (Object) key)
                : Optional.empty();
    }

    static <T> SkillDataKey<T> create(
            StreamCodec<? super RegistryFriendlyByteBuf, T> packetCodec,
            T defaultValue,
            boolean synchronizeToRemotePlayers,
            Set<Class<? extends Skill>> referencingSkillClasses
    ) {
        return new SkillDataKey<>(packetCodec, defaultValue, synchronizeToRemotePlayers, referencingSkillClasses);
    }

    @SafeVarargs
    static <T, K extends SkillDataKey<T>> K withSkillClasses(K key, Class<? extends Skill>... skillClasses) {
        from(key).addSkillClasses(skillClasses);
        return key;
    }
}