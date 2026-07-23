package me.lucky.luckysui.hud.elements;

import me.lucky.luckysui.hud.LuckysHudElement;
import me.lucky.luckysui.util.ColorUtil;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;

public class KeystrokesElement extends LuckysHudElement {
	private static final int BOX = 18;
	private static final int GAP = 2;
	private static final int W = BOX * 3 + GAP * 2;

	public KeystrokesElement() {
		super("keystrokes", "Keystrokes", true, 0.012f, 0.55f);
	}

	@Override
	public int width(MinecraftClient mc) {
		return W;
	}

	@Override
	public int height(MinecraftClient mc) {
		return BOX * 2 + 12 + BOX + GAP * 3;
	}

	@Override
	public void render(DrawContext ctx, MinecraftClient mc) {
		bg(ctx, mc);
		var opts = mc.options;
		// W
		key(ctx, mc, BOX + GAP, 0, BOX, BOX, label(opts.forwardKey, "W"), pressed(mc, opts.forwardKey));
		// A S D
		int row2 = BOX + GAP;
		key(ctx, mc, 0, row2, BOX, BOX, label(opts.leftKey, "A"), pressed(mc, opts.leftKey));
		key(ctx, mc, BOX + GAP, row2, BOX, BOX, label(opts.backKey, "S"), pressed(mc, opts.backKey));
		key(ctx, mc, (BOX + GAP) * 2, row2, BOX, BOX, label(opts.rightKey, "D"), pressed(mc, opts.rightKey));
		// space
		int row3 = row2 + BOX + GAP;
		key(ctx, mc, 0, row3, W, 12, "———", pressed(mc, opts.jumpKey));
		// mouse
		int row4 = row3 + 12 + GAP;
		int half = (W - GAP) / 2;
		key(ctx, mc, 0, row4, half, BOX, "LMB", pressed(mc, opts.attackKey));
		key(ctx, mc, half + GAP, row4, half, BOX, "RMB", pressed(mc, opts.useKey));
	}

	private boolean pressed(MinecraftClient mc, KeyBinding binding) {
		return mc.player != null && binding.isPressed();
	}

	private String label(KeyBinding binding, String fallback) {
		String s = binding.getBoundKeyLocalizedText().getString();
		if (s.isEmpty() || s.length() > 3) {
			return fallback;
		}
		return s.toUpperCase();
	}

	private void key(DrawContext ctx, MinecraftClient mc, int x, int y, int w, int h, String label, boolean pressed) {
		int bgColor = pressed ? ColorUtil.withAlpha(accent(), 0xE0) : 0x66101018;
		ctx.fill(x, y, x + w, y + h, bgColor);
		int textColor = pressed ? 0xFF16121C : 0xFFEEEEF4;
		text(ctx, mc, label, x + w / 2 - textW(mc, label) / 2, y + h / 2 - 4, textColor);
	}
}
