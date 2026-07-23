package me.lucky.luckysui.util;

import me.lucky.luckysui.config.ConfigManager;

public final class ColorUtil {
	private ColorUtil() {
	}

	/** Rainbow color cycling over time. speedSeconds = full cycle length, offset shifts the hue (0..1). */
	public static int chroma(float speedSeconds, float offset) {
		if (speedSeconds < 0.5f) {
			speedSeconds = 0.5f;
		}
		long cycle = (long) (speedSeconds * 1000f);
		float hue = ((System.currentTimeMillis() % cycle) / (float) cycle + offset) % 1f;
		return 0xFF000000 | hsvToRgb(hue, 0.72f, 1f);
	}

	/** The mod accent color, honoring the chroma toggle. offset shifts hue for wave effects. */
	public static int accent(float offset) {
		var cfg = ConfigManager.get();
		return cfg.chromaAccent ? chroma(cfg.chromaSpeedSeconds, offset) : cfg.accentColor;
	}

	public static int accent() {
		return accent(0f);
	}

	public static int withAlpha(int rgb, int alpha) {
		return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0x00FFFFFF);
	}

	public static int hsvToRgb(float h, float s, float v) {
		float r, g, b;
		int i = (int) (h * 6f) % 6;
		float f = h * 6f - (int) (h * 6f);
		float p = v * (1f - s);
		float q = v * (1f - f * s);
		float t = v * (1f - (1f - f) * s);
		switch (i) {
			case 0 -> { r = v; g = t; b = p; }
			case 1 -> { r = q; g = v; b = p; }
			case 2 -> { r = p; g = v; b = t; }
			case 3 -> { r = p; g = q; b = v; }
			case 4 -> { r = t; g = p; b = v; }
			default -> { r = v; g = p; b = q; }
		}
		return ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
	}

	/** RGB (ignoring alpha) -> {hue, saturation, value}, each 0..1. */
	public static float[] rgbToHsv(int rgb) {
		float r = ((rgb >> 16) & 0xFF) / 255f;
		float g = ((rgb >> 8) & 0xFF) / 255f;
		float b = (rgb & 0xFF) / 255f;
		float max = Math.max(r, Math.max(g, b));
		float min = Math.min(r, Math.min(g, b));
		float d = max - min;
		float h = 0f;
		if (d != 0f) {
			if (max == r) {
				h = ((g - b) / d) % 6f;
			} else if (max == g) {
				h = (b - r) / d + 2f;
			} else {
				h = (r - g) / d + 4f;
			}
			h /= 6f;
			if (h < 0f) {
				h += 1f;
			}
		}
		float s = max == 0f ? 0f : d / max;
		return new float[] { h, s, max };
	}

	/** "RRGGBB" uppercase, no alpha, no leading #. */
	public static String toHex(int rgb) {
		return String.format("%06X", rgb & 0xFFFFFF);
	}

	/** Parse #RGB / #RRGGBB (with or without #) to an opaque ARGB int, or -1 if invalid. */
	public static int parseHex(String s) {
		if (s == null) {
			return -1;
		}
		s = s.trim();
		if (s.startsWith("#")) {
			s = s.substring(1);
		}
		if (s.length() == 3) {
			StringBuilder sb = new StringBuilder();
			for (int i = 0; i < 3; i++) {
				sb.append(s.charAt(i)).append(s.charAt(i));
			}
			s = sb.toString();
		}
		if (s.length() != 6) {
			return -1;
		}
		try {
			return 0xFF000000 | (int) Long.parseLong(s, 16);
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	/** Interpolate between two RGB colors (0..1). */
	public static int lerp(int from, int to, float t) {
		int fr = (from >> 16) & 0xFF, fg = (from >> 8) & 0xFF, fb = from & 0xFF;
		int tr = (to >> 16) & 0xFF, tg = (to >> 8) & 0xFF, tb = to & 0xFF;
		return 0xFF000000
				| ((int) (fr + (tr - fr) * t) << 16)
				| ((int) (fg + (tg - fg) * t) << 8)
				| (int) (fb + (tb - fb) * t);
	}
}
