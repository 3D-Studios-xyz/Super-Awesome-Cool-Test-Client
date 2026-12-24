package com.superawesomecooltestclient.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class HighlighterModule extends Module {
	// Default: orchid pink. It stands out against grass, stone, water, sand and caves.
	public static final float DEFAULT_HUE = 0.89f;
	public static final float DEFAULT_SATURATION = 0.65f;
	public static final float DEFAULT_BRIGHTNESS = 1.0f;

	public float hue = DEFAULT_HUE;
	public float saturation = DEFAULT_SATURATION;
	public float brightness = DEFAULT_BRIGHTNESS;
	public boolean rainbow = false;

	public HighlighterModule() {
		super("highlighter", "Highlighter", "Outlines loaded players through walls");
	}

	@Override
	public boolean hasSettings() {
		return true;
	}

	public boolean shouldHighlight(Entity entity) {
		return enabled && entity instanceof PlayerEntity && entity != MinecraftClient.getInstance().player;
	}

	/** Current color as 0xRRGGBB. */
	public int color() {
		float h = rainbow ? (System.currentTimeMillis() % 4000L) / 4000f : hue;
		return MathHelper.hsvToRgb(h % 1f, saturation, brightness) & 0xFFFFFF;
	}
}
