package me.lucky.luckysui.screen;

import java.util.ArrayList;
import java.util.List;

import me.lucky.luckysui.LuckysUI;
import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import me.lucky.luckysui.config.ThemePreset;
import me.lucky.luckysui.hud.HudManager;
import me.lucky.luckysui.hud.LuckysHudElement;
import me.lucky.luckysui.screen.widget.RowList;
import me.lucky.luckysui.screen.widget.Rows;
import me.lucky.luckysui.util.Anim;
import me.lucky.luckysui.util.ColorUtil;
import me.lucky.luckysui.util.Draw;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.joml.Matrix3x2fStack;

public class LuckysConfigScreen extends Screen {
	private static final int PANEL_W = 400;

	private final Screen parent;
	private Tab tab = Tab.HUD;
	private final RowList list = new RowList();
	private final Anim underlineX = new Anim(0f);
	private final Anim underlineW = new Anim(0f);
	private boolean underlineReady = false;

	private int panelX;
	private int panelY;
	private int panelW;
	private int panelH;
	private int tabsY;

	public LuckysConfigScreen(Screen parent) {
		super(Text.literal("Lucky's UI"));
		this.parent = parent;
	}

	private enum Tab {
		HUD("HUD"), RENDER("Render"), THEME("Theme");

		final String label;

		Tab(String label) {
			this.label = label;
		}
	}

