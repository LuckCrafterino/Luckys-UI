package me.lucky.luckysui.mixin;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public class ParticleManagerMixin {
	@Inject(
			method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
			at = @At("HEAD"),
			cancellable = true,
			require = 0
	)
	private void luckysui$filterExplosionParticles(
			ParticleEffect parameters, double x, double y, double z,
			double velocityX, double velocityY, double velocityZ,
			CallbackInfoReturnable<Particle> cir
	) {
		try {
			LuckysConfig cfg = ConfigManager.get();
			if (!cfg.masterEnabled || cfg.explosionParticles == LuckysConfig.ParticleMode.VANILLA) {
				return;
			}
			var type = parameters.getType();
			boolean emitter = type == ParticleTypes.EXPLOSION_EMITTER;
			boolean single = type == ParticleTypes.EXPLOSION;
			if (!emitter && !single) {
				return;
			}
			// REDUCED keeps the small explosion puff but kills the big emitter; OFF kills both.
			if (cfg.explosionParticles == LuckysConfig.ParticleMode.OFF || emitter) {
				cir.setReturnValue(null);
			}
		} catch (Throwable t) {
			LuckysUI.warnOnce("explosion particle filter", t);
		}
	}
}
