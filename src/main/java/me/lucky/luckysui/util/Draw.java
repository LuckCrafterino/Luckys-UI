package me.lucky.luckysui.util;

import net.minecraft.client.gui.DrawContext;

/** Rounded rectangles + soft shadows. Minecraft has no native rounded-rect, so corners
 *  are built from per-row spans using the circle equation. */
public final class Draw {
	private Draw() {
	}

	public static void roundedFill(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
		if (w <= 0 || h <= 0) {
			return;
		}
		r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
		if (r == 0) {
			ctx.fill(x, y, x + w, y + h, color);
			return;
		}
		ctx.fill(x, y + r, x + w, y + h - r, color);
		for (int i = 0; i < r; i++) {
			int inset = cornerInset(r, i);
			ctx.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
			ctx.fill(x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
		}
	}

	public static void roundedOutline(DrawContext ctx, int x, int y, int w, int h, int r, int color) {
		if (w <= 0 || h <= 0) {
			return;
		}
		r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
		if (r == 0) {
			ctx.drawStrokedRectangle(x, y, w, h, color);
			return;
		}
		ctx.fill(x + r, y, x + w - r, y + 1, color);
		ctx.fill(x + r, y + h - 1, x + w - r, y + h, color);
		ctx.fill(x, y + r, x + 1, y + h - r, color);
		ctx.fill(x + w - 1, y + r, x + w, y + h - r, color);
		for (int i = 0; i < r; i++) {
			int inset = cornerInset(r, i);
			ctx.fill(x + inset, y + i, x + inset + 1, y + i + 1, color);
			ctx.fill(x + w - inset - 1, y + i, x + w - inset, y + i + 1, color);
			ctx.fill(x + inset, y + h - 1 - i, x + inset + 1, y + h - i, color);
			ctx.fill(x + w - inset - 1, y + h - 1 - i, x + w - inset, y + h - i, color);
		}
	}

	/** Soft drop shadow behind a rounded panel — a few expanding translucent layers. */
	public static void shadow(DrawContext ctx, int x, int y, int w, int h, int r, int layers) {
		for (int i = layers; i >= 1; i--) {
			int alpha = Math.max(3, 14 - i * 2);
			roundedFill(ctx, x - i, y - i + 2, w + i * 2, h + i * 2, r + i, alpha << 24);
		}
	}

	private static int cornerInset(int r, int row) {
		double dy = r - row - 0.5;
		return (int) Math.round(r - Math.sqrt(Math.max(0, (double) r * r - dy * dy)));
	}
}
