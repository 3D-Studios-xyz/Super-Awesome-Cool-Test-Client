package com.superawesomecooltestclient.gui;

import com.superawesomecooltestclient.module.AutoCrystalModule;
import com.superawesomecooltestclient.module.Modules;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.math.MathHelper;

public class AutoCrystalSettingsScreen extends PanelScreen {
	private static final int BAR_X = 16;
	private static final int BAR_W = WIDTH - 32;
	private final Screen parent;
	private boolean dragging;

	public AutoCrystalSettingsScreen(Screen parent) {
		super("Auto Crystal Settings");
		this.parent = parent;
	}

	@Override
	protected int panelHeight() {
		return 116;
	}

	private void setRate(double mouseX) {
		float fraction = MathHelper.clamp((float) (mouseX - left - BAR_X) / BAR_W, 0f, 1f);
		Modules.AUTO_CRYSTAL.rate = 1 + Math.round(fraction * 19);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		beginReveal(context);
		drawPanel(context);
		int rate = Modules.AUTO_CRYSTAL.rate;
		context.drawTextWithShadow(textRenderer, "Attempts per second: " + rate, left + 12, top + 36, TEXT);
		int y = top + 55;
		int x = left + BAR_X;
		int filled = Math.round(animate("rate", (rate - 1) / 19f) * BAR_W);
		context.fill(x, y, x + BAR_W, y + 8, OFF);
		shape(context, x, y, filled, 8, 4, GREEN);
		context.fill(x + filled - 2, y - 3, x + filled + 2, y + 11, TEXT);
		context.drawTextWithShadow(textRenderer, "1/s", x, y + 15, MUTED);
		context.drawTextWithShadow(textRenderer, "20/s", x + BAR_W - 24, y + 15, MUTED);
		context.fill(left + 72, top + 92, left + 168, top + 110,
				inside(mouseX, mouseY, left + 72, top + 92, 96, 18) ? ROW_HOVER : ROW);
		context.drawCenteredTextWithShadow(textRenderer, "Back", left + 120, top + 97, TEXT);
		endReveal(context);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		if (click.button() != 0) return super.mouseClicked(click, doubled);
		if (inside(click.x(), click.y(), left + BAR_X - 4, top + 49, BAR_W + 8, 20)) {
			dragging = true;
			setRate(click.x());
			return true;
		}
		if (inside(click.x(), click.y(), left + 72, top + 92, 96, 18)) {
			close();
			return true;
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		if (!dragging) return super.mouseDragged(click, offsetX, offsetY);
		setRate(click.x());
		return true;
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = false;
		return super.mouseReleased(click);
	}

	@Override
	public void close() {
		client.setScreen(parent);
	}
}
