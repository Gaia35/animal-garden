package com.animalgarden;

import com.animalgarden.FlowerCatalog.Species;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.biome.Biome;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The animal behaviour. Every 30 seconds (600 ticks), each covered animal near
 * a player rolls its chances: grow a flower, drop seeds, peck (chicken) or
 * start walking to tall grass (cow). Every 30 seconds each player also rolls
 * the mushroom flush chance near a river or ocean.
 */
public final class GardenEvents {
	/** Ticks between two rolls (30 seconds). */
	public static final int CHECK_INTERVAL = 600;
	/** Animals further than this from every player are ignored. */
	public static final double PLAYER_RANGE = 24.0;
	/** Maximum horizontal distance of a new flower from the animal. */
	public static final int FLOWER_RADIUS = 20;
	/** Distance at which two animals of different species count as "near". */
	public static final double MIX_RANGE = 20.0;
	/** A mushroom flush happens only within this many blocks of a river or ocean. */
	public static final int WATER_RANGE = 50;

	private static final List<Item> SEEDS = List.of(
			Items.WHEAT_SEEDS,
			Items.BEETROOT_SEEDS,
			Items.MELON_SEEDS,
			Items.PUMPKIN_SEEDS,
			Items.PITCHER_POD
	);

	private GardenEvents() {
	}

	public static void onWorldTick(ServerWorld world) {
		CowGrazer.tick(world);

		List<ServerPlayerEntity> players = world.getPlayers();
		if (players.isEmpty()) {
			return;
		}

		long time = world.getTime();

		for (ServerPlayerEntity player : players) {
			if (player.isSpectator()) {
				continue;
			}

			if ((time + player.getId()) % CHECK_INTERVAL == 0) {
				tickMushrooms(world, player);
			}

			Box box = new Box(player.getBlockPos()).expand(PLAYER_RANGE);
			List<AnimalEntity> animals = world.getEntitiesByClass(AnimalEntity.class, box,
					animal -> FlowerCatalog.speciesOf(animal) != null);

			for (AnimalEntity animal : animals) {
				// Spread the checks over the 600 ticks so only a few run each tick.
				if ((time + animal.getId()) % CHECK_INTERVAL != 0) {
					continue;
				}

				if (!animal.isAlive() || animal.isRemoved()) {
					continue;
				}

				tickAnimal(world, animal);
			}
		}
	}

	private static void tickAnimal(ServerWorld world, AnimalEntity animal) {
		Species species = FlowerCatalog.speciesOf(animal);
		if (species == null) {
			return;
		}

		Random random = animal.getRandom();
		BlockPos feet = animal.getBlockPos();
		boolean onGrass = animal.isOnGround() && world.getBlockState(feet.down()).isOf(Blocks.GRASS_BLOCK);

		// 1. Flowers near animals that stand on grass.
		if (onGrass && roll(random, GardenConfig.get("flowerSpreadChance"))) {
			spawnFlower(world, animal, species);
		}

		// 2. Chickens peck the grass block they stand on, or one nearby.
		if (species == Species.CHICKEN && roll(random, GardenConfig.get("chickenPeckChance"))) {
			chickenPeck(world, animal);
		}

		// 3. Animals drop a seed.
		if (roll(random, GardenConfig.get("seedDropChance"))) {
			dropSeed(world, animal);
		}

		// 4. Cows walk to tall grass and eat it (only tall grass, never short grass).
		if (species == Species.COW && animal instanceof CowEntity cow) {
			if (!CowGrazer.isEating(cow) && roll(random, GardenConfig.get("cowEatChance"))) {
				CowGrazer.tryStart(cow, world);
			}
		}
	}

	private static boolean roll(Random random, double percent) {
		return percent > 0.0 && random.nextDouble() * 100.0 < percent;
	}

	// ---------------------------------------------------------------- flowers

