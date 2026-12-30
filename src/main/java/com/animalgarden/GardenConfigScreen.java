package com.animalgarden;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Slider screen for every chance in Animal Garden. Each row has a slider with
 * a yellow tick at its default value and its own Reset button.
 */
public class GardenConfigScreen extends Screen {
	private static final int ROW_HEIGHT = 25;
	private static final int SLIDER_WIDTH = 240;
	private static final int RESET_WIDTH = 55;
	private static final int GAP = 4;

	private final Screen parent;
	private final List<GardenSlider> sliders = new ArrayList<>();

	public GardenConfigScreen(Screen parent) {
		super(Text.translatable("screen.animalgarden.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.sliders.clear();

		int centerX = this.width / 2;
		int totalWidth = SLIDER_WIDTH + GAP + RESET_WIDTH;
		int left = centerX - totalWidth / 2;
		int rows = GardenConfig.SLIDERS.size();
		int startY = Math.max(40, (this.height - rows * ROW_HEIGHT) / 2 - 6);

		for (int i = 0; i < rows; i++) {
			GardenConfig.Slider slider = GardenConfig.SLIDERS.get(i);
			int y = startY + i * ROW_HEIGHT;

			GardenSlider widget = new GardenSlider(left, y, SLIDER_WIDTH, 20, slider);
			this.addDrawableChild(widget);
			this.sliders.add(widget);

			this.addDrawableChild(ButtonWidget.builder(
							Text.translatable("screen.animalgarden.reset"),
							button -> {
								GardenConfig.reset(slider.key());
								GardenConfig.save();
								widget.setValueFromDefault();
							})
					.dimensions(left + SLIDER_WIDTH + GAP, y, RESET_WIDTH, 20)
					.build());
		}

		int footerY = startY + rows * ROW_HEIGHT + 10;
		int halfWidth = (totalWidth - GAP) / 2;

		this.addDrawableChild(ButtonWidget.builder(
						Text.translatable("screen.animalgarden.reset_all"),
						button -> {
							GardenConfig.resetAll();
							GardenConfig.save();
							for (GardenSlider widget : this.sliders) {
								widget.setValueFromDefault();
							}
						})
				.dimensions(left, footerY, halfWidth, 20)
				.build());

		this.addDrawableChild(ButtonWidget.builder(
						Text.translatable("screen.animalgarden.done"),
						button -> this.close())
				.dimensions(left + halfWidth + GAP, footerY, halfWidth, 20)
				.build());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);

		int centerX = this.width / 2;
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, 15, 0xFFFFFFFF);

		int rows = GardenConfig.SLIDERS.size();
		int startY = Math.max(40, (this.height - rows * ROW_HEIGHT) / 2 - 6);
		context.drawCenteredTextWithShadow(this.textRenderer,
				Text.translatable("screen.animalgarden.hint"),
				centerX, startY - 12, 0xFFE0E0E0);
	}

	@Override
	public void close() {
		this.client.setScreen(this.parent);
	}
}
