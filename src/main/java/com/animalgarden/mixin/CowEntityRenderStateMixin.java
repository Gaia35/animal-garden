package com.animalgarden.mixin;

import com.animalgarden.EatingCowRenderState;
import net.minecraft.client.render.entity.state.CowEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Adds the eating phase field to the cow render state. */
@Mixin(CowEntityRenderState.class)
public abstract class CowEntityRenderStateMixin implements EatingCowRenderState {
	@Unique
	private int animalgarden$eatPhase;

	@Override
	public int animalgarden$getEatPhase() {
		return this.animalgarden$eatPhase;
	}

	@Override
	public void animalgarden$setEatPhase(int phase) {
		this.animalgarden$eatPhase = phase;
	}
}
