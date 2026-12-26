package team.frostfield.xtrafight.mixins.minecraft.common;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.frostfield.xtrafight.events.mc.MinecraftDispatchableEvents;
import team.frostfield.xtrafight.events.mc.entity.EntityPlaySoundDispatchEvent;

@Mixin(value = Entity.class, remap = false, priority = 1005)
public abstract class EntityMixin {
    @Shadow
    public abstract void playSound(SoundEvent sound, float volume, float pitch);

    @Unique
    private final Entity self = (Entity) (Object) this;
    @Inject(
            method = "playStepSound",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"
            ),
            remap = false,
            cancellable = true
    )
    private void xtrafight$InjectStepSoundEvent(BlockPos pos, BlockState state, CallbackInfo ci, @Local SoundType soundtype) {
        EntityPlaySoundDispatchEvent event = new EntityPlaySoundDispatchEvent(
                this.self,
                soundtype.getStepSound(),
                EntityPlaySoundDispatchEvent.SoundType.STEP
        );
        MinecraftDispatchableEvents.Entity.SOUND_PLAYING.postWithParams(
                event,
                params -> params.onEntitySound(this.self, soundtype.getStepSound(), EntityPlaySoundDispatchEvent.SoundType.STEP, null)
        );

        if (event.isCanceled()) {
            ci.cancel();
            return;
        }

        this.playSound(event.getPlayedSound(), soundtype.getVolume() * 0.15F, soundtype.getPitch());
        ci.cancel();
    }
}
