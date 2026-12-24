package com.superawesomecooltestclient.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.superawesomecooltestclient.module.Modules;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Stops players in not-yet-built chunk sections (e.g. hidden caves) from being skipped. */
@Mixin(WorldRenderer.class)
public class WorldRendererMixin {
	@Unique
	private boolean sactc$highlighted;

	@WrapOperation(method = "fillEntityRenderStates", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/entity/EntityRenderManager;shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/Frustum;DDD)Z"))
	private boolean rememberEntity(EntityRenderManager manager, Entity entity, Frustum frustum,
			double x, double y, double z, Operation<Boolean> original) {
		sactc$highlighted = Modules.HIGHLIGHTER.shouldHighlight(entity);
		return original.call(manager, entity, frustum, x, y, z);
	}

	@WrapOperation(method = "fillEntityRenderStates", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/WorldRenderer;isRenderingReady(Lnet/minecraft/util/math/BlockPos;)Z"))
	private boolean allowHighlighted(WorldRenderer renderer, BlockPos pos, Operation<Boolean> original) {
		return sactc$highlighted || original.call(renderer, pos);
	}
}
