package me.lucky.luckysui.mixin;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true, require = 0)
	private void luckysui$noHurtCam(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
		try {
			LuckysConfig cfg = ConfigManager.get();
			if (cfg.masterEnabled && cfg.noHurtCam) {
				ci.cancel();
			}
		} catch (Throwable t) {
			LuckysUI.warnOnce("no hurt cam", t);
		}
	}

	@Inject(method = "showFloatingItem", at = @At("HEAD"), cancellable = true, require = 0)
	private void luckysui$noTotemFlash(ItemStack floatingItem, CallbackInfo ci) {
		try {
			LuckysConfig cfg = ConfigManager.get();
			if (cfg.masterEnabled && cfg.noTotemFlash && floatingItem.isOf(Items.TOTEM_OF_UNDYING)) {
				ci.cancel();
			}
		} catch (Throwable t) {
			LuckysUI.warnOnce("no totem flash", t);
		}
	}
}
