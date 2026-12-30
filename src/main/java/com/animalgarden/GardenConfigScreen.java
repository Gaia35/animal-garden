package com.animalgarden;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CyclingButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Slider screen for every chance in Animal Garden. Each row has a slider with
 * a yellow tick at its default value and its own Reset button. Below the
 * sliders is one on/off option with its own Reset button.
 */
public class GardenConfigScreen extends Screen {
	private static final int ROW_HEIGHT = 23;
	private static final int SLIDER_WIDTH = 240;
	private static final int RESET_WIDTH = 55;
	private static final int GAP = 4;

	private final Screen parent;
	private final List<GardenSlider> sliders = new ArrayList<>();
	private final List<CyclingButtonWidget<Boolean>> toggles = new ArrayList<>();
	private final List<GardenConfig.Toggle> toggleDefs = new ArrayList<>();

	public GardenConfigScreen(Screen parent) {
		super(Text.translatable("screen.animalgarden.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.sliders.clear();
		this.toggles.clear();
		this.toggleDefs.clear();

		int centerX = this.width / 2;
		int totalWidth = SLIDER_WIDTH + GAP + RESET_WIDTH;
		int left = centerX - totalWidth / 2;
		int rows = GardenConfig.SLIDERS.size() + GardenConfig.TOGGLES.size();
		int startY = Math.max(34, (this.height - rows * ROW_HEIGHT) / 2 - 10);

		int row = 0;

		for (GardenConfig.Slider slider : GardenConfig.SLIDERS) {
			int y = startY + row * ROW_HEIGHT;
			row++;

			GardenSlider widget = new GardenSlider(left, y, SLIDER_WIDTH, 20, slider);
			this.addDrawableChild(widget);
			this.sliders.add(widget);

			this.addDrawableChild(ButtonWidget.builder(
							Text.translatable("screen.animalgarden.reset"),
							button -> {
								GardenConfig.reset(slider.key());
								GardenConfig.save();
								// Put the handle back on the default.
								widget.setValueFromDefault();
							})
					.dimensions(left + SLIDER_WIDTH + GAP, y, RESET_WIDTH, 20)
					.build());
		}

		for (GardenConfig.Toggle toggle : GardenConfig.TOGGLES) {
			int y = startY + row * ROW_HEIGHT;
			row++;

			CyclingButtonWidget<Boolean> widget = CyclingButtonWidget.onOffBuilder(GardenConfig.getBoolean(toggle.key()))
					.build(left, y, SLIDER_WIDTH, 20, Text.translatable(toggle.labelKey()),
							(button, value) -> {
								GardenConfig.setBoolean(toggle.key(), value);
								GardenConfig.save();
							});
			this.addDrawableChild(widget);
			this.toggles.add(widget);
			this.toggleDefs.add(toggle);

			this.addDrawableChild(ButtonWidget.builder(
							Text.translatable("screen.animalgarden.reset"),
							button -> {
								GardenConfig.reset(toggle.key());
								GardenConfig.save();
								widget.setValue(toggle.defaultValue());
							})
					.dimensions(left + SLIDER_WIDTH + GAP, y, RESET_WIDTH, 20)
					.build());
		}

		int footerY = startY + rows * ROW_HEIGHT + 8;
		int halfWidth = (totalWidth - GAP) / 2;

		this.addDrawableChild(ButtonWidget.builder(
						Text.translatable("screen.animalgarden.reset_all"),
						button -> {
							GardenConfig.resetAll();
							GardenConfig.save();
							for (GardenSlider widget : this.sliders) {
								widget.setValueFromDefault();
							}
							for (int i = 0; i < this.toggles.size(); i++) {
								this.toggles.get(i).setValue(this.toggleDefs.get(i).defaultValue());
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
		context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, 10, 0xFFFFFFFF);

		int rows = GardenConfig.SLIDERS.size() + GardenConfig.TOGGLES.size();
		int startY = Math.max(34, (this.height - rows * ROW_HEIGHT) / 2 - 10);
		context.drawCenteredTextWithShadow(this.textRenderer,
				Text.translatable("screen.animalgarden.hint"),
				centerX, startY - 12, 0xFFE0E0E0);
	}

	@Override
	public void close() {
		this.client.setScreen(this.parent);
	}
}
