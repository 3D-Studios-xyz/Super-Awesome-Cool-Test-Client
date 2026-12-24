package com.superawesomecooltestclient.gui;

import com.superawesomecooltestclient.module.HighlighterModule;
import com.superawesomecooltestclient.module.Modules;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.math.MathHelper;

public class HighlighterSettingsScreen extends PanelScreen {
	private static final String[] LABELS = {"Hue", "Saturation", "Brightness"};
	private static final int BAR_X = 80;
	private static final int BAR_W = 148;

	private final Screen parent;
	private final HighlighterModule module = Modules.HIGHLIGHTER;
	private int dragging = -1;

	public HighlighterSettingsScreen(Screen parent) {
		super("Highlighter Settings");
		this.parent = parent;
	}

	@Override
	protected int panelHeight() {
		return 166;
	}

	private int sliderY(int i) {
		return top + 32 + i * 22;
	}

	private float value(int i) {
		return i == 0 ? module.hue : i == 1 ? module.saturation : module.brightness;
	}

	private void setFromMouse(double mouseX) {
		float v = MathHelper.clamp((float) (mouseX - left - BAR_X) / BAR_W, 0f, 1f);
		if (dragging == 0) module.hue = Math.min(v, 0.999f);
		else if (dragging == 1) module.saturation = v;
		else if (dragging == 2) module.brightness = Math.max(v, 0.2f);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		drawPanel(context);
		context.fill(left + WIDTH - 36, top + 10, left + WIDTH - 12, top + 22, accent());

		for (int i = 0; i < 3; i++) {
			int y = sliderY(i);
			context.drawTextWithShadow(textRenderer, LABELS[i], left + 12, y + 3, TEXT);
			context.fill(left + BAR_X - 1, y + 1, left + BAR_X + BAR_W + 1, y + 13, 0xFF0B0D14);
			// Each bar is a gradient showing what that slider will do.
			for (int px = 0; px < BAR_W; px++) {
				float t = px / (float) (BAR_W - 1);
				int rgb = MathHelper.hsvToRgb(
						i == 0 ? t * 0.999f : module.hue,
						i == 1 ? t : i == 0 ? 0.8f : module.saturation,
						i == 2 ? t : i == 0 ? 1f : module.brightness);
				context.fill(left + BAR_X + px, y + 2, left + BAR_X + px + 1, y + 12, 0xFF000000 | rgb);
			}
			int knob = left + BAR_X + (int) (value(i) * BAR_W);
			context.fill(knob - 3, y - 1, knob + 3, y + 15, 0x885B9BFF);
			context.fill(knob - 2, y, knob + 2, y + 14, TEXT);
		}

		context.drawTextWithShadow(textRenderer, "Rainbow", left + 12, top + 100, TEXT);
		drawSwitch(context, left + BAR_X, top + 98, module.rainbow);

		int count = client.world == null ? 0
				: (int) client.world.getPlayers().stream().filter(p -> p != client.player).count();
		context.drawTextWithShadow(textRenderer, "Players loaded: " + count, left + 12, top + 120, MUTED);

		button(context, mouseX, mouseY, left + 12, "Reset color");
		button(context, mouseX, mouseY, left + WIDTH - 108, "Back");
	}

	private void button(DrawContext context, int mouseX, int mouseY, int x, String label) {
		int y = top + 138;
		context.fill(x, y, x + 96, y + 18, inside(mouseX, mouseY, x, y, 96, 18) ? ROW_HOVER : ROW);
		context.drawCenteredTextWithShadow(textRenderer, label, x + 48, y + 5, TEXT);
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		double x = click.x();
		double y = click.y();
		if (click.button() != 0) return super.mouseClicked(click, doubled);

		for (int i = 0; i < 3; i++) {
			if (inside(x, y, left + BAR_X - 2, sliderY(i), BAR_W + 4, 14)) {
				dragging = i;
				setFromMouse(x);
				return true;
			}
		}
		if (inside(x, y, left + BAR_X, top + 98, 24, 12)) {
			module.rainbow = !module.rainbow;
		} else if (inside(x, y, left + 12, top + 138, 96, 18)) {
			module.hue = HighlighterModule.DEFAULT_HUE;
			module.saturation = HighlighterModule.DEFAULT_SATURATION;
			module.brightness = HighlighterModule.DEFAULT_BRIGHTNESS;
			module.rainbow = false;
		} else if (inside(x, y, left + WIDTH - 108, top + 138, 96, 18)) {
			close();
		}
		return true;
	}

	@Override
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		if (dragging < 0) return super.mouseDragged(click, offsetX, offsetY);
		setFromMouse(click.x());
		return true;
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = -1;
		return super.mouseReleased(click);
	}

	@Override
	public void close() {
		client.setScreen(parent);
	}
}
