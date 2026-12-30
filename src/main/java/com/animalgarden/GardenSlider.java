package com.animalgarden;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/**
 * One slider for one chance in percent (0 to 100). A yellow tick on the track
 * marks the default value, so the default is always visible. The handle snaps
 * to the default value when dragged past it, like the FOV slider snaps to
 * Normal: it holds for a moment, then moves on if you keep dragging.
 */
public class GardenSlider extends SliderWidget {
	/** How close to the default (as a fraction of the whole track) the handle catches. */
	private static final double SNAP_ZONE = 0.04;
	/** How long the handle holds on the default, in milliseconds. */
	private static final long SNAP_HOLD_MS = 350L;

	private final GardenConfig.Slider slider;
	private boolean snapLatched = false;
	private boolean snapReleased = false;
	private long snapStartMs = 0L;

	public GardenSlider(int x, int y, int width, int height, GardenConfig.Slider slider) {
		super(x, y, width, height, Text.empty(), currentFraction(slider));
		this.slider = slider;
		this.updateMessage();
	}

	private static double currentFraction(GardenConfig.Slider slider) {
		int value = GardenConfig.get(slider.key());
		return (value - GardenConfig.MIN) / (double) (GardenConfig.MAX - GardenConfig.MIN);
	}

	private double defaultFraction() {
		return (this.slider.defaultValue() - GardenConfig.MIN)
				/ (double) (GardenConfig.MAX - GardenConfig.MIN);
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
		this.resetSnap();
		this.setValue(this.defaultFraction());
		this.updateMessage();
	}

	private void resetSnap() {
		this.snapLatched = false;
		this.snapReleased = false;
		this.snapStartMs = 0L;
	}

	/**
	 * Snap to the default value, like the FOV slider snaps to Normal.
	 * While the handle is near the default (or crosses it), it holds on the
	 * default for SNAP_HOLD_MS. After that, dragging on moves the handle away.
	 */
	@Override
	protected void setValue(double newValue) {
		double def = this.defaultFraction();
		boolean inZone = Math.abs(newValue - def) <= SNAP_ZONE;
		boolean crosses = (this.value < def && newValue > def) || (this.value > def && newValue < def);

		if (!this.snapReleased && (inZone || crosses)) {
			long now = System.currentTimeMillis();
			if (!this.snapLatched) {
				this.snapLatched = true;
				this.snapStartMs = now;
			}

			// Hold on the default. After the hold time, let the handle move on.
			if (now - this.snapStartMs >= SNAP_HOLD_MS) {
				this.snapReleased = true;
			}
			super.setValue(def);
			return;
		}

		if (!inZone) {
			// Far from the default: the snap can catch again next time.
			this.snapLatched = false;
			this.snapReleased = false;
		}

		super.setValue(newValue);
	}

	@Override
	public void onRelease(Click click) {
		super.onRelease(click);
		this.resetSnap();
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
		double defaultFraction = this.defaultFraction();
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
