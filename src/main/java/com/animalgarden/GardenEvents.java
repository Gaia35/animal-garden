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

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * The animal behaviour and mushroom flushes. Every 30 seconds (600 ticks),
 * each covered animal near a player rolls its events: grow a flower, drop
 * seeds, peck (chicken) or start walking to tall grass (cow). Every 30 seconds
 * each player rolls the river/ocean and forest mushroom flush events. The
 * slider values are frequencies in events per hour; one roll is half a minute,
 * so the chance of one roll is value / 120.
 */
public final class GardenEvents {
	/** Ticks between two rolls (30 seconds). */
	public static final int CHECK_INTERVAL = 600;
	/** Rolls per hour: one roll every 30 seconds is 120 rolls per hour. */
	public static final double ROLLS_PER_HOUR = 120.0;
	/** Animals further than this from every player are ignored. */
	public static final double PLAYER_RANGE = 24.0;
	/** Maximum horizontal distance of a new flower from the animal. */
	public static final int FLOWER_RADIUS = 20;
	/** Distance at which two animals of different species count as "near". */
	public static final double MIX_RANGE = 20.0;
	/** A river/ocean flush happens only within this many blocks of such a biome. */
	public static final int WATER_RANGE = 50;

	/** Biomes for the red mushroom flush (pine and birch forests). */
	public static final Set<String> FOREST_BIOMES = Set.of(
			"taiga",
			"old_growth_pine_taiga",
			"old_growth_spruce_taiga",
			"snowy_taiga",
			"birch_forest",
			"old_growth_birch_forest"
	);

	private static final List<Item> SEEDS = List.of(
			Items.WHEAT_SEEDS,
			Items.BEETROOT_SEEDS,
			Items.MELON_SEEDS,
			Items.PUMPKIN_SEEDS,
			Items.PITCHER_POD
	);

	/** A mushroom flush that is still spreading its mushrooms over time. */
	private static final class Flush {
		final ServerWorld world;
		final ServerPlayerEntity player;
		final BlockPos origin;
		final boolean forest;
		int remaining;
		int cooldown = 40;
		int failedClusters = 0;
		BlockPos lastCluster;

		Flush(ServerWorld world, ServerPlayerEntity player, BlockPos origin, int amount, boolean forest) {
			this.world = world;
			this.player = player;
			this.origin = origin;
			this.remaining = amount;
			this.forest = forest;
		}
	}

	private static final Map<UUID, Flush> FLUSHES = new HashMap<>();

	private GardenEvents() {
	}

	public static void onWorldTick(ServerWorld world) {
		CowGrazer.tick(world);
		tickFlushes(world);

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
				tickMushroomEvents(world, player);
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

		double flowerFreq = GardenConfig.get("flowerSpreadChance");

		// 1. Flowers near animals that stand on grass.
		if (onGrass && rollFrequency(random, flowerFreq)) {
			spawnFlower(world, animal, species);
		}

		// 2. Chickens peck the grass block they stand on, or one nearby.
		if (species == Species.CHICKEN && rollFrequency(random, GardenConfig.get("chickenPeckChance"))) {
			chickenPeck(world, animal);
		}

		// 3. Animals drop a seed.
		if (rollFrequency(random, GardenConfig.get("seedDropChance"))) {
			dropSeed(world, animal);
		}

		// 4. Cows walk to tall grass and eat it (only tall grass, never short grass).
		if (species == Species.COW && animal instanceof CowEntity cow) {
			double eatFreq = GardenConfig.get("cowEatChance");
			if (!CowGrazer.isEating(cow) && rollFrequency(random, eatFreq)) {
				// Refusals per hour compared with lookups per hour gives the
				// refusal chance: 15 per hour with 60 lookups = 25%.
				double refuseFreq = GardenConfig.get("cowRefuseChance");
				double refuseChance = eatFreq > 0.0 ? Math.min(1.0, refuseFreq / eatFreq) : 0.0;
				if (refuseChance <= 0.0 || random.nextDouble() >= refuseChance) {
					CowGrazer.tryStart(cow, world);
				}
			}
		}
	}

