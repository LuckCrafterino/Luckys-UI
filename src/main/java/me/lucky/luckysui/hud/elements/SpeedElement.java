package me.lucky.luckysui.hud.elements;

import me.lucky.luckysui.hud.LuckysHudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class SpeedElement extends LuckysHudElement {
	public SpeedElement() {
		super("speed", "Speed", false, 0.005f, 0.87f);
	}

	private String value(MinecraftClient mc) {
		double bps = 0.0;
		if (mc.player != null) {
			bps = mc.player.getVelocity().horizontalLength() * 20.0;
		}
		return String.format("%.1f b/s", bps);
	}

	@Override
	public int width(MinecraftClient mc) {
		return textW(mc, value(mc));
	}

	@Override
	public int height(MinecraftClient mc) {
		return 10;
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		bg(ctx, mc);
		text(ctx, mc, value(mc), 0, 0, WHITE);
	}
}
