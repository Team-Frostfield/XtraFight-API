package team.frostfield.xtrafight.gameassets;

import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import team.frostfield.xtrafight.cls.loadable.ILoadableClass;
import team.frostfield.xtrafight.cls.loadable.marks.Invoke;
import team.frostfield.xtrafight.events.bus.ModBus;
import team.frostfield.xtrafight.main.XtraFightAPI;
import team.frostfield.xtrafight.skills.common.CounterAttack;
import team.frostfield.xtrafight.skills.common.HeavyAttack;
import yesman.epicfight.registry.EpicFightRegistries;
import yesman.epicfight.skill.Skill;
import yesman.epicfight.skill.SkillBuilder;

public class XtraFightAPISkills implements ILoadableClass {
    private static final DeferredRegister<Skill> SKILLS = DeferredRegister.create(EpicFightRegistries.SKILL, XtraFightAPI.MOD_ID);

    public static final DeferredHolder<Skill, HeavyAttack> HEAVY_ATTACKS = register("heavy_attack", HeavyAttack.createHeavyAttackBuilder());
    public static final DeferredHolder<Skill, CounterAttack> COUNTER_ATTACK = register("counter_attack", CounterAttack.createCounterAttackBuilder());

    @Invoke
    private XtraFightAPISkills(ModBus modBus) {
        SKILLS.register(modBus);
    }

    private static <T extends SkillBuilder<?>, S extends Skill> DeferredHolder<Skill, S> register(String name, T skillBuilder) {
        return SKILLS.register(name, skillBuilder::build);
    }
}
