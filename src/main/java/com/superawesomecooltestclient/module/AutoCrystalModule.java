package com.superawesomecooltestclient.module;

import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.item.Items;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.Direction;

/** Places or breaks a crystal under the crosshair while the use key is held. */
public class AutoCrystalModule extends Module {
	public static final int DEFAULT_RATE = 20;
	public int rate = DEFAULT_RATE;
	private int progress;

	public AutoCrystalModule() {
		super("auto_crystal", "Auto Crystal");
	}

	@Override
	public boolean hasSettings() {
		return true;
	}

	public void tick(MinecraftClient client) {
		if (!enabled || client.player == null || client.world == null
				|| client.currentScreen != null
				|| !client.options.useKey.isPressed()
				|| !client.player.getMainHandStack().isOf(Items.END_CRYSTAL)) {
			progress = 20;
			return;
		}

		// Client ticks run at 20 Hz. Accumulate fractional intervals for rates such as 7/s.
		progress += Math.max(1, Math.min(20, rate));
		if (progress < 20) return;
		progress %= 20;

		if (client.crosshairTarget instanceof EntityHitResult hit
				&& hit.getEntity() instanceof EndCrystalEntity crystal && crystal.isAlive()) {
			KeyBinding.onKeyPressed(KeyBindingHelper.getBoundKeyOf(client.options.attackKey));
		} else if (client.crosshairTarget instanceof BlockHitResult hit
				&& hit.getSide() == Direction.UP
				&& (client.world.getBlockState(hit.getBlockPos()).isOf(Blocks.OBSIDIAN)
				|| client.world.getBlockState(hit.getBlockPos()).isOf(Blocks.BEDROCK))) {
			// Queue the bound use input for vanilla to process through its normal handler.
			KeyBinding.onKeyPressed(KeyBindingHelper.getBoundKeyOf(client.options.useKey));
		}
	}
}
