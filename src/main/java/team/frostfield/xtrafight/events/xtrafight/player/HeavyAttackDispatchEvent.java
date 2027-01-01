package team.frostfield.xtrafight.events.xtrafight.player;

import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.impls.ParameterizedEvent;
import team.frostfield.xtrafight.events.dispatch.marks.HybridEvent;
import team.frostfield.xtrafight.events.listener.EventKey;
import yesman.epicfight.skill.SkillContainer;


@HybridEvent
public class HeavyAttackDispatchEvent extends DispatchEvent implements ParameterizedEvent {
    public static final EventKey<HeavyAttackDispatchEvent, HeavyAttackParams> KEY = EventKey.of(HeavyAttackDispatchEvent.class, HeavyAttackParams.class);
    protected final SkillContainer skillContainer;

    public HeavyAttackDispatchEvent(SkillContainer skillContainer) {
        this.skillContainer = skillContainer;
    }

    public SkillContainer getSkillContainer() {
        return this.skillContainer;
    }

    @FunctionalInterface
    public interface HeavyAttackParams extends EventParameters {
        void onHeavyAttack(SkillContainer container);
    }
}
