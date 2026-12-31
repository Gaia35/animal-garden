package com.animalgarden;

import com.animalgarden.FlowerCatalog.Species;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.random.Random;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The animal behaviour. Every 5 seconds (100 ticks), each covered animal near
 * a player rolls its chances: grow a flower, drop seeds, peck (chicken) or
 * start eating tall grass (cow).
 */
public final class GardenEvents {
	/** Ticks between two rolls for one animal. */
	public static final int CHECK_INTERVAL = 100;
	/** Animals further than this from every player are ignored. */
	public static final double PLAYER_RANGE = 24.0;
	/** Maximum horizontal distance of a new flower from the animal. */
	public static final int FLOWER_RADIUS = 20;
	/** Distance at which two animals of different species count as "near". */
	public static final double MIX_RANGE = 20.0;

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

			Box box = new Box(player.getBlockPos()).expand(PLAYER_RANGE);
			List<AnimalEntity> animals = world.getEntitiesByClass(AnimalEntity.class, box,
					animal -> FlowerCatalog.speciesOf(animal) != null);

			for (AnimalEntity animal : animals) {
				// Spread the checks over the 100 ticks so only a few run each tick.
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

		// 2. Chickens very rarely peck a grass block away.
		if (species == Species.CHICKEN && roll(random, GardenConfig.get("chickenPeckChance"))) {
			chickenPeck(world, animal);
		}

		// 3. Animals rarely drop a seed.
		if (roll(random, GardenConfig.get("seedDropChance"))) {
			dropSeed(world, animal);
		}

		// 4. Cows eat tall grass (only tall grass, never short grass).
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

			// A tall flower needs the block above too. If there is no room, try
			// another spot.
			if (flower instanceof TallPlantBlock) {
				if (!world.getBlockState(pos.up()).isAir()) {
					continue;
				}
				TallPlantBlock.placeAt(world, flower.getDefaultState().with(TallPlantBlock.HALF, DoubleBlockHalf.LOWER), pos, Block.NOTIFY_ALL);
				return;
			}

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

	private static void chickenPeck(ServerWorld world, AnimalEntity chicken) {
		Random random = chicken.getRandom();
		BlockPos feet = chicken.getBlockPos();

		// Look at every block in the 5x5 area around the chicken. The grass
		// block is the ground under the chicken (feet.down()), not the block
		// its feet are in. Keep the spots that can be pecked: grass below and
		// air or short grass above. Then pick one of them at random, so a peck
		// always works when at least one spot is near.
		List<BlockPos> spots = new ArrayList<>();
		for (int dx = -2; dx <= 2; dx++) {
			for (int dz = -2; dz <= 2; dz++) {
				BlockPos grassPos = feet.down().add(dx, 0, dz);
				if (!world.getBlockState(grassPos).isOf(Blocks.GRASS_BLOCK)) {
					continue;
				}
				BlockState above = world.getBlockState(grassPos.up());
				if (above.isAir() || above.isOf(Blocks.SHORT_GRASS)) {
					spots.add(grassPos);
				}
			}
		}

		if (spots.isEmpty()) {
			return;
		}

		BlockPos grassPos = spots.get(random.nextInt(spots.size()));
		BlockPos abovePos = grassPos.up();
		if (world.getBlockState(abovePos).isOf(Blocks.SHORT_GRASS)) {
			world.setBlockState(abovePos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
		}
		world.setBlockState(grassPos, Blocks.DIRT.getDefaultState(), Block.NOTIFY_ALL);
		world.syncWorldEvent(2001, grassPos, Block.getRawIdFromState(Blocks.GRASS_BLOCK.getDefaultState()));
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
}
