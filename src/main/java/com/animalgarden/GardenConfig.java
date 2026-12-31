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
import java.util.Locale;
import java.util.Map;

/**
 * All settings of Animal Garden. The sliders are frequencies in events per
 * hour (0 to 100); the slider steps by 0.1, the command can also set
 * hundredths like 0.03. The toggles are on/off options. Saved in
 * config/animalgarden.json. Every value has a default so the screen and the
 * commands can put one slider (or all of them) back to the default.
 */
public final class GardenConfig {
	public static final double MIN = 0.0;
	public static final double MAX = 100.0;
	/** One slider step is 0.1 events per hour; values are kept as whole hundredths (0 to 10000). */
	private static final int MAX_HUNDREDTHS = 10000;

	public record Slider(String key, double defaultValue) {
		public String labelKey() {
			return "screen.animalgarden.slider." + key;
		}

		/** Default value in hundredths. */
		public int defaultHundredths() {
			return toHundredths(defaultValue);
		}
	}

	public record Toggle(String key, boolean defaultValue) {
		public String labelKey() {
			return "screen.animalgarden.toggle." + key;
		}
	}

	/** The sliders, in the order the screen shows them. Values are events per hour; the step is 0.1. */
	public static final List<Slider> SLIDERS = List.of(
			new Slider("flowerSpreadChance", 6.0),
			new Slider("mixedFlowerChance", 3.0),
			new Slider("chickenPeckChance", 12.0),
			new Slider("seedDropChance", 3.0),
			new Slider("cowEatChance", 60.0),
			new Slider("cowRefuseChance", 15.0),
			new Slider("mushroomFlushChance", 1.0),
			new Slider("forestMushroomChance", 0.1)
	);

	/** The on/off options, shown under the sliders. */
	public static final List<Toggle> TOGGLES = List.of(
			new Toggle("goatTweaksEnabled", true)
	);

	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("animalgarden.json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	/** Slider values in hundredths (1 means 0.01 per hour, 10 means 0.1 per hour). */
	private static final Map<String, Integer> VALUES = new LinkedHashMap<>();
	private static final Map<String, Boolean> TOGGLE_VALUES = new LinkedHashMap<>();
	private static boolean loaded = false;

	private GardenConfig() {
	}

	public static synchronized void load() {
		VALUES.clear();
		for (Slider slider : SLIDERS) {
			VALUES.put(slider.key(), slider.defaultHundredths());
		}
		TOGGLE_VALUES.clear();
		for (Toggle toggle : TOGGLES) {
			TOGGLE_VALUES.put(toggle.key(), toggle.defaultValue());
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
						double value = root.get(slider.key()).getAsDouble();
						VALUES.put(slider.key(), clampHundredths(toHundredths(value)));
					} catch (Exception ignored) {
						// Keep the default for this slider.
					}
				}
			}
			for (Toggle toggle : TOGGLES) {
				if (root.has(toggle.key()) && root.get(toggle.key()).isJsonPrimitive()) {
					try {
						TOGGLE_VALUES.put(toggle.key(), root.get(toggle.key()).getAsBoolean());
					} catch (Exception ignored) {
						// Keep the default for this toggle.
					}
				}
			}
		} catch (Exception e) {
			// Broken file: keep all defaults.
			for (Slider slider : SLIDERS) {
				VALUES.put(slider.key(), slider.defaultHundredths());
			}
			for (Toggle toggle : TOGGLES) {
				TOGGLE_VALUES.put(toggle.key(), toggle.defaultValue());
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
			for (Toggle toggle : TOGGLES) {
				root.addProperty(toggle.key(), getBoolean(toggle.key()));
			}
			root.addProperty("_comment", "Frequencies in events per hour (0-100). Minutes between events = 60 / value. Checked every 30 seconds. Slider step 0.1; the command also takes two decimals like 0.03. Higher = more often. Command: /gardenconfig set <key> <value>");
			Files.createDirectories(PATH.getParent());
			Files.writeString(PATH, GSON.toJson(root), StandardCharsets.UTF_8);
		} catch (IOException e) {
			// Keep the values in memory even if the file cannot be written.
		}
	}

	/** Slider value in events per hour, with up to two decimals (for example 1.0 or 0.03). */
	public static double get(String key) {
		return getHundredths(key) / 100.0;
	}

	/** Slider value in hundredths (10 means 0.1 per hour, 100 means 1.0 per hour). */
	public static int getHundredths(String key) {
		ensureLoaded();
		synchronized (GardenConfig.class) {
			Integer value = VALUES.get(key);
			return value != null ? value : 0;
		}
	}

	/** Sets a slider in events per hour. The value is rounded to 0.01 and kept between 0 and 100. */
	public static void set(String key, double value) {
		ensureLoaded();
		synchronized (GardenConfig.class) {
			if (VALUES.containsKey(key)) {
				VALUES.put(key, clampHundredths(toHundredths(value)));
			}
		}
	}

	public static boolean getBoolean(String key) {
		ensureLoaded();
		synchronized (GardenConfig.class) {
			Boolean value = TOGGLE_VALUES.get(key);
			return value != null && value;
		}
	}

	public static void setBoolean(String key, boolean value) {
		ensureLoaded();
		synchronized (GardenConfig.class) {
			if (TOGGLE_VALUES.containsKey(key)) {
				TOGGLE_VALUES.put(key, value);
			}
		}
	}

	public static boolean isDefault(String key) {
		Slider slider = find(key);
		if (slider != null) {
			return getHundredths(key) == slider.defaultHundredths();
		}
		Toggle toggle = findToggle(key);
		return toggle != null && getBoolean(key) == toggle.defaultValue();
	}

	public static void reset(String key) {
		Slider slider = find(key);
		if (slider != null) {
			set(key, slider.defaultValue());
			return;
		}
		Toggle toggle = findToggle(key);
		if (toggle != null) {
			setBoolean(key, toggle.defaultValue());
		}
	}

	public static void resetAll() {
		for (Slider slider : SLIDERS) {
			set(slider.key(), slider.defaultValue());
		}
		for (Toggle toggle : TOGGLES) {
			setBoolean(toggle.key(), toggle.defaultValue());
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

	public static Toggle findToggle(String key) {
		for (Toggle toggle : TOGGLES) {
			if (toggle.key().equals(key)) {
				return toggle;
			}
		}
		return null;
	}

	public static List<String> keys() {
		List<String> keys = new ArrayList<>();
		for (Slider slider : SLIDERS) {
			keys.add(slider.key());
		}
		for (Toggle toggle : TOGGLES) {
			keys.add(toggle.key());
		}
		return keys;
	}

	private static int toHundredths(double value) {
		return (int) Math.round(value * 100.0);
	}

	private static int clampHundredths(int hundredths) {
		return Math.max(0, Math.min(MAX_HUNDREDTHS, hundredths));
	}

	/** Formats a value with one decimal, for example 0.4 or 35.0. */
	public static String formatPercent(double value) {
		return String.format(Locale.ROOT, "%.1f", value);
	}

	/** Formats a value with two decimals when needed, for example 0.03 or 1.0. */
	public static String formatValue(double value) {
		if (Math.round(value * 100.0) % 10 == 0) {
			return formatPercent(value);
		}
		return String.format(Locale.ROOT, "%.2f", value);
	}
}
