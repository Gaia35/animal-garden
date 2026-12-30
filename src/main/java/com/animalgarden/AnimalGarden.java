package com.animalgarden;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.item.ItemGroups;

public class AnimalGarden implements ModInitializer {
	public static final String MOD_ID = "animalgarden";

	@Override
	public void onInitialize() {
		// Load config/animalgarden.json (or the defaults when it is missing).
		GardenConfig.load();

		// Register all flower blocks and items.
		var flowers = FlowerCatalog.register();
		ItemGroupEvents.modifyEntriesEvent(ItemGroups.NATURAL).register(entries -> {
			for (FlowerCatalog.Flower flower : flowers) {
				entries.add(flower.item);
			}
		});

		// Animal behaviour on the server world tick.
		ServerTickEvents.END_WORLD_TICK.register(GardenEvents::onWorldTick);

		// Server commands: /gardenconfig get|set|reset
		GardenCommands.register();
	}
}
