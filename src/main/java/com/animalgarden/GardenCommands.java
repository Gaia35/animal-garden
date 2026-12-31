package com.animalgarden;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.CommandSource;
import net.minecraft.command.permission.Permission;
import net.minecraft.command.permission.PermissionLevel;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

/**
 * Server commands for the dedicated server (and singleplayer):
 * /gardenconfig get [key]
 * /gardenconfig set <key> <value>   (0-100 events per hour, up to two decimals like 0.03; true/false for a toggle)
 * /gardenconfig reset [key|all]
 */
public final class GardenCommands {
	private static final SuggestionProvider<ServerCommandSource> KEY_SUGGESTIONS =
			(context, builder) -> CommandSource.suggestMatching(GardenConfig.keys(), builder);

	private GardenCommands() {
	}

	public static void register() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
			dispatcher.register(CommandManager.literal("gardenconfig")
					.requires(source -> source.getPermissions().hasPermission(new Permission.Level(PermissionLevel.GAMEMASTERS)))
					.executes(GardenCommands::listAll)
					.then(CommandManager.literal("get")
							.executes(GardenCommands::listAll)
							.then(CommandManager.argument("key", StringArgumentType.word())
									.suggests(KEY_SUGGESTIONS)
									.executes(GardenCommands::getOne)))
					.then(CommandManager.literal("set")
							.then(CommandManager.argument("key", StringArgumentType.word())
									.suggests(KEY_SUGGESTIONS)
									.then(CommandManager.argument("value", StringArgumentType.word())
											.executes(GardenCommands::setOne))))
					.then(CommandManager.literal("reset")
							.executes(GardenCommands::resetAll)
							.then(CommandManager.literal("all")
									.executes(GardenCommands::resetAll))
							.then(CommandManager.argument("key", StringArgumentType.word())
									.suggests(KEY_SUGGESTIONS)
									.executes(GardenCommands::resetOne))));
		});
	}

	private static boolean known(String key) {
		return GardenConfig.find(key) != null || GardenConfig.findToggle(key) != null;
	}

	private static Text unknown(String key) {
		return Text.literal("Unknown setting '" + key + "'. Valid keys: " + String.join(", ", GardenConfig.keys()));
	}

	private static int listAll(CommandContext<ServerCommandSource> context) {
		GardenConfig.ensureLoaded();
		ServerCommandSource source = context.getSource();
		source.sendFeedback(() -> Text.literal("Animal Garden settings (events per hour 0-100; higher = more often; checked every 30 seconds):"), false);
		for (GardenConfig.Slider slider : GardenConfig.SLIDERS) {
			source.sendFeedback(() -> Text.literal("  " + line(slider)), false);
		}
		for (GardenConfig.Toggle toggle : GardenConfig.TOGGLES) {
			source.sendFeedback(() -> Text.literal("  " + line(toggle)), false);
		}
		return 1;
	}

	private static int getOne(CommandContext<ServerCommandSource> context) {
		String key = StringArgumentType.getString(context, "key");
		ServerCommandSource source = context.getSource();

		if (!known(key)) {
			source.sendError(unknown(key));
			return 0;
		}

		source.sendFeedback(() -> Text.literal(lineOf(key)), false);
		return 1;
	}

	private static int setOne(CommandContext<ServerCommandSource> context) {
		String key = StringArgumentType.getString(context, "key");
		String raw = StringArgumentType.getString(context, "value");
		ServerCommandSource source = context.getSource();

		if (!known(key)) {
			source.sendError(unknown(key));
			return 0;
		}

		GardenConfig.Slider slider = GardenConfig.find(key);
		if (slider != null) {
			double value;
			try {
				value = Double.parseDouble(raw);
			} catch (NumberFormatException e) {
				source.sendError(Text.literal(key + " needs a number from 0 to 100 per hour, with up to two decimals (like 0.03)."));
				return 0;
			}
			if (!Double.isFinite(value) || value < GardenConfig.MIN || value > GardenConfig.MAX) {
				source.sendError(Text.literal(key + " needs a number from 0 to 100 per hour, with up to two decimals (like 0.03)."));
				return 0;
			}
			GardenConfig.set(key, value);
			GardenConfig.save();
			source.sendFeedback(() -> Text.literal(key + " is now " + GardenConfig.formatValue(GardenConfig.get(key)) + " per hour (default " + GardenConfig.formatValue(slider.defaultValue()) + " per hour). Saved."), true);
			return 1;
		}

		GardenConfig.Toggle toggle = GardenConfig.findToggle(key);
		if (!raw.equalsIgnoreCase("true") && !raw.equalsIgnoreCase("false")) {
			context.getSource().sendError(Text.literal(key + " needs true or false."));
			return 0;
		}
		boolean value = Boolean.parseBoolean(raw.toLowerCase());
		GardenConfig.setBoolean(key, value);
		GardenConfig.save();
		source.sendFeedback(() -> Text.literal(key + " is now " + GardenConfig.getBoolean(key) + " (default " + toggle.defaultValue() + "). Saved."), true);
		return 1;
	}

	private static int resetOne(CommandContext<ServerCommandSource> context) {
		String key = StringArgumentType.getString(context, "key");
		ServerCommandSource source = context.getSource();

		if (!known(key)) {
			source.sendError(unknown(key));
			return 0;
		}

		GardenConfig.reset(key);
		GardenConfig.save();
		source.sendFeedback(() -> Text.literal(key + " is back to its default (" + defaultValueText(key) + "). Saved."), true);
		return 1;
	}

	private static int resetAll(CommandContext<ServerCommandSource> context) {
		GardenConfig.resetAll();
		GardenConfig.save();
		context.getSource().sendFeedback(() -> Text.literal("All Animal Garden settings are back to their defaults. Saved."), true);
		return 1;
	}

	private static String defaultValueText(String key) {
		GardenConfig.Slider slider = GardenConfig.find(key);
		if (slider != null) {
			return GardenConfig.formatValue(slider.defaultValue()) + " per hour";
		}
		GardenConfig.Toggle toggle = GardenConfig.findToggle(key);
		return toggle != null ? String.valueOf(toggle.defaultValue()) : "?";
	}

	private static String line(GardenConfig.Slider slider) {
		return slider.key() + " = " + GardenConfig.formatValue(GardenConfig.get(slider.key()))
				+ " per hour (default " + GardenConfig.formatValue(slider.defaultValue()) + " per hour)";
	}

	private static String line(GardenConfig.Toggle toggle) {
		return toggle.key() + " = " + GardenConfig.getBoolean(toggle.key()) + " (default " + toggle.defaultValue() + ")";
	}

	private static String lineOf(String key) {
		GardenConfig.Slider slider = GardenConfig.find(key);
		return slider != null ? line(slider) : line(GardenConfig.findToggle(key));
	}
}
