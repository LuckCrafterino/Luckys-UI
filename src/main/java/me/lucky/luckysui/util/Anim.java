package me.lucky.luckysui.util;

import me.lucky.luckysui.config.ConfigManager;

/**
 * Frame-rate independent exponential easing toward a target value.
 * Snaps instantly when the user has animations turned off.
 */
public class Anim {
	private float value;
	private long lastMs = System.currentTimeMillis();

	public Anim(float initial) {
		this.value = initial;
	}

	/** Ease toward target. speed ~8 (slow) to ~20 (snappy). Call once per frame. */
	public float update(float target, float speed) {
		long now = System.currentTimeMillis();
		float dt = Math.min(0.1f, (now - lastMs) / 1000f);
		lastMs = now;
		if (!ConfigManager.get().uiAnimations) {
			value = target;
			return value;
		}
		value += (target - value) * Math.min(1f, dt * speed);
		if (Math.abs(target - value) < 0.001f) {
			value = target;
		}
		return value;
	}

	public float value() {
		return value;
	}

	public void set(float v) {
		this.value = v;
	}
}
