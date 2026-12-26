package team.frostfield.xtrafight.mixins.minecraft.common;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import team.frostfield.xtrafight.events.mc.MinecraftDispatchableEvents;
import team.frostfield.xtrafight.events.mc.entity.EntityPlaySoundDispatchEvent;

import javax.annotation.Nullable;

@Mixin(value = Mob.class, remap = false, priority = 1005)
public abstract class MobMixin {
    @Shadow
    @Nullable
    protected abstract SoundEvent getAmbientSound();

    @Unique
    private final Mob self = (Mob) (Object) this;
    @Inject(
            at = @At("HEAD"),
            method = "playAmbientSound",
            remap = false
    )
    private void xtrafight$InjectAmbientSoundEvent(CallbackInfo ci) {
        EntityPlaySoundDispatchEvent event = new EntityPlaySoundDispatchEvent(this.self, this.getAmbientSound(), EntityPlaySoundDispatchEvent.SoundType.AMBIENT);
        MinecraftDispatchableEvents.Entity.SOUND_PLAYING.postWithParams(event, params -> params.onEntitySound(this.self, this.getAmbientSound(), EntityPlaySoundDispatchEvent.SoundType.AMBIENT, null));
    }

    @Inject(
            at = @At("HEAD"),
            method = "playHurtSound",
            remap = false
    )
    private void xtrafight$InjectHurtSoundEvent(DamageSource source, CallbackInfo callbackInfo) {
        EntityPlaySoundDispatchEvent event = new EntityPlaySoundDispatchEvent(this.self, this.getAmbientSound(), EntityPlaySoundDispatchEvent.SoundType.HURT);
        MinecraftDispatchableEvents.Entity.SOUND_PLAYING.postWithParams(event, params -> params.onEntitySound(this.self, this.getAmbientSound(), EntityPlaySoundDispatchEvent.SoundType.HURT, source));
    }

    @Inject(
            at = @At("HEAD"),
            method = "playAttackSound",
            remap = false
    )
    private void xtrafight$InjectAttackSoundEvent(CallbackInfo callbackInfo) {
        EntityPlaySoundDispatchEvent event = new EntityPlaySoundDispatchEvent(this.self, this.getAmbientSound(), EntityPlaySoundDispatchEvent.SoundType.ATTACK);
        MinecraftDispatchableEvents.Entity.SOUND_PLAYING.postWithParams(event, params -> params.onEntitySound(this.self, this.getAmbientSound(), EntityPlaySoundDispatchEvent.SoundType.ATTACK, null));
    }
}
