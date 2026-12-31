package com.animalgarden;

/**
 * Client render state field for the cow head-down animation, added to
 * CowEntityRenderState by CowEntityRenderStateMixin.
 */
public interface EatingCowRenderState {
	int animalgarden$getEatPhase();

	void animalgarden$setEatPhase(int phase);
}
