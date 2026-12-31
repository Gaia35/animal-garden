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
 * Cow eating tall grass. A cow lowers its head (25 ticks), chews (35 ticks),
 * then the tall grass disappears. Tall grass only: never short grass.
 */
public final class CowGrazer {
	private static final int HEAD_DOWN_TICKS = 25;
	private static final int CHEW_TICKS = 35;
	private static final int TOTAL_TICKS = HEAD_DOWN_TICKS + CHEW_TICKS;

	private static final class Eating {
		final CowEntity cow;
		final BlockPos tallGrass;
		int ticks;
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

	/** Called every 5 seconds for a cow near a player, after its cowEatChance roll passed. */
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

		Eating eating = new Eating(cow, tallGrass);
		if (!cow.isAiDisabled()) {
			cow.setAiDisabled(true);
			eating.aiWasEnabled = true;
		}
		cow.getNavigation().stop();
		ACTIVE.put(cow.getUuid(), eating);
	}

	private static BlockPos findTallGrass(CowEntity cow, ServerWorld world) {
		BlockPos origin = cow.getBlockPos();
		List<BlockPos> found = new ArrayList<>();

		// Check every block within 3 blocks of the cow. Then pick one of the
		// tall grass blocks at random. This way the cow always finds tall
		// grass that is near, and never fails because of a bad random pick.
		for (int dx = -3; dx <= 3; dx++) {
			for (int dz = -3; dz <= 3; dz++) {
				for (int dy = -1; dy <= 1; dy++) {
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
		return found.get(cow.getRandom().nextInt(found.size()));
	}

	private static boolean isLowerTallGrass(ServerWorld world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		if (!state.isOf(Blocks.TALL_GRASS) || state.get(TallPlantBlock.HALF) != DoubleBlockHalf.LOWER) {
			return false;
		}
		return world.getBlockState(pos.up()).isOf(Blocks.TALL_GRASS);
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

			if (eating.ticks >= TOTAL_TICKS) {
				finish(cow, eating, true, world);
				iterator.remove();
				continue;
			}

			// Keep the cow in place and make it look at the grass.
			cow.getNavigation().stop();
			cow.setVelocity(0.0, cow.getVelocity().y, 0.0);

			double bob = 0.0;
			if (eating.ticks >= HEAD_DOWN_TICKS) {
				// Chewing: small head bobs.
				bob = ((eating.ticks - HEAD_DOWN_TICKS) / 6) % 2 == 0 ? 0.0 : 0.35;
			}
			cow.getLookControl().lookAt(
					eating.tallGrass.getX() + 0.5,
					eating.tallGrass.getY() - 0.6 + bob,
					eating.tallGrass.getZ() + 0.5
			);
			eating.ticks++;
		}
	}

	private static void finish(CowEntity cow, Eating eating, boolean ate, ServerWorld world) {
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
