package me.lucky.luckysui.hud.elements;

import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.hud.LuckysHudElement;
import me.lucky.luckysui.util.PopTracker;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class PopCounterElement extends LuckysHudElement {
	public PopCounterElement() {
		super("pops", "Pop Counter", true, 0.665f, 0.845f);
	}

	private String value(MinecraftClient mc) {
		StringBuilder sb = new StringBuilder("Pops ").append(PopTracker.ownPops());
		if (ConfigManager.get().popCounterShowTarget && PopTracker.lastTargetName() != null) {
			String name = PopTracker.lastTargetName();
			if (name.length() > 10) {
				name = name.substring(0, 10);
			}
			sb.append(" | ").append(name).append(" ").append(PopTracker.lastTargetPops());
		}
		return sb.toString();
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
