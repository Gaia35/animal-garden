package com.animalgarden;

import com.mojang.brigadier.arguments.IntegerArgumentType;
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
 * /gardenconfig set <key> <0-100>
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
									.then(CommandManager.argument("value", IntegerArgumentType.integer(GardenConfig.MIN, GardenConfig.MAX))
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

	private static int listAll(CommandContext<ServerCommandSource> context) {
		GardenConfig.ensureLoaded();
		ServerCommandSource source = context.getSource();
		source.sendFeedback(() -> Text.literal("Animal Garden settings (percent, 0-100):"), false);
		for (GardenConfig.Slider slider : GardenConfig.SLIDERS) {
			source.sendFeedback(() -> Text.literal("  " + line(slider)), false);
		}
		return 1;
	}

	private static int getOne(CommandContext<ServerCommandSource> context) {
		String key = StringArgumentType.getString(context, "key");
		GardenConfig.Slider slider = GardenConfig.find(key);
		ServerCommandSource source = context.getSource();

		if (slider == null) {
			source.sendError(Text.literal("Unknown setting '" + key + "'. Valid keys: " + String.join(", ", GardenConfig.keys())));
			return 0;
		}

		source.sendFeedback(() -> Text.literal(line(slider)), false);
		return 1;
	}

	private static int setOne(CommandContext<ServerCommandSource> context) {
		String key = StringArgumentType.getString(context, "key");
		int value = IntegerArgumentType.getInteger(context, "value");
		GardenConfig.Slider slider = GardenConfig.find(key);
		ServerCommandSource source = context.getSource();

		if (slider == null) {
			source.sendError(Text.literal("Unknown setting '" + key + "'. Valid keys: " + String.join(", ", GardenConfig.keys())));
			return 0;
		}

		GardenConfig.set(key, value);
		GardenConfig.save();
		source.sendFeedback(() -> Text.literal(key + " is now " + GardenConfig.get(key) + "% (default " + slider.defaultValue() + "%). Saved."), true);
		return 1;
	}

	private static int resetOne(CommandContext<ServerCommandSource> context) {
		String key = StringArgumentType.getString(context, "key");
		GardenConfig.Slider slider = GardenConfig.find(key);
		ServerCommandSource source = context.getSource();

		if (slider == null) {
			source.sendError(Text.literal("Unknown setting '" + key + "'. Valid keys: " + String.join(", ", GardenConfig.keys())));
			return 0;
		}

		GardenConfig.reset(key);
		GardenConfig.save();
		source.sendFeedback(() -> Text.literal(key + " is back to its default of " + slider.defaultValue() + "%. Saved."), true);
		return 1;
	}

	private static int resetAll(CommandContext<ServerCommandSource> context) {
		GardenConfig.resetAll();
		GardenConfig.save();
		context.getSource().sendFeedback(() -> Text.literal("All Animal Garden settings are back to their defaults. Saved."), true);
		return 1;
	}

	private static String line(GardenConfig.Slider slider) {
		int value = GardenConfig.get(slider.key());
		return slider.key() + " = " + value + "% (default " + slider.defaultValue() + "%)";
	}
}