	private static void spawnFlower(ServerWorld world, AnimalEntity animal, Species species) {
		Random random = animal.getRandom();

		for (int attempt = 0; attempt < 6; attempt++) {
			// Uniform point in the disc of FLOWER_RADIUS blocks around the animal.
			double radius = FLOWER_RADIUS * Math.sqrt(random.nextDouble());
			double angle = random.nextDouble() * Math.PI * 2.0;
			int dx = (int) Math.round(radius * Math.cos(angle));
			int dz = (int) Math.round(radius * Math.sin(angle));
			int dy = random.nextInt(3) - 1;
			BlockPos pos = animal.getBlockPos().add(dx, dy, dz);

			if (!world.getBlockState(pos).isAir() || !world.getBlockState(pos.down()).isOf(Blocks.GRASS_BLOCK)) {
				continue;
			}

			// Start with a flower of this animal's own family.
			Block flower = FlowerCatalog.randomFromFamily(species, random);

			// Another species nearby raises the chance of a new mixed flower type.
			List<Species> others = nearbyOtherSpecies(world, animal, species);
			if (!others.isEmpty() && roll(random, GardenConfig.get("mixedFlowerChance"))) {
				Species other = others.get(random.nextInt(others.size()));
				Block mixed = FlowerCatalog.mixedFlower(species, other);
				if (mixed != null) {
					flower = mixed;
				}
			}

			// All flowers in the list are one block tall.
			world.setBlockState(pos, flower.getDefaultState(), Block.NOTIFY_ALL);
			return;
		}
	}

	private static List<Species> nearbyOtherSpecies(ServerWorld world, AnimalEntity animal, Species own) {
		Box box = new Box(animal.getBlockPos()).expand(MIX_RANGE);
		List<AnimalEntity> near = world.getEntitiesByClass(AnimalEntity.class, box, entity -> {
			if (entity == animal) {
				return false;
			}
			Species other = FlowerCatalog.speciesOf(entity);
			return other != null && other != own;
		});

		// Random order, so the nearest animals are not always picked first.
		Set<Species> species = new LinkedHashSet<>();
		List<Species> list = new ArrayList<>();
		for (AnimalEntity entity : near) {
			Species other = FlowerCatalog.speciesOf(entity);
			if (other != null && species.add(other)) {
				list.add(other);
			}
		}
		if (list.size() > 1) {
			java.util.Collections.shuffle(list, new java.util.Random(animal.getRandom().nextLong()));
		}
		return list;
	}

	// ------------------------------------------------------------------ peck

	/** True if this grass block can be pecked: air or short grass above. */
	private static boolean canPeck(ServerWorld world, BlockPos grassPos) {
		if (!world.getBlockState(grassPos).isOf(Blocks.GRASS_BLOCK)) {
			return false;
		}
		BlockState above = world.getBlockState(grassPos.up());
		return above.isAir() || above.isOf(Blocks.SHORT_GRASS);
	}

