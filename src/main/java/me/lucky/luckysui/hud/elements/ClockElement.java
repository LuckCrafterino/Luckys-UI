package me.lucky.luckysui.hud.elements;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import me.lucky.luckysui.LuckysUIClient;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import me.lucky.luckysui.hud.LuckysHudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class ClockElement extends LuckysHudElement {
	private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

	public ClockElement() {
		super("clock", "Clock / Session Timer", false, 0.005f, 0.095f);
	}

	private String value() {
		if (ConfigManager.get().clockMode == LuckysConfig.ClockMode.REAL) {
			return LocalTime.now().format(TIME);
		}
		long s = (System.currentTimeMillis() - LuckysUIClient.SESSION_START) / 1000L;
		long h = s / 3600L;
		long m = (s % 3600L) / 60L;
		long sec = s % 60L;
		return h > 0 ? String.format("%d:%02d:%02d", h, m, sec) : String.format("%02d:%02d", m, sec);
	}

	@Override
	public int width(MinecraftClient mc) {
		return textW(mc, value());
	}

	@Override
	public int height(MinecraftClient mc) {
		return 10;
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		bg(ctx, mc);
		text(ctx, mc, value(), 0, 0, WHITE);
	}
}
