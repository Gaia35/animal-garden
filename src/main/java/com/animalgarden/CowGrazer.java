package com.animalgarden;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.TallPlantBlock;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Cow eating tall grass. A cow walks to nearby tall grass (up to 12 blocks),
 * lowers its head (25 ticks), chews with a head bob (35 ticks), then the tall
 * grass disappears with grass break particles. Tall grass only: never short
 * grass. The eating state is synced so the client shows the head down.
 */
public final class CowGrazer {
	/** Distance the cow looks for tall grass in. */
	private static final int SEARCH_RADIUS = 12;
	private static final int HEAD_DOWN_TICKS = 25;
	private static final int CHEW_TICKS = 35;
	private static final int TOTAL_TICKS = HEAD_DOWN_TICKS + CHEW_TICKS;
	/** Give up walking after 15 seconds. */
	private static final int WALK_TIMEOUT_TICKS = 300;
	/** Distance at which the cow stops walking and starts eating. */
	private static final double EAT_DISTANCE = 2.2;

	private static final class Eating {
		final CowEntity cow;
		final BlockPos tallGrass;
		int ticks;
		int walkTicks;
		boolean startedEating;
		boolean aiWasEnabled;

		Eating(CowEntity cow, BlockPos tallGrass) {
			this.cow = cow;
			this.tallGrass = tallGrass;
		}
	}

	private static final Map<UUID, Eating> ACTIVE = new HashMap<>();

	private CowGrazer() {
	}

	public static boolean isEating(CowEntity cow) {
		return ACTIVE.containsKey(cow.getUuid());
	}

	/** Called every 30 seconds for a cow near a player, after its cowEatChance roll passed. */
	public static void tryStart(CowEntity cow, ServerWorld world) {
		if (isEating(cow) || cow.isBaby() || cow.hasVehicle()) {
			return;
		}

		BlockPos tallGrass = findTallGrass(cow, world);
		if (tallGrass == null) {
			return;
		}

		// Eating is a decision: the cow may decide not to eat and the grass stays.
		double refuse = GardenConfig.get("cowRefuseChance");
		if (refuse > 0.0 && cow.getRandom().nextDouble() * 100.0 < refuse) {
			return;
		}

		ACTIVE.put(cow.getUuid(), new Eating(cow, tallGrass));
	}

	private static BlockPos findTallGrass(CowEntity cow, ServerWorld world) {
		BlockPos origin = cow.getBlockPos();
		List<BlockPos> found = new ArrayList<>();

		// Check every block around the cow. Keep the tall grass that can be
		// reached. Pick among the nearest ones so the cow does not walk far.
		for (int dx = -SEARCH_RADIUS; dx <= SEARCH_RADIUS; dx++) {
			for (int dz = -SEARCH_RADIUS; dz <= SEARCH_RADIUS; dz++) {
				for (int dy = -2; dy <= 2; dy++) {
					BlockPos pos = origin.add(dx, dy, dz);
					if (isLowerTallGrass(world, pos)) {
						found.add(pos);
					}
				}
			}
		}

		if (found.isEmpty()) {
			return null;
		}

		found.sort((a, b) -> Double.compare(a.getSquaredDistance(origin), b.getSquaredDistance(origin)));
		int nearest = Math.min(found.size(), 5);
		return found.get(cow.getRandom().nextInt(nearest));
	}

	private static boolean isLowerTallGrass(ServerWorld world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		if (!state.isOf(Blocks.TALL_GRASS) || state.get(TallPlantBlock.HALF) != DoubleBlockHalf.LOWER) {
			return false;
		}
		return world.getBlockState(pos.up()).isOf(Blocks.TALL_GRASS);
	}

	private static void setEatPhase(CowEntity cow, int phase) {
		((EatingCowState) cow).animalgarden$setEatPhase(phase);
	}

	/** Runs every tick for one world. */
	public static void tick(ServerWorld world) {
		if (ACTIVE.isEmpty()) {
			return;
		}

		Iterator<Map.Entry<UUID, Eating>> iterator = ACTIVE.entrySet().iterator();

		while (iterator.hasNext()) {
			Eating eating = iterator.next().getValue();
			CowEntity cow = eating.cow;

			if (cow.getEntityWorld() != world) {
				continue;
			}

			if (!cow.isAlive() || cow.isRemoved() || !isLowerTallGrass(world, eating.tallGrass)) {
				finish(cow, eating, false, world);
				iterator.remove();
				continue;
			}

			double cx = eating.tallGrass.getX() + 0.5;
			double cy = eating.tallGrass.getY();
			double cz = eating.tallGrass.getZ() + 0.5;

			if (!eating.startedEating) {
				// Walk to the tall grass. Keep the cow's AI on so its movement
				// works, and tell it to walk to the grass again every tick.
				double ddx = cx - cow.getX();
				double ddy = cy - cow.getY();
				double ddz = cz - cow.getZ();
				double distSq = ddx * ddx + ddy * ddy + ddz * ddz;
				if (distSq <= EAT_DISTANCE * EAT_DISTANCE) {
					beginEating(cow, eating);
					continue;
				}
				eating.walkTicks++;
				if (eating.walkTicks > WALK_TIMEOUT_TICKS) {
					finish(cow, eating, false, world);
					iterator.remove();
					continue;
				}
				cow.getNavigation().startMovingTo(cx, cy, cz, 1.0);
				continue;
			}

			if (eating.ticks >= TOTAL_TICKS) {
				finish(cow, eating, true, world);
				iterator.remove();
				continue;
			}

			// Keep the cow in place and make it look at the grass.
			cow.getNavigation().stop();
			cow.setVelocity(0.0, cow.getVelocity().y, 0.0);
			cow.getLookControl().lookAt(cx, cy - 0.4, cz);

			// Synced to the client: 1 = head down, 2 = chewing.
			setEatPhase(cow, eating.ticks < HEAD_DOWN_TICKS ? 1 : 2);
			eating.ticks++;
		}
	}

	private static void beginEating(CowEntity cow, Eating eating) {
		eating.startedEating = true;
		eating.ticks = 0;
		if (!cow.isAiDisabled()) {
			cow.setAiDisabled(true);
			eating.aiWasEnabled = true;
		}
		cow.getNavigation().stop();
		cow.setVelocity(0.0, cow.getVelocity().y, 0.0);
		cow.getLookControl().lookAt(eating.tallGrass.getX() + 0.5, eating.tallGrass.getY() - 0.4,
				eating.tallGrass.getZ() + 0.5);
		setEatPhase(cow, 1);
	}

	private static void finish(CowEntity cow, Eating eating, boolean ate, ServerWorld world) {
		setEatPhase(cow, 0);

		if (ate) {
			BlockPos pos = eating.tallGrass;
			if (isLowerTallGrass(world, pos)) {
				int rawId = Block.getRawIdFromState(world.getBlockState(pos));
				world.setBlockState(pos, Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL);
				world.setBlockState(pos.up(), Blocks.AIR.getDefaultState(), Block.NOTIFY_ALL | Block.SKIP_DROPS);
				// Same grass break particles vanilla uses when a sheep eats.
				world.syncWorldEvent(2001, pos, rawId);
			}
		}

		if (eating.aiWasEnabled && cow.isAlive() && !cow.isRemoved()) {
			cow.setAiDisabled(false);
		}
	}

	public static void clear() {
		ACTIVE.clear();
	}
}
