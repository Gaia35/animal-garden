package com.animalgarden;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.GoatEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.util.math.random.Random;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The flower families of each animal and the flowers that come from mixing two
 * species. Every flower is a real vanilla Minecraft flower block.
 */
public final class FlowerCatalog {
	public enum Species {
		COW("cow"),
		PIG("pig"),
		CHICKEN("chicken"),
		HORSE("horse"),
		GOAT("goat");

		public final String id;

		Species(String id) {
			this.id = id;
		}
	}

	private static final Map<Species, List<Block>> FAMILIES = new LinkedHashMap<>();
	private static final Map<String, Block> MIXED = new LinkedHashMap<>();

	private static void family(Species species, Block first, Block second) {
		FAMILIES.put(species, List.of(first, second));
	}

	private static void mixed(Species a, Species b, Block flower) {
		MIXED.put(pairKey(a, b), flower);
	}

	static {
		// Cow family: yellow dandelion and white oxeye daisy of the pasture.
		family(Species.COW, Blocks.DANDELION, Blocks.OXEYE_DAISY);

		// Pig family: pink petals and pink tulip.
		family(Species.PIG, Blocks.PINK_PETALS, Blocks.PINK_TULIP);

		// Chicken family: small azure bluet and orange tulip.
		family(Species.CHICKEN, Blocks.AZURE_BLUET, Blocks.ORANGE_TULIP);

		// Horse family: blue orchid and cornflower.
		family(Species.HORSE, Blocks.BLUE_ORCHID, Blocks.CORNFLOWER);

		// Goat family: white lily of the valley and purple allium.
		family(Species.GOAT, Blocks.LILY_OF_THE_VALLEY, Blocks.ALLIUM);

		// Mixed flowers: one for each pair of species except cow and goat,
		// which has no mixed flower (cactus flower is not used).
		mixed(Species.COW, Species.PIG, Blocks.PEONY);                 // tall, 2 blocks
		mixed(Species.COW, Species.CHICKEN, Blocks.POPPY);
		mixed(Species.COW, Species.HORSE, Blocks.ROSE_BUSH);           // tall, 2 blocks
		mixed(Species.PIG, Species.CHICKEN, Blocks.RED_TULIP);
		mixed(Species.PIG, Species.HORSE, Blocks.LILAC);               // tall, 2 blocks
		mixed(Species.PIG, Species.GOAT, Blocks.OPEN_EYEBLOSSOM);
		mixed(Species.CHICKEN, Species.HORSE, Blocks.SUNFLOWER);       // tall, 2 blocks
		mixed(Species.CHICKEN, Species.GOAT, Blocks.WHITE_TULIP);
		mixed(Species.HORSE, Species.GOAT, Blocks.CLOSED_EYEBLOSSOM);
	}

	private FlowerCatalog() {
	}

	private static String pairKey(Species a, Species b) {
		return a.ordinal() < b.ordinal() ? a.id + "+" + b.id : b.id + "+" + a.id;
	}

	/** Species of a covered animal, or null for any other entity. */
	public static Species speciesOf(Entity entity) {
		if (entity instanceof CowEntity) {
			return Species.COW;
		}
		if (entity instanceof PigEntity) {
			return Species.PIG;
		}
		if (entity instanceof ChickenEntity) {
			return Species.CHICKEN;
		}
		if (entity instanceof HorseEntity) {
			return Species.HORSE;
		}
		if (entity instanceof GoatEntity) {
			return Species.GOAT;
		}
		return null;
	}

	public static Block randomFromFamily(Species species, Random random) {
		List<Block> family = FAMILIES.get(species);
		return family.get(random.nextInt(family.size()));
	}

	public static Block mixedFlower(Species a, Species b) {
		if (a == b) {
			return null;
		}
		return MIXED.get(pairKey(a, b));
	}
}
