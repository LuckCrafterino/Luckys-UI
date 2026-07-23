package me.lucky.luckysui.screen;

import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.screen.widget.Rows;
import me.lucky.luckysui.util.ColorUtil;
import me.lucky.luckysui.util.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

/** A full HSV color picker: saturation/value box, hue bar, an editable hex field
 *  (type or paste any color) and quick swatches. Pure client UI — no mixins, so it
 *  is inherently compatible with every mod. Live-applies as you drag. */
public class ColorPickerScreen extends Screen {
	private final Screen parent;
	private final IntSupplier get;
	private final IntConsumer set;

	private float hue;
	private float sat;
	private float val;

	private TextFieldWidget hexField;
	private boolean updatingField = false;
	private boolean draggingSv = false;
	private boolean draggingHue = false;

	private int panelX;
	private int panelY;
	private int panelW;
	private int panelH;
	private int svX;
	private int svY;
	private int svW;
	private int svH;
	private int hueX;
	private int hueW;

	public ColorPickerScreen(Screen parent, String title, IntSupplier get, IntConsumer set) {
		super(Text.literal(title));
		this.parent = parent;
		this.get = get;
		this.set = set;
	}

	/** Build a settings row that opens this picker for the given color field. */
	public static Rows.Color row(Screen parent, String label, IntSupplier get, IntConsumer set) {
		return new Rows.Color(label, get, set,
				() -> MinecraftClient.getInstance().setScreen(new ColorPickerScreen(parent, label, get, set)));
	}

