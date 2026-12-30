package com.animalgarden;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/**
 * One slider for one chance in percent (0 to 100). A yellow tick on the track
 * marks the default value, so the default is always visible.
 */
public class GardenSlider extends SliderWidget {
	private final GardenConfig.Slider slider;

	public GardenSlider(int x, int y, int width, int height, GardenConfig.Slider slider) {
		super(x, y, width, height, Text.empty(), currentFraction(slider));
		this.slider = slider;
		this.updateMessage();
	}

	private static double currentFraction(GardenConfig.Slider slider) {
		int value = GardenConfig.get(slider.key());
		return (value - GardenConfig.MIN) / (double) (GardenConfig.MAX - GardenConfig.MIN);
	}

	public int getPercent() {
		int range = GardenConfig.MAX - GardenConfig.MIN;
		return GardenConfig.MIN + (int) Math.round(this.value * range);
	}

	public GardenConfig.Slider getSlider() {
		return this.slider;
	}

	/** Moves the handle back to the default value of this slider. */
	public void setValueFromDefault() {
		double fraction = (this.slider.defaultValue() - GardenConfig.MIN)
				/ (double) (GardenConfig.MAX - GardenConfig.MIN);
		this.setValue(fraction);
		this.updateMessage();
	}

	@Override
	protected void updateMessage() {
		this.setMessage(Text.translatable(this.slider.labelKey(), this.getPercent(), this.slider.defaultValue()));
	}

	@Override
	protected void applyValue() {
		GardenConfig.set(this.slider.key(), this.getPercent());
		GardenConfig.save();
		this.updateMessage();
	}

	@Override
	public void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
		super.renderWidget(context, mouseX, mouseY, delta);

		// Yellow tick on the track at the default value.
		int range = GardenConfig.MAX - GardenConfig.MIN;
		double defaultFraction = (this.slider.defaultValue() - GardenConfig.MIN) / (double) range;
		int trackLeft = this.getX() + 4;
		int trackWidth = this.getWidth() - 8;
		int markerX = trackLeft + (int) Math.round(trackWidth * defaultFraction);

		// Draw a 2 pixel wide yellow tick from top to bottom of the widget.
		context.fill(markerX, this.getY(), markerX + 2, this.getY() + this.getHeight(), 0xFFFFFF55);
		// And a second, darker edge so it stands out on the track and on the handle.
		context.fill(markerX - 1, this.getY() + 2, markerX, this.getY() + this.getHeight() - 2, 0xFFB8860B);
		context.fill(markerX + 2, this.getY() + 2, markerX + 3, this.getY() + this.getHeight() - 2, 0xFFB8860B);
	}
}
