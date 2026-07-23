package me.lucky.luckysui.util;

import java.util.ArrayDeque;
import java.util.Deque;

import net.minecraft.client.MinecraftClient;

/** Tracks left/right clicks-per-second. Fed by MouseMixin on the render thread. */
public final class CpsTracker {
	private static final Deque<Long> LEFT = new ArrayDeque<>();
	private static final Deque<Long> RIGHT = new ArrayDeque<>();

	private CpsTracker() {
	}

	public static void onClick(int button) {
		// Only count clicks that go to the game, not menu clicking.
		if (MinecraftClient.getInstance().currentScreen != null) {
			return;
		}
		long now = System.currentTimeMillis();
		if (button == 0) {
			LEFT.addLast(now);
		} else if (button == 1) {
			RIGHT.addLast(now);
		}
	}

	public static int left() {
		return count(LEFT);
	}

	public static int right() {
		return count(RIGHT);
	}

	private static int count(Deque<Long> queue) {
		long cutoff = System.currentTimeMillis() - 1000L;
		while (!queue.isEmpty() && queue.peekFirst() < cutoff) {
			queue.pollFirst();
		}
		return queue.size();
	}
}
