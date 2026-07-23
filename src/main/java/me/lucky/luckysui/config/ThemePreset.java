package me.lucky.luckysui.config;

/** One-click whole-HUD color themes. Applying a preset only touches the global
 * theme fields — per-element custom overrides are left untouched. */
public enum ThemePreset {
	LUCKY_PURPLE("Lucky Purple", 0xFFB24BF3),
	OCEAN("Ocean", 0xFF4AE0E0),
	BLOOD("Blood", 0xFFFF5C5C),
	MINT("Mint", 0xFF7CFC8F),
	SUNSET("Sunset", 0xFFFF9F45),
	MONO("Mono", 0xFFF4F2F8);

	public final String label;
	public final int accent;

	ThemePreset(String label, int accent) {
		this.label = label;
		this.accent = accent;
	}

	public void apply(LuckysConfig cfg) {
		cfg.theme = this;
		cfg.accentColor = accent;
		cfg.chromaAccent = false;
	}
}
