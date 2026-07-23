package me.lucky.luckysui.hud.elements;

import me.lucky.luckysui.hud.LuckysHudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public class DirectionElement extends LuckysHudElement {
	public DirectionElement() {
		super("direction", "Direction", false, 0.005f, 0.935f);
	}

	private String value(MinecraftClient mc) {
		if (mc.player == null) {
			return "S · 180°";
		}
		String name = switch (mc.player.getHorizontalFacing()) {
			case NORTH -> "N";
			case SOUTH -> "S";
			case EAST -> "E";
			case WEST -> "W";
			default -> "?";
		};
		return name + String.format(" · %.0f°", MathHelper.wrapDegrees(mc.player.getYaw()));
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
