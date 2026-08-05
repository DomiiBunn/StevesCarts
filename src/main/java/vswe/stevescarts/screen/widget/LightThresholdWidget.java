package vswe.stevescarts.screen.widget;

import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import vswe.stevescarts.StevesCarts;

/**
 * Replaces Cotton {@code WLightThreshold}: a 46&times;9 slider selecting a light threshold 0..15.
 * Clicking maps the local X onto {@code [0,15]} and calls the setter; the module wires that value to the
 * server over the message bus. {@code light_threshold.png} is 128&times;32.
 *
 * <p>The {@code BAR} marker's V range is intentionally inverted ({@code 0.5 -> 0.1953125}) — preserved
 * verbatim so the marker samples flipped, exactly as the original.</p>
 */
public class LightThresholdWidget extends Widget {

	public static final TexRegion BG_NORMAL = new TexRegion(StevesCarts.id("textures/gui/light_threshold.png"), 0.0F, 0.0F, 0.359375F, 0.28125F);
	public static final TexRegion BG_HOVERED = new TexRegion(StevesCarts.id("textures/gui/light_threshold.png"), 0.359375F, 0F, 0.71875F, 0.28125F);
	public static final TexRegion FG = new TexRegion(StevesCarts.id("textures/gui/light_threshold.png"), 0.0F, 0.28125F, 0.34375F, 0.5F);
	public static final TexRegion BAR = new TexRegion(StevesCarts.id("textures/gui/light_threshold.png"), 0.0F, 0.5F, 0.0078125F, 0.1953125F);

	private final IntSupplier lightSupplier;
	private int current;
	private final IntConsumer setter;

	public LightThresholdWidget(IntSupplier lightSupplier, int current, IntConsumer setter) {
		this.lightSupplier = lightSupplier;
		this.current = current;
		this.setter = setter;
		this.width = 46;
		this.height = 9;
	}

	@Override
	public boolean mouseClicked(double mx, double my, int button, int leftPos, int topPos) {
		if (withinBounds(mx, my, leftPos, topPos)) {
			double localX = mx - (leftPos + x);
			int light = (int) ((localX / this.width) * 15);
			this.current = Mth.clamp(light, 0, 15);
			this.setter.accept(this.current);
			return true;
		}
		return false;
	}

	@Override
	public List<Component> getTooltip(int mx, int my) {
		if (mx < 0 || my < 0 || mx >= width || my >= height) {
			return List.of();
		}
		return List.of(
				Component.translatable("screen.stevescarts.cart.threshold", this.current),
				Component.translatable("screen.stevescarts.cart.current", this.lightSupplier.getAsInt()));
	}

	@Override
	public void render(GuiGraphics g, int leftPos, int topPos, int mouseX, int mouseY, float partial) {
		int lx = leftPos + x;
		int ly = topPos + y;
		boolean hovered = isHovered(mouseX, mouseY, leftPos, topPos);
		TexRegion bg = hovered ? BG_HOVERED : BG_NORMAL;
		blit(g, bg, lx, ly, 46, 9);

		float lightFraction = Mth.clamp(this.lightSupplier.getAsInt() / 15.0F, 0.0F, 1.0F);
		int lightWidth = (int) (44 * lightFraction);
		float lightU = 0.34375F * lightFraction;
		if (lightWidth > 0) {
			blit(g, FG.tex(), lx + 1, ly + 1, lightWidth, 7, FG.u1(), FG.v1(), lightU, FG.v2(), 0xFFFFFFFF);
		}

		int barX = (int) ((this.current / 15.0) * 44) + 1;
		blit(g, BAR, lx + barX, ly + 1, 1, 7);
	}
}
