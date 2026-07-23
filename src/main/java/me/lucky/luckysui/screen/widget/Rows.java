package me.lucky.luckysui.screen.widget;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import me.lucky.luckysui.hud.LuckysHudElement;
import me.lucky.luckysui.util.Anim;
import me.lucky.luckysui.util.ColorUtil;
import me.lucky.luckysui.util.Draw;
import me.lucky.luckysui.util.Sfx;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Reusable settings rows shared by every Lucky's UI screen. */
public final class Rows {
	public static final int ROW_H = 22;
	public static final int TOGGLE_W = 26;
	public static final int TOGGLE_H = 13;

	private static final int LABEL = 0xFFE6E2EE;
	private static final int MUTED = 0xFF8880A0;

	public static final int[] SWATCHES = {
			0xFFB24BF3, 0xFFE066FF, 0xFFFF5C8A, 0xFFFF6B4A, 0xFFFFD866,
			0xFF7CFC8F, 0xFF4AE0E0, 0xFF5C8AFF, 0xFFF4F2F8, 0xFF101018
	};

	private Rows() {
	}

	/** "SOME_VALUE" -> "Some value". */
	public static String pretty(String enumName) {
		String s = enumName.toLowerCase().replace('_', ' ');
		return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
	}

	/** Animated, rounded toggle pill. t = 0 (off) .. 1 (on). */
	private static void drawToggle(DrawContext ctx, int x, int y, float t) {
		int track = ColorUtil.lerp(0x39324A, ColorUtil.accent() & 0xFFFFFF, t);
		Draw.roundedFill(ctx, x, y, TOGGLE_W, TOGGLE_H, TOGGLE_H / 2, ColorUtil.withAlpha(track, 0xDD));
		int knobX = x + 2 + Math.round(t * (TOGGLE_W - 13));
		Draw.roundedFill(ctx, knobX, y + 2, 9, TOGGLE_H - 4, (TOGGLE_H - 4) / 2, 0xFFF4F2F8);
	}

	public abstract static class Row {
		/** Hover fade, driven by RowList. */
		public final Anim hover = new Anim(0f);

		public int height() {
			return ROW_H;
		}

		public boolean interactive() {
			return true;
		}

		public Slider asSlider() {
			return null;
		}

		public abstract void render(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, boolean hover);

		public boolean click(int x, int y, int w, double mx, double my) {
			return false;
		}
	}

	public static class Header extends Row {
		private final String label;

		public Header(String label) {
			this.label = label;
		}

		@Override
		public int height() {
			return 15;
		}

		@Override
		public boolean interactive() {
			return false;
		}

		@Override
		public void render(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, boolean hover) {
			ctx.drawText(tr, label.toUpperCase(), x, y + 4, MUTED, true);
			int lw = tr.getWidth(label.toUpperCase());
			ctx.fill(x + lw + 6, y + 8, x + w, y + 9, 0x33FFFFFF);
		}
	}

	public static class Toggle extends Row {
		private final String label;
		private final BooleanSupplier get;
		private final Consumer<Boolean> set;
		private final Anim anim = new Anim(0f);

		public Toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
			this.label = label;
			this.get = get;
			this.set = set;
			this.anim.set(get.getAsBoolean() ? 1f : 0f);
		}

		@Override
		public void render(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, boolean hover) {
			ctx.drawText(tr, label, x, y + 6, LABEL, true);
			drawToggle(ctx, x + w - TOGGLE_W, y + 3, anim.update(get.getAsBoolean() ? 1f : 0f, 16f));
		}

