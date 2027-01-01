package team.frostfield.xtrafight.events.xtrafight.skill;

import team.frostfield.xtrafight.events.dispatch.abstracts.DispatchEvent;
import team.frostfield.xtrafight.events.dispatch.dispatchers.extras.EventParameters;
import team.frostfield.xtrafight.events.dispatch.dispatchers.impls.ParameterizedEvent;
import team.frostfield.xtrafight.events.dispatch.marks.HybridEvent;
import team.frostfield.xtrafight.events.listener.EventKey;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.types.StaticAnimation;
import yesman.epicfight.skill.guard.GuardSkill;
import yesman.epicfight.skill.guard.GuardSkill.Builder;
import yesman.epicfight.skill.guard.ParryingSkill;
import yesman.epicfight.world.capabilities.entitypatch.player.PlayerPatch;
import yesman.epicfight.world.capabilities.item.CapabilityItem;
import yesman.epicfight.world.capabilities.item.WeaponCategory;

import java.util.List;
import java.util.function.BiFunction;

@HybridEvent
public abstract class AddGuardMotionsDispatchEvent extends DispatchEvent implements ParameterizedEvent {
    public static final EventKey<AddGuardMotionsDispatchEvent, AddGuardMotionParams> KEY = EventKey.of(AddGuardMotionsDispatchEvent.class, AddGuardMotionParams.class);
    protected final GuardSkill.Builder builder;

    public AddGuardMotionsDispatchEvent(GuardSkill.Builder builder) {
        this.builder = builder;
    }

    public Builder getBuilder() {
        return this.builder;
    }

    @FunctionalInterface
    public interface AddGuardMotionParams extends EventParameters {
        void onAddMotions(GuardSkill.Builder builder);
    }

    public static class Normal extends AddGuardMotionsDispatchEvent {

        public Normal(Builder builder) {
            super(builder);
        }


        public void addGuardMotion(WeaponCategory category, BiFunction<CapabilityItem, PlayerPatch<?>, ?> function) {
            this.builder.addGuardMotion(category, function);
        }

        public void addGuardMotion(WeaponCategory category, AnimationManager.AnimationAccessor<? extends StaticAnimation> animation) {
            this.builder.addGuardMotion(category, ((capabilityItem, playerPatch) -> animation));
        }

        public void addGuardBreakMotion(WeaponCategory category, BiFunction<CapabilityItem, PlayerPatch<?>, ?> function) {
            this.builder.addGuardBreakMotion(category, function);
        }

        public void addGuardBreakMotion(WeaponCategory category, AnimationManager.AnimationAccessor<? extends StaticAnimation> animation) {
            this.builder.addGuardBreakMotion(category, ((capabilityItem, playerPatch) -> animation));
        }
    }


    public static class Parry extends AddGuardMotionsDispatchEvent {

        public Parry(ParryingSkill.Builder builder) {
            super(builder);
        }

        public void addAdvancedGuardMotion(WeaponCategory category, List<AnimationManager.AnimationAccessor<? extends StaticAnimation>> animations) {
            this.builder.addAdvancedGuardMotion(category, (capabilityItem, playerPatch) -> animations);
        }

        public void addAdvancedGuardMotion(WeaponCategory category, BiFunction<CapabilityItem, PlayerPatch<?>, ?> function) {
            this.builder.addAdvancedGuardMotion(category, function);
        }
    }
}
