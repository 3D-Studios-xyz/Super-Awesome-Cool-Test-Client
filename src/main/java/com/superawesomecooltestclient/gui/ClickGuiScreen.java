package com.superawesomecooltestclient.gui;

import com.superawesomecooltestclient.module.Module;
import com.superawesomecooltestclient.module.Modules;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;

public class ClickGuiScreen extends PanelScreen {
	private static final int ROW_H = 32;

	public ClickGuiScreen() {
		super("Super Awesome Cool Test Client");
	}

	@Override
	protected int panelHeight() {
		return 32 + Modules.ALL.size() * (ROW_H + 4) + 20;
	}

	private int rowY(int i) {
		return top + 32 + i * (ROW_H + 4);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		drawPanel(context);
		float pulse = 0.5f + 0.5f * (float) Math.sin(System.nanoTime() / 650_000_000.0);
		for (int i = 0; i < Modules.ALL.size(); i++) {
			Module m = Modules.ALL.get(i);
			int y = rowY(i);
			boolean hover = inside(mouseX, mouseY, left + 8, y, WIDTH - 16, ROW_H);
			context.fill(left + 8, y + 1, left + WIDTH - 8, y + ROW_H + 1, 0x28000000);
			context.fill(left + 8, y, left + WIDTH - 8, y + ROW_H, hover ? ROW_HOVER : ROW);
			if (hover) context.fill(left + 8, y + 3, left + 10, y + ROW_H - 3, accent());
			if (m.enabled) context.fill(left + 12, y + 6, left + 14, y + 8, 0xFF000000 | ((int)(100 + 155 * pulse) << 16) | 0x004CFF);
			context.drawTextWithShadow(textRenderer, m.name, left + 16, y + 5, TEXT);
			context.drawTextWithShadow(textRenderer, m.description, left + 16, y + 19, MUTED);
			drawSwitch(context, left + WIDTH - 40, y + 4, m.enabled);
			if (m.hasSettings()) {
				context.drawTextWithShadow(textRenderer, "⚙", left + WIDTH - 24, y + 20, MUTED);
			}
		}
		context.drawCenteredTextWithShadow(textRenderer, "Click to toggle · Right-click for settings",
				width / 2, top + panelHeight() - 14, MUTED);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		for (int i = 0; i < Modules.ALL.size(); i++) {
			Module m = Modules.ALL.get(i);
			int y = rowY(i);
			if (!inside(click.x(), click.y(), left + 8, y, WIDTH - 16, ROW_H)) continue;

			boolean gear = inside(click.x(), click.y(), left + WIDTH - 32, y + 17, 24, 15);
			if (m.hasSettings() && (click.button() == 1 || gear)) {
				// Highlighter is the only module with settings so far.
				client.setScreen(new HighlighterSettingsScreen(this));
			} else if (click.button() == 0) {
				m.enabled = !m.enabled;
			}
			return true;
		}
		return super.mouseClicked(click, doubled);
	}
}
