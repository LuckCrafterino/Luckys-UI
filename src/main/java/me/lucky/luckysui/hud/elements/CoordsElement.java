package me.lucky.luckysui.hud.elements;

import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.hud.LuckysHudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.world.World;

public class CoordsElement extends LuckysHudElement {
	public CoordsElement() {
		super("coords", "Coordinates", true, 0.005f, 0.90f);
	}

	private String mainLine(MinecraftClient mc) {
		if (mc.player == null) {
			return "128 64 -256";
		}
		return String.format("%.0f %.0f %.0f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
	}

	private String otherLine(MinecraftClient mc) {
		if (!ConfigManager.get().coordsNetherConversion) {
			return null;
		}
		if (mc.player == null || mc.world == null) {
			return "Nether: 16 -32";
		}
		boolean inNether = mc.world.getRegistryKey() == World.NETHER;
		double factor = inNether ? 8.0 : 0.125;
		String label = inNether ? "Over: " : "Nether: ";
		return label + String.format("%.0f %.0f", mc.player.getX() * factor, mc.player.getZ() * factor);
	}

	@Override
	public int width(MinecraftClient mc) {
		int w = textW(mc, "XYZ ") + textW(mc, mainLine(mc));
		String other = otherLine(mc);
		if (other != null) {
			w = Math.max(w, textW(mc, other));
		}
		return w;
	}

	@Override
	public int height(MinecraftClient mc) {
		return otherLine(mc) != null ? 21 : 10;
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		bg(ctx, mc);
		text(ctx, mc, "XYZ ", 0, 0, DIM);
		text(ctx, mc, mainLine(mc), textW(mc, "XYZ "), 0, WHITE);
		String other = otherLine(mc);
		if (other != null) {
			text(ctx, mc, other, 0, 11, DIM);
		}
	}
}
