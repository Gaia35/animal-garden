package com.animalgarden.mixin;

import com.animalgarden.EatingCowState;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.passive.CowEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Adds the synced eating state (0, 1, 2) to cows. */
@Mixin(CowEntity.class)
public abstract class CowEntityMixin implements EatingCowState {
	private static final TrackedData<Integer> ANIMALGARDEN_EAT_PHASE =
			DataTracker.registerData(CowEntity.class, TrackedDataHandlerRegistry.INTEGER);

	@Inject(method = "initDataTracker", at = @At("TAIL"))
	private void animalgarden$addEatPhase(DataTracker.Builder builder, CallbackInfo ci) {
		builder.add(ANIMALGARDEN_EAT_PHASE, 0);
	}

	@Override
	public int animalgarden$getEatPhase() {
		return ((CowEntity) (Object) this).getDataTracker().get(ANIMALGARDEN_EAT_PHASE);
	}

	@Override
	public void animalgarden$setEatPhase(int phase) {
		((CowEntity) (Object) this).getDataTracker().set(ANIMALGARDEN_EAT_PHASE, phase);
	}
}
