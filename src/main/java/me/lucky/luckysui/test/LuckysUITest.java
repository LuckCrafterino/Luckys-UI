package me.lucky.luckysui.test;

import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.hud.HudManager;
import me.lucky.luckysui.hud.LuckysHudElement;
import me.lucky.luckysui.screen.ColorPickerScreen;
import me.lucky.luckysui.screen.ElementSettingsScreen;
import me.lucky.luckysui.screen.HudEditScreen;
import me.lucky.luckysui.screen.LuckysConfigScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/**
 * Automated regression test (runs via gradlew runClientGameTest, never in normal play).
 * Reproduces the 0.1.0 crash path (config screen from title = "Can only blur once per
 * frame") and renders every custom screen — config, per-element settings, HUD editor —
 * so any render crash fails the build.
 */
public class LuckysUITest implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		// Config screen — the screen that crashed in 0.1.0
		context.setScreen(() -> new LuckysConfigScreen(null));
		context.waitTicks(30);
		context.takeScreenshot("luckysui-config-screen");

		// Per-element deep settings screen (v0.2), with live preview
		LuckysHudElement first = HudManager.ELEMENTS.get(0);
		context.setScreen(() -> new ElementSettingsScreen(null, first));
		context.waitTicks(30);
		context.takeScreenshot("luckysui-element-settings");

		// Full HSV/hex color picker (v0.2.1)
		context.setScreen(() -> new ColorPickerScreen(null, "Accent color",
				() -> ConfigManager.get().accentColor, v -> ConfigManager.get().accentColor = v));
		context.waitTicks(30);
		context.takeScreenshot("luckysui-color-picker");

		// HUD editor — custom renderBackground override + anchor geometry
		context.setScreen(() -> new HudEditScreen(null));
		context.waitTicks(30);
		context.takeScreenshot("luckysui-hud-editor");

		context.setScreen(() -> null);
	}
}
