package com.animalgarden.mixin;

import com.animalgarden.EatingCowRenderState;
import com.animalgarden.EatingCowState;
import net.minecraft.client.render.entity.CowEntityRenderer;
import net.minecraft.client.render.entity.state.CowEntityRenderState;
import net.minecraft.entity.passive.CowEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Copies the cow eating state into the client render state. */
@Mixin(CowEntityRenderer.class)
public abstract class CowEntityRendererMixin {
	@Inject(
			method = "updateRenderState(Lnet/minecraft/entity/passive/CowEntity;Lnet/minecraft/client/render/entity/state/CowEntityRenderState;F)V",
			at = @At("TAIL")
	)
	private void animalgarden$copyEatPhase(CowEntity entity, CowEntityRenderState state, float tickDelta, CallbackInfo ci) {
		((EatingCowRenderState) state).animalgarden$setEatPhase(((EatingCowState) entity).animalgarden$getEatPhase());
	}
}
