package com.animalgarden;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.FlowerBlock;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.GoatEntity;
import net.minecraft.entity.passive.HorseEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The flower families of each animal and the flowers that come from mixing two
 * species. Each flower is a real flower block with an item, a model, a loot
 * table and a 16x16 texture.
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

	public static final class Flower {
		public final String id;
		public final Species owner;
		public final Species partner; // null for a normal family flower; set for a mixed flower
		private final RegistryEntry<StatusEffect> stewEffect;
		private final float stewSeconds;
		public Block block;
		public Item item;

		private Flower(String id, Species owner, Species partner, RegistryEntry<StatusEffect> effect, float seconds) {
			this.id = id;
			this.owner = owner;
			this.partner = partner;
			this.stewEffect = effect;
			this.stewSeconds = seconds;
		}

		public boolean isMixed() {
			return partner != null;
		}
	}

	private static final Map<String, Flower> FLOWERS = new LinkedHashMap<>();
	private static final Map<Species, List<Flower>> FAMILIES = new LinkedHashMap<>();
	private static final Map<String, Flower> MIXED = new LinkedHashMap<>();

	private static void family(Species species, String id, RegistryEntry<StatusEffect> effect, float seconds) {
		Flower flower = new Flower(id, species, null, effect, seconds);
		FLOWERS.put(id, flower);
		FAMILIES.computeIfAbsent(species, key -> new ArrayList<>()).add(flower);
	}

	private static void mixed(Species a, Species b, String id, RegistryEntry<StatusEffect> effect, float seconds) {
		Flower flower = new Flower(id, a, b, effect, seconds);
		FLOWERS.put(id, flower);
		MIXED.put(pairKey(a, b), flower);
	}

	static {
		// Cow family: butter yellow and clover pink.
		family(Species.COW, "buttercup", StatusEffects.SPEED, 6.0F);
		family(Species.COW, "meadow_clover", StatusEffects.REGENERATION, 4.0F);

		// Pig family: soft pinks.
		family(Species.PIG, "pinkbell", StatusEffects.JUMP_BOOST, 5.0F);
		family(Species.PIG, "sweet_daisy", StatusEffects.SATURATION, 4.0F);

		// Chicken family: small whites and golds.
		family(Species.CHICKEN, "chickweed", StatusEffects.NIGHT_VISION, 5.0F);
		family(Species.CHICKEN, "goldspire", StatusEffects.HASTE, 5.0F);

		// Horse family: flax blue and wild oat tan.
		family(Species.HORSE, "blue_flax", StatusEffects.SPEED, 7.0F);
		family(Species.HORSE, "wild_oat", StatusEffects.ABSORPTION, 4.0F);

		// Goat family: snow white and mountain purple.
		family(Species.GOAT, "snowdrop", StatusEffects.REGENERATION, 5.0F);
		family(Species.GOAT, "mountain_thistle", StatusEffects.STRENGTH, 5.0F);

		// Mixed flowers: one for each pair of species.
		mixed(Species.COW, Species.PIG, "moo_rose", StatusEffects.HEALTH_BOOST, 5.0F);
		mixed(Species.COW, Species.CHICKEN, "yolk_lily", StatusEffects.SATURATION, 6.0F);
		mixed(Species.COW, Species.HORSE, "meadowbell", StatusEffects.SPEED, 8.0F);
		mixed(Species.COW, Species.GOAT, "alpine_poppy", StatusEffects.STRENGTH, 6.0F);
		mixed(Species.PIG, Species.CHICKEN, "pecker_peony", StatusEffects.JUMP_BOOST, 6.0F);
		mixed(Species.PIG, Species.HORSE, "dusty_dahlia", StatusEffects.ABSORPTION, 5.0F);
		mixed(Species.PIG, Species.GOAT, "bramble_rose", StatusEffects.REGENERATION, 6.0F);
		mixed(Species.CHICKEN, Species.HORSE, "sunny_aster", StatusEffects.NIGHT_VISION, 8.0F);
		mixed(Species.CHICKEN, Species.GOAT, "peak_crocus", StatusEffects.HASTE, 6.0F);
		mixed(Species.HORSE, Species.GOAT, "summit_iris", StatusEffects.HEALTH_BOOST, 6.0F);
	}

	private FlowerCatalog() {
	}

	private static String pairKey(Species a, Species b) {
		return a.ordinal() < b.ordinal() ? a.id + "+" + b.id : b.id + "+" + a.id;
	}

	/** Makes all flower blocks and items and returns them in a stable order. */
	public static List<Flower> register() {
		List<Flower> list = new ArrayList<>();

		for (Flower flower : FLOWERS.values()) {
			Identifier id = Identifier.of(AnimalGarden.MOD_ID, flower.id);

			RegistryKey<Block> blockKey = RegistryKey.of(RegistryKeys.BLOCK, id);
			AbstractBlock.Settings settings = AbstractBlock.Settings.create()
					.mapColor(MapColor.DARK_GREEN)
					.noCollision()
					.breakInstantly()
					.sounds(BlockSoundGroup.GRASS)
					.offset(AbstractBlock.OffsetType.XZ)
					.burnable()
					.pistonBehavior(PistonBehavior.DESTROY)
					.registryKey(blockKey);
			Block block = Registry.register(Registries.BLOCK, blockKey,
					new FlowerBlock(flower.stewEffect, flower.stewSeconds, settings));

			RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, id);
			Item item = Registry.register(Registries.ITEM, itemKey,
					new BlockItem(block, new Item.Settings().registryKey(itemKey).useBlockPrefixedTranslationKey()));

			flower.block = block;
			flower.item = item;
			list.add(flower);
		}

		return list;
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

	public static Flower randomFromFamily(Species species, Random random) {
		List<Flower> family = FAMILIES.get(species);
		return family.get(random.nextInt(family.size()));
	}

	public static Flower mixedFlower(Species a, Species b) {
		if (a == b) {
			return null;
		}
		return MIXED.get(pairKey(a, b));
	}

	public static Iterable<Flower> all() {
		return FLOWERS.values();
	}

	public static Flower byId(String id) {
		return FLOWERS.get(id);
	}
}
