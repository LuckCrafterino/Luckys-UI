package me.lucky.luckysui.mixin;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
	// require = 0: if a performance mod (Sodium, etc.) has already replaced this method,
	// the injection just no-ops instead of hard-crashing the game at load.
	@Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true, require = 0)
	private void luckysui$noVignette(DrawContext context, Entity entity, CallbackInfo ci) {
		try {
			LuckysConfig cfg = ConfigManager.get();
			if (cfg.masterEnabled && cfg.noVignette) {
				ci.cancel();
			}
		} catch (Throwable t) {
			LuckysUI.warnOnce("no vignette", t);
		}
	}
}
