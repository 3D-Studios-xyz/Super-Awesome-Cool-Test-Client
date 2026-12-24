package com.superawesomecooltestclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.EntityHitResult;

/** Queues the vanilla attack key while a player NPC is directly under the crosshair. */
public class NpcSwingModule extends Module {
	public NpcSwingModule() {
		super("npc_swing", "NPC Swing", "Clicks at player NPCs when your sword is ready (singleplayer)");
	}

	public void tick(MinecraftClient client) {
		if (!enabled) return;

		if (client.player == null || client.world == null || client.currentScreen != null) return;
		if (!(client.crosshairTarget instanceof EntityHitResult hit)
				|| !(hit.getEntity() instanceof PlayerEntity target)
				|| target == client.player) return;

		double reach = client.player.getEntityInteractionRange();
		if (client.player.squaredDistanceTo(target) > reach * reach) return;
		if (client.player.getAttackCooldownProgress(0.0F) < 0.9F) return;

		ItemStack held = client.player.getMainHandStack();
		if (!held.isIn(net.minecraft.registry.tag.ItemTags.SWORDS)) return;

		// Feed the regular attack binding into vanilla's input queue. Vanilla performs the
		// swing and interaction, keeping normal singleplayer attack behavior intact.
		KeyBinding.onKeyPressed(client.options.attackKey.getDefaultKey());
	}
}
