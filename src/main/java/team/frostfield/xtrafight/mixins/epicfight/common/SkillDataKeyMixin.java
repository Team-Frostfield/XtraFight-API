package team.frostfield.xtrafight.mixins.epicfight.common;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import team.frostfield.xtrafight.skills.data.ModifiableSkillDataKey;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillDataKey;

import java.util.List;
import java.util.Set;

@Mixin(value = SkillDataKey.class, remap = false, priority = 1005)
public class SkillDataKeyMixin implements ModifiableSkillDataKey {
    @Shadow
    @Final
    private Set<Class<? extends Skill>> referencingSkillClasses;

    @Override
    public Set<Class<? extends Skill>> getSkillClasses() {
        return this.referencingSkillClasses;
    }

    @SafeVarargs
    @Override
    public final void addSkillClasses(Class<? extends Skill>... skillClasses) {
        this.referencingSkillClasses.addAll(List.of(skillClasses));
    }
}
