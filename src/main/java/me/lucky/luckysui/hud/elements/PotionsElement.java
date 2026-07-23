package me.lucky.luckysui.hud.elements;

import java.util.ArrayList;
import java.util.List;

import me.lucky.luckysui.hud.LuckysHudElement;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectCategory;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;

public class PotionsElement extends LuckysHudElement {
	private record Line(String text, int color) {
	}

	public PotionsElement() {
		super("potions", "Potion Effects", true, 0.72f, 0.01f);
	}

	private List<Line> lines(MinecraftClient mc) {
		List<Line> lines = new ArrayList<>();
		if (mc.player == null) {
			lines.add(new Line("Strength II · 1:23", 0xFF7CFC8F));
			lines.add(new Line("Fire Resistance · 4:05", 0xFF7CFC8F));
			return lines;
		}
		float tickRate = mc.world != null ? mc.world.getTickManager().getTickRate() : 20.0f;
		for (StatusEffectInstance inst : mc.player.getStatusEffects()) {
			String name = inst.getEffectType().value().getName().getString();
			if (inst.getAmplifier() > 0) {
				name += " " + (inst.getAmplifier() + 1);
			}
			String time = inst.isInfinite() ? "∞" : StatusEffectUtil.getDurationText(inst, 1.0f, tickRate).getString();
			StatusEffectCategory cat = inst.getEffectType().value().getCategory();
			int color = cat == StatusEffectCategory.HARMFUL ? 0xFFFF6B6B
					: cat == StatusEffectCategory.BENEFICIAL ? 0xFF7CFC8F : 0xFFCCCCCC;
			lines.add(new Line(name + " · " + time, color));
		}
		return lines;
	}

	@Override
	public int width(MinecraftClient mc) {
		int w = 60;
		for (Line line : lines(mc)) {
			w = Math.max(w, textW(mc, line.text()));
		}
		return w;
	}

	@Override
	public int height(MinecraftClient mc) {
		return Math.max(10, lines(mc).size() * 11 - 1);
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		List<Line> lines = lines(mc);
		if (lines.isEmpty()) {
			return;
		}
		bg(ctx, mc);
		int y = 0;
		for (Line line : lines) {
			text(ctx, mc, line.text(), 0, y, line.color());
			y += 11;
		}
	}
}
