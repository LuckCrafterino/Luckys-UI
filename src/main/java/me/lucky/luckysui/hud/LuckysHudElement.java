package me.lucky.luckysui.hud;

import me.lucky.luckysui.config.ConfigManager;
import me.lucky.luckysui.config.LuckysConfig;
import me.lucky.luckysui.util.ColorUtil;
import me.lucky.luckysui.util.Draw;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

/**
 * Base class for every Lucky's UI HUD element. Elements render at (0,0) in their
 * own coordinate space; {@link HudManager} translates/scales them into place.
 * The drawing helpers here honor each element's per-element style overrides
 * (color mode, background, border, text shadow) so every element is fully customizable.
 */
public abstract class LuckysHudElement {
	protected static final int PAD = 2;
	protected static final int WHITE = 0xFFFFFFFF;
	protected static final int DIM = 0xFFB8B8C4;

	public final String id;
	public final String displayName;
	private final boolean defaultEnabled;
	private final float defaultX;
	private final float defaultY;

	protected LuckysHudElement(String id, String displayName, boolean defaultEnabled, float defaultX, float defaultY) {
		this.id = id;
		this.displayName = displayName;
		this.defaultEnabled = defaultEnabled;
		this.defaultX = defaultX;
		this.defaultY = defaultY;
	}

	public LuckysConfig.ElementState state() {
		return ConfigManager.get().element(id, defaultEnabled, defaultX, defaultY);
	}

	public boolean enabled() {
		return state().enabled;
	}

	/** Reset position/scale/anchor only (keeps color/style tweaks). */
	public void resetPosition() {
		LuckysConfig.ElementState st = state();
		st.x = defaultX;
		st.y = defaultY;
		st.scale = 1.0f;
		st.align = LuckysConfig.Align.LEFT;
	}

	/** Reset every style override back to following the theme. */
	public void resetStyle() {
		LuckysConfig.ElementState st = state();
		st.colorMode = LuckysConfig.ColorMode.THEME;
		st.customColor = 0xFFFFFFFF;
		st.background = LuckysConfig.TriState.THEME;
		st.backgroundColor = 0xFF101018;
		st.backgroundOpacity = 140;
		st.border = false;
		st.borderColor = ColorUtil.accent();
		st.textShadow = LuckysConfig.TriState.THEME;
	}

	/** Unscaled pixel width, used for layout and drag bounds. */
	public abstract int width(MinecraftClient mc);

	/** Unscaled pixel height, used for layout and drag bounds. */
	public abstract int height(MinecraftClient mc);

	/** Render at (0,0). Must be null-safe for mc.player (menu previews). */
	public abstract void render(DrawContext ctx, MinecraftClient mc);

	// ---- shared drawing helpers (all honor per-element overrides) ----

	/** Stable per-element hue offset so wave-mode chroma varies element to element. */
	private float waveOffset() {
		return ConfigManager.get().chromaWave ? (Math.abs(id.hashCode() % 100) / 100f) : 0f;
	}

	protected void bg(DrawContext ctx, MinecraftClient mc) {
		LuckysConfig cfg = ConfigManager.get();
		LuckysConfig.ElementState st = state();
		boolean show = switch (st.background) {
			case THEME -> cfg.hudBackground;
			case ON -> true;
			case OFF -> false;
		};
		int r = cfg.hudCornerRadius;
		if (show) {
			int alpha = st.background == LuckysConfig.TriState.ON ? st.backgroundOpacity : cfg.hudBackgroundOpacity;
			int rgb = st.background == LuckysConfig.TriState.ON ? st.backgroundColor : 0x000000;
			Draw.roundedFill(ctx, -PAD, -PAD, width(mc) + 2 * PAD, height(mc) + 2 * PAD, r, ColorUtil.withAlpha(rgb, alpha));
		}
		if (st.border) {
			Draw.roundedOutline(ctx, -PAD, -PAD, width(mc) + 2 * PAD, height(mc) + 2 * PAD, r, st.borderColor);
		}
	}

	protected void text(DrawContext ctx, MinecraftClient mc, String s, int x, int y, int color) {
		LuckysConfig.ElementState st = state();
		boolean shadow = switch (st.textShadow) {
			case THEME -> ConfigManager.get().hudTextShadow;
			case ON -> true;
			case OFF -> false;
		};
		ctx.drawText(mc.textRenderer, s, x, y, color, shadow);
	}

	protected int textW(MinecraftClient mc, String s) {
		return mc.textRenderer.getWidth(s);
	}

	/** The element's primary/accent color, resolving its per-element color mode. */
	protected int accent() {
		LuckysConfig.ElementState st = state();
		return switch (st.colorMode) {
			case THEME -> ColorUtil.accent(waveOffset());
			case CUSTOM -> st.customColor;
			case CHROMA -> ColorUtil.chroma(ConfigManager.get().chromaSpeedSeconds, waveOffset());
		};
	}
}
