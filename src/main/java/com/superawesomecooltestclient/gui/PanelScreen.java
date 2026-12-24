package com.superawesomecooltestclient.gui;

import com.superawesomecooltestclient.SuperAwesomeCoolTestClientClient;
import com.superawesomecooltestclient.module.Config;
import com.superawesomecooltestclient.module.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

/** Shared look for the mod's screens: a centered dark panel with an accent bar. */
abstract class PanelScreen extends Screen {
	static final int PANEL = 0xF0121420;
	static final int ROW = 0xC51D202D;
	static final int ROW_HOVER = 0xEE292D3D;
	static final int TEXT = 0xFFF2F2F7;
	static final int MUTED = 0xFF8E91A3;
	static final int OFF = 0xFF4A4D5E;
	static final int WIDTH = 240;

	protected int left;
	protected int top;

	protected PanelScreen(String title) {
		super(Text.literal(title));
	}

	protected abstract int panelHeight();

	@Override
	protected void init() {
		left = (width - WIDTH) / 2;
		top = (height - panelHeight()) / 2;
	}

	protected static int accent() {
		return 0xFF000000 | Modules.HIGHLIGHTER.color();
	}

	// Plain dim instead of the vanilla blur, so you can preview the highlight behind the menu.
	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, width, height, 0x70000000);
	}

	protected void drawPanel(DrawContext context) {
		// Layered translucent edges and a soft offset shadow give the panel depth.
		context.fill(left - 4, top + 5, left + WIDTH + 4, top + panelHeight() + 5, 0x36000000);
		context.fill(left - 1, top - 1, left + WIDTH + 1, top + panelHeight() + 1, 0x552D3347);
		context.fill(left, top, left + WIDTH, top + panelHeight(), PANEL);
		int color = accent();
		for (int px = 0; px < WIDTH; px++) {
			float t = px / (float) WIDTH;
			int r = (int) (((color >> 16) & 255) * (1f - t * 0.42f));
			int g = (int) (((color >> 8) & 255) * (1f - t * 0.12f) + 32 * t);
			int b = (int) ((color & 255) * (1f - t * 0.25f) + 24 * t);
			context.fill(left + px, top, left + px + 1, top + 2, 0xFF000000 | r << 16 | g << 8 | b);
		}
		context.fill(left + 12, top + 27, left + WIDTH - 12, top + 28, 0x333C4052);
		context.drawTextWithShadow(textRenderer, title, left + 12, top + 11, TEXT);
	}

	protected void drawSwitch(DrawContext context, int x, int y, boolean on) {
		context.fill(x - 1, y - 1, x + 25, y + 13, on ? 0x884A75FF : 0x554A4D5E);
		context.fill(x, y, x + 24, y + 12, on ? accent() : OFF);
		int knob = on ? x + 14 : x + 2;
		context.fill(knob, y + 2, knob + 8, y + 10, TEXT);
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
	public void removed() {
		Config.save();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}
