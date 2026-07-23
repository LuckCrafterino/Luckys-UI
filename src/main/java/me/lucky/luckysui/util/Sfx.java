package me.lucky.luckysui.util;

import me.lucky.luckysui.config.ConfigManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;

/** Tiny UI click feedback — makes the menu feel responsive instead of dead. */
public final class Sfx {
	private Sfx() {
	}

	public static void click() {
		click(1.0f);
	}

	/** pitch > 1 reads as "on", < 1 reads as "off". */
	public static void click(float pitch) {
		try {
			if (!ConfigManager.get().uiSounds) {
				return;
			}
			MinecraftClient mc = MinecraftClient.getInstance();
			if (mc != null && mc.getSoundManager() != null) {
				mc.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.UI_BUTTON_CLICK, pitch));
			}
		} catch (Throwable ignored) {
			// never let a sound break the UI
		}
	}
}
