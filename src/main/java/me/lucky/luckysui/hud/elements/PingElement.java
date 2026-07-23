package me.lucky.luckysui.hud.elements;

import me.lucky.luckysui.hud.LuckysHudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class PingElement extends LuckysHudElement {
	public PingElement() {
		super("ping", "Ping", true, 0.005f, 0.035f);
	}

	private int ping(MinecraftClient mc) {
		if (mc.player != null && mc.getNetworkHandler() != null) {
			PlayerListEntry entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
			if (entry != null) {
				return entry.getLatency();
			}
		}
		return 0;
	}

	@Override
	public int width(MinecraftClient mc) {
		return textW(mc, ping(mc) + " ms");
	}

	@Override
	public int height(MinecraftClient mc) {
		return 10;
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		bg(ctx, mc);
		int ping = ping(mc);
		int color = ping < 80 ? 0xFF7CFC8F : ping < 180 ? 0xFFFFD866 : 0xFFFF6B6B;
		String v = Integer.toString(ping);
		text(ctx, mc, v, 0, 0, color);
		text(ctx, mc, " ms", textW(mc, v), 0, DIM);
	}
}
