package com.animalgarden;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.option.KeybindsScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class AnimalGardenClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		GardenConfig.load();

		// Client-side command: /animalgarden (or /animalgarden config) opens the slider screen.
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			dispatcher.register(ClientCommandManager.literal("animalgarden")
					.executes(context -> openScreen(context.getSource().getClient()))
					.then(ClientCommandManager.literal("config")
							.executes(context -> openScreen(context.getSource().getClient()))));
		});

		// Add an "Animal Garden..." button to the Key Binds screen, next to Sit Button if installed.
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof KeybindsScreen) {
				ButtonWidget settingsButton = ButtonWidget.builder(
								Text.translatable("screen.animalgarden.open"),
								button -> client.setScreen(new GardenConfigScreen(screen)))
						.dimensions(scaledWidth - 212, 6, 100, 18)
						.build();
				Screens.getButtons(screen).add(settingsButton);
			}
		});
	}

	private static int openScreen(MinecraftClient client) {
		client.execute(() -> client.setScreen(new GardenConfigScreen(null)));
		return 1;
	}
}