	/** Rolls one event from a frequency in events per hour (one roll is 30 seconds). */
	private static boolean rollFrequency(Random random, double eventsPerHour) {
		if (eventsPerHour <= 0.0) {
			return false;
		}
		double chance = Math.min(1.0, eventsPerHour / ROLLS_PER_HOUR);
		return random.nextDouble() < chance;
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
			if (!others.isEmpty()) {
				// Mixed flower frequency compared with the flower frequency gives
				// the mixed chance: 3 per hour with 6 flowers per hour = 33%.
				double flowerFreq = GardenConfig.get("flowerSpreadChance");
				double mixedFreq = GardenConfig.get("mixedFlowerChance");
				double mixedChance = mixedFreq + flowerFreq > 0.0
						? Math.min(1.0, mixedFreq / (mixedFreq + flowerFreq))
						: 0.0;
				if (random.nextDouble() < mixedChance) {
					Species other = others.get(random.nextInt(others.size()));
					Block mixed = FlowerCatalog.mixedFlower(species, other);
					if (mixed != null) {
						flower = mixed;
					}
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

	private static void tickMushroomEvents(ServerWorld world, ServerPlayerEntity player) {
		if (FLUSHES.containsKey(player.getUuid())) {
			// One flush at a time. Wait until the old one is fully out.
			return;
		}

		// River or ocean flush: red and brown mushrooms, 2 to 64.
		double waterFreq = GardenConfig.get("mushroomFlushChance");
		if (rollFrequency(player.getRandom(), waterFreq) && isNearWater(world, player.getBlockPos())) {
			startFlush(world, player, player.getBlockPos(), randomFlushSize(player.getRandom()), false);
			return;
		}

		// Forest flush: red mushrooms only, 1 to 12, in pine and birch forests.
		double forestFreq = GardenConfig.get("forestMushroomChance");
		if (rollFrequency(player.getRandom(), forestFreq) && isForestBiome(world.getBiome(player.getBlockPos()))) {
			int amount = 1 + player.getRandom().nextInt(12);
			startFlush(world, player, player.getBlockPos(), amount, true);
		}
	}

	/** Flush size for a river/ocean flush: 2 to 64, most 9 to 16. */
	private static int randomFlushSize(Random random) {
		double pick = random.nextDouble();
		if (pick < 0.15) {
			return 2 + random.nextInt(7);          // 2 to 8
		} else if (pick < 0.85) {
			return 9 + random.nextInt(8);          // 9 to 16
		} else {
			return 17 + random.nextInt(48);        // 17 to 64
		}
	}

	private static void startFlush(ServerWorld world, ServerPlayerEntity player, BlockPos origin, int amount, boolean forest) {
		UUID id = player != null ? player.getUuid() : UUID.nameUUIDFromBytes(("agtest:" + origin).getBytes(StandardCharsets.UTF_8));
		if (FLUSHES.containsKey(id)) {
			return;
		}
		FLUSHES.put(id, new Flush(world, player, origin, amount, forest));
	}

	/** True if a river or ocean biome is within WATER_RANGE blocks of the pos. */
	public static boolean isNearWater(ServerWorld world, BlockPos origin) {
		for (int dx = -WATER_RANGE; dx <= WATER_RANGE; dx += 5) {
			for (int dz = -WATER_RANGE; dz <= WATER_RANGE; dz += 5) {
				if (dx * dx + dz * dz > WATER_RANGE * WATER_RANGE) {
					continue;
				}
				BlockPos pos = origin.add(dx, 0, dz);
				if (isWaterOrOceanBiome(world.getBiome(pos))) {
					return true;
				}
			}
		}
		return false;
	}

	private static boolean isWaterOrOceanBiome(RegistryEntry<Biome> biome) {
		String path = biome.getKey().map(key -> key.getValue().getPath()).orElse("");
		return path.contains("river") || path.contains("ocean");
	}

	/** True if the biome is one of the pine and birch forest biomes for red flushes. */
	public static boolean isForestBiome(RegistryEntry<Biome> biome) {
		String path = biome.getKey().map(key -> key.getValue().getPath()).orElse("");
		return FOREST_BIOMES.contains(path);
	}

	/** Runs every tick: puts out the next small cluster of each active flush. */
	private static void tickFlushes(ServerWorld world) {
		if (FLUSHES.isEmpty()) {
			return;
		}

		Iterator<Map.Entry<UUID, Flush>> iterator = FLUSHES.entrySet().iterator();
		while (iterator.hasNext()) {
			Flush flush = iterator.next().getValue();
			if (flush.world != world) {
				continue;
			}
			if (flush.player != null
					&& (flush.player.isRemoved() || !flush.player.isAlive() || flush.player.getEntityWorld() != world)) {
				iterator.remove();
				continue;
			}

			if (flush.remaining <= 0) {
				iterator.remove();
				continue;
			}

			if (flush.cooldown > 0) {
				flush.cooldown--;
				continue;
			}

			BlockPos base = flush.player != null ? flush.player.getBlockPos() : flush.origin;
			Random random = flush.player != null ? flush.player.getRandom() : world.getRandom();
			int groupSize = Math.min(flush.remaining, 1 + random.nextInt(3));
			int placed = spawnCluster(world, random, base, flush, groupSize);

			if (placed > 0) {
				flush.remaining -= placed;
				flush.failedClusters = 0;
			} else {
				flush.failedClusters++;
				if (flush.failedClusters > 20) {
					iterator.remove();
					continue;
				}
			}

			// 3 to 7 seconds until the next cluster comes out.
			flush.cooldown = 60 + random.nextInt(80);
		}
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

	/**
	 * Places one small cluster (1 to 3 mushrooms) around a new center, a little
	 * away from the last cluster and near the player. Returns how many were placed.
	 */
	private static int spawnCluster(ServerWorld world, Random random, BlockPos base, Flush flush, int groupSize) {
		BlockPos center = null;
		for (int attempt = 0; attempt < 16; attempt++) {
			int x;
			int z;
			if (flush.lastCluster == null) {
				double radius = 22.0 * Math.sqrt(random.nextDouble());
				double angle = random.nextDouble() * Math.PI * 2.0;
				x = base.getX() + (int) Math.round(radius * Math.cos(angle));
				z = base.getZ() + (int) Math.round(radius * Math.sin(angle));
			} else {
				double angle = random.nextDouble() * Math.PI * 2.0;
				// 4 to 15 blocks away from the last cluster.
				double dist = 4.0 + random.nextDouble() * 11.0;
				x = flush.lastCluster.getX() + (int) Math.round(dist * Math.cos(angle));
				z = flush.lastCluster.getZ() + (int) Math.round(dist * Math.sin(angle));
			}
			double dx = x - base.getX();
			double dz = z - base.getZ();
			if (dx * dx + dz * dz > 40.0 * 40.0) {
				continue;
			}
			// Only on grass, never in water.
			center = findGrassTop(world, new BlockPos(x, base.getY(), z), 8, 12);
			if (center != null) {
				break;
			}
		}
		if (center == null) {
			return 0;
		}

		int placed = 0;
		if (placeMushroom(world, center, random, flush.forest)) {
			placed++;
		}
		List<BlockPos> group = new ArrayList<>();
		group.add(center);
		for (int i = 1; i < groupSize; i++) {
			BlockPos from = group.get(random.nextInt(group.size()));
			int dx = random.nextInt(5) - 2;
			int dz = random.nextInt(5) - 2;
			if (dx == 0 && dz == 0) {
				dx = random.nextBoolean() ? 1 : -1;
			}
			BlockPos spot = findGrassTop(world, from.add(dx, 0, dz), 2, 2);
			if (spot == null) {
				continue;
			}
			if (!world.getBlockState(spot.down()).isOf(Blocks.GRASS_BLOCK) || !world.getBlockState(spot).isAir()) {
				continue;
			}
			if (placeMushroom(world, spot, random, flush.forest)) {
				placed++;
				group.add(spot);
			}
		}
		flush.lastCluster = center;
		return placed;
	}

	private static boolean placeMushroom(ServerWorld world, BlockPos pos, Random random, boolean redOnly) {
		if (!world.getBlockState(pos.down()).isOf(Blocks.GRASS_BLOCK) || !world.getBlockState(pos).isAir()) {
			return false;
		}
		Block mushroom;
		if (redOnly) {
			mushroom = Blocks.RED_MUSHROOM;
		} else {
			mushroom = random.nextBoolean() ? Blocks.BROWN_MUSHROOM : Blocks.RED_MUSHROOM;
		}
		// FORCE_STATE keeps the mushroom there even in daylight (a red
		// mushroom in light would otherwise pop off right away).
		world.setBlockState(pos, mushroom.getDefaultState(), Block.NOTIFY_LISTENERS | Block.FORCE_STATE);
		return true;
	}
}
