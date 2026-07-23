package me.lucky.luckysui.hud.elements;

import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.hud.LuckysHudElement;
import me.lucky.luckysui.util.CpsTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class CpsElement extends LuckysHudElement {
	public CpsElement() {
		super("cps", "CPS Counter", true, 0.005f, 0.065f);
	}

	private String value() {
		if (ConfigManager.get().cpsShowRight) {
			return CpsTracker.left() + " | " + CpsTracker.right();
		}
		return Integer.toString(CpsTracker.left());
	}

	@Override
	public int width(MinecraftClient mc) {
		return textW(mc, "CPS ") + textW(mc, value());
	}

	@Override
	public int height(MinecraftClient mc) {
		return 10;
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		bg(ctx, mc);
		text(ctx, mc, "CPS ", 0, 0, DIM);
		text(ctx, mc, value(), textW(mc, "CPS "), 0, accent());
	}
}
