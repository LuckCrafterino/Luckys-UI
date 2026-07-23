package me.lucky.luckysui.mixin;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.util.PopTracker;
import net.minecraft.entity.EntityStatuses;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
	@Inject(method = "handleStatus", at = @At("HEAD"))
	private void luckysui$trackTotemPops(byte status, CallbackInfo ci) {
		try {
			if (status == EntityStatuses.USE_TOTEM_OF_UNDYING) {
				LivingEntity self = (LivingEntity) (Object) this;
				if (self.getEntityWorld() != null && self.getEntityWorld().isClient()) {
					PopTracker.onPop(self);
				}
			}
		} catch (Throwable t) {
			LuckysUI.warnOnce("totem pop tracking", t);
		}
	}
}
