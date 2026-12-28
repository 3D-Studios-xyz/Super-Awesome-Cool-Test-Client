package com.superawesomecooltestclient.gui;

import com.superawesomecooltestclient.module.Module;
import com.superawesomecooltestclient.module.Modules;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;

public class ClickGuiScreen extends PanelScreen {
	private static final int ROW_H = 28;
	private static final int STEP = 32;

	public ClickGuiScreen() { super("Modules"); }

	@Override
	protected int panelHeight() { return 16 + Modules.ALL.size() * STEP; }

	private int rowY(int i) { return top + 8 + i * STEP; }

	@Override
	public void render(DrawContext c, int mouseX, int mouseY, float delta) {
		beginReveal(c);
		drawPanel(c);
		for (int i = 0; i < Modules.ALL.size(); i++) {
			Module m = Modules.ALL.get(i);
			int y = rowY(i);
			boolean hover = inside(mouseX, mouseY, left + 8, y, WIDTH - 16, ROW_H);
			shape(c, left + 8, y, WIDTH - 16, ROW_H, 5, hover ? ROW_HOVER : ROW);
			if (m.enabled) shape(c, left + 10, y + 6, 3, 16, 1, GREEN);
			// Reserve separate space for the label, settings button and switch.
			String label = textRenderer.trimToWidth(m.name, 146);
			int labelX = left + 16 + (146 - textRenderer.getWidth(label)) / 2;
			c.drawTextWithShadow(textRenderer, label, labelX, y + 10, m.enabled ? GREEN : TEXT);
			if (m.hasSettings()) {
				boolean overGear = inside(mouseX, mouseY, left + 170, y + 3, 24, 22);
				shape(c, left + 170, y + 3, 24, 22, 4, overGear ? OFF : 0x55272D39);
				gear(c, left + 176, y + 8, overGear ? TEXT : MUTED);
			}
			drawSwitch(c, left + 200, y + 7, m.enabled, m);
		}
		endReveal(c);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		for (int i = 0; i < Modules.ALL.size(); i++) {
			Module m = Modules.ALL.get(i);
			int y = rowY(i);
			if (!inside(click.x(), click.y(), left + 8, y, WIDTH - 16, ROW_H)) continue;
			boolean gear = inside(click.x(), click.y(), left + 170, y + 3, 24, 22);
			if (m.hasSettings() && (click.button() == 1 || (click.button() == 0 && gear))) {
				PanelScreen screen = m == Modules.AUTO_CRYSTAL ? new AutoCrystalSettingsScreen(this)
						: new HighlighterSettingsScreen(this);
				screen.setRevealOrigin(y + ROW_H / 2);
				client.setScreen(screen);
			} else if (click.button() == 0) {
				m.enabled = !m.enabled;
			}
			return true;
		}
		return super.mouseClicked(click, doubled);
	}
}
