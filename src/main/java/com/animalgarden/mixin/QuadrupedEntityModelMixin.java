package com.animalgarden.mixin;

import com.animalgarden.EatingCowRenderState;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.entity.model.QuadrupedEntityModel;
import net.minecraft.client.render.entity.state.CowEntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Cow head-down animation: while a cow eats tall grass the head tips far down
 * and bobs up and down while chewing.
 */
@Mixin(QuadrupedEntityModel.class)
public abstract class QuadrupedEntityModelMixin {
	@Shadow
	@Final
	protected ModelPart head;

	@Inject(method = "setAngles", at = @At("TAIL"))
	private void animalgarden$cowHeadDown(LivingEntityRenderState state, CallbackInfo ci) {
		if (!(state instanceof CowEntityRenderState cowState)) {
			return;
		}
		int phase = ((EatingCowRenderState) cowState).animalgarden$getEatPhase();
		if (phase <= 0) {
			return;
		}
		// Tip the head down (about 55 degrees) and move it a little lower.
		float pitch = 0.95f;
		if (phase == 2) {
			// Chewing: clear up-and-down head movement.
			pitch += 0.16f * (float) Math.sin(cowState.age * 0.65);
		}
		this.head.pitch = pitch;
		this.head.originY += 2.0f;
	}
}
