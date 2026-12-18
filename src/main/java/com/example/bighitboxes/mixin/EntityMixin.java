package com.example.bighitboxes.mixin;

import com.example.bighitboxes.module.ModuleManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {
	/**
	 * getPickRadius is how much an entity's box is inflated when the crosshair
	 * ray is tested against it. Raising it enlarges what you can target without
	 * touching real collision.
	 */
	@Inject(method = "getPickRadius", at = @At("HEAD"), cancellable = true)
	private void bighitboxes$pickRadius(CallbackInfoReturnable<Float> cir) {
		float r = ModuleManager.get().hitboxes.radiusFor((Entity) (Object) this);
		if (r >= 0) cir.setReturnValue(r);
	}
}
