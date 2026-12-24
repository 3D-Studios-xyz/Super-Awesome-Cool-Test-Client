package com.superawesomecooltestclient.mixin;

import com.superawesomecooltestclient.module.Modules;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderManager.class)
public class EntityRenderManagerMixin {
	// Skips the vanilla distance limit for highlighted players. Off-screen ones are still culled.
	@Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
	private void ignoreDistance(Entity entity, Frustum frustum, double x, double y, double z,
			CallbackInfoReturnable<Boolean> cir) {
		if (Modules.HIGHLIGHTER.shouldHighlight(entity) && frustum.isVisible(entity.getBoundingBox().expand(0.5))) {
			cir.setReturnValue(true);
		}
	}
}
