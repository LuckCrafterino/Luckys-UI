package me.lucky.luckysui.hud.elements;

import me.lucky.luckysui.hud.LuckysHudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class FpsElement extends LuckysHudElement {
	public FpsElement() {
		super("fps", "FPS", true, 0.005f, 0.005f);
	}

	private String value(MinecraftClient mc) {
		return Integer.toString(mc.getCurrentFps());
	}

	@Override
	public int width(MinecraftClient mc) {
		return textW(mc, value(mc)) + textW(mc, " fps");
	}

	@Override
	public int height(MinecraftClient mc) {
		return 10;
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		bg(ctx, mc);
		String v = value(mc);
		text(ctx, mc, v, 0, 0, accent());
		text(ctx, mc, " fps", textW(mc, v), 0, DIM);
	}
}
