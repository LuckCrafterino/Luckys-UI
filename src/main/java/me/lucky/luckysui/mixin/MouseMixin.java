package me.lucky.luckysui.mixin;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.util.CpsTracker;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
	@Inject(method = "onMouseButton", at = @At("HEAD"))
	private void luckysui$countClicks(long window, MouseInput input, int action, CallbackInfo ci) {
		try {
			if (action == GLFW.GLFW_PRESS) {
				CpsTracker.onClick(input.button());
			}
		} catch (Throwable t) {
			LuckysUI.warnOnce("cps tracking", t);
		}
	}
}
