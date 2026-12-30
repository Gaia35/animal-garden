package com.animalgarden;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

public class AnimalGarden implements ModInitializer {
	public static final String MOD_ID = "animalgarden";

	@Override
	public void onInitialize() {
		// Load config/animalgarden.json (or the defaults when it is missing).
		GardenConfig.load();

		// Animal behaviour on the server world tick.
		ServerTickEvents.END_WORLD_TICK.register(GardenEvents::onWorldTick);

		// Server commands: /gardenconfig get|set|reset
		GardenCommands.register();
	}
}
