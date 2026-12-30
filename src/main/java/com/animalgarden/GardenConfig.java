package com.animalgarden;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * All chances of Animal Garden, in percent (0 to 100). Saved in
 * config/animalgarden.json. Every value has a default so the screen and the
 * commands can put one slider (or all of them) back to the default.
 */
public final class GardenConfig {
	public static final int MIN = 0;
	public static final int MAX = 100;

	public record Slider(String key, int defaultValue) {
		public String labelKey() {
			return "screen.animalgarden.slider." + key;
		}
	}

	/** The sliders, in the order the screen shows them. */
	public static final List<Slider> SLIDERS = List.of(
			new Slider("flowerSpreadChance", 4),
			new Slider("mixedFlowerChance", 35),
			new Slider("chickenPeckChance", 2),
			new Slider("seedDropChance", 2),
			new Slider("cowEatChance", 50),
			new Slider("cowRefuseChance", 25)
	);

	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("animalgarden.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static final Map<String, Integer> VALUES = new LinkedHashMap<>();
	private static boolean loaded = false;

	private GardenConfig() {
	}

	public static synchronized void load() {
		VALUES.clear();
		for (Slider slider : SLIDERS) {
			VALUES.put(slider.key(), slider.defaultValue());
		}

		loaded = true;

		try {
			if (!Files.exists(PATH)) {
				return;
			}

			JsonObject root = JsonParser.parseString(Files.readString(PATH, StandardCharsets.UTF_8)).getAsJsonObject();
			for (Slider slider : SLIDERS) {
				if (root.has(slider.key()) && root.get(slider.key()).isJsonPrimitive()) {
					try {
						int value = root.get(slider.key()).getAsInt();
						VALUES.put(slider.key(), clamp(value));
					} catch (Exception ignored) {
						// Keep the default for this slider.
					}
				}
			}
		} catch (Exception e) {
			// Broken file: keep all defaults.
			for (Slider slider : SLIDERS) {
				VALUES.put(slider.key(), slider.defaultValue());
			}
		}
	}

	public static void ensureLoaded() {
		if (!loaded) {
			load();
		}
	}

	public static synchronized void save() {
		try {
			JsonObject root = new JsonObject();
			for (Slider slider : SLIDERS) {
				root.addProperty(slider.key(), get(slider.key()));
			}
			root.addProperty("_comment", "Chances in percent (0-100). Checked every 5 seconds for each animal near a player. Command: /gardenconfig set <key> <value>");
			Files.createDirectories(PATH.getParent());
			Files.writeString(PATH, GSON.toJson(root), StandardCharsets.UTF_8);
		} catch (IOException e) {
			// Keep the values in memory even if the file cannot be written.
		}
	}

	public static int get(String key) {
		ensureLoaded();
		synchronized (GardenConfig.class) {
			Integer value = VALUES.get(key);
			return value != null ? value : 0;
		}
	}

	public static void set(String key, int value) {
		ensureLoaded();
		synchronized (GardenConfig.class) {
			if (VALUES.containsKey(key)) {
				VALUES.put(key, clamp(value));
			}
		}
	}

	public static boolean isDefault(String key) {
		Slider slider = find(key);
		return slider != null && get(key) == slider.defaultValue();
	}

	public static void reset(String key) {
		Slider slider = find(key);
		if (slider != null) {
			set(key, slider.defaultValue());
		}
	}

	public static void resetAll() {
		for (Slider slider : SLIDERS) {
			set(slider.key(), slider.defaultValue());
		}
	}

	public static Slider find(String key) {
		for (Slider slider : SLIDERS) {
			if (slider.key().equals(key)) {
				return slider;
			}
		}
		return null;
	}

	public static List<String> keys() {
		List<String> keys = new ArrayList<>();
		for (Slider slider : SLIDERS) {
			keys.add(slider.key());
		}
		return keys;
	}

	private static int clamp(int value) {
		return Math.max(MIN, Math.min(MAX, value));
	}
}
