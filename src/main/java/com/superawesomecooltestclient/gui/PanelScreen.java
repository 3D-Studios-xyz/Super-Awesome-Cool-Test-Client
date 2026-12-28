package com.superawesomecooltestclient.gui;

import com.superawesomecooltestclient.SuperAwesomeCoolTestClientClient;
import com.superawesomecooltestclient.module.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.Map;

abstract class PanelScreen extends Screen {
	static final int PANEL = 0xD9141721;
	static final int ROW = 0xB0202430;
	static final int ROW_HOVER = 0xE02B303D;
	static final int TEXT = 0xFFF2F4F7;
	static final int MUTED = 0xFFADB4C4;
	static final int OFF = 0xFF414858;
	static final int GREEN = 0xFF52F58A;
	static final int WIDTH = 240;
	protected int left, top;
	private long opened, lastFrame;
	private final Map<Object, Float> animations = new HashMap<>();
	private int originY = Integer.MIN_VALUE;

	protected PanelScreen(String title) { super(Text.literal(title)); }
	protected abstract int panelHeight();

	/** Anchor settings reveals at the row that opened them. */
	public void setRevealOrigin(int screenY) { originY = screenY; }

	@Override
	protected void init() {
		left = (width - WIDTH) / 2;
		top = (height - panelHeight()) / 2;
		opened = lastFrame = System.nanoTime();
	}

	protected float animate(Object key, float target) {
		long now = System.nanoTime();
		float dt = Math.min(0.05f, (now - lastFrame) / 1_000_000_000f);
		float current = animations.getOrDefault(key, target);
		float next = current + (target - current) * (1f - (float) Math.exp(-18f * dt));
		animations.put(key, next);
		return next;
	}

	/** Clip a reveal without moving text or its hit targets. Balance with endReveal. */
	protected void beginReveal(DrawContext context) {
		long now = System.nanoTime();
		float t = Math.min(1f, (now - opened) / 220_000_000f);
		float eased = 1f - (float) Math.pow(1f - t, 3);
		int anchor = originY == Integer.MIN_VALUE ? top + panelHeight() / 2 : originY;
		anchor = Math.max(top, Math.min(top + panelHeight(), anchor));
		int x1 = Math.round(left + WIDTH / 2f * (1f - eased));
		int x2 = Math.round(left + WIDTH / 2f * (1f + eased));
		int y1 = Math.round(anchor + (top - anchor) * eased);
		int y2 = Math.round(anchor + (top + panelHeight() - anchor) * eased);
		context.enableScissor(x1, y1, Math.max(x1 + 1, x2), Math.max(y1 + 1, y2));
	}

	protected void endReveal(DrawContext context) {
		context.disableScissor();
		lastFrame = System.nanoTime();
	}

	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, width, height, 0x30000000);
	}

	/** Filled rounded rectangle using integer GUI coordinates. */
	protected static void shape(DrawContext c, int x, int y, int w, int h, int radius, int color) {
		if (w <= 0 || h <= 0) return;
		int r = Math.max(0, Math.min(radius, Math.min(w, h) / 2));
		for (int row = 0; row < h; row++) {
			int edge = Math.min(row, h - 1 - row);
			int inset = edge >= r ? 0 : (int) Math.ceil(r - Math.sqrt(r * r - (r - edge - 0.5) * (r - edge - 0.5)));
			c.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
		}
	}

	/** Pixel-drawn cog with a hollow center. */
	protected static void gear(DrawContext c, int x, int y, int color) {
		for (int dy = 0; dy < 11; dy++) {
			for (int dx = 0; dx < 11; dx++) {
				double ax = dx - 5, ay = dy - 5;
				double d = Math.sqrt(ax * ax + ay * ay);
				boolean tooth = (Math.abs(ax) <= 1 && Math.abs(ay) <= 5)
						|| (Math.abs(ay) <= 1 && Math.abs(ax) <= 5)
						|| (Math.abs(ax) >= 3 && Math.abs(ax) <= 4 && Math.abs(ay) >= 3 && Math.abs(ay) <= 4);
				if ((d <= 4.2 || tooth) && d >= 2.2) c.fill(x + dx, y + dy, x + dx + 1, y + dy + 1, color);
			}
		}
	}

	protected void drawPanel(DrawContext c) {
		shape(c, left - 2, top + 3, WIDTH + 4, panelHeight(), 5, 0x50000000);
		shape(c, left, top, WIDTH, panelHeight(), 4, PANEL);
		c.fill(left + 8, top, left + WIDTH - 8, top + 2, GREEN);
		if (!(this instanceof ClickGuiScreen)) {
			c.drawTextWithShadow(textRenderer, title, left + 12, top + 11, TEXT);
			c.fill(left + 12, top + 27, left + WIDTH - 12, top + 28, OFF);
		}
	}

	protected void drawSwitch(DrawContext c, int x, int y, boolean on) {
		drawSwitch(c, x, y, on, "switch");
	}

	protected void drawSwitch(DrawContext c, int x, int y, boolean on, Object key) {
		float a = animate(key, on ? 1f : 0f);
		shape(c, x, y, 26, 14, 7, blend(OFF, 0xFF267344, a));
		shape(c, x + 2 + Math.round(12 * a), y + 2, 10, 10, 5, blend(TEXT, GREEN, a));
	}

	private static int blend(int from, int to, float t) {
		int result = 0xFF000000;
		for (int shift = 0; shift <= 16; shift += 8) {
			int a = (from >> shift) & 255, b = (to >> shift) & 255;
			result |= Math.round(a + (b - a) * t) << shift;
		}
		return result;
	}

	protected static boolean inside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	@Override
	public boolean keyPressed(KeyInput input) {
		if (SuperAwesomeCoolTestClientClient.openGui.matchesKey(input)) {
			client.setScreen(null);
			return true;
		}
		return super.keyPressed(input);
	}

	@Override
	public void removed() { Config.save(); }
	@Override
	public boolean shouldPause() { return false; }
}
