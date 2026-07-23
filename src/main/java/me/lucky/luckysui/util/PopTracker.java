package me.lucky.luckysui.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;

/** Counts totem pops (yours and your last target's). Fed by LivingEntityMixin. */
public final class PopTracker {
	private static int ownPops = 0;
	private static String lastTargetName = null;
	private static int lastTargetPops = 0;

	private PopTracker() {
	}

	public static void onPop(LivingEntity entity) {
		MinecraftClient mc = MinecraftClient.getInstance();
		if (entity == mc.player) {
			ownPops++;
		} else if (entity instanceof PlayerEntity) {
			String name = entity.getName().getString();
			if (name.equals(lastTargetName)) {
				lastTargetPops++;
			} else {
				lastTargetName = name;
				lastTargetPops = 1;
			}
		}
	}

	public static int ownPops() {
		return ownPops;
	}

	public static String lastTargetName() {
		return lastTargetName;
	}

	public static int lastTargetPops() {
		return lastTargetPops;
	}

	public static void reset() {
		ownPops = 0;
		lastTargetName = null;
		lastTargetPops = 0;
	}
}
