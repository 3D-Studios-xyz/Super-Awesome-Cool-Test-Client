package com.superawesomecooltestclient.mixin;

import com.superawesomecooltestclient.module.Modules;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
	@Inject(method = "getTeamColorValue", at = @At("HEAD"), cancellable = true)
	private void highlightColor(CallbackInfoReturnable<Integer> cir) {
		Entity self = (Entity) (Object) this;
		// Client world only, so singleplayer's internal server is left alone.
		if (self.getEntityWorld().isClient() && Modules.HIGHLIGHTER.shouldHighlight(self)) {
			cir.setReturnValue(Modules.HIGHLIGHTER.color());
		}
	}
}