	@Override
	protected void init() {
		float[] hsv = ColorUtil.rgbToHsv(get.getAsInt());
		hue = hsv[0];
		sat = hsv[1];
		val = hsv[2];

		panelW = Math.min(300, width - 40);
		panelX = (width - panelW) / 2;
		panelH = Math.min(228, height - 40);
		panelY = (height - panelH) / 2;

		svX = panelX + 14;
		svY = panelY + 30;
		svW = panelW - 28 - 26;
		svH = 108;
		hueX = svX + svW + 10;
		hueW = 16;

		int fieldY = svY + svH + 10;
		hexField = new TextFieldWidget(textRenderer, svX + 12, fieldY, 76, 18, Text.literal("hex"));
		hexField.setMaxLength(7);
		hexField.setTextPredicate(s -> s.matches("#?[0-9a-fA-F]{0,6}"));
		hexField.setText(ColorUtil.toHex(get.getAsInt()));
		hexField.setChangedListener(this::onHexChanged);
		addDrawableChild(hexField);

		addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
				.dimensions(panelX + 14, panelY + panelH - 26, panelW - 28, 20).build());
	}

	private void onHexChanged(String text) {
		if (updatingField) {
			return;
		}
		int parsed = ColorUtil.parseHex(text);
		if (parsed != -1) {
			apply(parsed);
			float[] hsv = ColorUtil.rgbToHsv(parsed);
			hue = hsv[0];
			sat = hsv[1];
			val = hsv[2];
		}
	}

	private void apply(int argb) {
		set.accept(argb);
	}

	/** Recompute the color from the current H/S/V and push it to the setting + hex field. */
	private void commitHsv() {
		int rgb = ColorUtil.hsvToRgb(hue, sat, val);
		apply(0xFF000000 | rgb);
		updatingField = true;
		if (hexField != null && !hexField.isFocused()) {
			hexField.setText(ColorUtil.toHex(rgb));
		}
		updatingField = false;
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float deltaTicks) {
		int r = ConfigManager.get().uiCornerRadius;
		Draw.shadow(ctx, panelX, panelY, panelW, panelH, r, 4);
		Draw.roundedFill(ctx, panelX, panelY, panelW, panelH, r, 0xF0120B1C);
		Draw.roundedOutline(ctx, panelX, panelY, panelW, panelH, r, ColorUtil.accent());
		ctx.drawText(textRenderer, getTitle().getString(), panelX + 12, panelY + 11, ColorUtil.accent(), true);

		try {
			// SV box: one vertical gradient strip per column (hue@full-value -> black).
			for (int x = 0; x < svW; x++) {
				int top = 0xFF000000 | ColorUtil.hsvToRgb(hue, x / (float) svW, 1f);
				ctx.fillGradient(svX + x, svY, svX + x + 1, svY + svH, top, 0xFF000000);
			}
			ctx.drawStrokedRectangle(svX - 1, svY - 1, svW + 2, svH + 2, 0xFF000000);
			int cx = svX + Math.round(sat * svW);
			int cy = svY + Math.round((1f - val) * svH);
			ctx.drawStrokedRectangle(cx - 3, cy - 3, 6, 6, 0xFFFFFFFF);
			ctx.drawStrokedRectangle(cx - 2, cy - 2, 4, 4, 0xFF000000);

			// Hue bar
			for (int y = 0; y < svH; y++) {
				int c = 0xFF000000 | ColorUtil.hsvToRgb(y / (float) svH, 1f, 1f);
				ctx.fill(hueX, svY + y, hueX + hueW, svY + y + 1, c);
			}
			ctx.drawStrokedRectangle(hueX - 1, svY - 1, hueW + 2, svH + 2, 0xFF000000);
			int hy = svY + Math.round(hue * svH);
			ctx.fill(hueX - 2, hy - 1, hueX + hueW + 2, hy + 1, 0xFFFFFFFF);

			// Hex label + live preview chip
			int fieldY = svY + svH + 10;
			ctx.drawText(textRenderer, "#", svX, fieldY + 5, 0xFFB8B8C4, true);
			int previewX = svX + 100;
			ctx.fill(previewX, fieldY, previewX + panelW - 28 - 100, fieldY + 18, 0xFF000000 | (get.getAsInt() & 0xFFFFFF));
			ctx.drawStrokedRectangle(previewX, fieldY, panelW - 28 - 100, 18, 0xFF000000);

			// Quick swatches
			int swY = fieldY + 26;
			int size = 14;
			int gap = 4;
			for (int i = 0; i < Rows.SWATCHES.length; i++) {
				int sx = svX + i * (size + gap);
				ctx.fill(sx, swY, sx + size, swY + size, 0xFF000000 | (Rows.SWATCHES[i] & 0xFFFFFF));
				if ((get.getAsInt() & 0xFFFFFF) == (Rows.SWATCHES[i] & 0xFFFFFF)) {
					ctx.drawStrokedRectangle(sx - 1, swY - 1, size + 2, size + 2, 0xFFFFFFFF);
				}
			}
		} catch (Throwable t) {
			LuckysUI.warnOnce("color picker render", t);
		}

		super.render(ctx, mouseX, mouseY, deltaTicks);
	}

	private boolean inSv(double mx, double my) {
		return mx >= svX && mx <= svX + svW && my >= svY && my <= svY + svH;
	}

	private boolean inHue(double mx, double my) {
		return mx >= hueX && mx <= hueX + hueW && my >= svY && my <= svY + svH;
	}

	private void pickSv(double mx, double my) {
		sat = clamp01((float) ((mx - svX) / svW));
		val = 1f - clamp01((float) ((my - svY) / svH));
		commitHsv();
	}

	private void pickHue(double my) {
		hue = clamp01((float) ((my - svY) / svH));
		commitHsv();
	}

	private static float clamp01(float v) {
		return Math.max(0f, Math.min(1f, v));
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (super.mouseClicked(click, doubled)) {
			return true;
		}
		if (click.button() != 0) {
			return false;
		}
		double mx = click.x();
		double my = click.y();
		if (inSv(mx, my)) {
			draggingSv = true;
			pickSv(mx, my);
			return true;
		}
		if (inHue(mx, my)) {
			draggingHue = true;
			pickHue(my);
			return true;
		}
		// swatches
		int fieldY = svY + svH + 10;
		int swY = fieldY + 26;
		int size = 14;
		int gap = 4;
		for (int i = 0; i < Rows.SWATCHES.length; i++) {
			int sx = svX + i * (size + gap);
			if (mx >= sx && mx <= sx + size && my >= swY && my <= swY + size) {
				int argb = 0xFF000000 | (Rows.SWATCHES[i] & 0xFFFFFF);
				apply(argb);
				float[] hsv = ColorUtil.rgbToHsv(argb);
				hue = hsv[0];
				sat = hsv[1];
				val = hsv[2];
				updatingField = true;
				hexField.setText(ColorUtil.toHex(argb));
				updatingField = false;
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		if (draggingSv) {
			pickSv(click.x(), click.y());
			return true;
		}
		if (draggingHue) {
			pickHue(click.y());
			return true;
		}
		return super.mouseDragged(click, offsetX, offsetY);
	}

	@Override
	public boolean mouseReleased(Click click) {
		draggingSv = false;
		draggingHue = false;
		return super.mouseReleased(click);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void removed() {
		ConfigManager.save();
	}

	@Override
	public void close() {
		client.setScreen(parent);
	}
}