		@Override
		public boolean click(int x, int y, int w, double mx, double my) {
			boolean next = !get.getAsBoolean();
			set.accept(next);
			Sfx.click(next ? 1.1f : 0.85f);
			return true;
		}
	}

	public static class Cycle<E> extends Row {
		private final String label;
		private final E[] values;
		private final Supplier<E> get;
		private final Consumer<E> set;
		private final Function<E, String> pretty;

		public Cycle(String label, E[] values, Supplier<E> get, Consumer<E> set, Function<E, String> pretty) {
			this.label = label;
			this.values = values;
			this.get = get;
			this.set = set;
			this.pretty = pretty;
		}

		@Override
		public void render(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, boolean hover) {
			ctx.drawText(tr, label, x, y + 6, LABEL, true);
			String v = "◂ " + pretty.apply(get.get()) + " ▸";
			ctx.drawText(tr, v, x + w - tr.getWidth(v), y + 6, ColorUtil.accent(), true);
		}

		@Override
		public boolean click(int x, int y, int w, double mx, double my) {
			int idx = 0;
			E cur = get.get();
			for (int i = 0; i < values.length; i++) {
				if (values[i] == cur) {
					idx = i;
					break;
				}
			}
			set.accept(values[(idx + 1) % values.length]);
			Sfx.click();
			return true;
		}
	}

	public static class Slider extends Row {
		private static final int SW = 100;
		private final String label;
		private final int min;
		private final int max;
		private final IntSupplier get;
		private final IntConsumer set;
		private final String unit;

		public Slider(String label, int min, int max, IntSupplier get, IntConsumer set, String unit) {
			this.label = label;
			this.min = min;
			this.max = max;
			this.get = get;
			this.set = set;
			this.unit = unit;
		}

		@Override
		public Slider asSlider() {
			return this;
		}

		@Override
		public void render(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, boolean hover) {
			ctx.drawText(tr, label + " · " + get.getAsInt() + unit, x, y + 6, LABEL, true);
			int sx = x + w - SW;
			int sy = y + 8;
			float t = (get.getAsInt() - min) / (float) (max - min);
			int kx = sx + (int) (t * (SW - 6));
			Draw.roundedFill(ctx, sx, sy, SW, 4, 2, 0xFF39324A);
			Draw.roundedFill(ctx, sx, sy, Math.max(4, kx + 3 - sx), 4, 2, ColorUtil.withAlpha(ColorUtil.accent(), 0xDD));
			Draw.roundedFill(ctx, kx, sy - 3, 6, 10, 3, 0xFFF4F2F8);
		}

		@Override
		public boolean click(int x, int y, int w, double mx, double my) {
			int sx = x + w - SW;
			if (mx >= sx - 6 && mx <= sx + SW + 6) {
				drag(x, w, mx);
				Sfx.click(0.9f);
				return true;
			}
			return false;
		}

		public void drag(int x, int w, double mx) {
			int sx = x + w - SW;
			float t = (float) Math.max(0, Math.min(1, (mx - sx) / SW));
			set.accept(Math.round(min + t * (max - min)));
		}
	}

	public static class Palette extends Row {
		private static final int SIZE = 12;
		private static final int GAP = 3;
		private final String label;
		private final IntSupplier get;
		private final IntConsumer set;

		public Palette(String label, IntSupplier get, IntConsumer set) {
			this.label = label;
			this.get = get;
			this.set = set;
		}

		private int startX(int x, int w) {
			return x + w - SWATCHES.length * (SIZE + GAP) + GAP;
		}

		@Override
		public void render(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, boolean hover) {
			ctx.drawText(tr, label, x, y + 6, LABEL, true);
			int sx = startX(x, w);
			for (int i = 0; i < SWATCHES.length; i++) {
				int cx = sx + i * (SIZE + GAP);
				Draw.roundedFill(ctx, cx, y + 3, SIZE, SIZE, 2, 0xFF000000 | (SWATCHES[i] & 0xFFFFFF));
				if ((get.getAsInt() & 0xFFFFFF) == (SWATCHES[i] & 0xFFFFFF)) {
					Draw.roundedOutline(ctx, cx - 1, y + 2, SIZE + 2, SIZE + 2, 3, 0xFFFFFFFF);
				}
			}
		}

		@Override
		public boolean click(int x, int y, int w, double mx, double my) {
			int sx = startX(x, w);
			for (int i = 0; i < SWATCHES.length; i++) {
				int cx = sx + i * (SIZE + GAP);
				if (mx >= cx && mx <= cx + SIZE) {
					set.accept(SWATCHES[i]);
					Sfx.click();
					return true;
				}
			}
			return false;
		}
	}

	/** A color setting: shows the current hex + a live chip, and opens the full picker on click. */
	public static class Color extends Row {
		private final String label;
		private final IntSupplier get;
		private final Runnable onOpen;

		public Color(String label, IntSupplier get, IntConsumer set, Runnable onOpen) {
			this.label = label;
			this.get = get;
			this.onOpen = onOpen;
		}

		@Override
		public void render(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, boolean hover) {
			ctx.drawText(tr, label, x, y + 6, LABEL, true);
			int chip = 14;
			int chipX = x + w - chip;
			Draw.roundedFill(ctx, chipX, y + 3, chip, chip, 3, 0xFF000000 | (get.getAsInt() & 0xFFFFFF));
			Draw.roundedOutline(ctx, chipX, y + 3, chip, chip, 3, hover ? 0xFFFFFFFF : 0x66FFFFFF);
			String hex = "#" + ColorUtil.toHex(get.getAsInt());
			ctx.drawText(tr, hex, chipX - 6 - tr.getWidth(hex), y + 6, MUTED, true);
		}

		@Override
		public boolean click(int x, int y, int w, double mx, double my) {
			Sfx.click();
			onOpen.run();
			return true;
		}
	}

	public static class Button extends Row {
		private final String label;
		private final Supplier<String> action;
		private final Runnable onClick;

		public Button(String label, Supplier<String> action, Runnable onClick) {
			this.label = label;
			this.action = action;
			this.onClick = onClick;
		}

		@Override
		public void render(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, boolean hover) {
			ctx.drawText(tr, label, x, y + 6, LABEL, true);
			String a = action.get();
			int aw = tr.getWidth(a) + 12;
			int ax = x + w - aw;
			Draw.roundedFill(ctx, ax, y + 2, aw, 16, 3, hover ? ColorUtil.withAlpha(ColorUtil.accent(), 0x66) : 0x44FFFFFF);
			ctx.drawText(tr, a, ax + 6, y + 6, 0xFFF4F2F8, true);
		}

		@Override
		public boolean click(int x, int y, int w, double mx, double my) {
			Sfx.click();
			onClick.run();
			return true;
		}
	}

	/** A HUD element row: name + a ">" affordance that opens its settings, plus an enable toggle. */
	public static class Element extends Row {
		private final LuckysHudElement element;
		private final Consumer<LuckysHudElement> onOpen;
		private final Anim anim = new Anim(0f);

		public Element(LuckysHudElement element, Consumer<LuckysHudElement> onOpen) {
			this.element = element;
			this.onOpen = onOpen;
			this.anim.set(element.state().enabled ? 1f : 0f);
		}

		private int toggleX(int x, int w) {
			return x + w - TOGGLE_W;
		}

		@Override
		public void render(DrawContext ctx, TextRenderer tr, int x, int y, int w, int mouseX, int mouseY, boolean hover) {
			boolean on = element.state().enabled;
			ctx.drawText(tr, element.displayName, x, y + 6, on ? LABEL : MUTED, true);
			ctx.drawText(tr, "›", toggleX(x, w) - 14, y + 6, hover ? ColorUtil.accent() : MUTED, true);
			drawToggle(ctx, toggleX(x, w), y + 3, anim.update(on ? 1f : 0f, 16f));
		}

		@Override
		public boolean click(int x, int y, int w, double mx, double my) {
			if (mx >= toggleX(x, w) - 4) {
				LuckysConfig.ElementState st = element.state();
				st.enabled = !st.enabled;
				Sfx.click(st.enabled ? 1.1f : 0.85f);
			} else {
				Sfx.click();
				onOpen.accept(element);
			}
			return true;
		}
	}
}
