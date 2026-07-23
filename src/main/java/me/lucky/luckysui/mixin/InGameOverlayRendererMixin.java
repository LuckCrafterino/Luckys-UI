package me.lucky.luckysui.mixin;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
	@Unique
	private static boolean luckysui$firePushed = false;

	// require = 0: degrade gracefully if another mod owns the fire overlay method.
	@Inject(method = "renderFireOverlay", at = @At("HEAD"), cancellable = true, require = 0)
	private static void luckysui$fireOverlayHead(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Sprite sprite, CallbackInfo ci) {
		try {
			LuckysConfig cfg = ConfigManager.get();
			if (!cfg.masterEnabled) {
				return;
			}
			if (cfg.fireOverlay == LuckysConfig.FireOverlayMode.OFF) {
				ci.cancel();
			} else if (cfg.fireOverlay == LuckysConfig.FireOverlayMode.LOW) {
				matrices.push();
				matrices.translate(0.0F, -0.35F, 0.0F);
				luckysui$firePushed = true;
			}
		} catch (Throwable t) {
			LuckysUI.warnOnce("fire overlay", t);
		}
	}

	@Inject(method = "renderFireOverlay", at = @At("TAIL"), require = 0)
	private static void luckysui$fireOverlayTail(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Sprite sprite, CallbackInfo ci) {
		// Pop based on whether we actually pushed, not on current config — immune to
		// mid-frame config changes and to exceptions between HEAD and TAIL.
		if (luckysui$firePushed) {
			luckysui$firePushed = false;
			try {
				matrices.pop();
			} catch (Throwable t) {
				LuckysUI.warnOnce("fire overlay pop", t);
			}
		}
	}
}
