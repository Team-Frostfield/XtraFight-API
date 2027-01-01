package team.frostfield.xtrafight.events.xtrafight.player;

import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.impls.ParameterizedEvent;
import team.frostfield.xtrafight.events.dispatch.marks.HybridEvent;
import team.frostfield.xtrafight.events.listener.EventKey;
import yesman.epicfight.skill.SkillContainer;

@HybridEvent
public class CounterAttackDispatchEvent extends DispatchEvent implements ParameterizedEvent {
    public static final EventKey<CounterAttackDispatchEvent, CounterAttackParams> KEY = EventKey.of(CounterAttackDispatchEvent.class, CounterAttackParams.class);

    private final SkillContainer skillContainer;

    public CounterAttackDispatchEvent(SkillContainer skillContainer) {
        this.skillContainer = skillContainer;
    }

    public SkillContainer getSkillContainer() {
        return this.skillContainer;
    }

    @FunctionalInterface
    public interface CounterAttackParams extends EventParameters {
        void onCounterAttack(SkillContainer container);
    }


}
