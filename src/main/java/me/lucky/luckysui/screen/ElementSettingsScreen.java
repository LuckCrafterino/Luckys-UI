package me.lucky.luckysui.screen;

import java.util.ArrayList;
import java.util.List;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import me.lucky.luckysui.hud.LuckysHudElement;
import me.lucky.luckysui.screen.widget.RowList;
import me.lucky.luckysui.screen.widget.Rows;
import me.lucky.luckysui.util.ColorUtil;
import me.lucky.luckysui.util.Draw;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.joml.Matrix3x2fStack;

/** Deep per-element style editor: color, background, border, shadow, scale and anchor,
 *  with a live preview of the element at the top of the panel. */
public class ElementSettingsScreen extends Screen {
	private static final int PANEL_W = 400;

	private final Screen parent;
	private final LuckysHudElement element;
	private final RowList list = new RowList();

	private int panelX;
	private int panelY;
	private int panelW;
	private int panelH;
	private int previewY;

	public ElementSettingsScreen(Screen parent, LuckysHudElement element) {
		super(Text.literal(element.displayName));
		this.parent = parent;
		this.element = element;
	}

	@Override
	protected void init() {
		panelW = Math.min(PANEL_W, width - 40);
		panelX = (width - panelW) / 2;
		panelY = 20;
		panelH = height - 40;
		previewY = panelY + 32;

		int listY = panelY + 74;
		int listH = panelH - 74 - 38;
		list.bounds(panelX + 8, listY, panelW - 16, listH);

		addDrawableChild(ButtonWidget.builder(Text.literal("◂ Back"), b -> close())
				.dimensions(panelX + 8, panelY + panelH - 30, panelW - 16, 20).build());

		rebuildRows();
	}

	private void rebuildRows() {
		LuckysConfig.ElementState st = element.state();
		List<Rows.Row> rows = new ArrayList<>();

		rows.add(new Rows.Toggle("Enabled", () -> st.enabled, v -> st.enabled = v));
		rows.add(new Rows.Slider("Scale", 50, 300, () -> Math.round(st.scale * 100), v -> st.scale = v / 100f, "%"));
		rows.add(new Rows.Cycle<>("Anchor", LuckysConfig.Align.values(),
				() -> st.align, v -> st.align = v, v -> Rows.pretty(v.name())));

		rows.add(new Rows.Header("Color"));
		rows.add(new Rows.Cycle<>("Color mode", LuckysConfig.ColorMode.values(),
				() -> st.colorMode, v -> st.colorMode = v, v -> Rows.pretty(v.name())));
		rows.add(ColorPickerScreen.row(this, "Custom color", () -> st.customColor, v -> {
			st.customColor = v;
			st.colorMode = LuckysConfig.ColorMode.CUSTOM;
		}));

		rows.add(new Rows.Header("Background"));
		rows.add(new Rows.Cycle<>("Background", LuckysConfig.TriState.values(),
				() -> st.background, v -> st.background = v, v -> Rows.pretty(v.name())));
		rows.add(new Rows.Slider("Opacity", 0, 255, () -> st.backgroundOpacity, v -> {
			st.backgroundOpacity = v;
			st.background = LuckysConfig.TriState.ON;
		}, ""));
		rows.add(ColorPickerScreen.row(this, "Background color", () -> st.backgroundColor, v -> {
			st.backgroundColor = v;
			st.background = LuckysConfig.TriState.ON;
		}));
		rows.add(new Rows.Toggle("Border", () -> st.border, v -> st.border = v));
		rows.add(ColorPickerScreen.row(this, "Border color", () -> st.borderColor, v -> {
			st.borderColor = v;
			st.border = true;
		}));

		rows.add(new Rows.Header("Text"));
		rows.add(new Rows.Cycle<>("Text shadow", LuckysConfig.TriState.values(),
				() -> st.textShadow, v -> st.textShadow = v, v -> Rows.pretty(v.name())));

		rows.add(new Rows.Header("Reset"));
		rows.add(new Rows.Button("Position & scale", () -> "reset", element::resetPosition));
		rows.add(new Rows.Button("Style overrides", () -> "reset", element::resetStyle));

		list.setRows(rows);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float deltaTicks) {
		int r = ConfigManager.get().uiCornerRadius;
		Draw.shadow(ctx, panelX, panelY, panelW, panelH, r, 4);
		Draw.roundedFill(ctx, panelX, panelY, panelW, panelH, r, 0xF0120B1C);
		Draw.roundedOutline(ctx, panelX, panelY, panelW, panelH, r, ColorUtil.accent());

		ctx.drawText(textRenderer, element.displayName, panelX + 12, panelY + 11, ColorUtil.accent(), true);
		String hint = "live preview ↓";
		ctx.drawText(textRenderer, hint, panelX + panelW - 10 - textRenderer.getWidth(hint), panelY + 11, 0xFF8880A0, true);

		// Live preview strip — renders the actual element with its current style.
		int stripH = 34;
		ctx.fill(panelX + 8, previewY, panelX + panelW - 8, previewY + stripH, 0x40000000);
		ctx.enableScissor(panelX + 8, previewY, panelX + panelW - 8, previewY + stripH);
		try {
			int eh = element.height(client);
			int py = previewY + Math.max(2, (stripH - eh) / 2);
			Matrix3x2fStack m = ctx.getMatrices();
			m.pushMatrix();
			m.translate(panelX + 16, py);
			element.render(ctx, client);
			m.popMatrix();
		} catch (Throwable t) {
			LuckysUI.warnOnce("element preview '" + element.id + "'", t);
		} finally {
			ctx.disableScissor();
		}

		list.render(ctx, textRenderer, mouseX, mouseY);
		super.render(ctx, mouseX, mouseY, deltaTicks);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (super.mouseClicked(click, doubled)) {
			return true;
		}
		if (click.button() != 0) {
			return false;
		}
		return list.click(click.x(), click.y());
	}

	@Override
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		if (list.drag(click.x())) {
			return true;
		}
		return super.mouseDragged(click, offsetX, offsetY);
	}

	@Override
	public boolean mouseReleased(Click click) {
		list.release();
		return super.mouseReleased(click);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (list.scroll(verticalAmount)) {
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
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
