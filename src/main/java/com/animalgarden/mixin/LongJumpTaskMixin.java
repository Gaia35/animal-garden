package com.animalgarden.mixin;

import com.animalgarden.GardenConfig;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.GoatEntity;
import net.minecraft.entity.ai.brain.task.LongJumpTask;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Goat jump height. With the goatTweaksEnabled option on (default), a goat's
 * long jump goes one third as high as vanilla. Jump height grows with the
 * square of the upward speed, so the upward speed is multiplied by 1/sqrt(3).
 * Horizontal speed is not changed.
 */
@Mixin(LongJumpTask.class)
public abstract class LongJumpTaskMixin {
	private static final double ANIMALGARDEN_GOAT_JUMP_HEIGHT_FACTOR = 1.0 / 3.0;
	private static final double ANIMALGARDEN_GOAT_JUMP_SPEED_FACTOR = Math.sqrt(ANIMALGARDEN_GOAT_JUMP_HEIGHT_FACTOR);

	@Inject(
			method = "getJumpingVelocity(Lnet/minecraft/entity/mob/MobEntity;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;",
			at = @At("RETURN"),
			cancellable = true
	)
	private void animalgarden$lowerGoatJump(MobEntity entity, Vec3d target, CallbackInfoReturnable<Vec3d> cir) {
		if (!(entity instanceof GoatEntity) || !GardenConfig.getBoolean("goatTweaksEnabled")) {
			return;
		}
		Vec3d velocity = cir.getReturnValue();
		if (velocity == null || velocity.y <= 0.0) {
			return;
		}
		cir.setReturnValue(new Vec3d(velocity.x, velocity.y * ANIMALGARDEN_GOAT_JUMP_SPEED_FACTOR, velocity.z));
	}
}
