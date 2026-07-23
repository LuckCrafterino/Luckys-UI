package me.lucky.luckysui.screen.widget;

import java.util.ArrayList;
import java.util.List;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.util.Draw;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** A scrollable, scissor-clipped column of {@link Rows.Row}. Handles hover, click,
 *  slider dragging and scrolling so every screen shares one list implementation. */
public class RowList {
	private int x;
	private int y;
	private int w;
	private int h;
	private final List<Rows.Row> rows = new ArrayList<>();
	private double scroll;
	private double targetScroll;
	private long lastScrollMs = System.currentTimeMillis();
	private Rows.Slider dragging;
	private int dragRowX;
	private int dragRowW;

	public void bounds(int x, int y, int w, int h) {
		this.x = x;
		this.y = y;
		this.w = w;
		this.h = h;
	}

	public void setRows(List<Rows.Row> newRows) {
		rows.clear();
		rows.addAll(newRows);
		scroll = 0;
		targetScroll = 0;
		dragging = null;
	}

	/** Ease the scroll position toward its target for smooth wheel scrolling. */
	private void tickScroll() {
		long now = System.currentTimeMillis();
		float dt = Math.min(0.1f, (now - lastScrollMs) / 1000f);
		lastScrollMs = now;
		if (!ConfigManager.get().uiAnimations) {
			scroll = targetScroll;
			return;
		}
		scroll += (targetScroll - scroll) * Math.min(1f, dt * 16f);
		if (Math.abs(targetScroll - scroll) < 0.35) {
			scroll = targetScroll;
		}
	}

	private int contentHeight() {
		int total = 0;
		for (Rows.Row r : rows) {
			total += r.height();
		}
		return total;
	}

	public void render(DrawContext ctx, TextRenderer tr, int mouseX, int mouseY) {
		tickScroll();
		int rowX = x + 2;
		int rowW = w - 6;
		ctx.enableScissor(x, y, x + w, y + h);
		try {
			int cy = y - (int) scroll;
			for (Rows.Row row : rows) {
				int rh = row.height();
				if (cy + rh >= y && cy <= y + h) {
					boolean hover = row.interactive()
							&& mouseX >= rowX && mouseX <= rowX + rowW
							&& mouseY >= Math.max(cy, y) && mouseY < Math.min(cy + rh - 2, y + h);
					float ht = row.hover.update(hover ? 1f : 0f, 14f);
					if (ht > 0.01f) {
						Draw.roundedFill(ctx, rowX - 2, cy - 1, rowW + 4, rh - 2, 3,
								((int) (26 * ht) << 24) | 0xFFFFFF);
					}
					try {
						row.render(ctx, tr, rowX, cy, rowW, mouseX, mouseY, hover);
					} catch (Throwable t) {
						LuckysUI.warnOnce("row render", t);
					}
				}
				cy += rh;
			}
		} finally {
			ctx.disableScissor();
		}

		int content = contentHeight();
		if (content > h) {
			int barH = Math.max(20, h * h / content);
			int barY = y + (int) ((h - barH) * (scroll / (content - h)));
			ctx.fill(x + w - 3, barY, x + w, barY + barH, 0x66FFFFFF);
		}
	}

	public boolean click(double mx, double my) {
		if (my < y || my > y + h || mx < x || mx > x + w) {
			return false;
		}
		int rowX = x + 2;
		int rowW = w - 6;
		int cy = y - (int) scroll;
		for (Rows.Row row : rows) {
			int rh = row.height();
			if (my >= cy && my < cy + rh) {
				if (!row.interactive()) {
					return false;
				}
				boolean handled;
				try {
					handled = row.click(rowX, cy, rowW, mx, my);
				} catch (Throwable t) {
					LuckysUI.warnOnce("row click", t);
					handled = false;
				}
				if (handled) {
					dragging = row.asSlider();
					if (dragging != null) {
						dragRowX = rowX;
						dragRowW = rowW;
					}
				}
				return handled;
			}
			cy += rh;
		}
		return false;
	}

	public boolean drag(double mx) {
		if (dragging != null) {
			dragging.drag(dragRowX, dragRowW, mx);
			return true;
		}
		return false;
	}

	public void release() {
		dragging = null;
	}

	public boolean scroll(double amount) {
		int content = contentHeight();
		if (content > h) {
			targetScroll = Math.max(0, Math.min(targetScroll - amount * Rows.ROW_H * 1.5, content - h));
			return true;
		}
		return false;
	}
}