	private static void chickenPeck(ServerWorld world, AnimalEntity chicken) {
		Random random = chicken.getRandom();
		BlockPos feet = chicken.getBlockPos();

		// First choice: the grass block the chicken stands on, like a sheep
		// eating the grass under itself.
		BlockPos chosen = null;
		BlockPos under = feet.down();
		if (canPeck(world, under)) {
			chosen = under;
		} else {
			// Otherwise look at the 5x5 area around the chicken and pick one
			// grass block at random.
			List<BlockPos> spots = new ArrayList<>();
			for (int dx = -2; dx <= 2; dx++) {
				for (int dz = -2; dz <= 2; dz++) {
					BlockPos grassPos = under.add(dx, 0, dz);
					if (canPeck(world, grassPos)) {
						spots.add(grassPos);
					}
				}
			}
			if (!spots.isEmpty()) {
				chosen = spots.get(random.nextInt(spots.size()));
			}
		}

		if (chosen == null) {
			return;
		}

		BlockPos abovePos = chosen.up();
		if (world.getBlockState(abovePos).isOf(Blocks.SHORT_GRASS)) {
			world.setBlockState(abovePos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
		}
		// Same as a sheep eating grass: the block turns to dirt and grass
		// break particles show.
		world.setBlockState(chosen, Blocks.DIRT.getDefaultState(), Block.NOTIFY_ALL);
		world.syncWorldEvent(2001, chosen, Block.getRawIdFromState(Blocks.GRASS_BLOCK.getDefaultState()));
		world.playSound(null, chosen, SoundEvents.BLOCK_GRASS_BREAK, SoundCategory.NEUTRAL, 0.6f, 1.0f);
	}

	// ------------------------------------------------------------------ seeds

	private static void dropSeed(ServerWorld world, AnimalEntity animal) {
		Random random = animal.getRandom();
		Item seed = SEEDS.get(random.nextInt(SEEDS.size()));
		ItemEntity itemEntity = new ItemEntity(world,
				animal.getX(), animal.getY() + 0.4, animal.getZ(),
				new ItemStack(seed));
		itemEntity.setVelocity(
				(random.nextDouble() - 0.5) * 0.15,
				0.15,
				(random.nextDouble() - 0.5) * 0.15);
		world.spawnEntity(itemEntity);
	}

	// --------------------------------------------------------------- mushrooms

	private static void tickMushrooms(ServerWorld world, ServerPlayerEntity player) {
		double percent = GardenConfig.get("mushroomFlushChance");
		if (percent <= 0.0) {
			return;
		}

		// Local difficulty rises the longer a player stays in one area and
		// stops at about 6.75. Low difficulty = lower chance; at about 6.0
		// the slider value is reached (that is the cap).
		float localDifficulty = world.getLocalDifficulty(player.getBlockPos()).getLocalDifficulty();
		double scale = 0.2 + 0.8 * Math.min(1.0, Math.max(0.0, localDifficulty / 6.0));
		double chance = percent * scale;

		if (!roll(player.getRandom(), chance)) {
			return;
		}

		if (!isNearWater(world, player.getBlockPos())) {
			return;
		}

		spawnMushroomFlush(world, player);
	}

	/** True if a river or ocean biome is within WATER_RANGE blocks of the pos. */
	private static boolean isNearWater(ServerWorld world, BlockPos origin) {
		for (int dx = -WATER_RANGE; dx <= WATER_RANGE; dx += 5) {
			for (int dz = -WATER_RANGE; dz <= WATER_RANGE; dz += 5) {
				if (dx * dx + dz * dz > WATER_RANGE * WATER_RANGE) {
					continue;
				}
				BlockPos pos = origin.add(dx, 0, dz);
				RegistryEntry<Biome> biome = world.getBiome(pos);
				String path = biome.getKey().map(key -> key.getValue().getPath()).orElse("");
				if (path.contains("river") || path.contains("ocean")) {
					return true;
				}
			}
		}
		return false;
	}

	/** Air block on top of a grass block in this column, near y. */
	private static BlockPos findGrassTop(ServerWorld world, BlockPos around, int up, int down) {
		for (int dy = up; dy >= -down; dy--) {
			BlockPos pos = around.add(0, dy, 0);
			if (world.getBlockState(pos).isOf(Blocks.GRASS_BLOCK) && world.getBlockState(pos.up()).isAir()) {
				return pos.up();
			}
		}
		return null;
	}

	private static void spawnMushroomFlush(ServerWorld world, ServerPlayerEntity player) {
		Random random = player.getRandom();
		BlockPos origin = player.getBlockPos();

		// Pick a grass spot near the player.
		BlockPos center = null;
		for (int attempt = 0; attempt < 32; attempt++) {
			double radius = 24.0 * Math.sqrt(random.nextDouble());
			double angle = random.nextDouble() * Math.PI * 2.0;
			int dx = (int) Math.round(radius * Math.cos(angle));
			int dz = (int) Math.round(radius * Math.sin(angle));
			center = findGrassTop(world, origin.add(dx, 0, dz), 8, 12);
			if (center != null) {
				break;
			}
		}
		if (center == null) {
			return;
		}

		// Patch size: 2 to 64, most flushes 9 to 16, some small, a few big.
		double pick = random.nextDouble();
		int size;
		if (pick < 0.15) {
			size = 2 + random.nextInt(7);          // 2 to 8
		} else if (pick < 0.85) {
			size = 9 + random.nextInt(8);          // 9 to 16
		} else {
			size = 17 + random.nextInt(48);        // 17 to 64
		}

		List<BlockPos> placed = new ArrayList<>();
		placed.add(center);
		placeMushroom(world, center, random);

		int tries = 0;
		while (placed.size() < size && tries < size * 12) {
			tries++;
			BlockPos from = placed.get(random.nextInt(placed.size()));
			int dx = random.nextInt(5) - 2;
			int dz = random.nextInt(5) - 2;
			// Small random walk so the patch stays a natural clump.
			if (dx == 0 && dz == 0) {
				dx = random.nextBoolean() ? 1 : -1;
			}
			BlockPos spot = findGrassTop(world, from.add(dx, 0, dz), 2, 2);
			if (spot == null) {
				continue;
			}
			// Only on grass, never in water.
			if (!world.getBlockState(spot.down()).isOf(Blocks.GRASS_BLOCK) || !world.getBlockState(spot).isAir()) {
				continue;
			}
			placeMushroom(world, spot, random);
			placed.add(spot);
		}
	}

	private static void placeMushroom(ServerWorld world, BlockPos pos, Random random) {
		Block mushroom = random.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM;
		// FORCE_STATE keeps the mushroom there even in daylight (a red
		// mushroom in light would otherwise pop off right away).
		world.setBlockState(pos, mushroom.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
	}
}
