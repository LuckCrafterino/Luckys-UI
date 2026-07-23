package me.lucky.luckysui.mixin;

import me.lucky.luckysui.util.HotbarSync;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerInventory.class)
public class PlayerInventoryMixin {
	@Inject(method = "setSelectedSlot", at = @At("TAIL"), require = 0)
	private void luckysui$hotbarSync(int slot, CallbackInfo ci) {
		MinecraftClient mc = MinecraftClient.getInstance();
		// Only react to the local player's own hotbar changes.
		if (mc.player != null && mc.player.getInventory() == (Object) this) {
			HotbarSync.onSlotChanged();
		}
	}
}