	@Override
	protected void init() {
		panelW = Math.min(PANEL_W, width - 40);
		panelX = (width - panelW) / 2;
		panelY = 20;
		panelH = height - 40;
		tabsY = panelY + 40;

		int listY = panelY + 58;
		int listH = panelH - 58 - 38;
		list.bounds(panelX + 8, listY, panelW - 16, listH);

		addDrawableChild(ButtonWidget.builder(Text.literal("Edit HUD Layout"), b -> client.setScreen(new HudEditScreen(this)))
				.dimensions(panelX + 8, panelY + panelH - 30, (panelW - 24) / 2, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
				.dimensions(panelX + panelW / 2 + 4, panelY + panelH - 30, (panelW - 24) / 2, 20).build());
		rebuildRows();
	}

	private void openElement(LuckysHudElement e) {
		client.setScreen(new ElementSettingsScreen(this, e));
	}

	private void rebuildRows() {
		List<Rows.Row> rows = new ArrayList<>();
		LuckysConfig cfg = ConfigManager.get();
		switch (tab) {
			case HUD -> {
				for (LuckysHudElement e : HudManager.ELEMENTS) {
					rows.add(new Rows.Element(e, this::openElement));
				}
				rows.add(new Rows.Header("Element options"));
				rows.add(new Rows.Toggle("Coords: Nether conversion", () -> cfg.coordsNetherConversion, v -> cfg.coordsNetherConversion = v));
				rows.add(new Rows.Toggle("CPS: show right clicks", () -> cfg.cpsShowRight, v -> cfg.cpsShowRight = v));
				rows.add(new Rows.Toggle("Pops: show target pops", () -> cfg.popCounterShowTarget, v -> cfg.popCounterShowTarget = v));
				rows.add(new Rows.Toggle("Items: hide zero counts", () -> cfg.hideZeroItemCounts, v -> cfg.hideZeroItemCounts = v));
				rows.add(new Rows.Cycle<>("Clock mode", LuckysConfig.ClockMode.values(),
						() -> cfg.clockMode, v -> cfg.clockMode = v, v -> Rows.pretty(v.name())));
			}
			case RENDER -> {
				rows.add(new Rows.Toggle("Instant crystal break", () -> cfg.instantCrystalBreak, v -> cfg.instantCrystalBreak = v));
				rows.add(new Rows.Cycle<>("Explosion particles", LuckysConfig.ParticleMode.values(),
						() -> cfg.explosionParticles, v -> cfg.explosionParticles = v, v -> Rows.pretty(v.name())));
				rows.add(new Rows.Toggle("No hurt camera shake", () -> cfg.noHurtCam, v -> cfg.noHurtCam = v));
				rows.add(new Rows.Cycle<>("Fire overlay", LuckysConfig.FireOverlayMode.values(),
						() -> cfg.fireOverlay, v -> cfg.fireOverlay = v, v -> Rows.pretty(v.name())));
				rows.add(new Rows.Toggle("No totem pop flash", () -> cfg.noTotemFlash, v -> cfg.noTotemFlash = v));
				rows.add(new Rows.Toggle("Fullbright", () -> cfg.fullbright, v -> cfg.fullbright = v));
				rows.add(new Rows.Toggle("No vignette", () -> cfg.noVignette, v -> cfg.noVignette = v));
				rows.add(new Rows.Header("⚠ Hotbar Sync — bannable on some servers"));
				rows.add(new Rows.Toggle("Hotbar sync (instant slot packet)", () -> cfg.hotbarSync, v -> cfg.hotbarSync = v));
				rows.add(new Rows.Toggle("Allow multiple switches / tick (more flags)", () -> cfg.hotbarSyncMultiPerTick, v -> cfg.hotbarSyncMultiPerTick = v));
			}
			case THEME -> {
				rows.add(new Rows.Cycle<>("Theme preset", ThemePreset.values(),
						() -> cfg.theme, v -> v.apply(cfg), v -> v.label));
				rows.add(new Rows.Toggle("Master switch (everything)", () -> cfg.masterEnabled, v -> cfg.masterEnabled = v));
				rows.add(new Rows.Header("Accent"));
				rows.add(ColorPickerScreen.row(this, "Accent color", () -> cfg.accentColor, v -> cfg.accentColor = v));
				rows.add(new Rows.Toggle("Chroma accent", () -> cfg.chromaAccent, v -> cfg.chromaAccent = v));
				rows.add(new Rows.Slider("Chroma speed", 1, 10, () -> cfg.chromaSpeedSeconds, v -> cfg.chromaSpeedSeconds = v, "s"));
				rows.add(new Rows.Toggle("Chroma wave (vary per element)", () -> cfg.chromaWave, v -> cfg.chromaWave = v));
				rows.add(new Rows.Header("HUD look"));
				rows.add(new Rows.Toggle("HUD backgrounds", () -> cfg.hudBackground, v -> cfg.hudBackground = v));
				rows.add(new Rows.Slider("HUD background opacity", 0, 255, () -> cfg.hudBackgroundOpacity, v -> cfg.hudBackgroundOpacity = v, ""));
				rows.add(new Rows.Toggle("HUD text shadow", () -> cfg.hudTextShadow, v -> cfg.hudTextShadow = v));
				rows.add(new Rows.Header("UI feel"));
				rows.add(new Rows.Toggle("Animations", () -> cfg.uiAnimations, v -> cfg.uiAnimations = v));
				rows.add(new Rows.Toggle("Click sounds", () -> cfg.uiSounds, v -> cfg.uiSounds = v));
				rows.add(new Rows.Slider("Menu corner radius", 0, 10, () -> cfg.uiCornerRadius, v -> cfg.uiCornerRadius = v, "px"));
				rows.add(new Rows.Slider("HUD corner radius", 0, 8, () -> cfg.hudCornerRadius, v -> cfg.hudCornerRadius = v, "px"));
			}
		}
		list.setRows(rows);
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float deltaTicks) {
		// Background is already drawn by the pipeline (never call renderBackground here).
		int r = ConfigManager.get().uiCornerRadius;
		Draw.shadow(ctx, panelX, panelY, panelW, panelH, r, 4);
		Draw.roundedFill(ctx, panelX, panelY, panelW, panelH, r, 0xF0120B1C);
		Draw.roundedOutline(ctx, panelX, panelY, panelW, panelH, r, ColorUtil.accent());

		Matrix3x2fStack m = ctx.getMatrices();
		m.pushMatrix();
		m.translate(panelX + 12, panelY + 9);
		m.scale(1.4f, 1.4f);
		ctx.drawText(textRenderer, "Lucky's UI", 0, 0, ColorUtil.accent(), true);
		m.popMatrix();
		String ver = "v" + LuckysUI.VERSION;
		ctx.drawText(textRenderer, ver, panelX + panelW - 10 - textRenderer.getWidth(ver), panelY + 13, 0xFF8880A0, true);

		int tx = panelX + 12;
		int activeX = tx;
		int activeW = 0;
		for (Tab t : Tab.values()) {
			int w = textRenderer.getWidth(t.label);
			boolean active = t == tab;
			boolean hover = mouseX >= tx - 4 && mouseX <= tx + w + 4 && mouseY >= tabsY - 4 && mouseY <= tabsY + 12;
			ctx.drawText(textRenderer, t.label, tx, tabsY, active ? ColorUtil.accent() : hover ? 0xFFE6E2EE : 0xFF8880A0, true);
			if (active) {
				activeX = tx;
				activeW = w;
			}
			tx += w + 18;
		}
		// Underline slides between tabs instead of snapping.
		if (!underlineReady) {
			underlineX.set(activeX);
			underlineW.set(activeW);
			underlineReady = true;
		}
		Draw.roundedFill(ctx, Math.round(underlineX.update(activeX, 18f)), tabsY + 11,
				Math.round(underlineW.update(activeW, 18f)), 2, 1, ColorUtil.accent());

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
		double mx = click.x();
		double my = click.y();
		int tx = panelX + 12;
		for (Tab t : Tab.values()) {
			int w = textRenderer.getWidth(t.label);
			if (mx >= tx - 4 && mx <= tx + w + 6 && my >= tabsY - 6 && my <= tabsY + 14) {
				if (tab != t) {
					tab = t;
					rebuildRows();
				}
				return true;
			}
			tx += w + 18;
		}
		return list.click(mx, my);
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
