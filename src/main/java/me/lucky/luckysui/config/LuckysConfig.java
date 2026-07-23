package me.lucky.luckysui.config;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * All of Lucky's UI settings. Serialized to config/luckysui.json via gson.
 * Every feature in the mod is driven by a field in here so everything is togglable,
 * and every HUD element carries its own full style override (color/background/border/
 * shadow/anchor) so the HUD is fully customizable per-element.
 */
public class LuckysConfig {
	public int configVersion = 2;

	// ---- global theme ----
	public boolean masterEnabled = true;
	public ThemePreset theme = ThemePreset.LUCKY_PURPLE;
	/** ARGB accent color used wherever an element follows the theme. */
	public int accentColor = 0xFFB24BF3;
	public boolean chromaAccent = false;
	/** Seconds for one full chroma hue cycle. */
	public int chromaSpeedSeconds = 4;
	/** true = hue varies across elements (wave), false = whole HUD shares one shifting hue. */
	public boolean chromaWave = true;
	// ---- UI feel ----
	public boolean uiAnimations = true;
	public boolean uiSounds = true;
	public int uiCornerRadius = 4;
	public int hudCornerRadius = 3;

	public boolean hudBackground = true;
	/** 0-255 alpha for theme HUD element backgrounds. */
	public int hudBackgroundOpacity = 96;
	public boolean hudTextShadow = true;

	// ---- hud element states (id -> position/style) ----
	public Map<String, ElementState> hudElements = new LinkedHashMap<>();

	// ---- element-specific options ----
	public boolean coordsNetherConversion = true;
	public boolean hideZeroItemCounts = true;
	public boolean cpsShowRight = true;
	public boolean popCounterShowTarget = true;
	public ClockMode clockMode = ClockMode.SESSION;

	// ---- render / performance ----
	public boolean instantCrystalBreak = true;
	public ParticleMode explosionParticles = ParticleMode.REDUCED;
	public boolean noHurtCam = true;
	public FireOverlayMode fireOverlay = FireOverlayMode.LOW;
	public boolean noTotemFlash = false;
	public boolean fullbright = false;
	public boolean noVignette = false;

	// ---- hotbar sync (⚠ edgy: bannable on some servers — OFF by default) ----
	public boolean hotbarSync = false;
	public boolean hotbarSyncMultiPerTick = false;

	public enum ParticleMode {
		VANILLA, REDUCED, OFF
	}

	public enum FireOverlayMode {
		VANILLA, LOW, OFF
	}

	public enum ClockMode {
		REAL, SESSION
	}

	/** How an element picks its primary (accent) color. */
	public enum ColorMode {
		THEME, CUSTOM, CHROMA
	}

	/** Per-element three-way override: follow the theme, force on, or force off. */
	public enum TriState {
		THEME, ON, OFF
	}

	/** Horizontal anchor: which edge of the element sits at its stored x. */
	public enum Align {
		LEFT, CENTER, RIGHT
	}

	public static class ElementState {
		public boolean enabled = true;
		/** Anchor position relative to screen size (0..1). */
		public float x = 0.5f;
		public float y = 0.5f;
		public float scale = 1.0f;
		public Align align = Align.LEFT;

		// --- style overrides (default to following the global theme) ---
		public ColorMode colorMode = ColorMode.THEME;
		public int customColor = 0xFFFFFFFF;
		public TriState background = TriState.THEME;
		public int backgroundColor = 0xFF101018;
		public int backgroundOpacity = 140;
		public boolean border = false;
		public int borderColor = 0xFFB24BF3;
		public TriState textShadow = TriState.THEME;

		public ElementState() {
		}

		public ElementState(boolean enabled, float x, float y) {
			this.enabled = enabled;
			this.x = x;
			this.y = y;
		}
	}

	/** Get (or lazily create with defaults) the state for a HUD element. */
	public ElementState element(String id, boolean defEnabled, float defX, float defY) {
		return hudElements.computeIfAbsent(id, k -> new ElementState(defEnabled, defX, defY));
	}
}
