package com.animalgarden.mixin;

import com.animalgarden.GardenConfig;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.GoatEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Goat ram target rule. With the goatTweaksEnabled option on (default), a goat
 * may only ram another goat. Players and armor stands keep their vanilla rule.
 * Any other animal or mob is never a ram target.
 *
 * Target: GoatBrain's target predicate (the synthetic method method_36285).
 */
@Mixin(targets = "net.minecraft.entity.passive.GoatBrain")
public abstract class GoatBrainMixin {
	@Inject(
			method = "method_36285(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/server/world/ServerWorld;)Z",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void animalgarden$onlyRamGoats(LivingEntity target, ServerWorld world, CallbackInfoReturnable<Boolean> cir) {
		if (!GardenConfig.getBoolean("goatTweaksEnabled")) {
			return;
		}
		if (target instanceof GoatEntity) {
			return;
		}
		// Keep the vanilla handling of the player (and armor stands, which vanilla
		// also rams when doMobGriefing is on).
		if (target instanceof PlayerEntity || target instanceof ArmorStandEntity) {
			return;
		}
		cir.setReturnValue(false);
	}
}
