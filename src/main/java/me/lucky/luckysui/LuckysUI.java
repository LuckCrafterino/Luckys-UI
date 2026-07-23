package me.lucky.luckysui;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class LuckysUI {
	public static final String MOD_ID = "luckysui";
	public static final String MOD_NAME = "Lucky's UI";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);
	public static final String VERSION = FabricLoader.getInstance().getModContainer(MOD_ID)
			.map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("dev");

	private static final Set<String> WARNED = ConcurrentHashMap.newKeySet();

	private LuckysUI() {
	}

	/**
	 * Crash armor: log an unexpected error once per site and keep the game running.
	 * A HUD mod should never take the game down over a rendering hiccup.
	 */
	public static void warnOnce(String site, Throwable t) {
		if (WARNED.add(site)) {
			LOGGER.error("Lucky's UI caught an error in '{}' — feature disabled/skipped, game keeps running. Please report this!", site, t);
		}
	}
}
