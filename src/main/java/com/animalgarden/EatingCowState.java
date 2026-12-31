package com.animalgarden;

/**
 * Synced eating state of a cow (0 = not eating, 1 = head down, 2 = chewing).
 * Added to CowEntity by CowEntityMixin so the client renderer can show the
 * head-down animation.
 */
public interface EatingCowState {
	int animalgarden$getEatPhase();

	void animalgarden$setEatPhase(int phase);
}
