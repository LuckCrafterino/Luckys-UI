package me.lucky.luckysui.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import me.lucky.luckysui.LuckysUI;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("luckysui.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static LuckysConfig config;

	private ConfigManager() {
	}

	public static LuckysConfig get() {
		if (config == null) {
			load();
		}
		return config;
	}

	public static void load() {
		if (Files.exists(PATH)) {
			try {
				config = GSON.fromJson(Files.readString(PATH), LuckysConfig.class);
			} catch (IOException | RuntimeException e) {
				LuckysUI.LOGGER.warn("Could not read config, falling back to defaults", e);
			}
		}
		if (config == null) {
			config = new LuckysConfig();
		}
	}

	public static void save() {
		try {
			Files.createDirectories(PATH.getParent());
			Files.writeString(PATH, GSON.toJson(get()));
		} catch (IOException e) {
			LuckysUI.LOGGER.error("Could not save config", e);
		}
	}
}
